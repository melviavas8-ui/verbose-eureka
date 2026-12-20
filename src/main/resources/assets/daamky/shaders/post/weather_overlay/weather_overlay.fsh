#version 150

uniform sampler2D SceneSampler;
uniform sampler2D DepthSampler;

layout(std140) uniform WeatherData {
    vec4 WeatherParams; // x = type (1 rain, 2 thunder, 3 snow), y = intensity, z = time, w = lightning flash
    vec4 WeatherExtra;  // x = aspect, y = snow cover, z = wind slant, w = lightning seed
    vec4 LensData;      // x = lens wetness, y = wipe progress, z = wipe start x, w = wipe start y
    vec4 WipeData;      // x = wipe dir x, y = wipe dir y, z = wipe strength, w = rain slider
};

in vec2 texCoord;
out vec4 fragColor;

const float TAU = 6.28318530718;

float hash11(float n) {
    return fract(sin(n * 12.9898) * 43758.5453);
}

float hash21(vec2 p) {
    p = fract(p * vec2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}

float weatherNoise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    float a = hash21(i);
    float b = hash21(i + vec2(1.0, 0.0));
    float c = hash21(i + vec2(0.0, 1.0));
    float d = hash21(i + vec2(1.0, 1.0));
    return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}

// One static camera-lens bead layer. Drops live on a jittered grid (one bead per
// cell, small jitter so they never look like a lattice). `p` is the
// aspect-corrected screen position. Outputs coverage mask, dark rim, specular
// highlight and the refraction sample offset (in `p` space).
void beadLayer(vec2 p, float scale, float seed, float density,
               float radiusMin, float radiusMax,
               out float mask, out float rim, out float spec, out vec2 offset) {
    mask = 0.0;
    rim = 0.0;
    spec = 0.0;
    offset = vec2(0.0);
    if (density <= 0.001) return;
    vec2 g = p * scale;
    vec2 cell = floor(g);
    vec2 f = fract(g);
    float r1 = hash21(cell + vec2(seed * 3.17, seed * 1.31));
    float r2 = hash21(cell + vec2(17.3, 5.1) + seed);
    float presence = hash21(cell + vec2(27.3, 13.9) + seed * 2.0);
    if (presence > density) return;
    vec2 center = vec2(0.5 + (r1 - 0.5) * 0.12, 0.5 + (r2 - 0.5) * 0.12);
    float radius = mix(radiusMin, radiusMax, r1 * r1 * 0.55 + r2 * 0.45);
    vec2 d = (f - center) / radius;
    // Slightly elongated vertically, like beads resting on a glass lens.
    float dist = length(d * vec2(1.0, 0.92));
    if (dist >= 1.0) return;
    float body = 1.0 - smoothstep(0.80, 1.0, dist);
    float dome = sqrt(max(0.0, 1.0 - dist * dist));
    mask = body;
    rim = smoothstep(0.60, 0.97, dist);
    // Main upper-left glint plus a tiny lower-right pinpoint on bigger beads.
    float hl = length((d - vec2(-0.30, 0.38)) * vec2(1.0, 0.90));
    spec = 1.0 - smoothstep(0.0, 0.32, hl);
    spec += (1.0 - smoothstep(0.0, 0.11, length(d - vec2(0.26, -0.30)))) * 0.35 * step(0.24, radius);
    // Droplets act like tiny fisheye lenses: sample further out toward the edge.
    offset = d * radius * (0.70 + 0.30 * dome) / scale;
}

vec3 applyBeadLayer(vec3 col, vec2 uv, float aspect, float scale, float seed, float density,
                    float radiusMin, float radiusMax, float opacity, float vis, float power) {
    if (vis <= 0.001 || power <= 0.001) return col;
    vec2 p = vec2(uv.x * aspect, uv.y);
    float mask, rim, spec;
    vec2 off;
    beadLayer(p, scale, seed, density, radiusMin, radiusMax, mask, rim, spec, off);
    mask *= vis;
    if (mask <= 0.001) return col;
    vec2 ruv = clamp((p + off) / vec2(aspect, 1.0), vec2(0.0005), vec2(0.9995));
    vec3 refr = textureLod(SceneSampler, ruv, 0.0).rgb;
    refr = refr * 1.07 + vec3(0.012, 0.018, 0.028);
    vec3 drop = mix(refr, refr * 0.58, rim * 0.62);
    drop += vec3(0.82, 0.90, 1.0) * spec * 0.80;
    float cover = clamp(mask * opacity * clamp(0.35 + 0.75 * power, 0.0, 1.35), 0.0, 1.0);
    return mix(col, drop, cover);
}

