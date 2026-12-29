#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:dynamictransforms.glsl>
#include <minecraft:projection.glsl>
#include <minecraft:light.glsl>
#include <minecraft:fog.glsl>
#include <minecraft:globals.glsl>
#include <minecraft:sample_lightmap.glsl>

layout(location = 0) in vec3 Position;
layout(location = 1) in vec4 Color;
layout(location = 2) in vec2 UV0;
layout(location = 3) in ivec2 UV1;
layout(location = 4) in ivec2 UV2;
layout(location = 5) in vec3 Normal;

uniform sampler2D Sampler1;
uniform sampler2D Sampler2;

layout(location = 5) out float sphericalVertexDistance;
layout(location = 6) out float cylindricalVertexDistance;
layout(location = 0) out vec4 vertexColor;
layout(location = 2) out vec4 lightMapColor;
layout(location = 3) out vec4 overlayColor;
layout(location = 1) out vec2 texCoord0;
layout(location = 4) out vec4 normal;

void main() {
    float animation = GameTime * 3000.0;
    float xs = cos(Position.x * 3 + animation + 0.5);
    float ys = sin(Position.y * 3 + animation);
    float zs = cos(Position.z * 3 + animation - 0.5);
    vec4 animatedPos = vec4(Position, 1) + vec4(xs * 0.05, ys * 0.05, zs * 0.05, 0);
    gl_Position = ProjMat * ModelViewMat * animatedPos;
    sphericalVertexDistance = fog_spherical_distance(animatedPos.xyz);
    cylindricalVertexDistance = fog_cylindrical_distance(animatedPos.xyz);
    vertexColor = minecraft_mix_light(Light0_Direction, Light1_Direction, Normal, Color);
    lightMapColor = sample_lightmap(Sampler2, UV2);
    overlayColor = texelFetch(Sampler1, UV1, 0);
    texCoord0 = UV0;
    normal = ProjMat * ModelViewMat * vec4(Normal, 0.0);
}
