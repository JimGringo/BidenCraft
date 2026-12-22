package net.thog.bidencraft.client.portal;

import net.fabricmc.loader.api.FabricLoader;
import net.irisshaders.iris.api.v0.IrisApi;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PortalShaders {
    public static final String CLIP_UNIFORM = "bidencraft_portalClip";
    public static final String OPENING_UNIFORM = "bidencraft_portalOpening";

    public static final String SUN_TURN_UNIFORM = "bidencraft_sunTurn";

    private static final boolean IRIS = FabricLoader.getInstance().isModLoaded("iris");
    private static final Pattern MAIN = Pattern.compile("void\\s+main\\s*\\(\\s*(void)?\\s*\\)\\s*\\{");
    private static final Pattern VIEW_UNIFORM = Pattern.compile("uniform\\s+mat4\\s+gbufferModelView\\s*;");
    private static final Pattern SUN_VECTOR = Pattern.compile("gbufferModelView\\s*\\*\\s*(?=vec4\\s*\\(\\s*vec3\\s*\\(\\s*-\\s*sin\\s*\\()");
    private static Vector4f clip = new Vector4f(0.0F, 0.0F, 0.0F, 1.0F);
    private static Matrix4f opening = new Matrix4f();

    public static boolean isPackInUse() {
        return IRIS && IrisApi.getInstance().isShaderPackInUse();
    }

    public static Vector4f getClip() {
        return new Vector4f(clip);
    }

    public static Matrix4f getOpening() {
        return opening;
    }

    public static void setOpening(Vector4f center, Vector4f side, Vector4f up, int width, int height) {
        Matrix3f window = new Matrix3f(2.0F / width, 0.0F, 0.0F, 0.0F, 2.0F / height, 0.0F, -1.0F, -1.0F, 1.0F);
        opening = new Matrix4f(new Matrix3f(
                side.x, side.y, side.w,
                up.x, up.y, up.w,
                center.x, center.y, center.w).invert().mul(window));
    }

    public static void setClip(@Nullable Vector4f plane, int width, int height) {
        clip = plane == null ? new Vector4f(0.0F, 0.0F, 0.0F, 1.0F) : new Vector4f(
                2.0F * plane.x / width,
                2.0F * plane.y / height,
                2.0F * plane.z,
                plane.w - plane.x - plane.y - plane.z);
    }

    public static String turnSun(String source) {
        if (!VIEW_UNIFORM.matcher(source).find()) return source;

        Matcher sun = SUN_VECTOR.matcher(source);
        if (!sun.find()) return source;
        return VIEW_UNIFORM.matcher(sun.replaceAll("gbufferModelView * " + SUN_TURN_UNIFORM + " * "))
                .replaceFirst("uniform mat4 gbufferModelView;\nuniform mat4 " + SUN_TURN_UNIFORM + ";");
    }

    public static String addClip(String program, String fragment) {
        if (fragment == null || program.contains("shadow") || program.contains("sky")) return fragment;

        Matcher main = MAIN.matcher(fragment);
        if (!main.find()) return fragment;
        return fragment.substring(0, main.start())
                + "uniform vec4 " + CLIP_UNIFORM + ";\n"
                + "uniform mat4 " + OPENING_UNIFORM + ";\n"
                + main.group()
                + "\nif (dot(" + CLIP_UNIFORM + ", vec4(gl_FragCoord.xyz, 1.0)) < 0.0) {\n"
                + "vec3 bidencraft_hit = mat3(" + OPENING_UNIFORM + ") * vec3(gl_FragCoord.xy, 1.0);\n"
                + "if (max(abs(bidencraft_hit.x), abs(bidencraft_hit.y)) < bidencraft_hit.z * 1.002) discard;\n"
                + "}\n"
                + fragment.substring(main.end());
    }
}