// Camera-lens rain: static droplets on the "lens" (refracting the scene behind
// them) that get wiped away by a moving front with a smeared water film when the
// player sprints, swings, jumps or breaks blocks.
vec3 applyRain(vec3 scene, vec2 uv, float aspect, float intensity, float time) {
    float power = clamp(intensity * WipeData.w, 0.0, 2.0);
    if (power <= 0.001) return scene;

    float wet = clamp(LensData.x, 0.0, 1.0);
    float strength = clamp(power, 0.0, 1.0);
    vec2 p = vec2(uv.x * aspect, uv.y);

    float wipeVis = 1.0;
    float smear = 0.0;
    vec2 wipeDir = vec2(1.0, 0.0);
    if (LensData.y < 0.995 && WipeData.z > 0.001) {
        float dl = length(WipeData.xy);
        wipeDir = dl > 0.0001 ? WipeData.xy / dl : vec2(1.0, 0.0);
        vec2 start = vec2(LensData.z * aspect, LensData.w);
        float span = aspect + 0.5;
        float along = dot(p - start, wipeDir) / span;
        float front = LensData.y * 1.08;
        // Droplets behind the moving front are already wiped off the glass.
        wipeVis = smoothstep(front - 0.085, front - 0.015, along);
        smear = 1.0 - smoothstep(0.0, 0.055, abs(along - front + 0.02));
        float fade = smoothstep(0.0, 0.10, LensData.y) * (1.0 - smoothstep(0.72, 0.96, LensData.y));
        smear *= fade * WipeData.z;
    }

    vec3 col = scene;
    if (wet > 0.01) {
        // Three static bead layers: fine mist beads, medium drops, sparse large drops.
        float dens = wet * 0.85;
        col = applyBeadLayer(col, uv, aspect, 30.0, 1.7, dens * 0.95, 0.130, 0.270, 0.62, wipeVis, power);
        col = applyBeadLayer(col, uv, aspect, 15.0, 4.3, dens * 0.72, 0.160, 0.310, 0.80, wipeVis, power);
        col = applyBeadLayer(col, uv, aspect, 8.5, 9.1, dens * 0.46, 0.150, 0.320, 0.92, wipeVis, power);
    }

    if (smear > 0.001) {
        // Moving wiper band: displaced scene sampling + watery sheen.
        vec2 perp = vec2(-wipeDir.y, wipeDir.x);
        float side = dot(p, perp);
        float ripple = 0.6 * sin(side * 46.0 + time * 11.0) + 0.4 * sin(side * 19.0 - time * 6.0);
        vec2 disp = (wipeDir * (0.010 + 0.011 * ripple) + perp * 0.006 * ripple) / vec2(aspect, 1.0);
        vec2 suv = clamp(uv + disp * smear, vec2(0.0005), vec2(0.9995));
        vec3 smeared = textureLod(SceneSampler, suv, 0.0).rgb;
        float amt = smear * clamp(0.55 + 0.45 * power, 0.0, 1.0);
        col = mix(col, smeared, amt * 0.60);
        float sheen = smear * smear * (0.55 + 0.45 * ripple);
        col += vec3(0.55, 0.66, 0.84) * sheen * 0.40 * strength;
    }

    // Subtle rain grade: slightly cooler, dimmer and misty without hiding the scene.
    float luma = dot(col, vec3(0.2126, 0.7152, 0.0722));
    col = mix(col, vec3(luma), 0.14 * strength);
    col *= 1.0 - 0.11 * strength;
    float mist = weatherNoise(vec2(uv.x * aspect * 3.0 - time * 0.35 * WeatherExtra.z, uv.y * 5.0 + time * 1.3));
    col += vec3(0.34, 0.40, 0.50) * mist * 0.050 * strength * (0.65 + 0.35 * wet);
    return col;
}

