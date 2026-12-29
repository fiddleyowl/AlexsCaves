#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:dynamictransforms.glsl>
#include <minecraft:globals.glsl>

uniform sampler2D Sampler0;

layout(location = 0) in vec4 vertexColor;
layout(location = 1) in vec2 texCoord0;

layout(location = 0) out vec4 fragColor;

void main() {
    float animation = GameTime * 2000.0;
    float animation1 = sin(animation) + 1;
    vec4 defaultColor = texture(Sampler0, texCoord0) * vertexColor;
    if (defaultColor.a < 0.1) {
        discard;
    }
    vec4 color = vec4(0, animation1 * 0.15 + 0.85, animation1 * 0.15 + 0.85, defaultColor.a);
    fragColor = color * ColorModulator;
}