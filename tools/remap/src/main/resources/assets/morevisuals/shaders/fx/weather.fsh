#version 330

// «Погода» (ТЗ 08.7; owner 27.11: «погода шейдерная», «туман дымкой вдали», «небо шейдерное или под погоду»; owner 28.11:
// «все погоды на 300 % красивее», «каждая чем-то интересна и уникальна», «небо красивее», «ночью некрасиво», «пекло —
// свечение повышенное»): one pass over the drawn world, before the hands.
//  · skies: the game's · the weather's (a real atmosphere tinted by it) · a real atmosphere by the sun — day, a dusk with
//    the belt of Venus, night with the Milky Way, airglow and a moon with seas · clouds lit from the sun with silver edges
//    · a sunset · a starry night · the northern lights · space · retro neon · under water · a sky of fire · an eclipse ·
//    a blood moon · the cold light of bioluminescence;
//  · haze in the distance, lit by the sun, thicker low; billows; veils of rain; low mist creeping over the ground;
//  · puddles that mirror the sky; rings of rain (owner 28.11: the snow is gone — «уберём снег… он не получается»; the
//    cover and frost below stay at 0 and cost nothing);
//  · what makes each weather its own: wind streaks (dust storm), a volcano glowing on the horizon (ash, hell), glowing
//    pools (acid), scan lines and colour fringes (neon), red kept in grey (noir), a prismatic edge (dream), the northern
//    lights (starfall);
//  · drops of rain on the screen; caustics, rays and a sway under water; a neon grid; film grain; a real glow round what
//    is bright (from the softened copy of the world); heat shimmer; frost from the screen's edges; the weather's grade —
//    one that keeps black black at night — and vignette.
// Every part costs nothing when its strength is 0.
uniform sampler2D InSampler;      // the world (a copy)
uniform sampler2D DepthSampler;   // its depth
uniform sampler2D TrailSampler;   // footprints, top-down (red)
uniform sampler2D SurfaceSampler; // the tops of the columns, one texel a block: red — water or lava, green — top height (low byte), blue — light
uniform sampler2D BlurSampler;    // the world at a quarter of its size, softened — the distance blurs into it, the glow comes from it

layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;    // inverse (projection × view)
    vec4 ColorModulator;  // time s, lightning flash, snow lying, frost at the edges
    vec3 ModelOffset;     // the camera: x, z mod 2048; y as it is
    mat4 TextureMat;      // [0] weather sky top rgb, its share · [1] sky horizon rgb, wetness · [2] haze rgb, density · [3] haze falloff, billows, wind x, z
};

layout(std140) uniform WeatherParams {
    mat4 Grade;           // [0] tint rgb, share · [1] contrast, saturation, heat shimmer, falling stars · [2] trail corner x, z, size, on · [3] snow rgb, glitter
    vec4 Vignette;        // rgb, strength
    vec3 Extra;           // lightning bolt: azimuth, seed, strength
    mat4 Spare;           // [0] surface corner x, z, size, on · [1] toward the sun xyz, sky mode · [2] daylight, far haze, rain veil, drops on the screen · [3] the game's fog rgb, overcast
};

layout(std140) uniform WeatherMore {
    mat4 World;           // [0] caustics, sway, light rays, neon grid · [1] film grain, glow, distance blur, real snow radius
                          // [2] rays rgb, own light at night · [3] low mist, sun halo, wind streaks, scan lines
    vec4 More;            // colour fringes, red kept in grey, dream prism, glowing pools
    vec3 More2;           // volcano, sky of fire, clouds
    mat4 More3;           // [0] northern lights, light round the camera (0.12…1), petals instead of snow, -
};

in vec2 texCoord;
out vec4 fragColor;

float T;
vec3 SUN;
float DAY, DUSK;
vec3 NIGHT_K;   // the weather's own colours at this hour: full by day, a deep blue at night (unless the weather lights itself)
int MODE;
float AMBIENT;

/** A hash without sin: sin of the large numbers far from the origin loses its precision and draws rows and stripes. */
float hash(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * 0.103100206);
    p3 += dot(p3, p3.yzx + 33.3299333);
    return fract((p3.x + p3.y) * p3.z);
}

float noise(vec2 p) {
    vec2 i = floor(p), f = fract(p);
    vec2 u = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + vec2(1.0, 0.0)), u.x), mix(hash(i + vec2(0.0, 1.0)), hash(i + vec2(1.0, 1.0)), u.x), u.y);
}

float fbm(vec2 p) {
    float v = 0.0, a = 0.5;
    for (int i = 0; i < 4; i++) {
        v += a * noise(p);
        p = p * 2.02999594 + vec2(17.0999658, 9.4000188);
        a *= 0.5;
    }
    return v;
}

/** fbm(p), and its first two octaves — the large shapes — in {@code low}. */
float fbmSplit(vec2 p, out float low) {
    float v = 0.5 * noise(p);
    p = p * 2.03000406 + vec2(17.0999658, 9.3999812);
    v += 0.25 * noise(p);
    low = v;
    p = p * 2.03000406 + vec2(17.1000342, 9.4000188);
    v += 0.125 * noise(p);
    p = p * 2.03000406 + vec2(17.1000342, 9.3999812);
    return v + 0.0625 * noise(p);
}

/** The first two octaves of fbm(p). */
float fbm2(vec2 p) {
    return 0.5 * noise(p) + 0.25 * noise(p * 2.03000406 + vec2(17.1000342, 9.4000188));
}

float fbm3(vec2 p) {
    float v = 0.0, a = 0.5;
    for (int i = 0; i < 3; i++) {
        v += a * noise(p);
        p = p * 2.07000414 + vec2(5.3000106, 11.7000234);
        a *= 0.5;
    }
    return v / 0.875;
}

float lum(vec3 c) {
    return dot(c, vec3(0.298999402, 0.587001174, 0.113999772));
}

vec3 rainbow(float h) {
    return 0.5 + 0.5 * cos(6.28311257 * (h + vec3(0.0, 0.32999934, 0.67000134)));
}

/* ================================================================ skies */

vec3 stars(vec3 dir, float amount) {
    vec3 c = vec3(0.0);
    float az = atan(dir.x, dir.z);
    for (int layer = 0; layer < 3; layer++) {
        float scale = layer == 0 ? 60.0 : layer == 1 ? 140.0 : 260.0;
        vec2 g = vec2(az * scale, dir.y * scale * 1.5999968);
        vec2 cell = floor(g), f = fract(g) - 0.5;
        float s = hash(cell + float(layer) * 31.6999366);
        float thr = 1.0 - (layer == 0 ? 0.0500001 : layer == 1 ? 0.09000018 : 0.12000024) * amount;
        if (s < thr) continue;
        vec2 o = (vec2(hash(cell + 7.1000142), hash(cell + 3.8999922)) - 0.5) * 0.6999986;
        float size = (layer == 0 ? 0.07499985 : layer == 1 ? 0.04499991 : 0.03500007) + 0.05999988 * hash(cell + 11.2999774);
        float dot_ = smoothstep(size, 0.0, length(f - o));
        // the twinkle: stronger low over the horizon, where the air is thick
        float tw = 0.5499989 + 0.4499991 * sin(T * (1.3000026 + s * 4.0) + s * 60.0) * mix(0.3999992, 1.0, 1.0 - clamp(dir.y * 2.0, 0.0, 1.0));
        vec3 tint = mix(vec3(0.78000156, 0.8500017, 1.0), vec3(1.0, 0.88000176, 0.73999852), hash(cell + 5.5));
        c += tint * dot_ * tw * (layer == 0 ? 1.4000028 : layer == 1 ? 0.75 : 0.3999992);
    }
    return c * smoothstep(-0.02000004, 0.17999964, dir.y);
}

vec3 milkyWay(vec3 dir) {
    vec3 axis = normalize(vec3(0.2999994, 0.25, 0.91999816));
    float d = dot(dir, axis);
    float band = exp(-d * d * 22.0);
    vec2 q = vec2(atan(dir.x, dir.z) * 2.0, dir.y * 3.0);
    float clouds = fbm(q * 3.0 + 4.0), dust = fbm(q * 7.0 - 2.0);
    vec3 glow = mix(vec3(0.4500009, 0.42000084, 0.62000124), vec3(0.75, 0.62000124, 0.5), clouds);
    // the dark rift of dust down its middle
    float rift = smoothstep(0.5499989, 0.75, dust) * exp(-d * d * 120.0);
    return glow * band * clouds * 0.5499989 * (1.0 - rift * 0.8000016) * smoothstep(0.0, 0.25, dir.y);
}

