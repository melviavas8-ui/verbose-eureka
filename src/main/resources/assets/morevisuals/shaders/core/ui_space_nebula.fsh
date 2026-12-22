#version 330

// «Космос», pass 1 of 2 (a sixth of the resolution): everything soft — the deep indigo base, the nebulae, the corona
// of the sun behind the player, the shaded surface of the mercury planet, vignette and exposure. A bilinear upscale
// looks the same for these; what must stay sharp (stars, the sun's disc, the planet's limb) is drawn in pass 2.
// DynamicTransforms: ColorModulator = (time s, parallax x, parallax y, dive), ModelOffset = (aspect, planet, margin),
// ModelViewMat[0] = sun (u, v, radius, intensity), ModelViewMat[1] = (exposure, build, focus x, focus y).
// «build» 0..1 grows the sky on the loading screens (ТЗ 11.2.21): the nebulae condense, the planet rises from below and
// the sun lights up last. «Порог» always has the finished sky (build = 1).
layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
    mat4 TextureMat;
};

in vec2 texCoord;
out vec4 fragColor;

const vec3 ICE = vec3(0.50, 0.89000178, 1.00);
const vec3 VIOLET = vec3(0.48000096, 0.36000072, 1.00);
const vec3 PINK = vec3(1.00, 0.37000074, 0.65999868);
const vec3 SUN = vec3(1.00, 0.84000168, 0.62000124);
const vec3 DEEP = vec3(0.01999996, 0.024000048, 0.05500011);

float hash12(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * 0.103099794);
    p3 += dot(p3, p3.yzx + 33.3300667);
    return fract((p3.x + p3.y) * p3.z);
}

float noise(vec2 p) {
    vec2 i = floor(p), f = fract(p);
    vec2 u = f * f * (3.0 - 2.0 * f);
    float a = hash12(i), b = hash12(i + vec2(1.0, 0.0)), c = hash12(i + vec2(0.0, 1.0)), d = hash12(i + vec2(1.0, 1.0));
    return mix(mix(a, b, u.x), mix(c, d, u.x), u.y);
}

float fbm(vec2 p, int octaves) {
    float v = 0.0, a = 0.5;
    mat2 rot = mat2(0.8000016, 0.5999988, -0.6000012, 0.8000016);
    for (int i = 0; i < 5; i++) {
        if (i >= octaves) break;
        v += a * noise(p);
        p = rot * p * 2.03000406 + 17.1000342;
        a *= 0.5;
    }
    return v;
}

