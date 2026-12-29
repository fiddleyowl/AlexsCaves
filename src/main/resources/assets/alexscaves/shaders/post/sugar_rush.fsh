#version 330
#extension GL_ARB_separate_shader_objects : require

uniform sampler2D DiffuseSampler;

layout(std140) uniform ColorConfig {
    float Saturation;
};

layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;

void main() {
    vec3 color = texture(DiffuseSampler, texCoord).rgb;
    float luma = dot(color, vec3(0.3, 0.59, 0.11));
    fragColor = vec4((color - luma) * Saturation + luma, 1.0);
}