/** The moon: a lit disc with darker seas, a soft halo; {@code night} fades it with the day. */
vec3 moon(vec3 dir, vec3 m, float night) {
    if (m.y < -0.0500001) return vec3(0.0);
    float md = dot(dir, m);
    vec3 c = vec3(0.85999828, 0.8999982, 1.0) * pow(max(md, 0.0), 220.0) * 0.3500007;
    if (md > 0.999298001) {
        vec3 side = normalize(cross(m, vec3(0.0, 1.0, 0.0) + vec3(1.000002e-4))), upv = cross(side, m);
        vec2 p = vec2(dot(dir, side), dot(dir, upv)) / 0.037500075;
        float r = length(p);
        float seas = smoothstep(0.4499991, 0.7000014, fbm(p * 1.6000032 + 7.0)) * 0.31999936 + smoothstep(0.61999876, 0.8000016, noise(p * 6.0)) * 0.07999984;
        float limb = sqrt(max(0.0, 1.0 - r * r));
        c += vec3(0.92000184, 0.94000188, 1.0) * (0.5500011 + 0.4500009 * limb) * (1.0 - seas) * smoothstep(1.0, 0.95999808, r) * 1.3499973;
    }
    return c * night;
}

/**
 * The sky's light by the sun, without what is in it: blue by day, a warm dusk with the belt of Venus opposite the sun, a
 * deep blue night; the sun's glow. Cheap — the far haze takes its colour from it on every pixel.
 */
vec3 skyBase(vec3 dir, vec3 sun, float day, float dusk) {
    float y = dir.y;
    vec3 zen = mix(vec3(0.003999992, 0.008000016, 0.025999948), vec3(0.11000022, 0.29000058, 0.72000144), day);
    vec3 hor = mix(vec3(0.022000044, 0.031999936, 0.06999986), vec3(0.6000012, 0.75999848, 0.9499981), day);
    float toward = 0.5 + 0.5 * dot(normalize(dir.xz + vec2(1.000002e-4)), normalize(sun.xz + vec2(1.000002e-4)));
    vec3 duskTo = vec3(1.0, 0.45999908, 0.17999964), duskAway = vec3(0.5, 0.35999928, 0.6000012);
    hor = mix(hor, mix(duskAway, duskTo, toward * toward), dusk * 0.88000176);
    zen = mix(zen, vec3(0.1500003, 0.1500003, 0.37999924), dusk * 0.4500009);
    vec3 c = mix(hor, zen, pow(clamp(y, 0.0, 1.0), 0.4499991));
    // the belt of Venus: pink over the earth's shadow, opposite the low sun
    c += vec3(0.61999876, 0.2999994, 0.42000084) * dusk * (1.0 - toward) * exp(-pow((y - 0.0999998) * 10.0, 2.0)) * 0.4499991;
    if (y < 0.0) c = mix(hor, hor * 0.5, clamp(-y * 5.0, 0.0, 1.0));
    float d = max(dot(dir, sun), 0.0);
    vec3 sunCol = mix(vec3(1.0, 0.4499991, 0.17999964), vec3(1.0, 0.95999808, 0.85999828), day);
    float up = smoothstep(-0.07999984, 0.02000004, sun.y);
    c += sunCol * (pow(d, 12.0) * 0.17999964 * (day + dusk * 1.5) + pow(d, 3.0) * 0.07000014 * dusk) * up;
    return c;
}

/** A real sky by the sun: {@link skyBase}, the sun's disc, and at night stars, the Milky Way, airglow and the moon. */
vec3 atmosphere(vec3 dir, vec3 sun, float day, float dusk) {
    vec3 c = skyBase(dir, sun, day, dusk);
    float d = dot(dir, sun);
    vec3 sunCol = mix(vec3(1.0, 0.4500009, 0.18000036), vec3(1.0, 0.95999808, 0.86000172), day);
    c += sunCol * (smoothstep(0.999551999, 0.999762, d) * 8.0 + pow(max(d, 0.0), 120.0) * 0.7999984) * smoothstep(-0.08000016, 0.02000004, sun.y);
    float night = clamp(1.0 - day * 1.3500027, 0.0, 1.0);
    if (night > 0.00999998) {
        c += stars(dir, 1.3000026) * night;
        c += milkyWay(dir) * night * 0.8999982;
        c += vec3(0.0499999, 0.13000026, 0.07999984) * exp(-max(dir.y, 0.0) * 12.0) * night * 0.2999994;   // airglow low over the horizon
        c += moon(dir, -sun, night);
    }
    return c;
}

/**
 * Clouds in the sky: a layer of heaped clouds and a thin high one drawn into streaks; lit from the sun — bright tops,
 * darker bellies, a silver edge where they are thin toward the sun; their colour follows the hour. {@code amount} 0…1.
 */
vec4 clouds(vec3 dir, vec3 sun, float amount, float day, float dusk, float stormy) {
    if (dir.y < 0.012000024 || amount < 0.00999998) return vec4(0.0);
    float t = (300.0 - ModelOffset.y) / dir.y;
    if (t <= 0.0) return vec4(0.0);
    vec2 wind = TextureMat[3].zw;
    vec2 p = (ModelOffset.xz + dir.xz * t) * 0.0027999944 + T * (0.004000008 + wind * 0.0003999992);
    float low;
    float n = fbmSplit(p, low) * 0.71999856 + fbm3(p * 2.3999952 + 3.0999938) * 0.94000188 * 0.37999924;
    float dens = smoothstep(1.02000204 - amount * 0.75, 1.24000248 - amount * 0.5499989, n);
    // the high streaks
    vec2 pc = (ModelOffset.xz + dir.xz * (900.0 - ModelOffset.y) / dir.y) * 0.0008999982 * vec2(1.0, 4.0) + T * 0.001999996;
    float cirrus = smoothstep(0.5500011, 0.8500017, fbm(pc)) * amount * 0.5;
    // the light inside: how much thinner the cloud is a step toward the sun — its large shapes are enough for that
    // (two octaves, not two whole fbm: a third of the clouds' cost)
    float thick = clamp((low - fbm2(p + sun.xz * 0.06000012)) * 0.72000144 * 4.2000084 + 0.5500011, 0.0, 1.0);
    float toSun = pow(max(dot(dir, sun), 0.0), 5.0) * step(-0.0500001, sun.y);
    vec3 lit = mix(vec3(0.14000028, 0.16000032, 0.22000044), vec3(1.0, 0.98000196, 0.9500019), day) + vec3(0.9500019, 0.42000084, 0.16000032) * dusk;
    vec3 shade = mix(vec3(0.02500005, 0.02999994, 0.04499991), mix(vec3(0.46000092, 0.52000104, 0.62000124), vec3(0.2000004, 0.21999956, 0.27999944), stormy), day) + vec3(0.28000056, 0.12000024, 0.15999968) * dusk;
    vec3 col = mix(shade, lit, thick) + lit * toSun * (1.0 - dens) * 1.5999968;
    float a = max(dens, cirrus) * smoothstep(0.012000024, 0.14000028, dir.y);
    col = mix(lit * 0.9499981, col, dens / max(a, 1.000002e-4));
    return vec4(col, a);
}

vec3 aurora(vec3 dir) {
    if (dir.y < 0.04000008) return vec3(0.0);
    vec2 q = dir.xz / (dir.y + 0.1499997);
    vec3 c = vec3(0.0);
    for (int i = 0; i < 3; i++) {
        float fi = float(i);
        float wave = 0.3499993 * sin(q.x * 1.5999968 + T * 0.07000014 + fi * 2.1000042) + 0.1999996 * (noise(vec2(q.x * 0.8000016 + T * 0.03000006, fi)) - 0.5);
        float band = exp(-pow((q.y + fi * 0.4500009 - 0.6000012 - wave) * 3.2000064, 2.0));
        float rays = 0.5499989 + 0.4500009 * noise(vec2(q.x * 14.0 + T * 0.3999992, fi * 7.0));
        c += mix(vec3(0.1499997, 1.0, 0.5499989), vec3(0.6499987, 0.2999994, 1.0), fi / 2.0) * band * rays;
    }
    return c * smoothstep(0.04000008, 0.3000006, dir.y) * 0.5499989;
}

/** Space: a nebula, many stars, a planet with a ring. */
vec3 space(vec3 dir) {
    vec2 q = vec2(atan(dir.x, dir.z), dir.y * 2.2000044);
    float n1 = fbm(q * 1.3999972 + 3.0), n2 = fbm(q * 2.5999948 - 5.0 + n1 * 1.5);
    vec3 c = vec3(0.006000012, 0.006000012, 0.01999996) + vec3(0.41999916, 0.1000002, 0.5499989) * pow(n1, 3.0) * 1.4000028 + vec3(0.03999992, 0.32000064, 0.5) * pow(n2, 4.0) * 1.8000036;
    c += stars(vec3(dir.x, abs(dir.y) + 0.0499999, dir.z), 2.4000048) * 1.3000026;
    vec3 pc = normalize(vec3(0.5500011, 0.32000064, 0.76999846));
    vec3 side = normalize(cross(pc, vec3(0.0, 1.0, 0.0))), upv = cross(side, pc);
    float pr = 0.13999972;
    vec2 o = vec2(dot(dir, side), dot(dir, upv)) / pr;
    bool front = dot(dir, pc) > 0.0;
    float rr = dot(o, o);
    float ringE = length(vec2(o.x, o.y * 3.4000068));
    float ring = smoothstep(0.31999936, 0.0, abs(ringE - 1.75)) * (0.5499989 + 0.4499991 * noise(vec2(ringE * 24.0, 1.0))) * (front ? 1.0 : 0.0);
    if (front && rr < 1.0) {
        float z = sqrt(1.0 - rr);
        float light = clamp(dot(vec3(o, z), normalize(vec3(-0.7000014, 0.4499991, 0.4000008))), 0.0, 1.0);
        float bands = 0.5 + 0.5 * sin(o.y * 16.0 + fbm(o * 2.5) * 4.0);
        vec3 surf = mix(vec3(0.71999856, 0.41999916, 0.27999944), vec3(0.96000192, 0.81999836, 0.61999876), bands);
        c = mix(c, surf * (0.05999988 + 1.0 * light), smoothstep(1.0, 0.95999808, rr));
        if (o.y > 0.0) ring = 0.0;
    }
    c += vec3(0.9500019, 0.8499983, 0.7000014) * ring * 0.5500011;
    return c;
}

