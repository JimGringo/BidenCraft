#version 330

uniform sampler2D Sampler0;

#ifdef PORTAL_NEAR
in float clipDepth;
#endif

out vec4 fragColor;

void main() {
    fragColor = vec4(texelFetch(Sampler0, ivec2(gl_FragCoord.xy), 0).rgb, 1.0);
#ifdef PORTAL_NEAR
    gl_FragDepth = clamp(clipDepth * gl_FragCoord.w * 0.5 + 0.5, 0.0, 1.0);
#ifdef BEHIND_HAND
    gl_FragDepth = max(gl_FragDepth, 0.57);
#endif
#endif
}