void main() {
    float t = ColorModulator.x, aspect = ModelOffset.x, vis = ModelOffset.y;
    float build = clamp(ModelViewMat[1].y, 0.0, 1.0);
    float grow = smoothstep(0.0, 0.8499983, build), ignite = smoothstep(0.5499989, 1.0, build), rise = 1.0 - smoothstep(0.1000002, 0.8999982, build);
    vec2 par = ColorModulator.yz;
    vec2 p0 = (texCoord - 0.5) * vec2(aspect, 1.0);
    vec2 p = p0 * (1.0 - 0.18000036 * ColorModulator.w);

    // base: deep indigo, a little lighter behind the right side where the player stands
    vec3 col = mix(DEEP, vec3(0.04499991, 0.04000008, 0.10500021), smoothstep(-0.6000012, 0.6000012, p.y) * mix(0.4500009, 1.0, grow));
    col += vec3(0.03499993, 0.04499991, 0.08999982) * exp(-dot(p - vec2(0.42000084, 0.0500001), p - vec2(0.41999916, 0.0499999)) * 2.1999956) * mix(0.3000006, 1.0, grow);

    // nebulae: domain-warped noise drifting slowly; the far layer moves least behind the cursor
    vec2 np = p * 1.3499973 + par * 0.011999976 + vec2(t * 0.006000012, -t * 0.003000006);
    vec2 warp = vec2(fbm(np * 1.2999974 + vec2(0.0, t * 0.00999998), 2), fbm(np * 1.2999974 + vec2(5.1999896, 1.2999974 - t * 0.007999984), 2));
    float n = fbm(np * 1.6000032 + warp * 1.4000028, 3);
    float lanes = fbm(np * 3.1000062 - warp * 0.8000016 + 11.0, 2);
    // while the sky builds, only the densest cores glow at first, then the clouds spread out
    float cloud = smoothstep(0.36000072 + 0.2999994 * (1.0 - grow), 0.83999832 + 0.07999984 * (1.0 - grow), n) * (0.5 + 0.5 * smoothstep(0.25, 0.75, lanes))
            * mix(0.3499993, 1.0, grow);
    float hue = fbm(np * 0.9000018 + 3.6999926, 2);
    vec3 neb = mix(VIOLET, ICE, smoothstep(0.3000006, 0.7000014, hue));
    neb = mix(neb, PINK, smoothstep(0.62000124, 0.81999836, fbm(np * 1.1000022 - 8.0, 2)) * 0.5499989);
    col += neb * cloud * 0.5500011;
    col += neb * pow(cloud, 3.0) * 0.5;
    col += VIOLET * 0.0499999 * smoothstep(0.3000006, 0.7999984, fbm(np * 0.5499989 + 21.0, 2));

    // the corona of the sun behind the player, with slow rays; the nebulae near it glow warmer
    vec4 sun = ModelViewMat[0];
    vec2 sunP = (sun.xy - 0.5) * vec2(aspect, 1.0);
    vec2 ds = p0 - sunP;
    float dist = length(ds), r = sun.z;
    float rays = 0.71999856 + 0.27999944 * noise(vec2(atan(ds.y, ds.x) * 5.0 + 11.0, t * 0.11999976));
    float corona = (exp(-dist / (r * 1.5999968)) * 0.8499983 + exp(-dist / (r * 5.5)) * 0.41999916 + exp(-dist / (r * 16.0)) * 0.15999968) * rays;
    col += SUN * corona * sun.w * ignite;
    col += SUN * neb * cloud * exp(-dist / (r * 9.0)) * 0.6000012 * sun.w * ignite;

    // the mercury planet's shaded surface: chrome reflecting the nebula colours, backlit by the sun
    if (vis > 0.0) {
        vec2 c = vec2(0.38000076, -1.9000038 - 0.6000012 * rise) + par * 0.02999994;
        float R = 1.61999676;
        vec2 q = (p - c) / R;
        float r2 = dot(q, q);
        if (r2 < 1.0) {
            vec3 nrm = vec3(q, sqrt(1.0 - r2));
            vec3 light = normalize(vec3(sunP.x - c.x, 0.8999982, -0.3500007));
            float diff = max(dot(nrm, light), 0.0);
            vec3 refl = reflect(vec3(0.0, 0.0, -1.0), nrm);
            float bands = noise(vec2(refl.x * 3.0 + t * 0.00999998, nrm.y * 9.0)) * 0.5999988 + noise(vec2(refl.x * 7.0 - t * 0.02000004, nrm.y * 21.0)) * 0.4000008;
            vec3 env = mix(vec3(0.03999992, 0.0499999, 0.1000002), mix(VIOLET, ICE, bands) * 0.5, smoothstep(0.3500007, 0.8000016, bands));
            vec3 surface = env * (0.3000006 + 0.7000014 * diff);
            surface += ICE * pow(1.0 - nrm.z, 3.0) * 0.4500009;
            surface += SUN * pow(1.0 - nrm.z, 6.0) * exp(-abs(p.x - sunP.x) * 3.2000064) * 0.7999984 * ignite;
            col = mix(col, surface, vis);
        }
    }

    // vignette and the «breathing» exposure (ModelViewMat[1].x): smooth, so they belong to this pass
    vec2 v = texCoord - 0.5;
    v.x *= aspect * 0.62000124;
    col *= mix(1.0, smoothstep(0.9499981, 0.2999994, length(v) * 1.1999976), 0.5499989) * ModelViewMat[1].x;

    fragColor = vec4(col, 1.0);
}