/** Retro neon: a violet sky down to a hot horizon, a great sun cut by stripes. */
vec3 retro(vec3 dir) {
    float h = clamp(dir.y, -0.1999996, 1.0);
    vec3 c = mix(vec3(0.9500019, 0.3499993, 0.5499989), vec3(0.08000016, 0.01999996, 0.18000036), pow(clamp(h * 1.5999968, 0.0, 1.0), 0.5999988));
    c = mix(c, vec3(1.0, 0.5500011, 0.2999994), exp(-max(h, 0.0) * 14.0) * 0.5999988);
    vec3 sp = normalize(vec3(0.0, 0.11000022, 1.0));
    float d = acos(clamp(dot(dir, sp), -1.0, 1.0)), r = 0.1999996;
    if (d < r) {
        float y = (dir.y - sp.y) / r;
        float stripes = y < 0.1499997 ? step(0.3500007 + 0.25 * (0.1499997 - y), fract(y * 6.0 - T * 0.1500003)) : 1.0;
        vec3 sunc = mix(vec3(1.0, 0.22000044, 0.6000012), vec3(1.0, 0.85999828, 0.3000006), clamp(y * 0.5 + 0.5, 0.0, 1.0));
        c = mix(c, sunc, smoothstep(r, r * 0.97000194, d) * stripes);
    }
    c += vec3(1.0, 0.3999992, 0.7000014) * pow(max(dot(dir, sp), 0.0), 30.0) * 0.3999992;
    c += stars(dir, 0.8000016) * smoothstep(0.1499997, 0.5999988, dir.y) * 0.7999984;
    return c;
}

/** Under water: the surface above, bright and moving, darkening to the deep at the horizon. */
vec3 underwaterSky(vec3 dir) {
    float h = clamp(dir.y, 0.0, 1.0);
    vec3 c = mix(vec3(0.01999996, 0.13999972, 0.22000044), vec3(0.25, 0.7000014, 0.8000016), pow(h, 1.5));
    vec2 q = dir.xz / max(dir.y, 0.0500001) * 2.0;
    float waves = noise(q * 3.0 + T * 0.4000008) * noise(q * 5.0 - T * 0.2999994);
    return c + vec3(0.5999988, 0.9500019, 1.0) * pow(waves, 2.0) * h * 0.8999982;
}

/**
 * A sky of fire (hell): roiling smoke lit from below by the fires — near black overhead, ember-orange toward the
 * horizon, flickers of fire deep in the clouds, a band of flame along the horizon.
 */
vec3 fireSky(vec3 dir) {
    float y = clamp(dir.y, -0.2000004, 1.0);
    vec2 q = dir.xz / (max(y, 0.01999996) + 0.2999994) * 1.1999976;
    float n = fbm(q * 1.1000022 + vec2(T * 0.02000004, -T * 0.04499991)), n2 = fbm(q * 2.5999948 - vec2(T * 0.06000012, T * 0.02000004) + n * 1.3999972);
    float smoke = clamp(n * 0.6999986 + n2 * 0.5, 0.0, 1.0);
    float low = exp(-max(y, 0.0) * 5.0);
    vec3 c = mix(vec3(0.021999956, 0.003999992, 0.002999994), vec3(0.2999994, 0.04499991, 0.018000036), low);
    float pulse = 0.8000016 + 0.1999996 * sin(T * 1.6000032 + n * 9.0);
    c += vec3(1.0, 0.2999994, 0.06000012) * pow(smoke, 3.0) * (0.21999956 + 1.25 * low) * pulse;
    c *= mix(1.0, 0.32000064, smoothstep(0.4500009, 0.81999836, n2) * (1.0 - low * 0.5));
    float flick = step(0.986001972, hash(vec2(floor(T * 9.0), floor(atan(dir.x, dir.z) * 3.0))));
    c += vec3(1.0, 0.5, 0.18000036) * flick * smoothstep(0.5499989, 0.8999982, n) * 0.9000018 * step(0.0499999, y);
    c += vec3(1.0, 0.42000084, 0.1000002) * exp(-pow((y + 0.01000002) * 13.0, 2.0)) * 0.8499983;
    return c;
}

/** A volcano far away on the horizon: a dark cone, its crater glowing, a plume of ash lit from below. */
vec3 volcano(vec3 dir, vec3 c, float amount) {
    float az = atan(dir.x, dir.z), da = mod(az - 2.0999958 + 3.14159628, 6.28311257) - 3.14159628;
    float y = dir.y, cone = 0.07499985 - abs(da) * 0.41999916;
    float plumeX = da - 0.04000008 * sin(y * 9.0 + T * 0.2999994);
    float plume = smoothstep(0.08000016 + y * 0.3500007, 0.0, abs(plumeX)) * smoothstep(0.06000012, 0.11999976, y) * smoothstep(0.7999984, 0.1999996, y)
            * (0.5499989 + 0.4500009 * fbm(vec2(plumeX * 9.0, y * 5.0 - T * 0.07999984)));
    c = mix(c, vec3(0.05999988, 0.03000006, 0.03000006), plume * amount * 0.8499983);
    c += vec3(1.0, 0.31999936, 0.07999984) * plume * amount * exp(-max(y - 0.06999986, 0.0) * 9.0) * 0.5999988;
    if (y < cone && y > -0.02000004) c = mix(c, vec3(0.011999976, 0.006000012, 0.006000012), amount);
    float crater = exp(-pow(da * 30.0, 2.0)) * exp(-pow((y - 0.07499985) * 60.0, 2.0));
    c += vec3(1.0, 0.4500009, 0.0999998) * crater * amount * (1.5999968 + 0.4000008 * sin(T * 3.0));
    return c;
}

/** The halo of ice round the sun: a ring at 22° with red inside, the two sun dogs, a pillar of light. */
vec3 sunHalo(vec3 dir, float amount) {
    if (amount < 0.00999998 || SUN.y < -0.0999998) return vec3(0.0);
    float a = acos(clamp(dot(dir, SUN), -1.0, 1.0));
    float ring = exp(-pow((a - 0.384000768) * 45.0, 2.0));
    vec3 tint = mix(vec3(1.0, 0.5999988, 0.4500009), vec3(0.8500017, 0.92000184, 1.0), clamp((a - 0.36999926) * 40.0, 0.0, 1.0));
    vec3 side = normalize(cross(SUN, vec3(0.0, 1.0, 0.0)) + vec3(1.000002e-4));
    float dogs = 0.0;
    for (int s = -1; s <= 1; s += 2) {
        vec3 dogDir = normalize(SUN * cos(0.3999992) + side * float(s) * sin(0.4000008));
        dogs += pow(max(dot(dir, dogDir), 0.0), 1400.0) * 1.6000032;
    }
    float dx = abs(atan(dir.x, dir.z) - atan(SUN.x, SUN.z));
    float pillar = exp(-pow(dx * 55.0, 2.0)) * exp(-abs(dir.y - SUN.y) * 7.0) * 0.5999988;
    return (tint * ring * 0.41999916 + vec3(1.0, 0.91999816, 0.82000164) * (dogs + pillar)) * amount * smoothstep(-0.1000002, 0.0999998, SUN.y);
}

/**
 * An eclipse (owner 28.11: three new weathers instead of the snow): the day gone dark — a deep sky with the glow of a
 * sunset all round the horizon, the black disc over the sun in its crown of light (uneven streamers, a bright inner ring,
 * one bead of the sun still showing), stars out by day.
 */
