#version 330

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>

in vec3 Position;

#ifdef PORTAL_NEAR
out float clipDepth;
#endif

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
#ifdef PORTAL_NEAR
    clipDepth = gl_Position.z;
    gl_Position.z = -gl_Position.w * 0.9999;
#endif
}
