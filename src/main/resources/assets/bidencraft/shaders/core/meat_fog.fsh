#version 330

uniform sampler2D DepthSampler;

layout(std140) uniform MeatFog {
    mat4 InverseProjection;
    vec4 FogColor;
    float Range;
    float Strength;
    float Cover;
};

in vec2 texCoord;

out vec4 fragColor;

void main() {
    float depth = texelFetch(DepthSampler, ivec2(gl_FragCoord.xy), 0).r;
    float fog = 1.0;
    if (depth < 1.0) {
        vec4 position = InverseProjection * vec4(vec3(texCoord, depth) * 2.0 - 1.0, 1.0);
        fog = clamp(length(position.xyz / position.w) / Range, 0.0, 1.0);
    }
    fragColor = vec4(FogColor.rgb, max(fog * Strength, Cover));
}