vec3 eclipseSky(vec3 dir) {
    float y = clamp(dir.y, -0.2000004, 1.0);
    vec3 c = mix(vec3(0.5, 0.23000046, 0.11000022), vec3(0.012000024, 0.02000004, 0.05999988), pow(clamp(y * 2.6000052, 0.0, 1.0), 0.5500011));
    c = mix(c, vec3(0.25, 0.12000024, 0.3000006), exp(-pow((y - 0.11999976) * 7.0, 2.0)) * 0.3500007);
    c += stars(dir, 0.9000018) * smoothstep(0.1000002, 0.5, y) * 0.6999986;
    vec3 e = normalize(vec3(0.32000064, 0.61999876, 0.71999856));
    vec3 side = normalize(cross(e, vec3(0.0, 1.0, 0.0))), upv = cross(side, e);
    vec2 p = vec2(dot(dir, side), dot(dir, upv));
    float front = step(0.0, dot(dir, e));
    float r = length(p) / 0.0500001, ang = atan(p.y, p.x);
    float streak = pow(noise(vec2(ang * 5.0, T * 0.0500001)) * 0.6000012 + noise(vec2(ang * 13.0, 3.0)) * 0.4000008, 2.0);
    float crown = exp(-(r - 1.0) * (1.6000032 - streak * 1.0999978)) * step(1.0, r);
    float ring = exp(-pow((r - 1.02000204) * 18.0, 2.0));
    vec3 corona = vec3(1.0, 0.92000184, 0.82000164) * (crown * 0.9000018 + ring * 1.5999968) + vec3(0.8999982, 0.5499989, 1.0) * crown * 0.25;
    vec2 bead = p - vec2(cos(2.2999954), sin(2.2999954)) * 0.0500001;
    float diamond = exp(-dot(bead, bead) / 6.2499875e-6) * 3.0 + exp(-dot(bead, bead) / 1.44000288e-4) * 0.6000012;
    c += (corona + vec3(1.0, 0.97000194, 0.9000018) * diamond) * front;
    if (r < 1.0) c = mix(c, vec3(0.003999992, 0.004000008, 0.007999984), front * smoothstep(1.0, 0.96999806, r));
    c += vec3(0.5999988, 0.5, 0.7000014) * pow(max(dot(dir, e), 0.0), 60.0) * 0.25;
    return c;
}

/** A blood moon: a red night, a huge red moon low over the horizon with its seas and a wide glow, dark rags of cloud. */
vec3 bloodMoonSky(vec3 dir) {
    float y = clamp(dir.y, -0.2000004, 1.0);
    vec3 c = mix(vec3(0.31999936, 0.02999994, 0.02499995), vec3(0.018000036, 0.002000004, 0.005999988), pow(clamp(y * 2.2000044, 0.0, 1.0), 0.6000012));
    c += stars(dir, 0.7000014) * vec3(1.0, 0.5499989, 0.5) * smoothstep(0.11999976, 0.5, y) * 0.5999988;
    vec3 m = normalize(vec3(-0.5499989, 0.2000004, 0.80999838));
    vec3 side = normalize(cross(m, vec3(0.0, 1.0, 0.0))), upv = cross(side, m);
    vec2 p = vec2(dot(dir, side), dot(dir, upv)) / 0.13499973;
    float r = length(p), front = step(0.0, dot(dir, m));
    c += vec3(0.9500019, 0.08000016, 0.04000008) * exp(-max(r - 1.0, 0.0) * 0.6999986) * 0.3000006 * front;
    c += vec3(1.0, 0.2000004, 0.07999984) * exp(-max(r - 1.0, 0.0) * 3.5) * 0.4500009 * front;
    if (r < 1.0) {
        float seas = smoothstep(0.4499991, 0.71999856, fbm(p * 1.3999972 + 3.0)) * 0.4500009 + smoothstep(0.6000012, 0.8499983, noise(p * 7.0)) * 0.11999976;
        float limb = sqrt(max(0.0, 1.0 - r * r));
        vec3 disc = mix(vec3(0.5, 0.03000006, 0.01999996), vec3(1.0, 0.22000044, 0.07999984), limb) * (1.0 - seas) * (0.5500011 + 0.4500009 * limb);
        c = mix(c, disc * 1.6000032, smoothstep(1.0, 0.97999804, r) * front);
    }
    vec2 q = dir.xz / (max(y, 0.02000004) + 0.25);
    float wisp = smoothstep(0.5499989, 0.8500017, fbm(q * vec2(0.7999984, 3.0) + vec2(T * 0.01999996, 0.0)));
    c = mix(c, vec3(0.02999994, 0.0, 0.003999992), wisp * 0.75 * smoothstep(0.0, 0.08000016, y));
    c += vec3(0.5, 0.0499999, 0.02000004) * exp(-max(y, 0.0) * 9.0) * 0.4000008;
    return c;
}

/** Bioluminescence: a deep teal night, veils of cold light (teal and violet) drifting, many stars, the woods glowing low. */
vec3 glowSky(vec3 dir) {
    float y = clamp(dir.y, -0.1999996, 1.0);
    vec3 c = mix(vec3(0.01999996, 0.16000032, 0.1999996), vec3(0.003999992, 0.011999976, 0.02999994), pow(clamp(y * 2.0, 0.0, 1.0), 0.6000012));
    vec2 q = vec2(atan(dir.x, dir.z) * 1.6000032, y * 2.3999952);
    float n1 = fbm(q * 1.1999976 + vec2(T * 0.00999998, 0.0)), n2 = fbm(q * 2.8000056 - 4.0 + n1);
    c += vec3(0.0500001, 0.5500011, 0.5) * pow(n1, 3.0) * 0.9000018 * smoothstep(0.0500001, 0.3999992, y);
    c += vec3(0.3500007, 0.18000036, 0.75) * pow(n2, 4.0) * 1.2000024 * smoothstep(0.1000002, 0.6000012, y);
    c += stars(dir, 1.6000032) * vec3(0.7000014, 1.0, 0.9499981) * 0.8999982;
    c += vec3(0.1000002, 0.8000016, 0.6499987) * exp(-max(y, 0.0) * 10.0) * 0.28000056;
    return c;
}

/* ---------------------------------------------------------------- the skies of «Небо» that flow (owner 1.12: «добавь
   шейдерных небес с переливаниями там прикольных») */

/** A rainbow of a thin film: the hue {@code h} (0 … 1) as soap and oil show it. */
vec3 film(float h) {
    return 0.5 + 0.5 * cos(6.28317273 * (h + vec3(0.0, 0.32999934, 0.66999866)));
}

/** The point of the sky toward {@code dir} on a dome over the camera (far toward the horizon). */
vec2 dome(vec3 dir, float lift) {
    return dir.xz / (max(dir.y, -0.0499999) + lift);
}

/** 13 «Перелив»: silk of a thin film over a deep evening — bands of the rainbow flowing slowly across, bright crests, stars. */
vec3 iridescentSky(vec3 dir) {
    float y = dir.y;
    vec2 p = dome(dir, 0.3500007) * 0.6000012;
    float w = fbm(p * 0.8999982 + vec2(T * 0.03000006, -T * 0.02000004));
    float bands = sin((p.x * 1.3999972 + p.y * 0.7999984 + w * 3.0) * 2.1999956 - T * 0.25);
    vec3 f = film(w * 0.9000018 + p.x * 0.06999986 + T * 0.01500003);
    vec3 base = mix(vec3(0.0499999, 0.04000008, 0.12000024), vec3(0.2000004, 0.1500003, 0.38000076), smoothstep(-0.1000002, 0.6000012, y));
    float up = smoothstep(-0.0500001, 0.25, y);
    vec3 c = base + f * (0.32000064 + 0.21999956 * bands) * up;
    c += f * pow(max(bands, 0.0), 8.0) * 0.3000006 * up;
    c += stars(dir, 1.0) * 0.3500007 * (1.0 - up * 0.5);
    return c;
}

/** 14 «Опал»: a milky sky with the play of an opal — flecks of colour that change as they drift. */
vec3 opalSky(vec3 dir) {
    float y = dir.y;
    vec2 p = dome(dir, 0.2999994);
    vec3 milk = mix(vec3(0.5999988, 0.64000128, 0.72000144), vec3(0.86000172, 0.87999824, 0.93999812), smoothstep(-0.0999998, 0.7000014, y));
    float n = fbm(p * 1.3000026 + T * 0.01999996);
    float play = fbm(p * 3.1000062 - T * 0.02999994 + 4.0);
    vec3 fire = film(play * 1.7000034 + dir.x * 0.2999994 + T * 0.00999998);
    float flecks = smoothstep(0.4499991, 0.75, play) * smoothstep(-0.0499999, 0.3000006, y);
    vec3 c = mix(milk * (0.8500017 + 0.1999996 * n), fire * 0.8999982 + 0.0999998, flecks * 0.5500011);
    return c * mix(0.4500009, 1.0, DAY);
}

/** 15 «Голограмма»: a sky of holographic foil — the rainbow turning with the look, fine lines of diffraction over it. */
vec3 holoSky(vec3 dir) {
    float y = dir.y;
    float ang = atan(dir.z, dir.x);
    vec3 foil = film(ang / 6.28319787 * 2.0 + y * 0.7999984 + T * 0.02000004);
    float lines = 0.5 + 0.5 * sin(ang * 26.0 + y * 60.0 + T * 0.5);
    vec3 base = mix(vec3(0.72000144, 0.75, 0.83000166), vec3(0.92000184, 0.94000188, 0.97999804), smoothstep(0.0, 0.7999984, y));
    vec3 c = mix(base, foil, 0.33999932 + 0.11999976 * lines) * (0.8499983 + 0.1500003 * smoothstep(-0.1000002, 0.5, y));
    return c * mix(0.3999992, 1.0, DAY);
}

/**
 * 16 «Пастель»: soft colours slowly going round the wheel — the zenith, the horizon and waves of a third pastel drifting
 * across between them — and a few light clouds.
 */
