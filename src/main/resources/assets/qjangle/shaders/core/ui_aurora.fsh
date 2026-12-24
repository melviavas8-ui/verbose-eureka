#version 330

// «Сияние» (owner 24.11 with a reference of «Ателье»: «там HD шейдерное… задний фон переливается»): the living glass of
// «Ателье», all of it computed here, nothing drawn from shapes.
//   kind 0 — the sheet: the world behind, blurred and bent at the edge like «Линза», sunk deep; in it a slow nebula of
//            the theme's colours (domain-warped smoke that flows and shifts its hue); light pooling in the bottom-right
//            corner and leaking in through the glass in soft moving bands; a line of light along the edge with a glow
//            inside it and bloom outside, strongest where the light comes in; fine grain against banding.
//   kind 1 — a card: thin frosted glass over the sheet, lighter at the top, a bevel of light (white at the top-left,
//            the accent at the bottom-right); under the pointer it lifts and glows.
//   kind 2 — the banner: a lit strip of the accent, a sheen gliding across it, a small leak of its own.
//   kind 3 — a ring of light: an ellipse (shape = its half axes) with a white-hot core, a glow and bloom, a bead running
//            along it with a fading tail; flag 8 keeps only its near (lower) half, flag 16 only the far one, dimmer.
//   kind 4 — the backdrop of «Ателье»: the whole screen — the world blurred and sunk, a vignette, and (hover = 1) the
//            theme's light breathing in behind the stage, under the dock and at the corner of the sheet.
//   kind 5 — the backdrop of the wardrobe: the world blurred over the whole screen but for a clear window round the
//            player (an ellipse at the middle of the quad, its half axes = (third, second) of the quad's half size).
// Colours: tint = the accent; the deep end and the far hue are turned from it here. Position.z = time (s).
// Normal = (opacity, hover — or the bead's speed / 4 for a ring, — the bead's phase / 2π).
uniform sampler2D Sampler0;   // blur pyramid, level L2
uniform sampler2D Sampler1;   // pyramid 1/64

layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
    mat4 TextureMat;
};

in vec2 localPos;
in vec2 screenUV;
in vec4 tint;
flat in vec3 shape;
flat in vec3 params;
flat in int flags;
flat in float time;

out vec4 fragColor;

const float TAU = 6.28319787;

float sdRoundBox(vec2 p, vec2 b, float r) {
    r = min(r, min(b.x, b.y));
    vec2 q = abs(p) - b + r;
    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r;
}

float hash12(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * 0.103099794);
    p3 += dot(p3, p3.yzx + 33.3299333);
    return fract((p3.x + p3.y) * p3.z);
}

float noise(vec2 p) {
    vec2 i = floor(p), f = fract(p);
    vec2 u = f * f * (3.0 - 2.0 * f);
    float a = hash12(i), b = hash12(i + vec2(1.0, 0.0)), c = hash12(i + vec2(0.0, 1.0)), d = hash12(i + vec2(1.0, 1.0));
    return mix(mix(a, b, u.x), mix(c, d, u.x), u.y);
}

float fbm(vec2 p) {
    float v = 0.0, a = 0.5;
    mat2 rot = mat2(0.7999984, 0.5999988, -0.5999988, 0.8000016);
    for (int i = 0; i < 4; i++) {
        v += a * noise(p);
        p = rot * p * 2.03000406 + 17.1000342;
        a *= 0.5;
    }
    return v;
}

// three octaves: enough for the fields that only bend the smoke (a quarter of the cost saved, the look the same)
float fbm3(vec2 p) {
    float v = 0.0, a = 0.5;
    mat2 rot = mat2(0.7999984, 0.6000012, -0.6000012, 0.8000016);
    for (int i = 0; i < 3; i++) {
        v += a * noise(p);
        p = rot * p * 2.03000406 + 17.0999658;
        a *= 0.5;
    }
    return v * 1.14000228;
}

float grain(vec2 p) {
    return fract(52.9828129 * fract(dot(p, vec2(0.0671104258, 0.00583716167))));
}

vec3 rgb2hsv(vec3 c) {
    vec4 K = vec4(0.0, -1.0 / 3.0, 2.0 / 3.0, -1.0);
    vec4 p = mix(vec4(c.bg, K.wz), vec4(c.gb, K.xy), step(c.b, c.g));
    vec4 q = mix(vec4(p.xyw, c.r), vec4(c.r, p.yzx), step(p.x, c.r));
    float d = q.x - min(q.w, q.y);
    return vec3(abs(q.z + (q.w - q.y) / (6.0 * d + 1.000002e-10)), d / (q.x + 9.99998e-11), q.x);
}

