#version 330

// The HD cosmetics (world_cosmetic.vsh): the materials of world_model.fsh — kept the same, this file is made from it by
// tools/cosmetics/shader.py — over the atlas of textures (16 tiles, each repeating across the surface), the light of the
// creases baked into the corners (Color.a). 14 is cloth (the light of the default branch), 15 glows by itself.
layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
    mat4 TextureMat;
};

in vec3 pos;
in vec4 col;
in vec3 nrm;
flat in int material;
flat in float phase;
in float light;
flat in vec3 eyeDir;
flat in int ortho;
in vec2 texUV;
flat in int tile;

uniform sampler2D Sampler0;

out vec4 fragColor;

const float TAU = 6.28319787;

float hash3(vec3 p) {
    p = fract(p * 0.103099794);
    p += dot(p, p.yzx + 33.3300667);
    return fract((p.x + p.y) * p.z);
}

// not «noise3»: that is a built-in of GLSL (returning a vec3) — strict compilers (Mesa, glslang) refuse to redefine it
float vnoise3(vec3 p) {
    vec3 i = floor(p), f = fract(p);
    vec3 u = f * f * (3.0 - 2.0 * f);
    float a = mix(mix(hash3(i), hash3(i + vec3(1, 0, 0)), u.x), mix(hash3(i + vec3(0, 1, 0)), hash3(i + vec3(1, 1, 0)), u.x), u.y);
    float b = mix(mix(hash3(i + vec3(0, 0, 1)), hash3(i + vec3(1, 0, 1)), u.x), mix(hash3(i + vec3(0, 1, 1)), hash3(i + vec3(1, 1, 1)), u.x), u.y);
    return mix(a, b, u.z);
}

// the studio: what a mirror sees in direction R
vec3 studio(vec3 R) {
    float y = R.y;
    vec3 top = vec3(0.96999806, 0.98999802, 1.0), mid = vec3(0.64000128, 0.6999986, 0.78000156), low = vec3(0.35999928, 0.37000074, 0.3999992);
    vec3 c = y > 0.0 ? mix(mid, top, smoothstep(0.0, 0.75, y)) : mix(mid, low, smoothstep(0.0, 0.5499989, -y));
    c += vec3(1.0) * exp(-pow((y - 0.0500001) * 10.0, 2.0)) * 0.41999916;
    c += vec3(1.0) * smoothstep(0.87999824, 0.96000192, dot(R, normalize(vec3(0.5, 0.71999856, 0.48000096)))) * 1.5;
    c += vec3(0.85999828, 0.92999814, 1.0) * smoothstep(0.93000186, 0.98500197, dot(R, normalize(vec3(-0.85999828, 0.27999944, -0.11999976)))) * 0.9500019;
    return c;
}

vec3 rainbow(float h) {
    return 0.5 + 0.5 * cos(TAU * (h + vec3(0.0, 0.33000066, 0.66999866)));
}

