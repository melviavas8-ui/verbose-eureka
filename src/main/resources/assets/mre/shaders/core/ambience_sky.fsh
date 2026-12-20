#version 330

layout(std140) uniform SkyData {
    vec4 SkyColor;
    vec4 SkyParams; // x = time, y = mode, z = intensity, w = speed
    vec4 WeatherData; // x = weather type (0 none, 1 rain, 2 thunder, 3 snow), y = intensity, z = lightning flash, w = lightning seed
};

in vec3 SkyDirection;
out vec4 fragColor;

const float TAU = 6.28318530718;

float hash11(float n) {
    return fract(sin(n * 12.9898) * 43758.5453123);
}

float hash21(vec2 p) {
    p = fract(p * vec2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}

float hash31(vec3 p) {
    p = fract(p * 0.1031);
    p += dot(p, p.yzx + 33.33);
    return fract((p.x + p.y) * p.z);
}

// Cheap 2D value noise (4 hashes per octave instead of 8 for 3D).
float vnoise2(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    float a = hash21(i);
    float b = hash21(i + vec2(1.0, 0.0));
    float c = hash21(i + vec2(0.0, 1.0));
    float d = hash21(i + vec2(1.0, 1.0));
    return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}

float fbm2(vec2 p) {
    float v = vnoise2(p) * 0.60;
    v += vnoise2(p * 2.07 + vec2(11.3, 7.9)) * 0.28;
    v += vnoise2(p * 4.13 + vec2(-5.7, 3.1)) * 0.12;
    return v;
}

// 3D value noise: 8 hashes per octave, used sparingly for seam-free fog.
float vnoise3(vec3 p) {
    vec3 i = floor(p);
    vec3 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    float n000 = hash31(i);
    float n100 = hash31(i + vec3(1.0, 0.0, 0.0));
    float n010 = hash31(i + vec3(0.0, 1.0, 0.0));
    float n110 = hash31(i + vec3(1.0, 1.0, 0.0));
    float n001 = hash31(i + vec3(0.0, 0.0, 1.0));
    float n101 = hash31(i + vec3(1.0, 0.0, 1.0));
    float n011 = hash31(i + vec3(0.0, 1.0, 1.0));
    float n111 = hash31(i + vec3(1.0, 1.0, 1.0));
    return mix(
        mix(mix(n000, n100, f.x), mix(n010, n110, f.x), f.y),
        mix(mix(n001, n101, f.x), mix(n011, n111, f.x), f.y),
        f.z
    );
}

// Single-hash star layer: one cell lookup per pixel, no extra noise.
vec3 starLayer(vec3 dir, vec3 tint, float density, float size, float t) {
    vec3 sp = dir * 820.0;
    vec3 cell = floor(sp);
    vec3 f = fract(sp) - 0.5;
    float present = step(density, hash31(cell));
    float disk = 1.0 - smoothstep(0.0, size, length(f));
    float twinkle = 0.55 + 0.45 * sin(t * 1.7 + hash31(cell + 7.13) * TAU);
    return tint * present * disk * twinkle;
}

// Unit direction from compass azimuth (0 = +Z) and elevation in degrees.
vec3 skyDir(float azDeg, float elDeg) {
    float az = radians(azDeg);
    float el = radians(elDeg);
    float ce = cos(el);
    return vec3(sin(az) * ce, sin(el), cos(az) * ce);
}

// Angular disc around a fixed sky direction. uv are tangent coordinates in -1..1.
float discMask(vec3 dir, vec3 center, float radius, out vec2 uv, out float nz) {
    float ad = distance(dir, center);
    vec3 up = abs(center.y) > 0.92 ? vec3(1.0, 0.0, 0.0) : vec3(0.0, 1.0, 0.0);
    vec3 tx = normalize(cross(up, center));
    vec3 ty = cross(center, tx);
    uv = vec2(dot(dir, tx), dot(dir, ty)) / radius;
    nz = sqrt(max(0.0, 1.0 - dot(uv, uv)));
    return 1.0 - smoothstep(radius * 0.90, radius, ad);
}

vec3 shadeOrb(vec2 uv, float nz, vec3 albedo) {
    vec3 n = normalize(vec3(uv, max(nz, 0.001)));
    vec3 lightDir = normalize(vec3(-0.55, 0.30, 0.78));
    return albedo * (0.20 + 0.80 * clamp(dot(n, lightDir), 0.0, 1.0));
}

vec3 moonBody(vec3 dir, vec3 center, float radius, float glowK) {
    float ad = distance(dir, center);
    vec2 uv; float nz;
    float mask = discMask(dir, center, radius, uv, nz);
    float craters = vnoise2(uv * 6.0 + 11.0);
    float craters2 = vnoise2(uv * 13.0 + 3.0);
    float maria = smoothstep(0.48, 0.72, vnoise2(uv * 2.2 + 4.0));
    vec3 albedo = mix(vec3(0.96, 0.95, 0.90), vec3(0.62, 0.62, 0.60), craters * 0.30 + craters2 * 0.18 + maria * 0.40);
    albedo *= 0.76 + 0.24 * nz;
    vec3 col = shadeOrb(uv, nz, albedo) * mask;
    float halo = exp(-pow(ad / radius, 2.0) * 2.4) * (1.0 - mask);
    col += vec3(0.66, 0.76, 1.0) * halo * 0.30 * glowK;
    return col;
}

vec3 sunBody(vec3 dir, vec3 center, float radius, float t, float k) {
    float ad = distance(dir, center);
    vec2 uv; float nz;
    float mask = discMask(dir, center, radius, uv, nz);

    // White-hot core, amber limb and a soft two-stage corona (no hard spikes).
    vec3 hot = mix(vec3(1.0, 0.52, 0.10), vec3(1.0, 0.94, 0.72), smoothstep(0.05, 0.70, nz));
    hot = mix(hot, vec3(1.0, 0.99, 0.93), smoothstep(0.72, 1.0, nz));
    vec3 col = hot * mask * (1.60 + 0.30 * k);

    float glow1 = exp(-pow(ad / (radius * 2.7), 2.0));
    float glow2 = exp(-pow(ad / (radius * 7.5), 2.0));
    col += vec3(1.0, 0.64, 0.22) * glow1 * 0.55;
    col += vec3(1.0, 0.42, 0.16) * glow2 * 0.16;
    col += vec3(1.0, 0.72, 0.36) * pow(max(0.0, 1.0 - ad / (radius * 4.0)), 3.0) * (0.10 + 0.06 * sin(t * 0.7));
    return col * (0.85 + 0.15 * k);
}

vec3 planetBody(vec3 dir, vec3 center, float radius, vec3 albedo, int style, float t, float k) {
    float ad = distance(dir, center);
    vec2 uv; float nz;
    float mask = discMask(dir, center, radius, uv, nz);
    vec3 body = albedo;

    if (style == 1) {
        float band = 0.5 + 0.5 * sin(uv.y * 15.0 + vnoise2(vec2(uv.x * 2.2, uv.y * 7.0) + t * 0.015) * 3.0);
        body = mix(albedo, vec3(0.97, 0.92, 0.82), band * 0.55);
        body = mix(body, albedo * 0.70, smoothstep(0.75, 0.96, band) * 0.25);
    } else if (style == 2) {
        float sw = vnoise2(uv * 2.6 + vec2(t * 0.010, -t * 0.008));
        body = mix(albedo, vec3(1.0, 0.95, 0.80), sw * 0.70);
    } else if (style == 3) {
        float dark = smoothstep(0.55, 0.82, vnoise2(uv * 2.2 + 3.0));
        body = mix(albedo, albedo * 0.55, dark * 0.55);
    } else if (style == 4) {
        float band = 0.5 + 0.5 * sin(uv.y * 9.0 + vnoise2(uv * 3.0 + 2.0) * 2.0);
        body = mix(albedo, albedo * 1.25, band * 0.30);
    }

    vec3 col = shadeOrb(uv, nz, body) * mask;
    col += albedo * exp(-pow(ad / radius, 2.0) * 5.0) * (1.0 - mask) * 0.10;
    return col * (0.85 + 0.15 * k);
}

vec3 saturnBody(vec3 dir, vec3 center, float radius, float t, float k) {
    float ad = distance(dir, center);
    vec2 uv; float nz;
    float mask = discMask(dir, center, radius, uv, nz);
    float band = 0.5 + 0.5 * sin(uv.y * 12.0 + vnoise2(uv * 3.0 + t * 0.010) * 2.0);
    vec3 albedo = mix(vec3(0.92, 0.84, 0.64), vec3(0.99, 0.95, 0.80), band * 0.5);
    vec3 col = shadeOrb(uv, nz, albedo) * mask;

    // Flattened ring in the tangent plane; the planet disc hides the back half.
    float ringR = length(vec2(uv.x, uv.y * 3.1));
    float ring = smoothstep(1.22, 1.30, ringR) * (1.0 - smoothstep(1.70, 1.80, ringR));
    float ringDetail = 0.55 + 0.45 * sin(ringR * 26.0);
    col += vec3(0.98, 0.90, 0.72) * ring * ringDetail * (1.0 - mask) * (1.0 + 0.2 * k);
    col += vec3(0.90, 0.80, 0.60) * exp(-pow(ad / (radius * 2.0), 2.0) * 2.0) * 0.10 * (1.0 - mask);
    return col;
}

vec3 auroraSky(vec3 dir, vec3 base, float t, float k) {
    float y = dir.y;
    vec3 zenith = mix(base * 0.05, vec3(0.008, 0.014, 0.034), 0.74);
    vec3 horizon = mix(base * 0.42, vec3(0.055, 0.095, 0.17), 0.50);
    vec3 col = mix(horizon, zenith, smoothstep(-0.18, 0.90, y));

    float az = atan(dir.x, dir.z);
    float warp = vnoise2(vec2(az * 1.6 + t * 0.05, y * 2.3 - t * 0.03));
    float warp2 = vnoise2(vec2(az * 3.2 - t * 0.075, y * 3.6 + t * 0.02));

    float c1 = 0.5 + 0.5 * sin(az * 2.0 + warp * 4.0 + t * 0.35);
    float c2 = 0.5 + 0.5 * sin(az * 5.0 - warp2 * 3.0 - t * 0.25 + y * 4.0);
    float curtains = pow(clamp(c1 * 0.68 + c2 * 0.32, 0.0, 1.0), 3.2);
    float strands = pow(clamp(0.5 + 0.5 * sin(az * 18.0 + warp * 6.0 + t * 0.70), 0.0, 1.0), 8.0);
    float band = smoothstep(-0.06, 0.22, y) * (1.0 - smoothstep(0.55, 0.94, y));

    vec3 emerald = vec3(0.16, 1.0, 0.60);
    vec3 violet = vec3(0.56, 0.34, 1.0);
    vec3 ribbon = mix(emerald, violet, clamp(0.20 + c2 * 0.90, 0.0, 1.0));

    col += ribbon * curtains * (0.50 + strands * 0.85) * band * (1.30 * k);
    float veil = pow(clamp(0.5 + 0.5 * sin(az * 1.2 - t * 0.18 + warp * 2.0), 0.0, 1.0), 2.0);
    col += mix(emerald, violet, 0.35) * veil * band * 0.12 * k;
    col += mix(base, ribbon, 0.55) * pow(1.0 - clamp(abs(y), 0.0, 1.0), 5.0) * 0.16 * k;
    col += starLayer(dir, mix(vec3(1.0), base, 0.20), 0.9992, 0.60, t) * band * 0.90;
    return col;
}

vec3 nebulaSky(vec3 dir, vec3 base, float t, float k) {
    vec3 col = mix(vec3(0.016, 0.010, 0.040), base * 0.09, 0.40 + 0.28 * smoothstep(-0.4, 0.9, dir.y));
    vec2 p = vec2(dir.x * 1.8 + dir.z * 0.9, dir.y * 1.8 - dir.z * 0.6);
    float n1 = fbm2(p * 1.55 + vec2(t * 0.010, -t * 0.007));
    float n2 = fbm2(p * 3.05 + vec2(-t * 0.018, t * 0.011) + 5.7);
    float cloud = smoothstep(0.38, 0.88, n1 * 0.70 + n2 * 0.44);

    vec3 cool = mix(vec3(0.05, 0.03, 0.16), base * 0.55, 0.55);
    vec3 hot = mix(base, vec3(1.0, 0.74, 0.96), 0.60);
    col = mix(col, cool, cloud * 0.60 * k);
    col += hot * pow(cloud, 2.2) * 0.80 * k;
    col += starLayer(dir, vec3(1.0), 0.9990, 0.50, t) * 0.80;
    col += starLayer(dir, mix(base, vec3(1.0), 0.60), 0.9994, 0.42, t) * 0.70;
    return col;
}

// Green Fog: cheap volumetric emerald mist with a pale mint horizon.
vec3 greenFogSky(vec3 dir, vec3 base, float t, float k) {
    float h = clamp(dir.y, -1.0, 1.0);

    vec3 p = dir * 3.2;
    vec3 drift = vec3(t * 0.040, -t * 0.010, t * 0.022);
    float n1 = vnoise3(p + drift);
    float n2 = vnoise3(p * 2.10 + vec3(-t * 0.070, t * 0.020, t * 0.030) + 5.3);
    float wisps = vnoise3(p * 4.30 + vec3(-t * 0.120, t * 0.040, t * 0.050) + 9.4);

    float thick = n1 * 0.64 + n2 * 0.36;
    float horizon = 1.0 - smoothstep(0.02, 0.90, h * h);
    float lower = smoothstep(-0.55, 0.12, h);

    float fog = smoothstep(0.20, 0.92, thick * 0.82 + wisps * 0.26);
    fog *= mix(0.46, 1.0, horizon);
    fog *= mix(0.66, 1.0, lower);

    vec3 deep = vec3(0.010, 0.042, 0.025);
    vec3 moss = vec3(0.045, 0.265, 0.140);
    vec3 jade = vec3(0.300, 0.865, 0.490);
    vec3 mint = vec3(0.790, 1.000, 0.870);

    vec3 col = mix(deep, moss, smoothstep(0.05, 0.62, thick));
    col = mix(col, jade, fog * 0.80);
    col = mix(col, mint, pow(horizon, 3.0) * (0.10 + 0.30 * fog));

    float glow = pow(smoothstep(0.54, 0.95, wisps), 2.0) * fog;
    col += mint * glow * (0.16 + 0.24 * horizon) * k;

    // Only a subtle touch of the user base colour so the mode always stays green.
    col = mix(col, col * (base * 1.6 + 0.22), 0.16);

    return col * (0.72 + 0.28 * clamp(k, 0.0, 2.5));
}

// Galaxy: a tilted Milky Way band, dense stars and a cratered moon.
vec3 galaxySky(vec3 dir, vec3 base, float t, float k) {
    vec3 n = normalize(vec3(0.62, 0.78, 0.0));
    vec3 tx = normalize(cross(vec3(0.0, 1.0, 0.0), n));
    vec3 ty = cross(n, tx);
    vec3 vp = dir * 4.0;

    vec3 col = mix(vec3(0.003, 0.004, 0.014), base * 0.012, 0.18);
    float plane = dot(dir, n);
    float band = exp(-plane * plane * 10.0);

    float f1 = vnoise3(vp + vec3(t * 0.006, -t * 0.004, t * 0.003));
    float f2 = vnoise3(vp * 2.3 + vec3(-t * 0.010, t * 0.006, -t * 0.005) + 7.1);
    float f3 = vnoise3(vp * 5.0 + vec3(t * 0.016, -t * 0.011, t * 0.008) + 3.3);
    float cloud = smoothstep(0.28, 0.80, f1 * 0.60 + f2 * 0.28 + f3 * 0.12);

    vec3 coreCol = vec3(1.0, 0.90, 0.76);
    vec3 edgeCol = vec3(0.42, 0.40, 0.95);
    vec3 dustCol = vec3(0.09, 0.05, 0.14);
    vec3 roseCol = vec3(0.70, 0.24, 0.58);
    vec3 cyanCol = vec3(0.30, 0.55, 0.90);

    vec3 bandCol = mix(edgeCol, coreCol, smoothstep(0.20, 0.86, f1 * 0.8 + f2 * 0.3));
    col += bandCol * band * (0.14 + cloud * 0.60) * (0.75 + 0.25 * k);
    col += coreCol * pow(cloud, 2.0) * band * 0.30 * k;

    // Pink and blue nebulae drifting through the band.
    float rosy = smoothstep(0.62, 0.90, f2) * band;
    float icy = smoothstep(0.60, 0.88, f3) * band;
    col += roseCol * rosy * 0.45 * k;
    col += cyanCol * icy * 0.30 * k;

    // Dark dust lanes cutting through the bright core.
    float dust = smoothstep(0.52, 0.80, vnoise3(vp * 1.9 + vec3(-t * 0.004, t * 0.003, 0.0) + 1.7));
    col = mix(col, dustCol, dust * band * 0.70);

    // Bright galactic core bulge.
    float bulge = exp(-distance(dir, normalize(vec3(0.42, 0.62, 0.66))) * 6.0);
    col += vec3(1.0, 0.86, 0.68) * bulge * 0.24 * k;

    // Dense star field with mixed tints.
    col += starLayer(dir, vec3(0.92, 0.96, 1.0), 0.9900, 0.55, t) * 1.10;
    col += starLayer(dir, vec3(1.0, 0.94, 0.86), 0.9950, 0.45, t) * 0.95;
    col += starLayer(dir, vec3(0.80, 0.86, 1.0), 0.9980, 0.34, t) * 0.80;

    col += moonBody(dir, skyDir(-28.0, 34.0), 0.052, 1.0);
    return col;
}

float segmentDistance(vec2 p, vec2 a, vec2 b, out float along);

float polyDist(vec2 p, vec2 a, vec2 b, vec2 c, vec2 d, vec2 e, vec2 f) {
    float u;
    float d1 = segmentDistance(p, a, b, u);
    float d2 = segmentDistance(p, b, c, u);
    float d3 = segmentDistance(p, c, d, u);
    float d4 = segmentDistance(p, d, e, u);
    float d5 = segmentDistance(p, e, f, u);
    return min(min(d1, d2), min(min(d3, d4), d5));
}

// Sakura: dusk sky with a real cherry tree silhouette and crisp blossoms.
vec3 sakuraSky(vec3 dir, vec3 base, float t, float k) {
    float y = clamp(dir.y, -1.0, 1.0);
    float az = atan(dir.x, dir.z);

    // Warm dusk gradient: peach at the horizon, lilac, deep indigo above.
    vec3 low = vec3(0.86, 0.46, 0.48);
    vec3 mid = vec3(0.52, 0.22, 0.42);
    vec3 high = vec3(0.09, 0.05, 0.19);
    vec3 col = mix(low, mid, smoothstep(-0.14, 0.30, y));
    col = mix(col, high, smoothstep(0.30, 0.96, y));

    // Low sun glow.
    float gd = distance(dir, skyDir(12.0, 4.0));
    col += vec3(1.0, 0.60, 0.34) * exp(-gd * gd * 8.0) * 0.40;

    // Soft, wide cloud bands (direction-based, no polar seam).
    vec2 cp = vec2(dir.x * 2.1 + dir.z * 0.7, dir.y * 2.7 - dir.z * 0.4);
    float cloud = smoothstep(0.46, 0.88, fbm2(cp * 1.1 + vec2(t * 0.008, t * 0.002)));
    col = mix(col, vec3(0.95, 0.66, 0.70), cloud * 0.22);

    // First stars near the zenith.
    col += starLayer(dir, vec3(1.0, 0.92, 0.95), 0.9965, 0.35, t) * smoothstep(0.35, 0.90, y) * 0.80;

    // ---- Cherry tree silhouette ------------------------------------------
    // Mirrored around x = 0, so one limb network draws both sides of the sky.
    // A small odd harmonic keeps the two sides from looking identical.
    vec2 q = vec2(abs(az * 1.15), y * 1.30 + 0.020 * sin(az * 3.0));

    // Branch segments (single side), x1,y1,x2,y2. Cheap tapered capsules.
    const int LIMBS = 23;
    const vec4 LIMB[LIMBS] = vec4[LIMBS](
        vec4(1.30, -0.10, 1.20, 0.10),
        vec4(1.20,  0.10, 1.05, 0.30),
        vec4(1.05,  0.30, 0.88, 0.48),
        vec4(0.88,  0.48, 0.68, 0.63),
        vec4(0.68,  0.63, 0.45, 0.76),
        vec4(0.45,  0.76, 0.22, 0.87),
        vec4(0.22,  0.87, 0.04, 0.96),
        vec4(1.05,  0.30, 1.18, 0.42),
        vec4(1.18,  0.42, 1.24, 0.58),
        vec4(1.24,  0.58, 1.22, 0.72),
        vec4(0.88,  0.48, 1.00, 0.62),
        vec4(1.00,  0.62, 1.04, 0.78),
        vec4(0.68,  0.63, 0.60, 0.80),
        vec4(0.60,  0.80, 0.56, 0.96),
        vec4(0.45,  0.76, 0.36, 0.90),
        vec4(0.36,  0.90, 0.30, 1.05),
        vec4(0.68,  0.63, 0.55, 0.55),
        vec4(0.55,  0.55, 0.44, 0.46),
        vec4(0.44,  0.46, 0.38, 0.36),
        vec4(0.22,  0.87, 0.14, 1.00),
        vec4(1.20,  0.10, 1.30, 0.02),
        vec4(0.88,  0.48, 0.80, 0.34),
        vec4(0.80,  0.34, 0.76, 0.22)
    );
    // Thickness at the start and the end of each segment.
    const vec2 THICK[LIMBS] = vec2[LIMBS](
        vec2(0.040, 0.034), vec2(0.034, 0.026), vec2(0.026, 0.019), vec2(0.019, 0.014),
        vec2(0.014, 0.010), vec2(0.010, 0.008), vec2(0.008, 0.005),
        vec2(0.010, 0.007), vec2(0.007, 0.004), vec2(0.004, 0.0025),
        vec2(0.009, 0.005), vec2(0.005, 0.0028),
        vec2(0.008, 0.004), vec2(0.004, 0.0022),
        vec2(0.007, 0.004), vec2(0.004, 0.0022),
        vec2(0.008, 0.005), vec2(0.005, 0.003), vec2(0.003, 0.002),
        vec2(0.006, 0.0025),
        vec2(0.008, 0.003),
        vec2(0.007, 0.004), vec2(0.004, 0.002)
    );

    float sd = 1e3;          // signed distance to the nearest limb surface
    float rel = 1e3;         // distance in local radii (0 = centre, 1 = edge)
    for (int i = 0; i < LIMBS; i++) {
        vec2 a = LIMB[i].xy;
        vec2 b = LIMB[i].zw;
        vec2 pv = q - a;
        vec2 bv = b - a;
        float h = clamp(dot(pv, bv) / max(dot(bv, bv), 0.00001), 0.0, 1.0);
        float d = length(pv - bv * h);
        float w = mix(THICK[i].x, THICK[i].y, h);
        sd = min(sd, d - w);
        rel = min(rel, d / max(w, 0.0015));
    }

    // Trunks fade in above the horizon and never wrap around the back.
    float zone = smoothstep(0.02, 0.10, y) * (1.0 - smoothstep(1.30, 1.42, q.x));
    float barkMask = (1.0 - smoothstep(-0.0035, 0.0035, sd)) * zone;

    float grain = vnoise2(vec2(q.x * 95.0, q.y * 15.0)) * 0.5 + 0.5;
    vec3 bark = vec3(0.098, 0.042, 0.062) * (0.65 + 0.65 * grain);
    bark += vec3(0.62, 0.34, 0.26) * smoothstep(0.55, 0.95, rel) * 0.22;  // dusk rim
    col = mix(col, bark, barkMask);

    // ---- Blossoms: thousands of tiny five-petal flowers around the twigs --
    float nearBranch = 1.0 - smoothstep(1.0, 3.2, rel);
    float cluster = smoothstep(0.24, 0.68, vnoise2(q * 6.5 + 4.0));
    float bloomZone = nearBranch * cluster * zone;

    // Extra blossom density around the branch tips.
    float tipBoost = 0.0;
    tipBoost = max(tipBoost, 1.0 - smoothstep(0.0, 0.075, length(q - vec2(0.04, 0.96))));
    tipBoost = max(tipBoost, 1.0 - smoothstep(0.0, 0.070, length(q - vec2(1.22, 0.72))));
    tipBoost = max(tipBoost, 1.0 - smoothstep(0.0, 0.070, length(q - vec2(1.04, 0.78))));
    tipBoost = max(tipBoost, 1.0 - smoothstep(0.0, 0.065, length(q - vec2(0.56, 0.96))));
    tipBoost = max(tipBoost, 1.0 - smoothstep(0.0, 0.065, length(q - vec2(0.30, 1.05))));
    tipBoost = max(tipBoost, 1.0 - smoothstep(0.0, 0.065, length(q - vec2(0.14, 1.00))));
    tipBoost = max(tipBoost, 1.0 - smoothstep(0.0, 0.062, length(q - vec2(0.38, 0.36))));
    tipBoost = max(tipBoost, 1.0 - smoothstep(0.0, 0.062, length(q - vec2(0.76, 0.22))));
    bloomZone = min(1.0, bloomZone * (1.0 + 1.5 * tipBoost));

    // Flowers use the true azimuth, so the left and right sides differ.
    vec2 fcoord = vec2(az * 1.15, y * 1.30 + 0.020 * sin(az * 3.0)) * 40.0 + vec2(3.7, 1.3);
    vec2 cid = floor(fcoord);
    vec2 cf = fract(fcoord) - 0.5;
    float hcell = hash21(cid);
    // Break the grid up so the flowers do not line up.
    cf -= (vec2(hash21(cid + 1.7), hash21(cid + 4.3)) - 0.5) * 0.55;
    float ang = atan(cf.y, cf.x);
    float rr = length(cf);
    float petalR = 0.34 + 0.13 * cos(ang * 5.0 + hcell * TAU);
    float flower = 1.0 - smoothstep(petalR - 0.05, petalR + 0.03, rr);
    float pistil = 1.0 - smoothstep(0.055, 0.095, rr);
    flower = max(flower, pistil * 0.85);
    float present = step(0.15, hcell);
    float bloom = flower * present * bloomZone;

    vec3 deepPink = vec3(0.90, 0.27, 0.50);
    vec3 softPink = vec3(1.0, 0.62, 0.76);
    vec3 palePink = vec3(1.0, 0.86, 0.92);
    vec3 petalCol = mix(deepPink, palePink, hash21(cid + 9.1));
    petalCol = mix(petalCol, softPink, 0.35);
    petalCol = mix(petalCol, vec3(1.0, 0.94, 0.78), pistil * 0.75);

    // A soft pink haze behind the crisp flowers, then the flowers themselves.
    float haze = exp(-pow(rel * 0.55, 2.0)) * cluster * zone;
    col += vec3(1.0, 0.52, 0.66) * haze * 0.12 * (0.75 + 0.25 * k);
    col = mix(col, petalCol, bloom * 0.96);
    col += petalCol * bloom * 0.12;

    // Falling petals.
    vec2 fp = vec2((dir.x * 1.3 + dir.z * 0.6) * 22.0 + t * 0.10,
                   (dir.y * 2.2 - dir.z * 0.7) * 18.0 - t * 0.42);
    vec2 cell = floor(fp);
    vec2 f = fract(fp) - 0.5;
    float seed = hash21(cell);
    f.x += sin(t * 1.4 + seed * TAU) * 0.16;
    vec2 pf = vec2(f.x * 0.62, f.y * 1.75);
    float petal = step(0.952, seed) * (1.0 - smoothstep(0.0, 0.10, length(pf)));
    petal *= smoothstep(0.04, 0.20, y);
    vec3 pcol = mix(vec3(1.0, 0.38, 0.60), vec3(1.0, 0.72, 0.82), seed);
    col = mix(col, pcol, petal * 0.92);

    return col;
}

// ---- Winter: polar night, aurora, Ded Moroz in a flying sleigh --------
float sdSeg2(vec2 p, vec2 a, vec2 b) {
    vec2 pa = p - a;
    vec2 ba = b - a;
    float h = clamp(dot(pa, ba) / max(dot(ba, ba), 0.00001), 0.0, 1.0);
    return length(pa - ba * h);
}

float sdBox2(vec2 p, vec2 c, vec2 hs) {
    vec2 d = abs(p - c) - hs;
    return length(max(d, vec2(0.0))) + min(max(d.x, d.y), 0.0);
}

float sdEll2(vec2 p, vec2 c, vec2 r) {
    vec2 d = (p - c) / r;
    return (length(d) - 1.0) * min(r.x, r.y);
}

float ink(float sd, float aa) {
    return 1.0 - smoothstep(-aa, aa, sd);
}

// One reindeer silhouette. u is the local unit space (body about 0.7 long).
void sleighReindeer(vec2 p, vec2 c, float s, float phase, inout vec3 col) {
    vec2 u = (p - c) / s;
    float d = sdEll2(u, vec2(0.0, 0.0), vec2(0.36, 0.175));
    d = min(d, sdEll2(u, vec2(-0.10, 0.02), vec2(0.30, 0.155)));
    d = min(d, sdSeg2(u, vec2(0.24, 0.06), vec2(0.42, 0.30)) - 0.075);
    d = min(d, sdEll2(u, vec2(0.47, 0.33), vec2(0.135, 0.085)));
    d = min(d, sdEll2(u, vec2(0.60, 0.285), vec2(0.085, 0.050)));
    d = min(d, sdSeg2(u, vec2(0.40, 0.40), vec2(0.33, 0.49)) - 0.022);
    float gait = sin(phase);
    d = min(d, sdSeg2(u, vec2(0.22, -0.12), vec2(0.30 + gait * 0.12, -0.52)) - 0.030);
    d = min(d, sdSeg2(u, vec2(0.05, -0.13), vec2(-0.06 - gait * 0.12, -0.54)) - 0.030);
    d = min(d, sdSeg2(u, vec2(-0.16, -0.12), vec2(-0.13 - gait * 0.14, -0.50)) - 0.029);
    d = min(d, sdSeg2(u, vec2(-0.30, -0.10), vec2(-0.40 + gait * 0.14, -0.47)) - 0.028);
    d = min(d, sdSeg2(u, vec2(-0.34, 0.03), vec2(-0.48, 0.10)) - 0.035);
    // Antlers: a main beam with two tines each.
    d = min(d, sdSeg2(u, vec2(0.44, 0.40), vec2(0.50, 0.60)) - 0.016);
    d = min(d, sdSeg2(u, vec2(0.50, 0.60), vec2(0.42, 0.70)) - 0.013);
    d = min(d, sdSeg2(u, vec2(0.50, 0.60), vec2(0.62, 0.66)) - 0.013);
    d = min(d, sdSeg2(u, vec2(0.47, 0.51), vec2(0.38, 0.60)) - 0.012);
    d = min(d, sdSeg2(u, vec2(0.44, 0.40), vec2(0.34, 0.58)) - 0.015);
    d = min(d, sdSeg2(u, vec2(0.34, 0.58), vec2(0.26, 0.68)) - 0.012);
    float m = ink(d * s, 0.0045);
    vec3 fur = mix(vec3(0.055, 0.055, 0.100), vec3(0.30, 0.33, 0.50), smoothstep(-0.05, 0.26, u.y));
    col = mix(col, fur, m * 0.96);
}

// Sleigh with Ded Moroz, drawn in the same local units as the reindeer.
void sleighBody(vec2 p, float aa, inout vec3 col) {
    // Runner with a curled front.
    float run = min(sdSeg2(p, vec2(-0.40, -0.155), vec2(0.22, -0.155)),
                    sdSeg2(p, vec2(0.22, -0.155), vec2(0.31, -0.075)));
    run = min(run, sdSeg2(p, vec2(0.31, -0.075), vec2(0.33, 0.005)));
    col = mix(col, vec3(0.86, 0.66, 0.28), ink(run - 0.011, aa));
    float strut = min(sdSeg2(p, vec2(-0.30, -0.15), vec2(-0.28, -0.02)),
                      sdSeg2(p, vec2(0.10, -0.15), vec2(0.12, -0.02)));
    col = mix(col, vec3(0.55, 0.40, 0.18), ink(strut - 0.010, aa));

    // Sleigh body and golden trim.
    float body = sdBox2(p, vec2(-0.08, 0.035), vec2(0.30, 0.085));
    col = mix(col, vec3(0.55, 0.08, 0.13), ink(body, aa));
    float trim = min(sdSeg2(p, vec2(-0.38, 0.115), vec2(0.22, 0.115)),
                     sdSeg2(p, vec2(-0.38, -0.045), vec2(0.22, -0.045)));
    col = mix(col, vec3(0.92, 0.72, 0.34), ink(trim - 0.006, aa));

    // Raised back rest.
    float back = sdBox2(p, vec2(-0.36, 0.17), vec2(0.055, 0.11));
    col = mix(col, vec3(0.48, 0.06, 0.11), ink(back, aa));
    col = mix(col, vec3(0.90, 0.70, 0.34), ink(sdBox2(p, vec2(-0.36, 0.275), vec2(0.065, 0.014)), aa));

    // Present sack behind him.
    float sack = sdEll2(p, vec2(-0.45, 0.18), vec2(0.085, 0.10));
    col = mix(col, vec3(0.30, 0.20, 0.14), ink(sack, aa));
    col = mix(col, vec3(0.62, 0.44, 0.26), ink(sack - 0.012, aa) * 0.55);

    // Ded Moroz: red coat, white fur, hat and beard.
    vec2 dm = vec2(-0.19, 0.24);
    col = mix(col, vec3(0.72, 0.09, 0.14), ink(sdEll2(p, dm, vec2(0.115, 0.135)), aa));
    col = mix(col, vec3(0.95, 0.94, 0.92), ink(sdBox2(p, dm + vec2(0.0, -0.02), vec2(0.108, 0.016)), aa));
    col = mix(col, vec3(0.95, 0.95, 0.97), ink(sdBox2(p, dm + vec2(0.0, -0.115), vec2(0.100, 0.020)), aa));
    col = mix(col, vec3(0.66, 0.07, 0.12), ink(sdSeg2(p, dm + vec2(0.03, 0.10), vec2(0.10, 0.12)) - 0.030, aa));
    col = mix(col, vec3(0.95, 0.95, 0.97), ink(sdEll2(p, vec2(0.105, 0.125), vec2(0.028, 0.024)), aa));

    vec2 hd = dm + vec2(0.0, 0.155);
    col = mix(col, vec3(0.98, 0.82, 0.70), ink(sdEll2(p, hd, vec2(0.052, 0.055)), aa));
    col = mix(col, vec3(0.96, 0.97, 1.0), ink(sdEll2(p, hd + vec2(0.0, -0.045), vec2(0.055, 0.070)), aa));
    col = mix(col, vec3(0.96, 0.97, 1.0), ink(sdEll2(p, hd + vec2(0.0, -0.088), vec2(0.035, 0.045)), aa));
    col = mix(col, vec3(0.98, 0.82, 0.70), ink(sdEll2(p, hd + vec2(0.0, 0.016), vec2(0.045, 0.040)), aa));
    col = mix(col, vec3(0.96, 0.97, 1.0), ink(sdBox2(p, hd + vec2(0.0, 0.052), vec2(0.062, 0.018)), aa));
    col = mix(col, vec3(0.72, 0.09, 0.14), ink(sdSeg2(p, hd + vec2(0.0, 0.062), hd + vec2(-0.045, 0.145)) - 0.028, aa));
    col = mix(col, vec3(0.97, 0.97, 1.0), ink(sdEll2(p, hd + vec2(-0.045, 0.15), vec2(0.028, 0.028)), aa));

    // Lantern at the front.
    vec2 lp = vec2(0.18, 0.03);
    col = mix(col, vec3(1.0, 0.85, 0.45), ink(sdEll2(p, lp, vec2(0.024, 0.030)), aa));
    col += vec3(1.0, 0.72, 0.30) * exp(-length(p - lp) * 22.0) * 0.35;
}

vec3 winterSky(vec3 dir, vec3 base, float t, float k) {
    float y = clamp(dir.y, -1.0, 1.0);
    float az = atan(dir.x, dir.z);

    // Deep polar night gradient.
    vec3 zenith = vec3(0.008, 0.014, 0.040);
    vec3 mid = vec3(0.024, 0.055, 0.120);
    vec3 horizon = vec3(0.105, 0.170, 0.290);
    vec3 col = mix(horizon, mid, smoothstep(-0.10, 0.42, y));
    col = mix(col, zenith, smoothstep(0.42, 0.98, y));

    // Green-violet aurora curtains. Seamless around the sky (integer harmonics).
    float warp = vnoise3(dir * 2.4 + vec3(0.0, t * 0.012, t * 0.008));
    float c1 = 0.5 + 0.5 * sin(az * 3.0 + warp * 6.0 + y * 2.0 + t * 0.20);
    float c2 = 0.5 + 0.5 * sin(az * 6.0 - warp * 4.0 - t * 0.13 + y * 3.4);
    float curtain = pow(clamp(c1, 0.0, 1.0), 3.0) * 0.72 + pow(clamp(c2, 0.0, 1.0), 6.0) * 0.38;
    float band = smoothstep(-0.06, 0.32, y) * (1.0 - smoothstep(0.72, 1.0, y));
    float rays = pow(clamp(0.5 + 0.5 * sin(az * 24.0 + warp * 3.0 + t * 0.10), 0.0, 1.0), 6.0) * band;
    vec3 auroraCol = mix(vec3(0.08, 0.85, 0.52), vec3(0.40, 0.34, 0.98), clamp(warp * 1.3, 0.0, 1.0));
    col += auroraCol * curtain * band * 0.62 * k;
    col += vec3(0.24, 0.62, 0.78) * rays * 0.12 * k;

    // Stars and a bright cold moon.
    col += starLayer(dir, vec3(0.90, 0.95, 1.0), 0.9920, 0.55, t) * 1.05;
    col += starLayer(dir, vec3(1.0, 0.94, 0.90), 0.9975, 0.38, t) * 0.85;
    col += starLayer(dir, vec3(0.82, 0.88, 1.0), 0.9830, 0.30, t) * 0.55;
    col += moonBody(dir, skyDir(-34.0, 30.0), 0.056, 1.25);

    // A thin veil of drifting snow in the night air.
    vec2 sp = vec2(dir.x * 44.0 + dir.z * 27.0 + t * 0.06, dir.y * 58.0 - t * 0.10);
    float sf = hash21(floor(sp));
    float snowDot = step(0.986, sf) * (1.0 - smoothstep(0.0, 0.32, length(fract(sp) - 0.5)));
    col += vec3(0.82, 0.90, 1.0) * snowDot * smoothstep(-0.04, 0.16, y) * 0.55;

    // Distant snow hills with sparse pines, only near the horizon.
    if (y < 0.14) {
        float hz = -0.012 + 0.045 * vnoise2(vec2(az * 2.4, 2.7)) + 0.020 * vnoise2(vec2(az * 6.0, 7.3));
        float land = (1.0 - smoothstep(hz - 0.002, hz + 0.003, y)) * smoothstep(hz - 0.11, hz - 0.02, y);
        vec3 snow = mix(vec3(0.30, 0.40, 0.58), vec3(0.62, 0.72, 0.88), smoothstep(hz - 0.10, hz, y));
        col = mix(col, snow, land * 0.92);

        float a2 = az * 7.0;
        float id = floor(a2);
        float fx = fract(a2) - 0.5;
        float hh = 0.030 + 0.070 * hash11(id * 1.7 + 0.3);
        float present = step(0.45, hash11(id * 3.1 + 2.0));
        float ty = (y - hz) / hh;
        float wid = 0.26 * (1.0 - clamp(ty, 0.0, 1.0));
        float pine = present * step(0.0, ty) * step(ty, 1.0) * (1.0 - smoothstep(wid * 0.55, wid, abs(fx)));
        col = mix(col, vec3(0.045, 0.075, 0.115), pine * 0.85);
        col += vec3(0.55, 0.70, 0.90) * pine * smoothstep(0.55, 0.95, ty) * 0.10;
    }

    // Deep night below the horizon.
    col = mix(col, vec3(0.010, 0.018, 0.040), (1.0 - smoothstep(-0.42, -0.02, y)) * 0.80);

    // Ded Moroz, his sleigh and three reindeer.
    vec3 cd = skyDir(8.0 + sin(t * 0.013) * 9.0, 21.0 + sin(t * 0.60) * 0.8);
    float facing = dot(dir, cd);
    if (facing > 0.78) {
        vec3 right = normalize(cross(vec3(0.0, 1.0, 0.0), cd));
        vec3 up = cross(cd, right);
        vec2 q = vec2(dot(dir, right), dot(dir, up)) / max(facing, 0.78) / 0.30;
        float aa = 0.0045;

        // Warm halo around the group so it reads against the sky.
        col += vec3(1.0, 0.72, 0.42) * exp(-dot(q - vec2(0.45, 0.08), q - vec2(0.45, 0.08)) * 1.6) * 0.045 * k;

        // Harness lines behind the reindeer.
        float reins = min(sdSeg2(q, vec2(0.33, -0.01), vec2(0.42, 0.05)),
                          sdSeg2(q, vec2(0.57, 0.09), vec2(0.85, 0.13)));
        reins = min(reins, sdSeg2(q, vec2(0.97, 0.16), vec2(1.21, 0.19)));
        col = mix(col, vec3(0.92, 0.74, 0.38), ink(reins - 0.006, aa) * 0.85);

        sleighBody(q, aa, col);
        sleighReindeer(q, vec2(0.52, 0.06), 0.300, t * 3.0, col);
        sleighReindeer(q, vec2(0.94, 0.13), 0.260, t * 3.0 + 2.1, col);
        sleighReindeer(q, vec2(1.30, 0.19), 0.220, t * 3.0 + 4.2, col);
    }

    return col;
}

// Solar System: sun, moon and the planets stretched along the ecliptic.
vec3 solarSystemSky(vec3 dir, vec3 base, float t, float k) {
    float y = clamp(dir.y, -1.0, 1.0);
    vec3 col = mix(vec3(0.030, 0.016, 0.055), vec3(0.002, 0.003, 0.011), smoothstep(-0.25, 0.85, y));

    // Purple and teal nebulae give the deep space background some colour.
    vec3 vp = dir * 3.4 + vec3(t * 0.004, 0.0, -t * 0.003);
    float n1 = vnoise3(vp);
    float n2 = vnoise3(vp * 2.1 + 4.7);
    float neb = smoothstep(0.48, 0.86, n1 * 0.62 + n2 * 0.38);
    col += mix(vec3(0.24, 0.09, 0.48), vec3(0.06, 0.32, 0.46), n2) * neb * 0.42 * k;
    col += vec3(0.58, 0.24, 0.62) * pow(neb, 3.0) * 0.40 * k;

    // Faint ecliptic dust lane.
    vec3 n = normalize(vec3(-0.25, 0.42, -0.87));
    float band = exp(-pow(dot(dir, n), 2.0) * 20.0);
    float haze = vnoise2(vec2(dot(dir, n) * 9.0, dot(dir, cross(n, vec3(0.0, 1.0, 0.0))) * 3.0) + t * 0.004);
    col += mix(vec3(0.26, 0.28, 0.52), vec3(0.86, 0.72, 0.54), haze) * band * 0.30;

    col += starLayer(dir, vec3(0.90, 0.95, 1.0), 0.9930, 0.55, t) * 0.95;
    col += starLayer(dir, vec3(1.0, 0.92, 0.85), 0.9980, 0.38, t) * 0.75;

    // Compact planetary arc, all inside a normal 70-degree view.
    float drift = t * 0.0025;
    col += sunBody(dir, skyDir(-26.0 + drift, 13.0), 0.046, t, k);
    col += moonBody(dir, skyDir(22.0, 37.0), 0.040, 0.85);
    col += planetBody(dir, skyDir(-10.0, 8.0), 0.0060, vec3(0.68, 0.66, 0.62), 0, t, k);
    col += planetBody(dir, skyDir(-3.0, 21.0), 0.0110, vec3(0.98, 0.90, 0.66), 2, t, k);
    col += planetBody(dir, skyDir(4.0, 9.0), 0.0080, vec3(0.88, 0.42, 0.26), 3, t, k);
    col += planetBody(dir, skyDir(11.0, 24.0), 0.0230, vec3(0.92, 0.80, 0.62), 1, t, k);
    col += saturnBody(dir, skyDir(19.0, 10.0), 0.0195, t, k);
    col += planetBody(dir, skyDir(26.0, 19.0), 0.0080, vec3(0.58, 0.88, 0.92), 4, t, k);
    col += planetBody(dir, skyDir(31.0, 7.0), 0.0080, vec3(0.30, 0.44, 0.98), 4, t, k);
    return col;
}

vec3 voidSky(vec3 dir, vec3 base, float t, float k) {
    float y = clamp(dir.y, -1.0, 1.0);
    vec3 col = mix(vec3(0.003, 0.004, 0.010), base * 0.05, 0.20 + 0.30 * smoothstep(-0.5, 0.9, y));
    vec2 p = vec2(dir.x * 2.6 + dir.z * 1.4, dir.y * 2.2 - dir.z * 0.8);
    float dust = fbm2(p + vec2(t * 0.008, -t * 0.005));
    col += base * smoothstep(0.42, 0.90, dust) * 0.07 * k;
    col += starLayer(dir, vec3(1.0), 0.9984, 0.50, t);
    col += starLayer(dir, mix(base, vec3(1.0), 0.70), 0.9994, 0.40, t) * 0.75;
    return col;
}

vec3 prismSky(vec3 dir, vec3 base, float t, float k) {
    float facet = vnoise2(vec2(dir.x * 2.0 + dir.z * 1.2, dir.y * 2.0 - dir.z * 0.8) * 1.4 + t * 0.02);
    float bands = 0.5 + 0.5 * sin((dir.x + dir.y * 0.72 - dir.z * 0.36) * 22.0 + facet * 5.0 + t * 0.30);
    bands = pow(bands, 3.0);
    vec3 col = mix(base * 0.14, base.brg * 0.70, bands);
    col = mix(col, mix(base.gbr, vec3(1.0), 0.45), smoothstep(0.55, 0.92, facet) * k);
    col += mix(base, vec3(1.0), 0.50) * pow(1.0 - clamp(abs(dir.y), 0.0, 1.0), 3.0) * 0.14 * k;
    return col;
}

vec3 stormSky(vec3 dir, vec3 base, float t, float k) {
    vec2 p = vec2(dir.x * 2.2 + dir.z * 1.35, dir.y * 2.2 - dir.z * 0.9);
    float n = fbm2(p * 1.5 + vec2(t * 0.030, -t * 0.014));
    float heavy = smoothstep(0.30, 0.86, n);
    vec3 col = mix(vec3(0.018, 0.022, 0.034), base * 0.36, heavy);
    col *= 0.72 + 0.42 * smoothstep(-0.7, 0.6, dir.y);
    col += mix(base, vec3(0.70, 0.78, 0.92), 0.55) * pow(heavy, 3.0) * 0.06 * (0.5 + k * 0.5);

    float cycle = floor(t * 0.5);
    float fp = fract(t * 0.5);
    float seed = hash11(cycle);
    float flash = step(0.60, seed) * exp(-fp * 16.0) * (0.65 + 0.35 * sin(fp * 88.0 + seed * TAU));
    float bolt = 1.0 - smoothstep(0.0, 0.08, abs(sin(dir.x * 36.0 + dir.y * 22.0 + n * 6.0)));
    bolt = pow(bolt, 8.0);
    vec3 lit = mix(base, vec3(0.85, 0.93, 1.0), 0.80);
    col += lit * flash * (0.30 + bolt * 1.70) * (0.70 + k * 0.30);
    col += base * pow(1.0 - clamp(abs(dir.y), 0.0, 1.0), 3.0) * 0.10 * k;
    return col;
}

// Overcast / storm cloud layer rendered on top of whichever custom sky mode is
// selected. type: 1 = rain, 2 = thunderstorm, 3 = snowfall overcast.
vec3 weatherSky(vec3 dir, vec3 baseCol, int type, float intensity, float flash, float seed, float t, float k) {
    float up = dir.y;
    float denom = max(up + 0.26, 0.07);
    vec2 cp = dir.xz / denom;
    float tw = t * 0.65;
    float n1 = fbm2(cp * 0.95 + vec2(tw * 0.040, -tw * 0.014) + vec2(3.1, 8.7));
    float n2 = fbm2(cp * 1.95 + vec2(-tw * 0.055, tw * 0.024) + vec2(17.3, 4.9));
    float n3 = fbm2(cp * 4.10 + vec2(tw * 0.090, -tw * 0.040) + vec2(-6.1, 12.4));
    float body = n1 * 0.56 + n2 * 0.29 + n3 * 0.15;
    // Sample shifted towards the light for volumetric relief shading.
    float shifted = fbm2((cp + vec2(0.16, -0.20)) * 0.95 + vec2(tw * 0.040, -tw * 0.014) + vec2(3.1, 8.7));
    float relief = clamp((body - shifted) * 2.6 + 0.56, 0.0, 1.0);
    float density = smoothstep(0.30, 0.76, body);
    float hband = exp(-abs(up + 0.02) * 5.0);

    vec3 core;
    vec3 mid;
    vec3 light;
    vec3 horizonCol;
    if (type == 2) {
        core = vec3(0.020, 0.025, 0.040);
        mid = vec3(0.075, 0.086, 0.120);
        light = vec3(0.26, 0.29, 0.37);
        horizonCol = vec3(0.14, 0.16, 0.22);
    } else if (type == 3) {
        core = vec3(0.46, 0.50, 0.59);
        mid = vec3(0.68, 0.72, 0.80);
        light = vec3(0.92, 0.95, 0.99);
        horizonCol = vec3(0.86, 0.89, 0.94);
    } else {
        core = vec3(0.075, 0.085, 0.115);
        mid = vec3(0.17, 0.19, 0.235);
        light = vec3(0.40, 0.44, 0.52);
        horizonCol = vec3(0.30, 0.33, 0.40);
    }

    vec3 cloud = mix(core, mid, density);
    cloud = mix(cloud, light, clamp(relief * (0.25 + 0.55 * density), 0.0, 1.0));
    cloud = mix(cloud, horizonCol, hband * 0.62);
    float underside = 1.0 - smoothstep(-0.35, 0.02, up);
    cloud = mix(cloud, horizonCol * 0.65, underside * 0.85);

    float cover = clamp(0.58 + 0.42 * intensity, 0.0, 1.0);
    vec3 result = mix(baseCol, cloud, cover);

    if (type == 2) {
        // Lightning illuminates cloud bellies from within.
        result += vec3(0.62, 0.73, 0.98) * flash * (0.16 + 0.42 * density + 0.56 * relief * density);
        if (flash > 0.012) {
            float az = atan(dir.x, -dir.z);
            float el = asin(clamp(up, -1.0, 1.0));
            float bx = (hash11(seed * 91.7 + 3.1) - 0.5) * 1.7;
            float endX = bx + (hash11(seed * 17.3 + 5.7) - 0.5) * 0.42;
            float endY = 0.05 + hash11(seed * 5.1 + 1.3) * 0.14;
            vec2 a = vec2(bx + (hash11(seed * 23.0) - 0.5) * 0.14, 1.02);
            vec2 p = vec2(az, el);
            float coreB = 0.0;
            float glowB = 0.0;
            for (int i = 0; i < 7; i++) {
                float f = (float(i) + 1.0) / 7.0;
                float jag = (hash11(seed * 37.0 + float(i) * 13.7) - 0.48) * 0.24 * sin(f * 3.14159 + 0.35) * (1.0 - f * 0.35);
                vec2 b = vec2(mix(bx, endX, f) + jag, mix(1.02, endY, f));
                vec2 ab = b - a;
                float h = clamp(dot(p - a, ab) / max(dot(ab, ab), 0.00001), 0.0, 1.0);
                float d = length(p - (a + ab * h));
                coreB = max(coreB, 1.0 - smoothstep(0.0, 0.007, d));
                glowB = max(glowB, exp(-d * d * 420.0));
                if (i == 2 || i == 4) {
                    float side = hash11(seed * 7.7 + float(i)) > 0.5 ? 1.0 : -1.0;
                    vec2 c = b + vec2(side * (0.10 + 0.07 * hash11(seed + float(i) * 3.3)), -0.13);
                    vec2 ab2 = c - b;
                    float h2 = clamp(dot(p - b, ab2) / max(dot(ab2, ab2), 0.00001), 0.0, 1.0);
                    float d2 = length(p - (b + ab2 * h2));
                    coreB = max(coreB, (1.0 - smoothstep(0.0, 0.005, d2)) * 0.6);
                    glowB = max(glowB, exp(-d2 * d2 * 500.0) * 0.55);
                }
                a = b;
            }
            result += vec3(0.82, 0.90, 1.0) * coreB * 2.3 * flash;
            result += vec3(0.52, 0.66, 0.98) * glowB * 0.55 * flash;
        }
    } else if (type == 3) {
        // Soft snow veil drifting across the lower sky.
        float veil = fbm2(cp * 0.55 + vec2(tw * 0.020, -tw * 0.008) + vec2(21.0, 7.0));
        result = mix(result, vec3(0.90, 0.93, 0.97), (1.0 - density) * 0.14 + veil * 0.07 * intensity);
    }
    return result;
}

float segmentDistance(vec2 p, vec2 a, vec2 b, out float along) {
    vec2 ab = b - a;
    float h = clamp(dot(p - a, ab) / max(dot(ab, ab), 0.00001), 0.0, 1.0);
    along = h;
    return length(p - (a + ab * h));
}

float feather(vec2 p, vec2 a, vec2 b, float w0, float w1) {
    float along;
    float d = segmentDistance(p, a, b, along);
    float w = mix(w0, w1, smoothstep(0.05, 0.92, along));
    return (1.0 - smoothstep(w * 0.6, w, d)) * (1.0 - smoothstep(0.92, 1.0, along));
}

vec3 heavenlySky(vec3 dir, vec3 base, float t, float k) {
    float y = dir.y;
    float horizon = pow(1.0 - clamp(abs(y), 0.0, 1.0), 2.0);
    vec3 wine = vec3(0.055, 0.004, 0.026);
    vec3 crimson = mix(max(base, vec3(0.42, 0.02, 0.14)), vec3(0.95, 0.03, 0.30), 0.50);
    vec3 col = mix(crimson * 0.62, wine, smoothstep(-0.10, 0.86, y) * 0.85);
    col += crimson * horizon * 0.40;

    vec2 cp = vec2(dir.x * 1.9 + dir.z * 0.7, dir.y * 1.9 - dir.z * 0.5);
    float c1 = fbm2(cp * 1.35 + vec2(t * 0.018, -t * 0.010));
    float c2 = fbm2(cp * 2.70 + vec2(-t * 0.026, t * 0.012) + 4.3);
    float body = smoothstep(0.44, 0.80, c1 * 0.70 + c2 * 0.45);
    body *= smoothstep(-0.35, 0.45, y);
    float edge = smoothstep(0.40, 0.60, c2) - smoothstep(0.66, 0.85, c2);
    col = mix(col, mix(vec3(0.16, 0.004, 0.06), crimson * 0.60, c1), body * 0.55);

    vec3 sdir = normalize(vec3(sin(t * 0.035) * 0.02, 0.14, 1.0));
    vec3 right = normalize(cross(vec3(0.0, 1.0, 0.0), sdir));
    vec3 up = cross(sdir, right);
    float facing = dot(dir, sdir);
    float vis = smoothstep(0.36, 0.72, facing);
    vec2 uv = vec2(dot(dir, right), dot(dir, up)) / max(facing, 0.18);
    vec2 p = vec2(abs(uv.x), uv.y);
    float flap = sin(t * 1.1) * 0.014 + sin(t * 0.43) * 0.006;

    // Wing base: a tapered blade from the shoulder towards the mid-wing.
    vec2 axisU = normalize(vec2(0.60, 0.55));
    vec2 axisV = vec2(-axisU.y, axisU.x);
    float wu = dot(p, axisU);
    float wv = dot(p, axisV);
    float chord = 0.115 * (1.0 - smoothstep(0.0, 0.62, wu));
    float wing = smoothstep(chord, chord * 0.30, abs(wv + 0.015))
        * smoothstep(-0.08, 0.02, wu)
        * (1.0 - smoothstep(0.46, 0.68, wu));

    // Primary feathers fan out from the outer half of the wing.
    for (int i = 0; i < 5; i++) {
        float f = float(i) / 4.0;
        vec2 a0 = vec2(0.26 + f * 0.14, 0.02 + f * 0.05);
        vec2 b0 = vec2(0.46 + f * 0.24, 0.12 + f * 0.28 + flap * (0.35 + f * 0.50));
        float w = feather(p, a0, b0, 0.050 - f * 0.014, 0.028 - f * 0.006);
        wing = max(wing, w);
    }
    for (int i = 0; i < 4; i++) {
        float f = float(i) / 3.0;
        vec2 a0 = vec2(0.18 + f * 0.12, -0.01 + f * 0.02);
        vec2 b0 = vec2(0.40 + f * 0.22, 0.04 - f * 0.09 + flap * (0.20 + f * 0.30));
        float w = feather(p, a0, b0, 0.044 - f * 0.010, 0.020);
        wing = max(wing, w * (0.92 - f * 0.10));
    }
    float along;
    float shoulder = 1.0 - smoothstep(0.070, 0.100, segmentDistance(p, vec2(0.015, -0.01), vec2(0.22, 0.11 + flap), along));
    wing = max(wing, shoulder * 0.90);
    wing *= vis;

    float r = length(uv * vec2(1.0, 1.32));
    float core = exp(-r * r * 150.0);
    float inner = exp(-r * r * 32.0);
    float outer = exp(-r * r * 7.0);
    float halo = exp(-r * r * 3.5);
    float rays = pow(max(0.0, 0.5 + 0.5 * sin(atan(uv.y, uv.x + 0.00001) * 17.0 + t * 0.25)), 12.0);
    rays *= exp(-r * 5.0) * vis;

    vec3 rose = vec3(1.0, 0.09, 0.40);
    vec3 warm = vec3(1.0, 0.88, 0.95);
    col += rose * halo * 0.22 * vis;
    col += rose * outer * 0.35 * vis;
    col += mix(rose, warm, clamp(0.20 + wing * 0.35, 0.0, 1.0)) * wing * (0.65 + k * 0.25);
    col += warm * rays * 0.12;
    col += mix(rose, warm, inner) * inner * 0.50 * vis;
    col += warm * core * (1.0 + k * 0.30) * vis;
    col += rose * edge * (0.10 + horizon * 0.10);
    col += vec3(1.0, 0.16, 0.42) * outer * body * 0.40 * vis;

    col = vec3(1.0) - exp(-max(col, vec3(0.0)) * 1.18);
    col = pow(col, vec3(0.90));
    return col;
}

void main() {
    vec3 dir = normalize(SkyDirection);
    float t = SkyParams.x * max(SkyParams.w, 0.01);
    float k = clamp(SkyParams.z, 0.0, 2.5);
    int mode = int(floor(SkyParams.y + 0.5));
    vec3 base = max(SkyColor.rgb, vec3(0.02));

    vec3 col;
    if (mode == 5) {
        col = heavenlySky(dir, base, t, k);
    } else if (mode == 1) {
        col = nebulaSky(dir, base, t, k);
    } else if (mode == 2) {
        col = voidSky(dir, base, t, k);
    } else if (mode == 3) {
        col = prismSky(dir, base, t, k);
    } else if (mode == 4) {
        col = stormSky(dir, base, t, k);
    } else if (mode == 6) {
        col = greenFogSky(dir, base, t, k);
    } else if (mode == 7) {
        col = galaxySky(dir, base, t, k);
    } else if (mode == 8) {
        col = sakuraSky(dir, base, t, k);
    } else if (mode == 9) {
        col = solarSystemSky(dir, base, t, k);
    } else if (mode == 10) {
        col = winterSky(dir, base, t, k);
    } else {
        col = auroraSky(dir, base, t, k);
    }

    col += base * pow(1.0 - clamp(abs(dir.y), 0.0, 1.0), 3.0) * 0.06 * k;
    col *= mix(0.78, 1.22, k / 2.5);

    int weatherType = int(floor(WeatherData.x + 0.5));
    if (weatherType > 0) {
        col = weatherSky(dir, col, weatherType, clamp(WeatherData.y, 0.0, 1.0),
                clamp(WeatherData.z, 0.0, 1.0), WeatherData.w, t, k);
    }

    // Small per-pixel dithering removes banding on 8-bit mobile displays.
    float dither = hash21(gl_FragCoord.xy + vec2(fract(t) * 17.0)) - 0.5;
    col += dither * (1.0 / 255.0);

    fragColor = vec4(clamp(col, 0.0, 1.0), 1.0);
}
