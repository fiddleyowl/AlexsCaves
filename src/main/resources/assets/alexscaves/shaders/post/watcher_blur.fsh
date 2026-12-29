#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:globals.glsl>

uniform sampler2D DiffuseSampler;
uniform sampler2D BlurSampler;

layout(std140) uniform ViewConfig {
    float _FOV;
};

layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;

void main() {
    vec4 ScaledTexel = texture(DiffuseSampler, texCoord);
    vec4 BlurTexel = texture(BlurSampler, texCoord);
    float distance = length(vec3(1., (2.*texCoord - 1.) * vec2(ScreenSize.x/ScreenSize.y, 1.) * tan(radians(_FOV / 2.))));
    float circleDistance = (distance * distance);
    vec4 OutTexel = ScaledTexel - BlurTexel + BlurTexel * circleDistance;
    fragColor = vec4(OutTexel.rgb, 1.0);
}