vec3 pastelSky(vec3 dir) {
    float y = dir.y, k = T * 0.02000004;
    vec3 top = 0.61999876 + 0.27999944 * cos(6.28319787 * (k + vec3(0.5500011, 0.75, 0.9499981)));
    vec3 low = 0.74000148 + 0.21999956 * cos(6.28317273 * (k + 0.3499993 + vec3(0.0, 0.25, 0.5)));
    vec3 c = mix(low, top, pow(clamp(y, 0.0, 1.0), 0.5999988));
    vec2 p = dome(dir, 0.5);
    float wave = 0.5 + 0.5 * sin(p.x * 1.3000026 + p.y * 0.9000018 + fbm(p * 0.5999988 + T * 0.00999998) * 4.0 - T * 0.06000012);
    vec3 third = 0.77999844 + 0.1999996 * cos(6.28317273 * (k * 1.7000034 + 0.6999986 + vec3(0.0, 0.33000066, 0.66999866)));
    c = mix(c, third, wave * wave * 0.5499989 * smoothstep(-0.0500001, 0.3000006, y));
    vec4 cl = clouds(dir, SUN, 0.3500007, 1.0, 0.0, 0.0);
    c = mix(c, mix(cl.rgb, vec3(1.0), 0.5), cl.a * 0.5999988);
    return c * mix(0.4500009, 1.0, DAY);
}

/** The horizon of the flowing skies, for the far haze (as the game's fog takes it). */
vec3 flowingHorizon(int mode) {
    if (mode == 13) return vec3(0.15999968, 0.11999976, 0.2999994);
    if (mode == 14) return vec3(0.6999986, 0.72000144, 0.7999984) * mix(0.4500009, 1.0, DAY);
    if (mode == 15) return vec3(0.8000016, 0.81999836, 0.8999982) * mix(0.4000008, 1.0, DAY);
    float k = T * 0.01999996;
    return (0.6999986 + 0.25 * cos(6.28319787 * (k + 0.3500007 + vec3(0.0, 0.25, 0.5)))) * mix(0.4500009, 1.0, DAY);
}

vec3 weatherSky(vec3 dir) {
    float h = clamp(dir.y * 1.3499973 + 0.12000024, 0.0, 1.0);
    return mix(TextureMat[1].rgb, TextureMat[0].rgb, pow(h, 0.75)) * NIGHT_K;
}

vec3 skyFor(vec3 dir, vec3 game) {
    vec3 c = game;
    float cloudAmount = More2.z, overcast = Spare[3].a, share = TextureMat[0].a;
    float stormy = clamp(overcast * 0.8000016 + Extra.z, 0.0, 1.0);
    if (MODE == 0) {
        // the game's own sky, tinted by the weather
        if (share > 0.001000002) c = mix(c, weatherSky(dir), share);
    } else if (MODE <= 3) {
        // a real atmosphere by the sun, the weather's own colours over it, the clouds over both — tinted by the weather
        c = atmosphere(dir, SUN, DAY, DUSK);
        float own = MODE == 1 ? share : share * overcast;
        if (own > 0.000999998) c = mix(c, weatherSky(dir), own);
        float amount = MODE == 3 ? max(0.5500011, cloudAmount) : MODE == 2 ? cloudAmount * 0.5999988 : cloudAmount;
        vec4 cl = clouds(dir, SUN, amount, DAY, DUSK, stormy);
        vec3 tint = MODE == 1 ? mix(vec3(1.0), TextureMat[1].rgb * 1.3000026, share * 0.5) : vec3(1.0);
        c = mix(c, cl.rgb * tint, cl.a);
    } else if (MODE == 4) {
        vec3 s = normalize(vec3(0.9000018, 0.06999986, 0.42000084));
        c = atmosphere(dir, s, 0.3499993, 1.0);
        vec4 cl = clouds(dir, s, 0.4500009, 0.3499993, 1.0, 0.0);
        c = mix(c, cl.rgb, cl.a * 0.8500017);
    } else if (MODE == 5) {
        c = atmosphere(dir, normalize(vec3(0.0, -0.9000018, 0.3000006)), 0.0, 0.0) + milkyWay(dir) * 0.6000012 + stars(dir, 2.0) * 0.7999984;
    } else if (MODE == 6) {
        c = atmosphere(dir, normalize(vec3(0.0, -0.9000018, 0.3000006)), 0.0, 0.0) + stars(dir, 1.4000028) * 0.6999986 + aurora(dir);
    } else if (MODE == 7) {
        c = space(dir);
    } else if (MODE == 8) {
        c = retro(dir);
    } else if (MODE == 9) {
        c = underwaterSky(dir);
    } else if (MODE == 10) {
        c = eclipseSky(dir);
    } else if (MODE == 11) {
        c = bloodMoonSky(dir);
    } else if (MODE == 12) {
        c = glowSky(dir);
    } else if (MODE == 13) {
        c = iridescentSky(dir);
    } else if (MODE == 14) {
        c = opalSky(dir);
    } else if (MODE == 15) {
        c = holoSky(dir);
    } else if (MODE >= 16) {
        c = pastelSky(dir);
    }
    // an overcast weather covers the chosen skies too
    if ((MODE >= 4 && MODE < 7 || MODE >= 13) && overcast > 0.000999998) c = mix(c, weatherSky(dir), clamp(share * 1.3000026, 0.0, 1.0) * overcast);
    float fire = More2.y;
    if (fire > 0.001000002) c = mix(c, fireSky(dir), fire);
    if (More2.x > 0.000999998) c = volcano(dir, c, More2.x);
    // the northern lights show on a dark sky only: at night, or under a weather's own dark sky
    float aur = More3[0].x * (1.0 - smoothstep(0.0500001, 0.22000044, lum(c)));
    if (aur > 0.001000002) c += aurora(dir) * aur;
    c += sunHalo(dir, World[3].y);
    return c;
}

/** The colour of the far haze toward {@code dir}: the horizon of the sky in use. */
vec3 horizon(vec3 dir) {
    vec3 h = normalize(vec3(dir.x, 0.02999994, dir.z));
    vec3 c;
    if (MODE >= 1 && MODE <= 3) c = skyBase(h, SUN, DAY, DUSK) * 0.91999816;
    else if (MODE == 4) c = vec3(0.9499981, 0.5500011, 0.38000076);
    else if (MODE == 5 || MODE == 6) c = vec3(0.02999994, 0.03999992, 0.08000016);
    else if (MODE == 7) c = vec3(0.03999992, 0.02499995, 0.08000016);
    else if (MODE == 8) c = vec3(0.75, 0.2999994, 0.4500009);
    else if (MODE == 9) c = vec3(0.02999994, 0.25, 0.32999934);
    else if (MODE == 10) c = vec3(0.5, 0.22999954, 0.10999978);
    else if (MODE == 11) c = vec3(0.31999936, 0.03000006, 0.02499995);
    else if (MODE == 12) c = vec3(0.01999996, 0.15999968, 0.1999996);
    else if (MODE >= 13) c = flowingHorizon(MODE);
    else c = Spare[3].rgb;
    float share = TextureMat[0].a;
    if (share > 0.000999998 && (MODE <= 1 || Spare[3].a > 0.000999998)) c = mix(c, TextureMat[1].rgb * NIGHT_K, MODE <= 1 ? share : share * Spare[3].a);
    if (More2.y > 0.000999998) c = mix(c, vec3(0.41999916, 0.07999984, 0.02999994), More2.y);
    return c;
}

/* ================================================================ the world */

/** The column under a point (from the camera, xz): its top (r: water or lava, g: height low byte); g < 0 — unknown. */
vec4 surfaceAt(vec2 xz) {
    if (Spare[0].w < 0.5) return vec4(0.0, -1.0, 0.0, 0.0);
    vec2 tc = floor(xz - Spare[0].xy);
    if (tc.x < 0.0 || tc.y < 0.0 || tc.x >= Spare[0].z || tc.y >= Spare[0].z) return vec4(0.0, -1.0, 0.0, 0.0);
    return texelFetch(SurfaceSampler, ivec2(tc), 0);
}

/** How far a height is above the column's top, the low byte wrapped. */
float aboveTop(float y, vec4 s) {
    return mod(y - s.g * 255.0 + 128.0, 256.0) - 128.0;
}

vec2 lightOf(vec4 t) {
    float lv = floor(t.b * 255.0 + 0.5);
    return vec2(floor(lv / 16.0) / 15.0, mod(lv, 16.0) / 15.0);
}

/** Sky and block light at a point (from the camera, xz), blended between the four nearest columns; x < 0 — unknown. */
vec2 lightAt(vec2 xz) {
    if (Spare[0].w < 0.5) return vec2(-1.0);
    vec2 p = xz - Spare[0].xy - 0.5;
    vec2 i = floor(p), f = fract(p);
    if (i.x < 0.0 || i.y < 0.0 || i.x + 1.0 >= Spare[0].z || i.y + 1.0 >= Spare[0].z) return vec2(-1.0);
    ivec2 c = ivec2(i);
    vec2 a = lightOf(texelFetch(SurfaceSampler, c, 0)), b = lightOf(texelFetch(SurfaceSampler, c + ivec2(1, 0), 0));
    vec2 d = lightOf(texelFetch(SurfaceSampler, c + ivec2(0, 1), 0)), e = lightOf(texelFetch(SurfaceSampler, c + ivec2(1, 1), 0));
    return mix(mix(a, b, f.x), mix(d, e, f.x), f.y);
}