// One camera-facing snow layer. `scale` is cells per screen height, radius is
// expressed in cell fractions. Far layers stay crisp with six-armed crystals;
// near layers become wide, low-alpha out-of-focus bokeh flakes.
float snowLayer(vec2 uv, float aspect, float scale, float speed, float seed,
                float radiusMin, float radiusMax, float softness, float density,
                float crystalAmount) {
    float time = WeatherParams.z;
    float wind = WeatherExtra.z;
    vec2 g = vec2(uv.x * aspect, uv.y) * scale;
    float col0 = floor(g.x);
    float colRnd = hash21(vec2(col0, seed * 11.3));
    // Speed and phase depend on the static screen column so flakes never jump
    // when the scrolling cell index changes along a column.
    float fall = speed * (0.72 + 0.56 * colRnd) * (0.75 + 0.55 * WeatherParams.y);
    float sway = sin(time * (0.55 + 0.6 * colRnd) + colRnd * TAU + seed) * (0.06 + 0.08 * colRnd);
    vec2 p = vec2(g.x - time * wind * speed * 0.28 + sway,
                  g.y + time * fall + hash21(vec2(col0, seed * 5.1)) * 29.0);
    vec2 cell = floor(p);
    vec2 f = fract(p);
    float r1 = hash21(cell + seed * 5.7);
    float r2 = hash21(cell + vec2(9.1, 3.7) + seed);
    float presence = hash21(cell + vec2(27.3, 13.9) + seed * 2.0);
    if (presence > density) return 0.0;
    vec2 center = vec2(0.5 + (r1 - 0.5) * 0.34, 0.5 + (r2 - 0.5) * 0.34);
    vec2 d = f - center;
    float radius = mix(radiusMin, radiusMax, r1 * r1 * 0.55 + r2 * 0.45);
    float dist = length(d) / radius;
    if (dist > 1.7) return 0.0;
    float alphaVar = 0.55 + 0.45 * r2;
    float softFalloff = exp(-dist * dist * mix(6.2, 2.6, softness)) * (1.0 - smoothstep(0.82, 1.0, dist));
    float core = 1.0 - smoothstep(0.0, mix(0.95, 0.55, softness), dist);
    float a = softFalloff * (0.30 + 0.34 * softness) + core * (0.92 - 0.66 * softness);
    if (crystalAmount > 0.001 && softness < 0.72) {
        float ang = atan(d.y, d.x);
        float arms = 0.5 + 0.5 * cos(ang * 6.0 + r1 * TAU);
        float spokes = pow(arms, 8.0) * (1.0 - smoothstep(0.25, 1.05, dist)) * (1.0 - softness);
        float ring = (1.0 - smoothstep(0.0, 0.16, abs(dist - 0.62))) * pow(arms, 2.0) * 0.55;
        a += (spokes * 0.55 + ring * 0.30) * crystalAmount;
    }
    return clamp(a, 0.0, 1.0) * alphaVar;
}

vec3 applySnow(vec3 scene, vec2 uv, float aspect, float intensity, float cover) {
    float amount = clamp(intensity * (0.72 + 0.42 * cover), 0.25, 1.25);
    float density = clamp(0.36 + 0.46 * amount, 0.20, 0.88);
    float s = 0.0;
    // Crisp distant crystals.
    s += snowLayer(uv, aspect, 22.0, 1.70, 1.3, 0.030, 0.072, 0.18, density * 0.88, 1.0) * 0.85;
    // Mid-distance flakes.
    s += snowLayer(uv + vec2(0.13, 0.41), aspect, 13.0, 1.55, 4.1, 0.062, 0.130, 0.48, density * 0.86, 0.55) * 0.92;
    // Large blurry near bokeh.
    s += snowLayer(uv + vec2(0.67, 0.23), aspect, 7.0, 1.35, 7.7, 0.100, 0.180, 0.94, density * 0.80, 0.0) * 0.98;
    s = clamp(s * amount, 0.0, 1.0);

    float luma = dot(scene, vec3(0.2126, 0.7152, 0.0722));
    vec3 graded = mix(scene, vec3(luma) * vec3(0.97, 0.99, 1.03), 0.16 * intensity);
    graded = mix(graded, graded * 1.03 + vec3(0.03, 0.04, 0.05), 0.35 * intensity);
    graded = mix(graded, vec3(0.90, 0.94, 0.99), s * (0.45 + 0.35 * amount));

    float veil = weatherNoise(vec2(uv.x * aspect * 4.0 - WeatherParams.z * 0.25, uv.y * 3.2 + WeatherParams.z * 0.15));
    graded += vec3(0.55, 0.61, 0.70) * veil * 0.045 * intensity * (0.5 + 0.5 * cover);
    return graded;
}

