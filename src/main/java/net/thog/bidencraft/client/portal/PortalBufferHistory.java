package net.thog.bidencraft.client.portal;

import it.unimi.dsi.fastutil.ints.IntList;
import net.irisshaders.iris.targets.RenderTarget;
import net.irisshaders.iris.targets.RenderTargets;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL45C;
import org.lwjgl.opengl.GLCapabilities;

import java.nio.ByteBuffer;
import java.util.List;
import java.util.UUID;

public class PortalBufferHistory {
    private final PortalViewStates<Saved[]> states = new PortalViewStates<>(PortalBufferHistory::free);

    private record Saved(int texture, int width, int height, int format) {
    }

    public void select(List<UUID> view, RenderTargets targets, IntList cleared) {
        List<UUID> live = this.states.getLive();
        if (view.equals(live) || !isSupported()) return;

        int count = targets.getRenderTargetCount();
        if (live != null) {
            Saved[] saved = this.states.get(live);
            if (saved == null) saved = new Saved[count];
            for (int i = 0; i < count; i++) {
                RenderTarget target = targets.get(i);
                if (target == null || cleared.contains(i)) continue;
                if (!fits(saved[i], target)) {
                    if (saved[i] != null) GL45C.glDeleteTextures(saved[i].texture);
                    saved[i] = create(target);
                }
                copy(target.getMainTexture(), saved[i].texture, target);
            }
            this.states.put(live, saved);
        }

        Saved[] saved = this.states.get(view);
        for (int i = 0; i < count; i++) {
            RenderTarget target = targets.get(i);
            if (target == null || cleared.contains(i)) continue;
            if (saved != null && fits(saved[i], target)) {
                copy(saved[i].texture, target.getMainTexture(), target);
            } else {
                boolean integer = target.getInternalFormat().getPixelFormat().isInteger();
                GL45C.glClearTexImage(target.getMainTexture(), 0, integer ? GL45C.GL_RGBA_INTEGER : GL45C.GL_RGBA,
                        integer ? GL45C.GL_INT : GL45C.GL_FLOAT, (ByteBuffer) null);
            }
        }
        this.states.setLive(view);
    }

    private static boolean isSupported() {
        GLCapabilities gl = GL.getCapabilities();
        return gl.glCreateTextures != 0L && gl.glTextureStorage2D != 0L && gl.glCopyImageSubData != 0L && gl.glClearTexImage != 0L;
    }

    public void close() {
        this.states.clear();
    }

    private static boolean fits(Saved saved, RenderTarget target) {
        return saved != null && saved.width == target.getWidth() && saved.height == target.getHeight()
                && saved.format == target.getInternalFormat().getGlFormat();
    }

    private static Saved create(RenderTarget target) {
        int texture = GL45C.glCreateTextures(GL45C.GL_TEXTURE_2D);
        int format = target.getInternalFormat().getGlFormat();
        GL45C.glTextureStorage2D(texture, 1, format, target.getWidth(), target.getHeight());
        return new Saved(texture, target.getWidth(), target.getHeight(), format);
    }

    private static void copy(int from, int to, RenderTarget size) {
        GL45C.glCopyImageSubData(from, GL45C.GL_TEXTURE_2D, 0, 0, 0, 0, to, GL45C.GL_TEXTURE_2D, 0, 0, 0, 0,
                size.getWidth(), size.getHeight(), 1);
    }

    private static void free(Saved[] saved) {
        for (Saved texture : saved) {
            if (texture != null) GL45C.glDeleteTextures(texture.texture);
        }
    }
}