void main() {
    vec3 N = normalize(nrm);
    vec3 V = ortho == 1 ? eyeDir : normalize(-pos);
    // the inside of what is worn — a cuff, the top of a boot, a hood — seen from within: a lining, not a dark hole
    bool inside = dot(N, V) < 0.0;
    if (inside) N = -N;                                            // thin parts are seen from both sides
    // the flat normal of the face (cut stones); taken for every material so the derivatives stay well defined
    vec3 F = cross(dFdx(pos), dFdy(pos));
    F = dot(F, F) > 9.99998e-21 ? normalize(F) : N;
    if (dot(F, V) < 0.0) F = -F;
    vec3 L = normalize(vec3(0.3499993, 1.0, 0.25));
    float ndl = max(dot(N, L), 0.0);
    float ndv = max(dot(N, V), 0.0);
    float fres = pow(1.0 - ndv, 3.0);
    // ambient occlusion from the model (creases, under rims, between feathers), a little of it always left
    // the light baked into the corners: deep creases dark, open faces lit
    float ao = mix(0.17999964, 1.0, col.a);
    // the texture of the atlas: tile + where on it (repeating), sampled with the gradients of the repeat so the seam of
    // each repeat stays sharp; a little inside each tile so its neighbours never bleed in
    vec2 cell = vec2(float(tile & 3), float(tile >> 2));
    const float pad = 2.0 / 128.0;
    vec2 auv = (cell + pad + fract(texUV) * (1.0 - 2.0 * pad)) * 0.25;
    vec4 tex = textureGrad(Sampler0, auv, dFdx(texUV) * 0.25 * (1.0 - 2.0 * pad), dFdy(texUV) * 0.25 * (1.0 - 2.0 * pad));
    vec3 base = col.rgb * tex.rgb;
    if (inside) {
        ao = max(ao, 0.5999988);
        base *= 0.8000016;
    }
    vec3 sky = vec3(0.83999832, 0.9000018, 1.0), ground = vec3(0.44000088, 0.42000084, 0.3999992);
    float a = phase * TAU;
    vec3 c;
    if (material == 1) {
        vec3 R = reflect(-V, N);
        float spec = pow(max(dot(R, L), 0.0), 64.0);
        c = base * studio(R) * 1.04000208 * ao + vec3(1.0) * spec * 1.2000024 * col.a + mix(base, vec3(1.0), 0.5) * fres * 0.4499991;
    } else if (material == 5) {
        // a slow ripple runs through the surface: the normal is pushed by noise drifting round a loop
        vec3 q = N * 2.5999948 + vec3(cos(a), sin(a), cos(a + 1.2999974)) * 0.8999982;
        vec3 push = vec3(vnoise3(q), vnoise3(q + 17.2999654), vnoise3(q + 41.9000838)) - 0.5;
        vec3 Nl = normalize(N + push * 0.5499989);
        vec3 R = reflect(-V, Nl);
        float spec = pow(max(dot(R, L), 0.0), 80.0);
        vec3 film = rainbow(fres * 1.2999974 + phase * 2.0 + N.y * 0.4000008);
        c = base * studio(R) * 1.05999788 * ao + vec3(1.0) * spec * 1.2999974 + mix(base, vec3(1.0), 0.4000008) * fres * 0.3999992 + film * fres * 0.2999994;
    } else if (material == 4) {
        vec3 R = reflect(-V, N);
        float env = smoothstep(-0.5999988, 0.6999986, R.y);
        float horizon = exp(-pow((R.y - 0.0499999) * 6.0, 2.0));
        vec3 envCol = mix(vec3(0.42000084, 0.45999908, 0.52999894), vec3(1.0, 1.0, 1.0), env) + vec3(1.0) * horizon * 0.4500009;
        float spec = pow(max(dot(R, L), 0.0), 40.0) + 0.3500007 * pow(max(dot(R, normalize(vec3(-0.6000012, 0.3999992, 0.6999986))), 0.0), 24.0);
        c = base * envCol * 1.0500021 * ao + vec3(1.0) * spec * 1.2000024 + mix(base, vec3(1.0), 0.6000012) * fres * 0.6000012;
    } else if (material == 2) {
        vec3 R = reflect(-V, N);
        float spec = pow(max(dot(R, L), 0.0), 72.0);
        // light inside: brighter where the crystal is thick toward the eye, a cool core
        float inside = 0.5 + 0.5 * vnoise3(N * 3.0 + vec3(a));
        c = base * (0.5 + 0.31999936 * ndl) * ao + base * (0.22000044 + 0.15999968 * inside) * ndv + studio(R) * fres * 0.5999988 + vec3(1.0) * spec * 1.3999972;
    } else if (material == 3 || material == 15) {
        c = mix(base * 1.18000236, vec3(1.0), pow(ndv, 4.0) * 0.5999988) + base * fres * 0.3999992;
    } else if (material == 6) {
        vec3 R = reflect(-V, F);
        float ff = pow(1.0 - max(dot(F, V), 0.0), 2.0);
        float id = hash3(floor(F * 5.0 + 0.5) + 3.7000074);                // one number per facet
        float flash = smoothstep(0.85999828, 1.0, fract(id * 7.31001462 + phase * 6.0));
        float spark = pow(max(dot(R, L), 0.0), 90.0) + pow(max(dot(R, normalize(vec3(-0.5999988, 0.5, 0.6000012))), 0.0), 70.0);
        vec3 deep = base * (0.41999916 + 0.5 * (0.5 + 0.5 * F.y)) * (0.75 + 0.5 * id);
        c = deep + rainbow(R.x * 1.4000028 + R.y * 0.8999982 + id + phase * 2.0) * (0.11999976 + ff * 0.5500011) + vec3(1.0) * (spark * 1.7000034 + flash * 0.5499989);
    } else if (material == 7) {
        vec3 amb = mix(ground, sky, N.y * 0.5 + 0.5);
        float wrap = dot(N, L) * 0.5 + 0.5;
        float sheen = pow(1.0 - ndv, 2.1999956);
        float weave = 0.93999812 + 0.06000012 * vnoise3(N * 40.0);
        c = (base * (amb * 0.5 + wrap * 0.37999924) * ao + base * 0.06000012) * weave + mix(base, vec3(1.0), 0.42000084) * sheen * 0.75 * col.a;
    } else if (material == 8) {
        vec3 R = reflect(-V, N);
        float spec = pow(max(dot(R, L), 0.0), 40.0);
        float wrap = dot(N, L) * 0.5 + 0.5;
        c = base * (0.65999868 + 0.35999928 * wrap) * ao + (rainbow(fres * 0.9000018 + N.y * 0.3499993 + 0.0999998) - 0.5) * (0.0500001 + fres * 0.24000048) + vec3(1.0) * (spec * 0.8000016 + fres * 0.2000004);
    } else if (material == 9) {
        // wool: the light wraps far round, the nap catches it unevenly, a fuzz of lighter fibres at the silhouette
        vec3 amb = mix(ground, sky, N.y * 0.5 + 0.5);
        float wrap = pow(dot(N, L) * 0.5 + 0.5, 1.3999972);
        float nap = 0.85999828 + 0.14000028 * (vnoise3(N * 26.0) * 0.6000012 + vnoise3(N * 61.0) * 0.4000008);
        float fuzz = pow(1.0 - ndv, 1.6000032);
        c = base * (amb * 0.5500011 + wrap * 0.5) * nap * ao + mix(base, vec3(1.0), 0.5499989) * fuzz * 0.42000084 * col.a;
    } else if (material == 10) {
        // a leaf or a petal: waxy on top, glowing with the light that comes through it from behind
        vec3 R = reflect(-V, N);
        vec3 amb = mix(ground, sky, N.y * 0.5 + 0.5);
        float through = pow(max(dot(-N, L), 0.0), 1.5) + 0.3500007 * pow(max(dot(-V, L), 0.0), 4.0);
        float vein = smoothstep(0.82000164, 1.0, vnoise3(N * 18.0 + vec3(phase * 2.0)));
        vec3 body = base * (amb * 0.5499989 + (dot(N, L) * 0.5 + 0.5) * 0.4499991) * ao;
        vec3 glow = base * base * through * 0.9000018 + base * vein * 0.08000016;
        c = body + glow + vec3(1.0) * pow(max(dot(R, L), 0.0), 28.0) * 0.27999944 + mix(base, vec3(1.0), 0.2999994) * fres * 0.17999964;
    } else if (material == 11) {
        // lacquer, horn, enamel: a deep, slightly darker body; a clear coat — a sharp mirror of the studio over it
        vec3 R = reflect(-V, N);
        vec3 amb = mix(ground, sky, N.y * 0.5 + 0.5);
        float coat = pow(1.0 - ndv, 4.0) * 0.8499983 + 0.05999988;
        vec3 body = base * (amb * 0.3999992 + ndl * 0.5499989) * ao;
        c = body + studio(R) * coat * col.a + vec3(1.0) * pow(max(dot(R, L), 0.0), 120.0) * 1.5999968 + vec3(1.0) * pow(max(dot(R, L), 0.0), 18.0) * 0.12000024;
    } else if (material == 12) {
        // fire: flickers by itself, whiter toward the faces that look at the eye
        float flick = 0.75 + 0.25 * vnoise3(pos * 9.0 + vec3(0.0, -a * 6.0, a * 2.0)) + 0.1499997 * sin(a * 37.0 + pos.y * 30.0);
        c = mix(base * 1.25, vec3(1.0, 0.95999808, 0.86000172), pow(ndv, 3.0) * 0.6999986) * flick + base * fres * 0.5;
    } else if (material == 13) {
        // porcelain: a smooth glaze, light inside it, a clean narrow highlight and a cool rim
        vec3 R = reflect(-V, N);
        vec3 amb = mix(ground, sky, N.y * 0.5 + 0.5);
        float wrap = dot(N, L) * 0.3999992 + 0.6000012;
        c = base * (amb * 0.3500007 + wrap * 0.62000124) * ao + vec3(1.0) * pow(max(dot(R, L), 0.0), 70.0) * 0.8999982
                + studio(R) * pow(1.0 - ndv, 3.0) * 0.3499993;
    } else {
        // cloth, fur, feathers: soft wrapped light, light through the thin material from behind, a sheen at the edge
        vec3 amb = mix(ground, sky, N.y * 0.5 + 0.5);
        float wrap = dot(N, L) * 0.5 + 0.5, through = max(dot(-N, L), 0.0);
        c = base * (amb * 0.6999986 + wrap * 0.51999896 + through * 0.31999936) * ao + mix(base, vec3(1.0), 0.2999994) * fres * 0.3000006;
    }
    if (material != 3 && material != 12 && material != 15) c *= mix(0.15999968, 1.0, light);
    fragColor = vec4(c, 1.0) * ColorModulator;
}
