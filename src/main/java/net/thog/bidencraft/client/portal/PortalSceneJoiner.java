package net.thog.bidencraft.client.portal;

import net.irisshaders.iris.targets.RenderTarget;
import net.irisshaders.iris.targets.RenderTargets;
import net.minecraft.client.texture.GlTexture;
import org.lwjgl.opengl.GL33C;
import org.lwjgl.opengl.GL45C;

public class PortalSceneJoiner {
    private static final String VERTEX = """
            #version 330 core
            void main() {
                gl_Position = vec4(gl_VertexID == 1 ? 3.0 : -1.0, gl_VertexID == 2 ? 3.0 : -1.0, 0.0, 1.0);
            }
            """;
    private static final String FRAGMENT = """
            #version 330 core
            uniform sampler2D scene;
            uniform sampler2D depth;
            uniform mat3 opening;
            uniform vec3 clipZ;
            uniform vec3 clipW;
            uniform bool near;
            uniform bool outside;
            out vec4 color;
            void main() {
                ivec2 pixel = ivec2(gl_FragCoord.xy);
                vec3 hit = opening * vec3(gl_FragCoord.xy, 1.0);
                bool inside = hit.z > 0.0 && max(abs(hit.x), abs(hit.y)) < hit.z;
                if (inside == outside) discard;
                if (!outside) {
                    vec3 point = vec3(hit.xy / hit.z, 1.0);
                    float portal = clamp(dot(clipZ, point) / dot(clipW, point) * 0.5 + 0.5, 0.0, 1.0);
                    if (near) portal = max(portal, 0.57);
                    if (texelFetch(depth, pixel, 0).r < portal) discard;
                }
                color = texelFetch(scene, pixel, 0);
            }
            """;
    private static final int[] CAPABILITIES = {GL33C.GL_BLEND, GL33C.GL_DEPTH_TEST, GL33C.GL_CULL_FACE, GL33C.GL_SCISSOR_TEST, GL33C.GL_STENCIL_TEST};

    private static final PortalScene PLAYER_SCENE = new PortalScene();
    private static int program;
    private static int vertexArray;
    private static int framebuffer;

    public static void join(RenderTargets targets, boolean flipped) {
        RenderTarget target = targets.get(0);
        if (target == null || !PortalBufferHistory.isSupported()) return;

        int texture = flipped ? target.getAltTexture() : target.getMainTexture();
        PortalView view = PortalRenderer.getActiveView();
        boolean surround = view != null && fits(PLAYER_SCENE, target) && PLAYER_SCENE.frame == PortalRenderer.getFrame() - 1;
        if (surround || !PortalRenderer.getVisibleViews().isEmpty()) {
            draw(target, texture, ((GlTexture) targets.getDepthTexture()).getGlId(), surround ? view.scene : null);
        }
        store(view == null ? PLAYER_SCENE : view.scene, target, texture);
    }

    private static void draw(RenderTarget target, int texture, int depth, PortalScene surrounded) {
        if (program == 0) create();
        int savedProgram = GL33C.glGetInteger(GL33C.GL_CURRENT_PROGRAM);
        int savedArray = GL33C.glGetInteger(GL33C.GL_VERTEX_ARRAY_BINDING);
        int savedDraw = GL33C.glGetInteger(GL33C.GL_DRAW_FRAMEBUFFER_BINDING);
        int savedUnit = GL33C.glGetInteger(GL33C.GL_ACTIVE_TEXTURE);
        int[] savedViewport = new int[4];
        GL33C.glGetIntegerv(GL33C.GL_VIEWPORT, savedViewport);
        int[] savedMask = new int[4];
        GL33C.glGetIntegerv(GL33C.GL_COLOR_WRITEMASK, savedMask);
        boolean[] savedCapabilities = new boolean[CAPABILITIES.length];
        for (int i = 0; i < CAPABILITIES.length; i++) {
            savedCapabilities[i] = GL33C.glIsEnabled(CAPABILITIES[i]);
            GL33C.glDisable(CAPABILITIES[i]);
        }
        int[] savedTextures = new int[2];
        int[] savedSamplers = new int[2];
        for (int i = 0; i < 2; i++) {
            GL33C.glActiveTexture(GL33C.GL_TEXTURE0 + i);
            savedTextures[i] = GL33C.glGetInteger(GL33C.GL_TEXTURE_BINDING_2D);
            savedSamplers[i] = GL33C.glGetInteger(GL33C.GL_SAMPLER_BINDING);
            GL33C.glBindSampler(i, 0);
        }

        GL33C.glBindTexture(GL33C.GL_TEXTURE_2D, depth);
        GL33C.glActiveTexture(GL33C.GL_TEXTURE0);
        GL33C.glBindFramebuffer(GL33C.GL_DRAW_FRAMEBUFFER, framebuffer);
        GL33C.glFramebufferTexture2D(GL33C.GL_DRAW_FRAMEBUFFER, GL33C.GL_COLOR_ATTACHMENT0, GL33C.GL_TEXTURE_2D, texture, 0);
        GL33C.glViewport(0, 0, target.getWidth(), target.getHeight());
        GL33C.glColorMask(true, true, true, true);
        GL33C.glUseProgram(program);
        GL33C.glBindVertexArray(vertexArray);
        for (PortalView child : PortalRenderer.getVisibleViews()) {
            if (fits(child.scene, target)) fill(child.scene, child.scene.texture, false);
        }
        if (surrounded != null) fill(surrounded, PLAYER_SCENE.texture, true);

        for (int i = 1; i >= 0; i--) {
            GL33C.glActiveTexture(GL33C.GL_TEXTURE0 + i);
            GL33C.glBindTexture(GL33C.GL_TEXTURE_2D, savedTextures[i]);
            GL33C.glBindSampler(i, savedSamplers[i]);
        }
        GL33C.glActiveTexture(savedUnit);
        for (int i = 0; i < CAPABILITIES.length; i++) {
            if (savedCapabilities[i]) GL33C.glEnable(CAPABILITIES[i]);
        }
        GL33C.glColorMask(savedMask[0] != 0, savedMask[1] != 0, savedMask[2] != 0, savedMask[3] != 0);
        GL33C.glViewport(savedViewport[0], savedViewport[1], savedViewport[2], savedViewport[3]);
        GL33C.glBindFramebuffer(GL33C.GL_DRAW_FRAMEBUFFER, savedDraw);
        GL33C.glBindVertexArray(savedArray);
        GL33C.glUseProgram(savedProgram);
    }

