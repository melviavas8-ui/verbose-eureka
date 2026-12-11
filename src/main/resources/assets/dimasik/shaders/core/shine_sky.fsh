#version 330
#define DIMASIK_DEPTH_TO_CLIP(value) ((value) * 2.0 - 1.0)

#moj_import <dimasik:sky_atmosphere.glsl>

layout(std140) uniform ShineSky {
    mat4 InvViewProj;
    vec4 AuroraA;
    vec4 AuroraB;
    vec4 Params;
};

in vec2 TexCoord;
out vec4 fragColor;

void main() {
    vec2 ndc = TexCoord * 2.0 - 1.0;
    vec4 nearPoint = InvViewProj * vec4(ndc, DIMASIK_DEPTH_TO_CLIP(1.0), 1.0);
    vec4 farPoint = InvViewProj * vec4(ndc, DIMASIK_DEPTH_TO_CLIP(0.000001), 1.0);
    vec3 dir = normalize(farPoint.xyz * nearPoint.w - nearPoint.xyz * farPoint.w);
    vec3 color = skyShine(dir, AuroraA.rgb, AuroraB.rgb, Params.x,
            clamp(Params.z, 0.0, 1.0), clamp(Params.w, 0.0, 1.0));
    fragColor = vec4(skyTone(color * max(Params.y, 0.0)), 1.0);
}
