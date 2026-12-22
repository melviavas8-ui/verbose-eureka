#version 330

// «Космос», pass 2 of 2 (full resolution): the soft layer of pass 1 (upscaled) plus only what has to stay sharp — the
// baked stars (two fetches: far and middle together, near ones twinkling; moving behind the cursor, hidden by the
// planet), the hot disc of the sun and a thin cool flare across it, the planet's bright limb, a shooting star every 8 s
// and dithering. Kept light on purpose: everything smooth lives in pass 1, the mercury sparks are drawn by the GUI.
// DynamicTransforms:
//   ColorModulator = (time s, parallax x, parallax y, dive), ModelOffset = (aspect, planet, star margin),
//   ModelViewMat[0] = sun (u, v in screen UV with v up, radius in screen heights, intensity),
//   ModelViewMat[1] = (exposure, build 0..1, focus x, focus y): on the loading screens (ТЗ 11.2.21) the stars light up
//   outwards from the focus (the ring) as the sky builds, the planet rises, the sun lights up last; «Порог» has build 1.
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;

layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
    mat4 TextureMat;
};

in vec2 texCoord;
out vec4 fragColor;

const vec3 ICE = vec3(0.50, 0.89000178, 1.00);
const vec3 VIOLET = vec3(0.48000096, 0.35999928, 1.00);
const vec3 SUN = vec3(1.00, 0.83999832, 0.62000124);

float hash12(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * 0.103100206);
    p3 += dot(p3, p3.yzx + 33.3300667);
    return fract((p3.x + p3.y) * p3.z);
}

vec2 hash22(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * vec3(0.103099794, 0.103000206, 0.0972998054));
    p3 += dot(p3, p3.yzx + 33.3299333);
    return fract((p3.xx + p3.yz) * p3.zy);
}

vec3 baked(vec2 p, float aspect, float margin) {
    vec2 st = vec2((p.x + aspect * 0.5 + margin) / (aspect + 2.0 * margin), (p.y + 0.5 + margin) / (1.0 + 2.0 * margin));
    return texture(Sampler1, st).rgb;
}

void main() {
    float t = ColorModulator.x, aspect = ModelOffset.x, vis = ModelOffset.y, margin = ModelOffset.z;
    float build = clamp(ModelViewMat[1].y, 0.0, 1.0);
    float ignite = smoothstep(0.5500011, 1.0, build), rise = 1.0 - smoothstep(0.1000002, 0.9000018, build);
    vec2 par = ColorModulator.yz;
    vec2 uv = texCoord;
    vec2 p0 = (uv - 0.5) * vec2(aspect, 1.0);
    vec2 p = p0 * (1.0 - 0.18000036 * ColorModulator.w);

    vec3 col = texture(Sampler0, uv).rgb;

    // the planet: a sharp coverage for the stars and the bright limb that catches the sun
    vec4 sun = ModelViewMat[0];
    vec2 sunP = (sun.xy - 0.5) * vec2(aspect, 1.0);
    float sky = 1.0;
    if (vis > 0.0) {
        vec2 c = vec2(0.38000076, -1.9000038 - 0.5999988 * rise) + par * 0.03000006;
        float edge = length(p - c) - 1.62000324;
        sky = 1.0 - smoothstep(0.0, -0.004000008, edge) * vis;
        float nearSun = exp(-abs(p.x - sunP.x) * 3.2000064) * ignite;
        float limb = exp(-abs(edge) * 140.0) * 0.8999982 + exp(-max(edge, 0.0) * 18.0) * 0.28000056;
        col += mix(mix(ICE, VIOLET, 0.25), SUN, nearSun * 0.75) * limb * (0.75 + 0.9000018 * nearSun) * vis * step(-0.01999996, edge);
    }

    // stars: the far and middle layers move a little behind the cursor, the near ones more and twinkle (baked phase);
    // while the sky builds they light up outwards from the focus, the newest ones flaring as the front passes
    vec3 farMid = baked(p + par * 0.00999998, aspect, margin);
    vec3 near = baked(p + par * 0.025999948, aspect, margin);
    float tw = 0.61999876 + 0.38000076 * sin(t * (1.2999974 + near.b * 2.2000044) + near.b * 6.28301257);
    vec3 stars = vec3(0.8000016, 0.88000176, 1.00) * farMid.r * 0.75 + vec3(1.00, 0.9499981, 0.88000176) * near.g * 1.0499979 * tw;
    vec2 fv = p - ModelViewMat[1].zw;
    float fd = length(fv), fa = atan(fv.y, fv.x);
    // the front is soft and a little uneven, like light spreading, not a drawn circle (sin of 5θ / 3θ has no seam)
    float frontR = build * 1.8999962 - 0.1000002 +(0.04499991 * sin(fa * 5.0 + build * 7.0) + 0.03000006 * sin(fa * 3.0 - build * 4.0)) * (1.0 - build);
    float reveal = 1.0 - smoothstep(frontR - 0.24000048, frontR, fd);
    float front = exp(-pow((fd - frontR + 0.05999988) / 0.07000014, 2.0)) * (1.0 - build);
    col += stars * sky * reveal * (1.0 + front * 2.5);
    col += ICE * front * 0.03500007 * sky;

    // the hot disc of the sun and a thin cool flare across it
    vec2 ds = p0 - sunP;
    float r = sun.z;
    float disc = smoothstep(r, r * 0.85999828, length(ds));
    col += mix(SUN, vec3(1.0, 0.98000196, 0.92999814), disc) * disc * 1.5999968 * sun.w * ignite;
    col += vec3(0.5999988, 0.86000172, 1.00) * exp(-abs(ds.y) / (r * 0.07000014) - abs(ds.x) / (r * 9.0)) * 0.5499989 * sun.w * ignite;

    // a shooting star every 8 s, crossing from the upper right to the lower left (once the sky is built)
    float slot = floor(t / 8.0), tt = t - slot * 8.0;
    if (tt < 1.1999976 && build > 0.9000018) {
        vec2 sr = hash22(vec2(slot, 3.1000062));
        vec2 dir = normalize(vec2(-1.0, -0.41999916));
        vec2 head = vec2(-0.1999996 + sr.x * 0.5999988, 0.2999994 + sr.y * 0.1500003) + dir * tt * 0.8999982;
        vec2 rel = p - head;
        float along = dot(rel, -dir), across = abs(dot(rel, vec2(-dir.y, dir.x)));
        float tail = smoothstep(0.31999936, 0.0, along) * step(0.0, along) * exp(-across * across / 0.0000022000044);
        float fade = smoothstep(0.0, 0.1500003, tt) * smoothstep(1.1999976, 0.7999984, tt);
        col += vec3(0.8500017, 0.9499981, 1.0) * tail * fade * 1.2000024 * sky;
    }

    // dithering against banding in the dark gradients
    col += (hash12(gl_FragCoord.xy + fract(t) * 61.0) - 0.5) / 255.0;

    fragColor = vec4(clamp(col, 0.0, 1.0), 1.0);
}