vec3 hsv2rgb(vec3 c) {
    vec3 p = abs(fract(c.xxx + vec3(1.0, 2.0 / 3.0, 1.0 / 3.0)) * 6.0 - 3.0);
    return c.z * mix(vec3(1.0), clamp(p - 1.0, 0.0, 1.0), c.y);
}

/** The accent turned along the wheel by {@code dh}, more saturated by {@code ds}, brighter by {@code dv}. */
vec3 turn(vec3 c, float dh, float ds, float dv) {
    vec3 h = rgb2hsv(c);
    return hsv2rgb(vec3(fract(h.x + dh), clamp(h.y + ds, 0.0, 1.0), clamp(h.z + dv, 0.0, 1.0)));
}

/** The world behind, blurred, bent towards the edge like «Линза». */
vec3 behind(float d, vec2 hs, float r) {
    vec2 e = vec2(0.25, 0.0);
    vec2 grad = vec2(sdRoundBox(localPos + e.xy, hs, r) - sdRoundBox(localPos - e.xy, hs, r),
                     sdRoundBox(localPos + e.yx, hs, r) - sdRoundBox(localPos - e.yx, hs, r));
    vec2 n = grad / max(length(grad), 1.000002e-5);
    vec2 uvPerDp = fwidth(screenUV) / max(fwidth(localPos), vec2(9.99998e-5));
    float t = clamp(-d / 12.0, 0.0, 1.0);
    float bend = 7.0 * (1.0 - sqrt(1.0 - (1.0 - t) * (1.0 - t)));
    return texture(Sampler0, screenUV + n * bend * uvPerDp).rgb;
}

/** Light leaking in at the bottom-right corner: a bloom and soft bands across the diagonal, drifting a little. */
vec3 leak(vec2 hs, vec3 A, vec3 M, float t, float k) {
    vec2 fc = (hs - localPos) / k;                     // from the corner, x to the left, y up
    float along = (fc.x + fc.y) * 0.707108194, across = (fc.x - fc.y) * 0.707108194;
    float bloom = exp(-length(fc) / 115.0);
    float bands = exp(-pow((along - 52.0 - 6.0 * sin(t * 0.6999986)) / 6.5, 2.0)) * 0.9499981
                + exp(-pow((along - 100.0 - 9.0 * sin(t * 0.5 + 1.0)) / 26.0, 2.0)) * 0.32000064
                + exp(-pow((along - 158.0 - 7.0 * sin(t * 0.43000086 + 2.0)) / 3.5999928, 2.0)) * 0.6000012
                + exp(-pow((along - 230.0 - 10.0 * sin(t * 0.31000062 + 4.0)) / 46.0, 2.0)) * 0.14000028;
    bands *= exp(-pow(across / 175.0, 2.0)) * smoothstep(-4.0, 10.0, along);
    vec3 c = mix(A, M, clamp(0.5 + across / 260.0, 0.0, 1.0) * 0.7000014);
    return c * (bloom * 0.5 + bands * 0.7999984) + vec3(1.0) * bands * bloom * 0.4499991;
}