float segmentDist(vec2 p, vec2 a, vec2 b) {
    vec2 ab = b - a;
    float h = clamp(dot(p - a, ab) / max(dot(ab, ab), 0.00001), 0.0, 1.0);
    return length(p - (a + ab * h));
}

vec3 applyThunder(vec3 scene, vec2 uv, float aspect, float intensity, float time, float flash, float seed) {
    vec3 col = applyRain(scene, uv, aspect, intensity, time);
    float rainAmt = clamp(intensity * WipeData.w, 0.0, 1.0);
    col *= 1.0 - 0.12 * rainAmt;
    float luma = dot(col, vec3(0.2126, 0.7152, 0.0722));
    col = mix(col, vec3(luma) * vec3(0.82, 0.88, 1.04), 0.24 * rainAmt);

    float clouds = weatherNoise(vec2(uv.x * aspect * 2.6 + time * 0.11, uv.y * 3.4 - time * 0.07));
    float ambient = flash * (0.32 + 0.55 * clouds);
    col += vec3(0.62, 0.72, 0.96) * ambient * (0.55 + 0.25 * intensity);

    if (flash > 0.008) {
        float az = (uv.x - 0.5) * aspect * 1.25;
        float el = uv.y * 1.25;
        float bx = (hash11(seed * 91.7 + 3.1) - 0.5) * 1.15;
        float endX = bx + (hash11(seed * 17.3 + 5.7) - 0.5) * 0.55;
        float endY = 0.28 + hash11(seed * 5.1 + 1.3) * 0.22;
        vec2 a = vec2(bx + (hash11(seed * 23.0) - 0.5) * 0.2, 1.30);
        vec2 p = vec2(az, el);
        float core = 0.0;
        float glow = 0.0;
        for (int i = 0; i < 7; i++) {
            float f = (float(i) + 1.0) / 7.0;
            float jag = (hash11(seed * 37.0 + float(i) * 13.7) - 0.5) * 0.26 * sin(f * 3.14159 + 0.3);
            vec2 b = vec2(mix(bx, endX, f) + jag, mix(1.30, endY, f));
            float d = segmentDist(p, a, b);
            core = max(core, 1.0 - smoothstep(0.0, 0.010, d));
            glow = max(glow, exp(-d * d * 240.0));
            if (i == 2 || i == 4) {
                float side = hash11(seed * 7.7 + float(i)) > 0.5 ? 1.0 : -1.0;
                vec2 c = b + vec2(side * (0.16 + 0.12 * hash11(seed + float(i) * 3.3)), -0.17);
                float db = segmentDist(p, b, c);
                core = max(core, (1.0 - smoothstep(0.0, 0.007, db)) * 0.55);
                glow = max(glow, exp(-db * db * 260.0) * 0.5);
            }
            a = b;
        }
        float fade = smoothstep(0.0, 0.22, uv.y);
        col += vec3(0.80, 0.89, 1.0) * core * 2.2 * flash * fade;
        col += vec3(0.55, 0.68, 0.98) * glow * 0.55 * flash * fade;
    }
    return col;
}

void main() {
    vec2 uv = texCoord;
    vec3 scene = texture(SceneSampler, uv).rgb;
    float depthSample = texture(DepthSampler, uv).r;
    float distant = smoothstep(0.82, 0.9995, depthSample);

    int type = int(floor(WeatherParams.x + 0.5));
    float intensity = clamp(WeatherParams.y, 0.0, 1.0);
    float time = WeatherParams.z;
    float flash = WeatherParams.w;
    float aspect = max(WeatherExtra.x, 0.1);
    float rainPower = clamp(intensity * WipeData.w, 0.0, 1.0);

    vec3 result = scene;
    if (type == 1) {
        result = applyRain(scene, uv, aspect, intensity, time);
        result = mix(result, result * 1.02 + vec3(0.03, 0.04, 0.055), distant * rainPower * 0.35);
    } else if (type == 2) {
        result = applyThunder(scene, uv, aspect, intensity, time, flash, WeatherExtra.w);
        result = mix(result, result * 1.02 + vec3(0.025, 0.03, 0.045), distant * rainPower * 0.35);
    } else if (type == 3) {
        result = applySnow(scene, uv, aspect, intensity, WeatherExtra.y);
        result = mix(result, result + vec3(0.045, 0.05, 0.06), distant * intensity * 0.5);
    }

    fragColor = vec4(clamp(result, 0.0, 1.0), 1.0);
}
