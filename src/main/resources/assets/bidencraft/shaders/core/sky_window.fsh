#version 330

uniform sampler2D Sampler0;

in vec3 viewDir;

out vec4 fragColor;

const float PI = 3.14159265;

void main() {
    vec3 d = normalize(viewDir);
    float u = atan(d.x, -d.z) / (2.0 * PI) + 0.5;
    float v = acos(clamp(d.y, -1.0, 1.0)) / PI;
    fragColor = vec4(texture(Sampler0, vec2(u, v)).rgb, 1.0);
}
