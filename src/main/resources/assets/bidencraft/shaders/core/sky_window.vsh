#version 330

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>

in vec3 Position;

out vec3 viewDir;

void main() {

    mat4 viewProj = ProjMat * ModelViewMat;
    gl_Position = viewProj * vec4(Position, 1.0);

    vec4 eye = inverse(viewProj) * vec4(0.0, 0.0, 1.0, 0.0);
    viewDir = Position - eye.xyz / eye.w;
}