/** Rings of raindrops: each falls at its own place and moment, two at most in a cell — no pattern repeats in rows. */
float rings(vec2 p, float t) {
    vec2 g = p * 1.7000034;
    vec2 cell = floor(g), f = fract(g);
    float sum = 0.0;
    for (int k = 0; k < 2; k++) {
        float h = hash(cell + float(k) * 7.31001462);
        float phase = t * (0.5499989 + 0.5 * h) + h * 11.0;
        float turn = floor(phase), life = fract(phase);
        if (hash(cell + vec2(turn * 0.36999926, float(k) * 3.3000066)) < 0.3500007) continue;
        vec2 c = 0.2999994 + 0.3999992 * vec2(hash(cell + vec2(3.1000062 + float(k), turn * 1.37000274)), hash(cell + vec2(turn * 2.11000422, 5.7000114 + float(k))));
        float d = length(f - c);
        sum += smoothstep(0.03499993, 0.0, abs(d - life * 0.2999994)) * (1.0 - life) * (1.0 - life);
    }
    return sum;
}

float caustics(vec2 p) {
    vec2 a = p * 2.1999956 + vec2(T * 0.3499993, T * 0.22000044), b = p * 2.9000058 - vec2(T * 0.26999946, -T * 0.31000062);
    float n = abs(noise(a) - noise(b + 3.0999938));
    return pow(1.0 - clamp(n * 3.2000064, 0.0, 1.0), 7.0);
}