    private static void fill(PortalScene shape, int texture, boolean outside) {
        GL33C.glBindTexture(GL33C.GL_TEXTURE_2D, texture);
        GL33C.glUniformMatrix3fv(GL33C.glGetUniformLocation(program, "opening"), false, shape.opening.get(new float[9]));
        GL33C.glUniform3f(GL33C.glGetUniformLocation(program, "clipZ"), shape.clipZ.x, shape.clipZ.y, shape.clipZ.z);
        GL33C.glUniform3f(GL33C.glGetUniformLocation(program, "clipW"), shape.clipW.x, shape.clipW.y, shape.clipW.z);
        GL33C.glUniform1i(GL33C.glGetUniformLocation(program, "near"), shape.near ? 1 : 0);
        GL33C.glUniform1i(GL33C.glGetUniformLocation(program, "outside"), outside ? 1 : 0);
        GL33C.glDrawArrays(GL33C.GL_TRIANGLES, 0, 3);
    }

    private static boolean fits(PortalScene scene, RenderTarget target) {
        return scene.texture != 0 && scene.width == target.getWidth() && scene.height == target.getHeight()
                && scene.format == target.getInternalFormat().getGlFormat();
    }

    private static void store(PortalScene scene, RenderTarget target, int texture) {
        if (!fits(scene, target)) {
            if (scene.texture != 0) GL33C.glDeleteTextures(scene.texture);
            scene.width = target.getWidth();
            scene.height = target.getHeight();
            scene.format = target.getInternalFormat().getGlFormat();
            scene.texture = GL45C.glCreateTextures(GL33C.GL_TEXTURE_2D);
            GL45C.glTextureStorage2D(scene.texture, 1, scene.format, scene.width, scene.height);
            GL45C.glTextureParameteri(scene.texture, GL33C.GL_TEXTURE_MIN_FILTER, GL33C.GL_NEAREST);
            GL45C.glTextureParameteri(scene.texture, GL33C.GL_TEXTURE_MAG_FILTER, GL33C.GL_NEAREST);
        }
        GL45C.glCopyImageSubData(texture, GL33C.GL_TEXTURE_2D, 0, 0, 0, 0, scene.texture, GL33C.GL_TEXTURE_2D, 0, 0, 0, 0,
                scene.width, scene.height, 1);
        scene.frame = PortalRenderer.getFrame();
    }

    private static void create() {
        int vertex = compile(GL33C.GL_VERTEX_SHADER, VERTEX);
        int fragment = compile(GL33C.GL_FRAGMENT_SHADER, FRAGMENT);
        program = GL33C.glCreateProgram();
        GL33C.glAttachShader(program, vertex);
        GL33C.glAttachShader(program, fragment);
        GL33C.glLinkProgram(program);
        if (GL33C.glGetProgrami(program, GL33C.GL_LINK_STATUS) == 0) {
            throw new IllegalStateException(GL33C.glGetProgramInfoLog(program));
        }
        GL33C.glDeleteShader(vertex);
        GL33C.glDeleteShader(fragment);
        int savedProgram = GL33C.glGetInteger(GL33C.GL_CURRENT_PROGRAM);
        GL33C.glUseProgram(program);
        GL33C.glUniform1i(GL33C.glGetUniformLocation(program, "scene"), 0);
        GL33C.glUniform1i(GL33C.glGetUniformLocation(program, "depth"), 1);
        GL33C.glUseProgram(savedProgram);
        vertexArray = GL33C.glGenVertexArrays();
        framebuffer = GL33C.glGenFramebuffers();
    }

    private static int compile(int type, String source) {
        int shader = GL33C.glCreateShader(type);
        GL33C.glShaderSource(shader, source);
        GL33C.glCompileShader(shader);
        if (GL33C.glGetShaderi(shader, GL33C.GL_COMPILE_STATUS) == 0) {
            throw new IllegalStateException(GL33C.glGetShaderInfoLog(shader));
        }
        return shader;
    }
}