void main() {
    vec3 A = tint.rgb;
    vec3 D = turn(A, 0.06000012, 0.18000036, -0.15999968);               // the deep end of gradients
    vec3 M = turn(A, 0.1500003, 0.07999984, 0.0);                 // the far hue the light shimmers into
    int kind = flags & 7;
    float t = time, opacity = params.x;

    if (kind == 3) {
        // a ring of light round the figure
        vec2 rr = max(shape.xy, vec2(1.0));
        vec2 p = localPos;
        float k = length(p / rr);
        float de = (k - 1.0) * k / max(length(p / (rr * rr)), 1.000002e-4);   // distance to the ellipse, close to it
        float part = 1.0;
        if ((flags & 8) != 0) part = smoothstep(-1.5, 1.5, p.y);
        if ((flags & 16) != 0) part = (1.0 - smoothstep(-1.5, 1.5, p.y)) * 0.5500011;
        float bead = t * params.y * 4.0 + params.z * TAU;
        float phi = atan(p.y / rr.y, p.x / rr.x);
        float behindBead = mod(bead - phi, TAU);
        if (params.y < 0.0) behindBead = mod(phi - bead, TAU);
        float tail = 0.3500007 + 0.6499987 * exp(-behindBead * 1.0999978);
        float core = exp(-pow(de / 1.3000026, 2.0)), glow = exp(-abs(de) / 6.0), bloom = exp(-abs(de) / 18.0);
        vec2 bp = vec2(cos(bead), sin(bead)) * rr;
        float db = length(p - bp);
        float spark = exp(-db * db / 14.0) + exp(-db / 10.0) * 0.4499991;
        // all the light dies out before the edge of the quad (18 mvdp round the ellipse) — never a square rim of light
        float fade = 1.0 - smoothstep(8.0, 16.0, max(de, 0.0));
        glow *= fade;
        bloom *= fade;
        spark *= fade;
        vec3 col = mix(A, vec3(1.0), 0.3499993) * core * tail + A * glow * tail + D * bloom * 0.6999986 + vec3(1.0) * spark;
        float a = clamp(core * tail * 0.9499981 + glow * 0.72000144 * tail + bloom * 0.32000064 + spark, 0.0, 1.0) * part * opacity;
        if (a <= 0.003000006) {
            discard;
        }
        fragColor = vec4(col / max(max(col.r, max(col.g, col.b)), 1.0), a) * ColorModulator;
        return;
    }

    if (kind == 5) {
        // the wardrobe (owner 28.11: «размытие фона кроме области персонажа, главное косметику чтобы не блюрило»): the
        // world blurred and a little sunk, but for a clear window round the player — an ellipse of half axes
        // (params.z × shape.x, params.y × shape.y) about the middle of the quad, the blur coming in softly past its edge
        vec3 world5 = texture(Sampler0, screenUV).rgb;
        vec3 col5 = mix(world5, vec3(0.018000036, 0.01999996, 0.034000068), 0.28000056);
        vec2 win = max(vec2(params.z * shape.x, params.y * shape.y), vec2(1.0));
        float clear = 1.0 - smoothstep(0.72000144, 1.3000026, length(localPos / win));
        col5 += (grain(gl_FragCoord.xy) - 0.5) * 0.012000024;
        float a5 = opacity * (1.0 - clear);
        if (a5 <= 0.002999994) {
            discard;
        }
        fragColor = vec4(col5, a5) * ColorModulator;
        return;
    }

    if (kind == 4) {
        vec2 uv4 = (localPos + shape.xy) / (2.0 * max(shape.xy, vec2(1.0)));
        vec3 world = texture(Sampler0, screenUV).rgb;
        vec3 col4 = mix(world, vec3(0.017999964, 0.02000004, 0.033999932), 0.4499991);
        if (params.y > 0.5) {
            float breathe = 0.8499983 + 0.1499997 * sin(t * 0.8000016);
            float l1 = exp(-length((uv4 - vec2(0.1499997, 0.62000124)) * vec2(1.5, 1.0)) / 0.3000006);
            float l2 = exp(-length((uv4 - vec2(0.9500019, 0.97000194)) * vec2(1.2000024, 1.0)) / 0.26000052);
            float l3 = exp(-length((uv4 - vec2(0.5500011, 0.0)) * vec2(0.9000018, 1.5)) / 0.2000004);
            col4 += (A * l1 * 0.3000006 + mix(A, M, 0.5) * l2 * 0.25999948 + D * l3 * 0.16000032) * breathe;
        }
        col4 *= mix(0.6000012, 1.0, smoothstep(1.1999976, 0.3000006, length((uv4 - 0.5) * vec2(1.5, 1.1999976))));
        col4 += (grain(gl_FragCoord.xy) - 0.5) * 0.012000024;
        fragColor = vec4(col4, opacity) * ColorModulator;
        return;
    }

    vec2 hs = shape.xy;
    float R = shape.z;
    float d = sdRoundBox(localPos, hs, R);
    float aa = max(fwidth(d), 1.000002e-4);
    float cover = clamp(0.5 - d / aa, 0.0, 1.0);
    vec2 uv = (localPos + hs) / (2.0 * hs);           // 0..1 over the shape, y down
    float toLight = smoothstep(0.3500007, 1.0, (uv.x + uv.y) * 0.5);
    float topLeft = 1.0 - smoothstep(0.0, 0.5, (uv.x + uv.y) * 0.5);
    float rimLine = exp(-pow((d + 0.8000016) / 0.75, 2.0));

    vec3 col = vec3(0.0);
    float a = 0.0;
    if (kind == 0) {
        vec3 world = behind(d, hs, R);
        vec3 base = vec3(0.027999944, 0.025999948, 0.048000096) + D * 0.0500001;
        col = mix(world * 0.4000008, base, 0.9000018);
        // the nebula: smoke warped by smoke, flowing; its hue drifting between the accent, its deep end and the far hue
        // (only inside the sheet — the margin round it is bloom alone)
        if (d < 0.5) {
            vec2 p = localPos / 230.0;
            vec2 q = vec2(fbm3(p + vec2(0.0, t * 0.03500007)), fbm3(p + vec2(5.2000104, 1.2999974) - vec2(t * 0.028000056, 0.0)));
            vec2 r2 = vec2(fbm3(p + 3.2000064 * q + vec2(1.6999966, 9.2000184) + t * 0.04500009), fbm3(p + 3.1999936 * q + vec2(8.2999834, 2.7999944) - t * 0.037000074));
            float n = fbm(p + 3.0 * r2);
            float drift = 0.5 + 0.5 * sin(t * 0.21999956 + n * 4.0 + uv.x * 2.2000044);
            vec3 smokeCol = mix(mix(D, A, smoothstep(0.41999916, 0.82000164, n)), M, drift * 0.3999992);
            float smoke = smoothstep(0.38000076, 0.9499981, n) * (0.3500007 + 0.6500013 * length(q));
            float gather = 0.22000044 + 0.9499981 * smoothstep(0.1500003, 1.1500023, uv.x * 0.5499989 + uv.y * 0.6500013);
            col += smokeCol * smoke * gather * 0.24000048;
            float filament = pow(clamp(1.0 - abs(r2.x - r2.y) * 3.1999936, 0.0, 1.0), 6.0) * smoke;
            col += mix(A, vec3(1.0), 0.3000006) * filament * 0.1000002 * gather;
        }
        col += leak(hs, A, M, t, 1.0);
        col += A * rimLine * (0.13999972 + 1.5 * toLight) + vec3(1.0) * rimLine * 0.23999952 * topLeft;
        col += A * exp(min(d, 0.0) / 11.0) * step(d, 0.0) * (0.01999996 + 0.25999948 * toLight);
        col += (grain(gl_FragCoord.xy) - 0.5) * 0.017999964;
        a = cover * opacity;
    } else if (kind == 1) {
        float hover = params.y;
        // thin frosted glass: a lighter veil tinted by the theme, brightest at the top, a faint frost
        float frost = noise(localPos / 3.0) * 0.5 + noise(localPos / 9.0 + 7.0) * 0.5;
        vec3 top = mix(vec3(0.117999764, 0.108000216, 0.177999644), A, 0.09000018), bottom = mix(vec3(0.071999856, 0.065999868, 0.116000232), D, 0.06999986);
        col = mix(top, bottom, smoothstep(0.0, 1.0, uv.y)) + (frost - 0.5) * 0.011999976 + A * hover * 0.021999956;
        a = cover * 0.83999832;
        // the bevel: white light on the top-left edges, the accent on the bottom-right ones
        vec3 bevel = mix(A, vec3(1.0), topLeft * 0.8000016);
        float bevelA = rimLine * (0.0999998 + 0.32000064 * topLeft + 0.2999994 * toLight + 0.3499993 * hover) * cover;
        col = (col * a + bevel * bevelA * (1.0 - a)) / max(a + bevelA * (1.0 - a), 9.99998e-5);
        a = a + bevelA * (1.0 - a);
        a *= opacity;
    } else {
        // the banner: a lit strip of the accent, deeper to the right, a sheen gliding across, a leak in its corner
        vec3 strip = mix(mix(vec3(0.1499997, 0.12000024, 0.27000054), A, 0.2999994), mix(vec3(0.08500017, 0.07000014, 0.15999968), D, 0.25), smoothstep(0.0, 1.0, uv.x));
        float s = fract(t * 0.06999986) * 2.6000052 - 0.8000016;
        float sheen = exp(-pow((uv.x - uv.y * 0.3000006 - s) / 0.05999988, 2.0)) * 0.16000032;
        col = strip + vec3(1.0) * sheen;
        col += leak(hs, A, M, t, 0.5500011);
        col += A * rimLine * (0.3000006 + 1.2000024 * toLight) + vec3(1.0) * rimLine * 0.3000006 * topLeft;
        a = cover * 0.85999828 * opacity;
    }

    // bloom outside the edge, strongest where the light comes in (and under the pointer for a card)
    float glowA = 0.0;
    if (d > 0.0) {
        float k = kind == 0 ? 0.1000002 + 0.8999982 * toLight : kind == 1 ? params.y * 0.37999924 : 0.1499997 + 0.5 * toLight;
        // gone well before the quad ends (30 mvdp round the sheet, 18 round the rest): the glow keeps the rounded shape
        float room = kind == 0 ? 30.0 : 18.0;
        glowA = exp(-d / (kind == 0 ? 9.0 : 6.0)) * k * 0.5499989 * opacity * (1.0 - smoothstep(room * 0.4000008, room * 0.88000176, d));
    }
    float outA = a + glowA * (1.0 - a);
    if (outA <= 0.002000004) {
        discard;
    }
    vec3 rgb = (col * a + A * glowA * (1.0 - a)) / outA;
    fragColor = vec4(rgb, outA) * ColorModulator;
}