void main() {
    T = ColorModulator.x;
    float flash = ColorModulator.y, cover = ColorModulator.z, frost = ColorModulator.w;
    SUN = normalize(Spare[1].xyz + vec3(0.0, 9.99998e-5, 0.0));
    MODE = int(Spare[1].w + 0.5);
    DAY = smoothstep(-0.0999998, 0.25, SUN.y);
    DUSK = exp(-pow(SUN.y * 4.5, 2.0));
    NIGHT_K = mix(vec3(0.08499983, 0.0999998, 0.16000032), vec3(1.0), max(smoothstep(0.01999996, 0.8500017, Spare[2].x), World[2].w));
    AMBIENT = mix(More3[0].y, 1.0, World[2].w);
    vec2 uv = texCoord;

    // what moves the picture: under water it sways; hot air trembles; frost and drops bend the light
    float sway = World[0].y;
    if (sway > 0.001000002) uv += vec2(sin(uv.y * 24.0 + T * 2.2000044), cos(uv.x * 19.0 + T * 1.7000034)) * 0.0015999968 * sway;
    float shimmer = Grade[1].z;
    if (shimmer > 0.001000002) {
        vec2 o = vec2(noise(uv * vec2(46.0, 30.0) + vec2(0.0, T * 1.8999962)), noise(uv * vec2(40.0, 34.0) - vec2(T * 1.3999972, 0.0))) - 0.5;
        uv += o * shimmer * 0.003500007 * smoothstep(0.7999984, 0.1500003, uv.y);
    }
    float edge = max(abs(uv.x - 0.5), abs(uv.y - 0.5)) * 2.0;
    float frostMask = 0.0;
    vec2 geo = uv;
    if (frost > 0.001000002) {
        frostMask = smoothstep(0.61999876, 1.02000204, edge + 0.31999936 * (fbm(uv * vec2(9.0, 6.0)) - 0.5)) * frost;
        uv += (vec2(noise(uv * 80.0), noise(uv * 80.0 + 7.0)) - 0.5) * frostMask * 0.005999988;
    }
    vec2 dropShift = vec2(0.0);
    float dropLight = 0.0;
    float drops = Spare[2].w;
    if (drops > 0.000999998) {
        vec2 g = texCoord * vec2(16.0, 9.0);
        vec2 cell = floor(g), f = fract(g) - 0.5;
        float life = fract(T * (0.07999984 + 0.08000016 * hash(cell)) + hash(cell + 3.0999938));
        vec2 c = (vec2(hash(cell + 1.3000026), hash(cell + 2.7000054)) - 0.5) * 0.5;
        c.y += life * 0.25;
        float r = 0.07999984 + 0.11999976 * hash(cell + 4.0999918);
        vec2 q = (f - c) * vec2(1.0, 1.3000026);
        float m = smoothstep(r, r * 0.6999986, length(q)) * step(0.4499991, hash(cell + 9.0)) * (1.0 - life) * drops;
        dropShift = q * m * 0.03500007;
        dropLight = m * smoothstep(0.0, r, -q.y - q.x * 0.3000006) * 0.25 * AMBIENT;
    }

    vec3 col = texture(InSampler, uv + dropShift).rgb;
    // colour fringes (neon): red and blue pulled apart toward the edges
    float chroma = More.x;
    if (chroma > 0.001000002) {
        vec2 dc = (uv - 0.5) * chroma * 0.008000016;
        col.r = texture(InSampler, uv + dropShift + dc).r;
        col.b = texture(InSampler, uv + dropShift - dc).b;
    }
    float depth = texture(DepthSampler, geo).r;
    bool sky = depth >= 0.999992;
    vec4 clip = vec4(geo * 2.0 - 1.0, depth * 2.0 - 1.0, 1.0);
    vec4 rel4 = ModelViewMat * clip;
    vec3 rel = rel4.xyz / rel4.w;
    vec3 dir = normalize(rel);
    float dist = sky ? 4000.0 : length(rel);
    float blurK = World[1].z;
    if (blurK > 0.001000002) col = mix(col, texture(BlurSampler, uv + dropShift).rgb, (sky ? 0.5999988 : smoothstep(16.0, 150.0, dist)) * blurK);
    vec3 world = vec3(ModelOffset.x + rel.x, ModelOffset.y + rel.y, ModelOffset.z + rel.z);

    // ---------------------------------------------------------------- the sky
    if (sky) {
        col = skyFor(dir, col);
        float meteors = Grade[1].w;
        if (meteors > 0.001000002 && dir.y > 0.0) {
            col += stars(dir, 1.0) * meteors * 0.7999984;
            for (int i = 0; i < 4; i++) {
                float fi = float(i), period = 3.8000076 + fi * 1.6999966, t = mod(T + fi * 2.3000046, period) / period;
                float seed = floor((T + fi * 2.2999954) / period) + fi * 13.0;
                float az = hash(vec2(seed, 1.0)) * 6.28311257, el = 0.3499993 + 0.4000008 * hash(vec2(seed, 2.0));
                vec3 a = normalize(vec3(sin(az) * cos(el), sin(el), cos(az) * cos(el)));
                vec3 b = normalize(a + vec3(0.31999936, -0.21999956, 0.17999964) * (hash(vec2(seed, 3.0)) > 0.5 ? 1.0 : -1.0));
                vec3 head = normalize(mix(a, b, t)), tail = normalize(mix(a, b, max(0.0, t - 0.2000004)));
                vec3 seg = head - tail;
                float k = clamp(dot(dir - tail, seg) / max(dot(seg, seg), 1.000002e-6), 0.0, 1.0);
                float d = length(dir - (tail + seg * k));
                // each falling star its own colour: white, gold, green, violet; a bright head
                vec3 tint = mix(vec3(0.7999984, 0.88000176, 1.0), rainbow(hash(vec2(seed, 5.0))), 0.3500007);
                col += tint * (exp(-d * d * 6.0e5) * k + exp(-d * d * 4.0e4) * pow(k, 8.0) * 0.5999988) * sin(t * 3.14158372) * meteors * 1.8000036;
            }
        }
        float bolt = Extra.z;
        if (bolt > 0.000999998 && dir.y > 0.02000004) {
            float az = atan(dir.x, dir.z), seed = Extra.y;
            float want = Extra.x + 0.07000014 * (noise(vec2(dir.y * 9.0, seed)) - 0.5) + 0.02500005 * (noise(vec2(dir.y * 31.0, seed + 5.0)) - 0.5);
            float da = abs(mod(az - want + 3.14158372, 6.28311257) - 3.14159628) * sqrt(max(0.0, 1.0 - dir.y * dir.y));
            // a branch splits off the main bolt half way down
            float wantB = want + 0.0500001 + 0.04000008 * (noise(vec2(dir.y * 14.0, seed + 9.0)) - 0.5);
            float db = abs(mod(az - wantB + 3.14159628, 6.28311257) - 3.14159628) * sqrt(max(0.0, 1.0 - dir.y * dir.y)) + smoothstep(0.28000056, 0.2000004, dir.y) * 10.0;
            col += vec3(0.8499983, 0.8999982, 1.0) * (exp(-da * da * 2.5e5) * 2.2000044 + exp(-da * da * 6.0e3) * 0.4500009 + exp(-db * db * 4.0e5) * 1.1999976) * bolt * smoothstep(0.9499981, 0.75, dir.y);
        }
    }

    // ---------------------------------------------------------------- the ground: snow, frost, puddles, caustics, grid
    float wet = TextureMat[1].a;
    float caust = World[0].x, grid = World[0].w;
    vec4 s = surfaceAt(rel.xz);
    // the surface's normal from the depth (taken outside any branch: derivatives need every pixel of the quad)
    vec3 n = normalize(cross(dFdx(rel), dFdy(rel)) + vec3(0.0, 1.000002e-7, 0.0));
    if (dot(n, rel) > 0.0) n = -n;
    if (!sky && (cover > 0.000999998 || wet > 0.000999998 || caust > 0.001000002 || grid > 0.001000002 || More.w > 0.001000002)) {
        float up = smoothstep(0.5, 0.87999824, n.y) * smoothstep(300.0, 190.0, dist);
        float at = s.g >= 0.0 ? aboveTop(world.y, s) : 99.0;
        bool onWater = s.g >= 0.0 && s.r > 0.5 && at > -1.5999968 && at < 0.3500007;
        // only the tops of the columns: never a head, a mob's back, a roof seen from under it
        bool onTop = s.g >= 0.0 && at > -0.07999984 && at < 0.6999986;
        if (cover > 0.000999998) {
            // the real snow lies near the camera; the painted snow only farther than it
            float meshR = World[1].w;
            float far = meshR > 0.5 ? smoothstep(meshR - 6.0, meshR, length(rel.xz)) : 1.0;
            float cap = 0.0;
            vec4 under = s;
            if (abs(n.y) < 0.3500007) {
                vec4 s2 = surfaceAt(rel.xz - n.xz * 0.04000008);
                if (s2.g >= 0.0 && s2.r < 0.5) {
                    float below = -aboveTop(world.y, s2);
                    float lip = 0.07999984 + 0.08000016 * noise(vec2(world.x + world.z, world.y) * 9.0);
                    cap = step(0.0, below) * smoothstep(lip, lip * 0.5499989, below);
                    under = s2;
                }
            }
            vec2 dp = world.xz * 0.28000056, mp = world.xz * 1.1500023, rp = world.xz * 3.1999936;
            float h0 = fbm3(dp), hx = fbm3(dp + vec2(0.1000002, 0.0)), hz = fbm3(dp + vec2(0.0, 0.1000002));
            float m0 = noise(mp), mx = noise(mp + vec2(0.25, 0.0)), mz = noise(mp + vec2(0.0, 0.25));
            float r0 = noise(rp), rx = noise(rp + vec2(0.2999994, 0.0)), rz = noise(rp + vec2(0.0, 0.3000006));
            vec3 sn = normalize(vec3((h0 - hx) * 6.0 + (m0 - mx) * 1.3000026 + (r0 - rx) * 0.5, 1.0, (h0 - hz) * 6.0 + (m0 - mz) * 1.2999974 + (r0 - rz) * 0.5));
            if (cap > 0.0) sn = normalize(vec3(n.x, 0.8999982, n.z));
            float lying = clamp(cover * 2.2000044 - (1.0 - h0) * 1.0999978, 0.0, 1.0);
            float mask = max(up * lying * (onTop ? 1.0 : 0.0), cap * cover) * (onWater ? 0.0 : 1.0) * far;
            if (mask > 0.001000002) {
                // footprints are dents: the map's slope tilts the surface, so one side of a print is lit and the other in shade
                float trodden = 0.0;
                if (Grade[2].w > 0.5 && cap <= 0.0) {
                    vec2 tuv = (rel.xz - Grade[2].xy) / Grade[2].z;
                    if (tuv.x > 0.0 && tuv.y > 0.0 && tuv.x < 1.0 && tuv.y < 1.0) {
                        float du = 1.0 / 384.0;
                        trodden = texture(TrailSampler, tuv).r;
                        float tx = texture(TrailSampler, tuv + vec2(du, 0.0)).r, tz = texture(TrailSampler, tuv + vec2(0.0, du)).r;
                        sn = normalize(sn + vec3(tx - trodden, 0.0, tz - trodden) * 7.0);
                    }
                }
                float skyL, blockL;
                vec2 lit = cap > 0.0 ? (under.g >= 0.0 ? lightOf(under) : vec2(-1.0)) : lightAt(rel.xz);
                if (lit.x >= 0.0) {
                    skyL = lit.x;
                    blockL = lit.y;
                } else {
                    skyL = clamp(lum(col) * 1.7999964, 0.0, 1.0);
                    blockL = 0.0;
                }
                float daylight = Spare[2].x;
                vec3 L = normalize(SUN + vec3(0.0, 0.0499999, 0.0));
                float sunUp = smoothstep(-0.0499999, 0.1500003, SUN.y);
                float direct = max(dot(sn, L), 0.0) * sunUp * daylight * skyL;
                float ao = 0.8000016 + 0.1999996 * smoothstep(0.25, 0.75, h0);
                vec3 fill = mix(vec3(0.06000012, 0.08000016, 0.1500003), vec3(0.3999992, 0.47999904, 0.64000128), daylight) * skyL * ao;
                vec3 sunCol = mix(vec3(1.0, 0.61999876, 0.38000076), vec3(1.0, 0.95999808, 0.88000176), smoothstep(0.0, 0.3999992, SUN.y));
                vec3 torch = vec3(1.0, 0.76000152, 0.48000096) * blockL * blockL * 0.8999982;
                vec3 light = fill + sunCol * direct * 0.62000124 + torch + vec3(0.013999972);
                float sheen = pow(1.0 - max(dot(-dir, sn), 0.0), 4.0) * 0.08000016 * daylight * skyL;
                // the snow's grain: a fine uneven crust, never flat white
                float grain = 0.90999818 + 0.0500001 * noise(world.xz * 23.0) + 0.04000008 * noise(world.xz * 61.0);
                vec3 snow = Grade[3].rgb * 0.92999814 * grain * light + sheen;
                // the bottom of a print is packed and lies a little in the blue of the shade
                vec3 lay = mix(snow, snow * vec3(0.8000016, 0.85999828, 0.97000194), trodden * 0.6000012);
                // the crust glitters: tiny points catching the sun (or a torch), more when looked at against the light
                vec2 sg = world.xz * 18.0, scell = floor(sg), sf = fract(sg) - 0.5;
                float spark = 0.0;
                if (hash(scell + floor(world.y * 3.0)) > 0.982001964) {
                    vec2 so = (vec2(hash(scell + 1.6999966), hash(scell + 4.2999914)) - 0.5) * 0.5999988;
                    spark = smoothstep(0.12999974, 0.0, length(sf - so)) * smoothstep(42.0, 10.0, dist);
                }
                float glint = spark * Grade[3].a * (pow(max(dot(reflect(dir, sn), L), 0.0), 6.0) * direct * 3.0 + blockL * 0.5 + 0.1499997 * daylight * skyL);
                col = mix(col, lay, mask) + glint * mask * (1.0 - trodden);
            }
            // frost on what sticks out of the snow (grass, flowers, ferns): their green whitens, no tell-tale green
            if (cover > 0.1499997 && More3[0].z < 0.5 && s.g >= 0.0 && s.r < 0.5 && at > 0.02000004 && at < 1.5) {
                float green = col.g - max(col.r, col.b);
                float frosty = smoothstep(0.01500003, 0.1000002, green) * (1.0 - smoothstep(1.0, 1.5, at)) * smoothstep(0.1499997, 0.5999988, cover) * smoothstep(70.0, 40.0, dist);
                float l = lum(col);
                col = mix(col, vec3(0.81999836, 0.9000018, 1.0) * (l * 1.25 + 0.05999988), frosty * 0.81999836);
            }
        }
        if (wet > 0.001000002 && up > 0.0) {
            float drops2 = rings(world.xz, T) * smoothstep(48.0, 8.0, dist);
            if (onWater) {
                col = mix(col, col * 1.1000022 + horizon(dir) * 0.25, clamp(drops2, 0.0, 1.0) * 0.5499989 * wet);
            } else {
                float puddle = up * smoothstep(0.52000104, 0.6000012, fbm(world.xz * 0.1999996 + 3.0)) * wet * (onTop ? 1.0 : 0.0);
                float fres = pow(1.0 - max(dot(-dir, n), 0.0), 5.0);
                col *= 1.0 - 0.1999996 * wet * up;
                col = mix(col, horizon(dir), fres * wet * up * 0.4500009);
                if (puddle > 0.000999998) {
                    vec3 mirror = skyFor(reflect(dir, vec3(0.0, 1.0, 0.0)), horizon(dir));
                    col = mix(col, mirror * 0.8000016, puddle * 0.6000012) + vec3(drops2 * 0.11999976 * puddle);
                    // glowing pools (acid): the puddles shine with their own green light, bubbles rising in them
                    float pools = More.w;
                    if (pools > 0.000999998) {
                        float bubbles = rings(world.xz * 2.3000046, T * 0.6999986);
                        col += vec3(0.3500007, 1.0, 0.17999964) * puddle * pools * (0.28000056 + 0.12000024 * sin(T * 2.0 + world.x)) + vec3(0.5999988, 1.0, 0.3999992) * bubbles * puddle * pools * 0.2999994;
                    }
                }
            }
        }
        if (caust > 0.001000002) col += World[2].rgb * caustics(world.xz) * caust * (0.3499993 + 0.6500013 * up) * (0.3000006 + lum(col)) * 0.4500009;
        if (grid > 0.000999998 && up > 0.0) {
            vec2 g = abs(fract(world.xz) - 0.5);
            float line = smoothstep(0.47000094, 0.5, max(g.x, g.y));
            float pulse = 0.7000014 + 0.3000006 * sin(length(rel.xz) * 0.3499993 - T * 2.0);
            col += mix(vec3(1.0, 0.25, 0.8500017), vec3(0.1999996, 0.8999982, 1.0), 0.5 + 0.5 * sin(world.x * 0.07000014 + world.z * 0.0499999)) * line * up * grid * pulse;
        }
    }

    // ---------------------------------------------------------------- haze in the distance, mist on the ground
    float density = TextureMat[2].a + Spare[2].y * 0.0025999948;
    if (density > 0.0000500001) {
        float falloff = max(TextureMat[3].x, Spare[2].y > 0.0 && TextureMat[2].a < 0.000499999 ? 0.02000004 : 0.0);
        float billow = TextureMat[3].y;
        vec2 wind = TextureMat[3].zw;
        float d = min(dist, 220.0);
        float height = sky ? max(0.0, dir.y) * 90.0 : max(0.0, rel.y + 4.0);
        float low = exp(-height * falloff);
        float b = 0.5;
        if (billow > 0.001000002) {
            vec3 probe = sky ? vec3(ModelOffset.x, ModelOffset.y, ModelOffset.z) + dir * 60.0 : world;
            b = fbm(probe.xz * 0.04499991 + probe.y * 0.02000004 - wind * T * 0.0499999);
        }
        float veil = Spare[2].z;
        float rainVeil = veil > 0.000999998 ? 1.0 + veil * 1.1999976 * smoothstep(0.3499993, 0.8999982, noise(vec2(atan(dir.x, dir.z) * 60.0, dir.y * 2.5 + T * 6.0))) : 1.0;
        float amount = 1.0 - exp(-density * d * low * mix(1.0, 0.3500007 + 1.3000026 * b, billow) * rainVeil);
        if (sky) amount *= 1.0 - smoothstep(0.0, 0.3500007, dir.y);
        vec3 fogCol = mix(horizon(dir), TextureMat[2].rgb * NIGHT_K, clamp(TextureMat[2].a * 70.0, 0.0, 1.0)) * mix(1.0, 0.78000156 + 0.3999992 * b, billow);
        fogCol += mix(vec3(1.0, 0.6000012, 0.3000006), vec3(1.0, 0.91999816, 0.77999844), DAY) * pow(max(dot(dir, SUN), 0.0), 9.0) * 0.4500009 * (DAY + DUSK) * step(0.5, float(MODE));
        col = mix(col, fogCol, clamp(amount, 0.0, 0.97000194));
    }
    float mist = World[3].x;
    if (mist > 0.001000002 && !sky && s.g >= 0.0) {
        // low mist creeping over the ground: thick at the ground, gone a block and a half up, drifting with the wind
        float at = aboveTop(world.y, s);
        float body = exp(-max(at, 0.0) * 1.5999968) * smoothstep(-1.0, 0.0, at);
        float drift = fbm(world.xz * 0.11999976 - TextureMat[3].zw * T * 0.05999988 + vec2(T * 0.02000004, 0.0));
        float m = body * smoothstep(0.2999994, 0.75, drift) * smoothstep(3.0, 14.0, dist) * mist;
        vec3 mistCol = mix(horizon(dir), TextureMat[2].rgb * NIGHT_K, 0.5) * 1.0499979 + vec3(0.02000004);
        col = mix(col, mistCol, clamp(m * 0.8499983, 0.0, 0.7999984));
    }

    // ---------------------------------------------------------------- light, signatures, grade, finish
    float rays = World[0].z;
    if (rays > 0.001000002) {
        float x = texCoord.x * 9.0 + texCoord.y * 2.0;
        float r = pow(noise(vec2(x + T * 0.0499999, T * 0.07999984)), 3.0) * 1.7999964 * smoothstep(0.25, 1.0, texCoord.y);
        col += World[2].rgb * r * rays * 0.3500007 * AMBIENT;
    }
    float streaks = World[3].z;
    if (streaks > 0.000999998) {
        // wind streaks: thin sheets of snow or dust racing across the view with the wind
        vec2 wind = TextureMat[3].zw;
        float dirX = sign(wind.x + 9.99998e-5);
        float speed = length(wind) * 0.05999988 + 0.3000006;
        float rows = 46.0;
        float row = floor(texCoord.y * rows + hash(vec2(floor(texCoord.y * rows), 1.0)) * 0.5);
        float x = texCoord.x * (1.5 + hash(vec2(row, 2.0))) * 3.0 - dirX * T * speed * (1.0 + hash(vec2(row, 3.0)));
        float line = smoothstep(0.8000016, 1.0, noise(vec2(x * 4.0, row * 7.2999854))) * smoothstep(0.0, 0.3000006, fract(texCoord.y * rows))
                * smoothstep(1.0, 0.7000014, fract(texCoord.y * rows));
        col = mix(col, TextureMat[2].rgb * NIGHT_K * 1.1500023 + vec3(0.04000008), line * streaks * 0.3500007);
    }
    col += flash * vec3(0.5999988, 0.65999868, 0.81999836) * (sky ? 1.1000022 : 0.4499991);
    col += vec3(dropLight);
    float gradeShare = Grade[0].a;
    if (gradeShare > 0.000999998) {
        col = mix(col, col * Grade[0].rgb, gradeShare);
        float l = lum(col);
        vec3 grey = mix(vec3(l), col, Grade[1].y);
        // red kept in the grey (noir): what is red stays red
        float keep = More.y;
        if (keep > 0.000999998) {
            float red = smoothstep(0.05999988, 0.22000044, col.r - max(col.g, col.b)) * smoothstep(0.0499999, 0.1500003, col.r);
            grey = mix(grey, col * vec3(1.25, 0.8000016, 0.8000016), red * keep);
        }
        col = grey;
        // contrast round a pivot by a power: black stays black at night, the darks do not go milky (owner 28.11)
        col = 0.41999916 * pow(max(col, vec3(0.0)) / 0.42000084, vec3(Grade[1].x));
    }
    float glow = World[1].y;
    if (glow > 0.000999998) {
        // a real glow: the softened world's bright parts spread round them (embers, lava, lamps, neon)
        vec3 soft = texture(BlurSampler, uv).rgb;
        col += max(soft - 0.41999916, 0.0) * glow * 1.5 + max(col - 0.5999988, 0.0) * glow * 0.6000012;
        col = mix(col, col + vec3(0.04000008, 0.02000004, 0.03999992) * DAY, 0.4000008 * glow);
    }
    float prism = More.z;
    if (prism > 0.001000002) {
        // the edge of a dream: soft and running with rainbow light
        float e = smoothstep(0.32000064, 0.8000016, length((texCoord - 0.5) * vec2(1.3000026, 1.0)));
        vec3 soft = texture(BlurSampler, uv).rgb;
        col = mix(col, soft * 1.0500021, e * prism * 0.7000014) + rainbow(atan(texCoord.y - 0.5, texCoord.x - 0.5) * 0.16000032 + T * 0.0499999) * e * prism * 0.07000014 * AMBIENT;
    }
    float grain = World[1].x;
    if (grain > 0.001000002) col += (hash(texCoord * vec2(1931.0, 1173.0) + fract(T * 13.0) * 91.0) - 0.5) * 0.11000022 * grain;
    float scan = World[3].w;
    if (scan > 0.001000002) {
        // scan lines and a slow rolling band, as on an old screen
        float lines = 0.5 + 0.5 * sin(gl_FragCoord.y * 3.14159628);
        float roll = smoothstep(0.0, 0.07999984, abs(fract(texCoord.y * 0.6000012 - T * 0.07000014) - 0.5) - 0.42000084);
        col *= 1.0 - scan * (0.1000002 * lines + 0.06000012 * (1.0 - roll));
    }
    if (Vignette.a > 0.001000002) {
        float v = smoothstep(0.2999994, 0.98000196, length((texCoord - 0.5) * vec2(1.25, 1.0)) * 1.3000026);
        col = mix(col, Vignette.rgb * NIGHT_K, v * Vignette.a);
    }
    if (frostMask > 0.000999998) {
        float crystals = smoothstep(0.5500011, 0.9500019, noise(texCoord * vec2(150.0, 95.0))) * 0.5
                + pow(abs(sin(fbm(texCoord * vec2(22.0, 14.0)) * 30.0)), 12.0) * 0.5999988;
        col = mix(col, vec3(0.86000172, 0.93000186, 1.0) * mix(0.25, 1.0, AMBIENT), clamp(frostMask * (0.42000084 + 0.57999884 * crystals), 0.0, 0.9000018));
    }
    fragColor = vec4(max(col, vec3(0.0)), 1.0);
}
