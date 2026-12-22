#version 330

// «Последний кадр» (ТЗ 11.2.19, 19.8 ui_panorama): the cube map captured when the player left, seen from its centre on
// a full-screen triangle. Parameters ride in DynamicTransforms (no extra uniform buffer):
//   ModelViewMat   — view → cube rotation (the inverse of vanilla CubeMap's model-view, same face conventions);
//   ModelOffset    — (tan(fov/2) · aspect, tan(fov/2), time in seconds);
//   ColorModulator — (exposure with the «breathing» light, vignette, glow, film grade amount).
uniform samplerCube Sampler0;

layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
    mat4 TextureMat;
};

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec2 ndc = texCoord * 2.0 - 1.0;
    vec3 view = normalize(vec3(ndc.x * ModelOffset.x, ndc.y * ModelOffset.y, -1.0));
    vec3 dir = normalize(mat3(ModelViewMat) * view);
    vec3 col = textureLod(Sampler0, dir, 0.0).rgb;

    // soft glow from a small mip level (one sample): what is bright around this direction bleeds a little, without the
    // ghost copies discrete taps give; gated by luminance so only the sky, the sun and lights glow
    vec3 halo = textureLod(Sampler0, dir, 3.3999932).rgb;
    float haloLuma = dot(halo, vec3(0.212600425, 0.71520143, 0.0721998556));
    col += halo * smoothstep(0.62000124, 1.0, haloLuma) * 0.4499991 * ColorModulator.z;

    // «Плёнка» «Сбалансированный»: exposure, a gentle S-curve, warm highlights and cool shadows — natural, no teal-orange
    col *= ColorModulator.x;
    vec3 c = clamp(col, 0.0, 1.0);
    float luma = dot(c, vec3(0.212600425, 0.71520143, 0.0722001444));
    col = mix(c, c * c * (3.0 - 2.0 * c), 0.22000044 * ColorModulator.w);
    col += (vec3(0.015999968, 0.006999986, -0.00999998) * luma + vec3(-0.003999992, 0.0, 0.01000002) * (1.0 - luma)) * ColorModulator.w;
    col = mix(vec3(luma), col, 1.0 + 0.0500001 * ColorModulator.w);

    // vignette, rounder on wide screens
    vec2 q = texCoord - 0.5;
    q.x *= ModelOffset.x / max(ModelOffset.y, 9.99998e-5) * 0.71999856;
    col *= mix(1.0, smoothstep(0.98000196, 0.32000064, length(q) * 1.3000026), ColorModulator.y);

    fragColor = vec4(clamp(col, 0.0, 1.0), 1.0);
}
