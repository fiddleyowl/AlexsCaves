#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:dynamictransforms.glsl>
#include <minecraft:fog.glsl>

uniform sampler2D Sampler0;

layout(location = 5) in float sphericalVertexDistance;
layout(location = 6) in float cylindricalVertexDistance;
layout(location = 0) in vec4 vertexColor;
layout(location = 2) in vec4 lightMapColor;
layout(location = 3) in vec4 overlayColor;
layout(location = 1) in vec2 texCoord0;
layout(location = 4) in vec4 normal;

layout(location = 0) out vec4 fragColor;

void main() {
    vec4 color = texture(Sampler0, texCoord0) * vertexColor * ColorModulator;
    if (color.a < 0.1) {
        discard;
    }
    color.rgb = mix(overlayColor.rgb, color.rgb, overlayColor.a);
    color *= lightMapColor;

    float targetR = .9;
    float targetG = .3;
    float targetB = .05;

    float colorVal = color.r;
    if(color.g > colorVal){
        colorVal = color.g;
    }
    if(color.b > colorVal){
        colorVal = color.b;
    }
    vec4 ghostColor = vec4(colorVal * targetR, colorVal * targetG, colorVal * targetB, color.a);
    fragColor = apply_fog(ghostColor, sphericalVertexDistance, cylindricalVertexDistance, FogEnvironmentalStart, FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd, FogColor);
}