#version 330

// MoreVisuals world effects — the shapes (see world_fx.vsh). Output is premultiplied: the glow pipeline adds it
// (ONE, ONE), the metal pipeline lays it over (ONE, ONE_MINUS_SRC_ALPHA). Kinds:
//  0 glow      — a soft light: white-hot core, coloured halo (fireflies, motes, pollen)
//  1 spark     — a streak along x (-1 tail … 1 head) with a hot head (hit sparks)
//  2 snowflake — six arms with side twigs, a bright centre
//  3 star      — a four-point twinkle with a halo
//  4 drop      — a drop of «Ртуть»: lit sphere, specular, fresnel rim, soft edge (metal pipeline)
//  5 ring      — liquid metal lying on the ground: a = radius, b = width (of the quad's half size), c = wobble
//  6 ribbon    — a band of light and metal: x along (0 head … 1 tail), y across (-1 … 1); the sheen runs with phase
//  7 beam      — a column of light: x across (-1 … 1), y along (0 bottom … 1 top); flickers with phase
//  8 heart     — a soft glowing heart
//  9 neon band — a band of light: a white-hot core, the colour around it, a slow pulse running toward the tail
// 10 aurora    — a band of light whose colour flows along it and with time, like an aurora (glow pipeline)
// 11 feather   — a feather of light: x across (-1 … 1), y along (0 root … 1 tip); a bright shaft, barbs, a glowing
//                edge, a pulse of light running from the root to the tip
// 12 petal     — a petal of a cherry flower: a round body with a notch at its tip, pale at the base (metal pipeline)
// 13 rain      — a streak of rain along x (-1 tail … 1 head), thin, a little lighter at the head (metal pipeline)
// 14 flake     — a real snowflake: a soft round body with a ragged edge and faint crystal lines, lit from above
// 15 ember     — an ember: a white-hot core in an orange glow that flickers (glow pipeline)
// 16 fire band — a band of fire: x along (0 head … 1 tail), y across; ragged tongues at its edges, a white-hot heart,
//                the fire flowing toward the tail (glow)
// 17 bolt      — lightning held in a band: two jagged lines that jump to a new shape many times a second (glow)
// 18 cosmos    — a band of deep space: dark, nebulae of the colour drifting along it, twinkling stars, glowing edges
//                (metal: it darkens what is behind it)
// 19 bubble    — a soap bubble: a thin film shimmering in all colours, brighter at its rim, two highlights; it pops
//                (a = its age, 0 … 1) into a ring flying apart (metal)
// 20 flame     — a tongue of fire: a round foot and a flickering tip, y up (a = its age) (glow)
// 21 smoke     — a soft ragged puff in the colour, spreading and thinning with its age (a) (metal)
// 22 seal      — a magic circle lying on the ground: rings, a band of runes, a six-pointed star; a = how far it is
//                drawn (0 … 1), the rings turning with phase (glow)
// 23 hex       — a floor of hexagons of light; a wave (a = its radius, 0 … 1) runs out and lights the cells it passes
//                (glow)
// 24 vortex    — b < 0.5: a portal turning on the ground — a dark heart, spiral arms of the colour, a bright rim;
//                b ≥ 0.5: a black hole — a black disc in a thin ring of bent light (a = how open, 0 … 1) (metal)
// 25 shock     — a shock wave: a thin ring running out (a = how far, 0 … 1) with its edges split into colours (glow)
// 26 blast     — a fireball (a = its age): white-hot, then orange, then dark smoke rolling out and thinning (metal)
// 27 fly       — a fly: a dark body, two blurred wings beating (metal)
// 28 scorch    — a burnt patch on the ground with embers dying in it (a = its age) (metal)
// 29 chunk     — a lump of earth or stone, lit from above (metal)
// 30 rune      — one rune of light, its strokes chosen by the phase (glow)
// 31 frame     — a face of the block under the crosshair: rounded lines of light along its edges or brackets at its
//                corners, a soft halo, the face filled lightly and brighter toward its edges, a slow sheen across;
//                a, b — the face's half sizes ÷ 2 (blocks), c — the fill (0 … 0.45), plus 0.5 for brackets (glow)
layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
    mat4 TextureMat;
};

in vec2 local;
in vec4 tint;
flat in int kind;
flat in float phase;
flat in vec3 params;

out vec4 fragColor;

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(127.099746, 311.700623))) * 43758.4578);
}

float noise(vec2 p) {
    vec2 i = floor(p), f = fract(p);
    vec2 u = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + vec2(1.0, 0.0)), u.x), mix(hash(i + vec2(0.0, 1.0)), hash(i + vec2(1.0, 1.0)), u.x), u.y);
}

// the metal of «Ртуть»: dark steel → tinted body → white highlight, by t in 0..1
vec3 metal(float t, vec3 tintRgb) {
    vec3 dark = mix(vec3(0.0999998, 0.12999974, 0.18000036), tintRgb * 0.25, 0.4000008);
    vec3 body = mix(vec3(0.62000124, 0.7000014, 0.78000156), tintRgb, 0.5500011);
    return t < 0.6000012 ? mix(dark, body, t / 0.6000012) : mix(body, vec3(1.0), (t - 0.6000012) / 0.4000008);
}

// value noise with a period of {per} cells along x: a pattern that scrolls by exactly one period loops without a seam
float pnoise(vec2 p, float per) {
    vec2 i = floor(p), f = fract(p);
    vec2 u = f * f * (3.0 - 2.0 * f);
    float x0 = mod(i.x, per), x1 = mod(i.x + 1.0, per);
    return mix(mix(hash(vec2(x0, i.y)), hash(vec2(x1, i.y)), u.x), mix(hash(vec2(x0, i.y + 1.0)), hash(vec2(x1, i.y + 1.0)), u.x), u.y);
}

float fbm3(vec2 p) {
    return noise(p) * 0.5499989 + noise(p * 2.0999958 + 7.3000146) * 0.3000006 + noise(p * 4.2999914 - 3.0999938) * 0.1500003;
}

// the distance from p to the segment a–b
float seg(vec2 p, vec2 a, vec2 b) {
    vec2 pa = p - a, ba = b - a;
    float h = clamp(dot(pa, ba) / max(dot(ba, ba), 1.000002e-6), 0.0, 1.0);
    return length(pa - ba * h);
}

// a rune in a cell of −0.5 … 0.5: a stave and up to three twigs, chosen by {seed}; the distance to its nearest stroke
float runeDist(vec2 q, float seed) {
    float h1 = hash(vec2(seed, 1.7000034)), h2 = hash(vec2(seed, 5.3000106)), h3 = hash(vec2(seed, 9.1000182));
    float d = seg(q, vec2(0.0, -0.4000008), vec2(0.0, 0.3999992));
    float s1 = h1 < 0.5 ? 1.0 : -1.0;
    d = min(d, seg(q, vec2(0.0, 0.0500001 + 0.3000006 * h2), vec2(0.26000052 * s1, 0.28000056 + 0.0999998 * h3)));
    if (h2 > 0.3500007) d = min(d, seg(q, vec2(0.0, -0.0999998 * h3), vec2(-0.23999952 * s1, -0.2999994 + 0.1999996 * h1)));
    if (h3 > 0.6000012) d = min(d, seg(q, vec2(-0.22000044, 0.4000008 * (h1 - 0.5)), vec2(0.22000044, 0.3999992 * (h2 - 0.5))));
    return d;
}

// hexagons: the offset from the nearest cell's heart (xy) and that heart (zw)
vec4 hexCell(vec2 p) {
    vec2 s = vec2(1.0, 1.73205426);
    vec4 h = floor(vec4(p, p - vec2(0.5, 1.0)) / s.xyxy) + 0.5;
    vec4 f = vec4(p - h.xy * s, p - (h.zw + 0.5) * s);
    return dot(f.xy, f.xy) < dot(f.zw, f.zw) ? vec4(f.xy, h.xy * s) : vec4(f.zw, (h.zw + 0.5) * s);
}

void main() {
    vec3 rgb = tint.rgb;
    vec2 p = local;
    float r = length(p);
    float tau = 6.28319787;
    vec4 c = vec4(0.0);

    if (kind == 0) {
        float core = exp(-r * r * 22.0), halo = exp(-r * r * 4.0) * 0.41999916, a = core + halo;
        c = vec4(mix(rgb, vec3(1.0), core * 0.75) * a, a);
    } else if (kind == 1) {
        float x = p.x, y = p.y;
        float body = exp(-y * y * 16.0) * smoothstep(-1.0, 0.5, x) * (1.0 - smoothstep(0.81999836, 1.0, x));
        float head = exp(-((x - 0.72000144) * (x - 0.71999856) * 18.0 + y * y * 18.0));
        float a = body * 0.7000014 + head * 1.1999976;
        c = vec4(mix(rgb, vec3(1.0), clamp(head * 0.8999982 + body * 0.25, 0.0, 1.0)) * a, a);
    } else if (kind == 2) {
        float ang = atan(p.y, p.x) + phase * tau;
        float arms = pow(abs(cos(ang * 3.0)), 24.0) * smoothstep(1.0, 0.1500003, r);
        float twigs = pow(abs(cos(ang * 9.0)), 30.0) * smoothstep(0.3500007, 0.5999988, r) * smoothstep(0.9499981, 0.6000012, r);
        float centre = exp(-r * r * 30.0);
        float a = clamp(arms * 0.8999982 + twigs * 0.5 + centre + exp(-r * r * 5.0) * 0.18000036, 0.0, 1.4000028);
        c = vec4(mix(rgb, vec3(1.0), 0.7000014) * a, a);
    } else if (kind == 3) {
        float rays = exp(-abs(p.x) * 14.0) * exp(-abs(p.y) * 2.1999956) + exp(-abs(p.y) * 14.0) * exp(-abs(p.x) * 2.2000044);
        float core = exp(-r * r * 26.0), halo = exp(-r * r * 3.0) * 0.25;
        float a = rays * 0.8999982 + core + halo;
        c = vec4(mix(rgb, vec3(1.0), clamp(core + rays * 0.4000008, 0.0, 1.0)) * a, a);
    } else if (kind == 4) {
        if (r > 1.0) discard;
        float z = sqrt(1.0 - r * r);
        vec3 n = vec3(p.x, -p.y, z);
        vec3 L = normalize(vec3(-0.5500011, 0.6500013, 0.5499989));
        float diff = max(dot(n, L), 0.0);
        float spec = pow(max(dot(reflect(-L, n), vec3(0.0, 0.0, 1.0)), 0.0), 36.0);
        float fres = pow(1.0 - z, 2.5);
        vec3 col = metal(0.1499997 + 0.6999986 * diff, rgb) + vec3(1.0) * spec * 1.2999974 + mix(rgb, vec3(1.0), 0.4000008) * fres * 0.5500011;
        float a = smoothstep(1.0, 0.9000018, r);
        c = vec4(col * a, a);
    } else if (kind == 5) {
        float ang = atan(p.y, p.x), t = phase * tau;
        float wob = params.z * (0.5999988 * sin(ang * 5.0 + t) + 0.3999992 * sin(ang * 3.0 - t * 1.3000026) + 0.25 * (noise(vec2(ang * 2.0, t)) - 0.5));
        float d = (r - params.x * (1.0 + wob)) / max(0.003999992, 0.5 * params.y);
        float band = exp(-d * d * 2.2000044), core = exp(-d * d * 18.0), glow = exp(-d * d * 0.2999994) * 0.3000006;
        // light from the upper left: one side of the ring catches more of it, like polished metal
        float lit = 0.5499989 + 0.4500009 * dot(normalize(p + 9.99998e-5), normalize(vec2(-0.5999988, -0.7999984)));
        vec3 col = metal(clamp(0.25 + 0.5500011 * lit, 0.0, 1.0), rgb) * band + vec3(1.0) * core * (0.5500011 + 0.4499991 * lit) + rgb * glow;
        float a = clamp(band * 0.92000184 + glow, 0.0, 1.0);
        c = vec4(col, 1.0) * a;
    } else if (kind == 6) {
        float y = p.y, along = p.x;
        float across = exp(-y * y * 2.5999948), core = exp(-y * y * 28.0);
        float sheen = exp(-pow((fract(along * 1.5 - phase) - 0.5) * 7.0, 2.0));
        vec3 col = metal(0.3500007 + 0.3999992 * across, rgb) * across + vec3(1.0) * (core * 0.8500017 + sheen * across * 0.4500009);
        float a = clamp(across * 0.87999824 + core * 0.2000004, 0.0, 1.0);
        c = vec4(col, 1.0) * a;
    } else if (kind == 7) {
        float x = p.x, y = clamp(p.y, 0.0, 1.0), t = phase * 40.0;
        float across = exp(-x * x * 5.0), core = exp(-x * x * 70.0);
        float flick = 0.7999984 + 0.2000004 * noise(vec2(y * 7.0 - t * 2.0, t));
        float fade = (1.0 - smoothstep(0.5500011, 1.0, y)) * smoothstep(0.0, 0.04000008, y);
        float a = (across * 0.5 + core) * fade * flick;
        c = vec4(mix(rgb, vec3(1.0), core) * a, a);
    } else if (kind == 9) {
        float y = p.y, along = p.x;
        float across = exp(-y * y * 3.1999936), core = exp(-y * y * 40.0);
        float pulse = 0.75 + 0.25 * sin(along * 18.0 - phase * 6.28308743 * 3.0);
        float a = (across * 0.5500011 + core) * pulse;
        c = vec4(mix(rgb, vec3(1.0), core * 0.7999984) * a, a);
    } else if (kind == 10) {
        float y = p.y, along = p.x;
        float across = exp(-y * y * 2.4000048), core = exp(-y * y * 26.0);
        // the hue flows along the band and with time; soft curtains of light across it
        float h = along * 0.9000018 - phase * 2.0;
        vec3 hue = 0.5 + 0.5 * cos(6.28308743 * (h + vec3(0.0, 0.33000066, 0.66999866)));
        vec3 col = mix(hue, rgb, 0.25);
        float curtain = 0.7000014 + 0.2999994 * noise(vec2(along * 6.0 - phase * 9.0, y * 2.0));
        float a = (across * 0.6000012 + core * 0.6999986) * curtain;
        c = vec4(mix(col, vec3(1.0), core * 0.5500011) * a, a);
    } else if (kind == 11) {
        float y = clamp(p.y, 0.0, 1.0), x = p.x;
        // a real feather's outline: fills out quickly, keeps its width, ends in a round tip
        float wv = y < 0.75 ? sqrt(clamp(y / 0.2000004, 0.0, 1.0)) * (1.0 - 0.11999976 * y) : 0.91000182 * sqrt(max(0.0, 1.0 - pow((y - 0.75) / 0.25, 2.0)));
        float edge = abs(x) / max(wv, 1.000002e-3);
        float vane = 1.0 - smoothstep(0.77999844, 1.0, edge);
        float shaft = exp(-x * x * 260.0) * smoothstep(0.0, 0.05999988, y) * (1.0 - smoothstep(0.9000018, 1.0, y));
        float barbs = 0.85999828 + 0.13999972 * sin((y * 15.0 - abs(x) * 5.0) * 3.14159628);
        float run = fract(y * 0.6999986 - phase * 1.5999968);
        float flow = smoothstep(0.0, 0.12000024, run) * (1.0 - smoothstep(0.12000024, 0.3499993, run));
        float rim = smoothstep(0.5, 0.9499981, edge) * vane;
        float a = vane * (0.2000004 * barbs + 0.1000002 * y + 0.41999916 * rim + 0.4000008 * flow) + shaft * 0.8500017;
        vec3 col = mix(rgb * 0.8500017, vec3(1.0), shaft * 0.6500013 + rim * 0.3000006 + flow * 0.3999992);
        col = mix(col, mix(rgb, vec3(1.0), 0.6000012), y * y * 0.5);
        c = vec4(col * a, a);
    } else if (kind == 12) {
        // a petal: an ellipse a little wider at the top, a notch cut into its tip, pale at the base, a soft edge
        vec2 q = vec2(p.x * (1.1500023 - 0.2000004 * p.y), p.y * 0.9500019);
        float body = length(vec2(q.x * 1.25, q.y));
        float notch = smoothstep(0.08000016, 0.0, abs(q.x)) * smoothstep(0.5499989, 0.9499981, q.y);
        float a = smoothstep(1.0, 0.86000172, body) * (1.0 - notch);
        vec3 col = mix(vec3(1.0, 0.95999808, 0.97000194), rgb, smoothstep(-0.8999982, 0.6000012, q.y)) * (0.86000172 + 0.13999972 * (1.0 - body));
        c = vec4(col * a, a) * 0.91999816;
    } else if (kind == 13) {
        float x = p.x, y = p.y;
        float body = exp(-y * y * 9.0) * smoothstep(-1.0, -0.5500011, x) * (1.0 - smoothstep(0.7000014, 1.0, x));
        float a = body * (0.4500009 + 0.25 * smoothstep(-0.1999996, 0.8000016, x));
        c = vec4(mix(rgb, vec3(1.0), 0.3500007) * a, a);
    } else if (kind == 14) {
        float ang = atan(p.y, p.x);
        float ragged = r * (1.0 + 0.15999968 * (noise(vec2(ang * 1.9000038 + phase * 40.0, phase * 13.0)) - 0.5));
        float body = smoothstep(1.0, 0.5, ragged);
        float crystal = pow(abs(cos((ang + phase * 6.28308743) * 3.0)), 18.0) * smoothstep(0.8999982, 0.1999996, r) * 0.3500007;
        float lit = 0.81999836 + 0.18000036 * (-p.y);
        float a = clamp(body * 0.8999982 + crystal * body, 0.0, 1.0);
        vec3 col = mix(rgb * 0.92000184, vec3(1.0), 0.5500011 + crystal) * lit;
        c = vec4(col * a, a);
    } else if (kind == 15) {
        float flick = 0.75 + 0.25 * sin(phase * 6.28311257 * 7.0);
        float core = exp(-r * r * 34.0), halo = exp(-r * r * 5.0) * 0.5499989;
        float a = (core + halo) * flick;
        vec3 col = mix(rgb, vec3(1.0, 0.9499981, 0.75), core);
        c = vec4(col * a, a);
    } else if (kind == 16) {
        // fire band: the flame's edge breathes with noise that flows toward the tail (a period of 8 cells: the phase loops)
        float along = p.x, y = p.y, flow = phase * 8.0;
        float n1 = pnoise(vec2(along * 9.0 - flow, y * 1.6999966 + 2.0), 8.0);
        float n2 = pnoise(vec2(along * 23.0 - flow * 2.0, y * 3.0999938 - 5.0), 16.0);
        float edge = 0.5 + 0.37999924 * n1 + 0.22000044 * n2 - 0.25 * along;
        float inside = smoothstep(edge, edge - 0.2999994, abs(y));
        float heat = clamp((1.0 - abs(y) / max(edge, 0.0499999)) * 1.1499977, 0.0, 1.0) * (1.0 - 0.5499989 * along);
        vec3 outer = mix(rgb, vec3(1.0, 0.31999936, 0.06000012), 0.4500009) * 0.8499983;
        vec3 col = mix(outer, mix(vec3(1.0, 0.62000124, 0.18000036), vec3(1.0, 0.92000184, 0.7000014), smoothstep(0.6999986, 1.0, heat)), smoothstep(0.2000004, 0.7999984, heat));
        float a = inside * (0.2999994 + 0.41999916 * heat);
        c = vec4(col * a, a);
    } else if (kind == 17) {
        // bolt: two jagged lines (polylines through hashed points at three scales); a new shape ~15 times a second
        float along = p.x, y = p.y, shape = floor(phase * 60.0);
        float glow = 0.0;
        for (int b = 0; b < 2; b++) {
            float sb = shape + float(b) * 17.0, yc = 0.0, amp = 0.5499989, fr = 5.0;
            for (int o = 0; o < 3; o++) {
                float x = along * fr + sb * 3.1000062;
                float i = floor(x), f = fract(x);
                yc += mix(hash(vec2(i, sb)) - 0.5, hash(vec2(i + 1.0, sb)) - 0.5, f) * amp;
                amp *= 0.4499991;
                fr *= 2.6000052;
            }
            float d = abs(y - yc * 1.25);
            glow += exp(-d * d * 700.0) * (b == 0 ? 1.2000024 : 0.6999986) + exp(-d * d * 30.0) * 0.28000056;
        }
        float flick = 0.6500013 + 0.3500007 * hash(vec2(shape, 3.0));
        float a = glow * flick * smoothstep(1.0, 0.7999984, abs(y));
        c = vec4(mix(rgb, vec3(1.0), clamp(glow - 0.7000014, 0.0, 1.0)) * a, a);
    } else if (kind == 18) {
        // cosmos: a band of deep space flowing toward the tail, its edges glowing
        float along = p.x, y = p.y, flow = phase * 6.0;
        float body = smoothstep(1.0, 0.5999988, abs(y));
        float rim = exp(-pow((abs(y) - 0.77999844) * 7.0, 2.0));
        float n1 = pnoise(vec2(along * 7.0 - flow, y * 1.4000028 + 3.0), 6.0) * 0.5999988 + pnoise(vec2(along * 15.0 - flow * 2.0, y * 2.7999944), 12.0) * 0.4000008;
        float n2 = pnoise(vec2(along * 11.0 - flow * 2.0 + 3.0, y * 2.0 - 4.0), 12.0);
        vec3 space = vec3(0.006000012, 0.007999984, 0.02999994) + rgb * smoothstep(0.3500007, 0.9500019, n1) * 1.1000022 + rgb.brg * smoothstep(0.5, 1.0, n2) * 0.7999984;
        vec2 sg = vec2(along * 46.0 - flow * 7.66661533, y * 3.1999936);
        vec2 cell = floor(sg), fr = fract(sg) - 0.5;
        cell.x = mod(cell.x, 46.0);
        float h = hash(cell + 11.0);
        float twinkle = 0.5500011 + 0.4500009 * sin(phase * 6.28308743 * 9.0 + h * 40.0);
        float st = h > 0.71999856 ? exp(-dot(fr - (hash(cell + 2.0) - 0.5) * 0.5, fr - (hash(cell + 2.0) - 0.5) * 0.5) * 160.0) * twinkle : 0.0;
        float fade = 1.0 - smoothstep(0.5500011, 1.0, along);
        float a = clamp(body * 0.97000194 + rim * 0.5, 0.0, 1.0) * fade;
        c = vec4(space * body * a + (vec3(1.0) * st * body * 1.2999974 + mix(rgb, vec3(1.0), 0.4500009) * rim * 0.8999982) * fade, a);
    } else if (kind == 19) {
        // bubble: a film of colours (brighter at the rim), two highlights; at the end of its life the film breaks
        float life = params.x, pop = smoothstep(0.8999982, 1.0, life);
        float rr = r / (1.0 + pop * 0.2999994);
        float ang = atan(p.y, p.x);
        float film = smoothstep(0.5499989, 1.0, rr);
        vec3 irid = 0.5 + 0.5 * cos(6.28308743 * (rr * 1.3000026 + ang * 0.1000002 + phase * 3.0 + vec3(0.0, 0.32999934, 0.67000134)));
        irid = mix(irid, rgb, 0.2999994);
        vec2 h1 = p - vec2(-0.35999928, 0.42000084), h2 = p - vec2(0.3999992, -0.37999924);
        float spec = exp(-dot(h1, h1) * 34.0) + exp(-dot(h2, h2) * 90.0) * 0.4499991;
        float edge = smoothstep(1.0, 0.94000188, rr);
        float a = (0.06000012 + 0.5 * film) * edge * (1.0 - pop);
        c = vec4(irid * (0.3500007 + 0.6500013 * film) * a + vec3(1.0) * spec * edge * (1.0 - pop) * 0.9000018, a);
        float ring = exp(-pow((r - (0.8999982 + pop * 0.3500007)) * 16.0, 2.0)) * pop * (1.0 - pop) * 3.5;
        c += vec4(mix(rgb, vec3(1.0), 0.5999988) * ring, ring * 0.5);
    } else if (kind == 20) {
        // flame: a round foot, a tip that sways and flickers; hotter low and in the middle
        float life = params.x, y = p.y * 0.5 + 0.5;
        float sway = (noise(vec2(y * 2.5 - phase * 40.0, phase * 9.0)) - 0.5) * 0.5499989 * y;
        float x = p.x + sway;
        float w = y < 0.2999994 ? sqrt(max(0.0, 0.08999982 - (0.3000006 - y) * (0.2999994 - y))) / 0.2999994 * 0.5499989 : 0.5500011 * pow(max(0.0, 1.0 - (y - 0.2999994) / 0.7000014), 1.1000022);
        w *= 0.8500017 + 0.2999994 * noise(vec2(y * 6.0 - phase * 55.0, 1.0));
        float inside = smoothstep(w, w - 0.11999976, abs(x));
        float heat = clamp(inside * (1.0 - abs(x) / max(w, 0.01999996)) * (1.1499977 - y), 0.0, 1.0);
        vec3 col = mix(mix(rgb, vec3(1.0, 0.3500007, 0.06000012), 0.4000008), mix(vec3(1.0, 0.75, 0.3000006), vec3(1.0, 0.97000194, 0.8499983), heat), smoothstep(0.1000002, 0.5999988, heat));
        float a = inside * (0.5 + 0.6000012 * heat) * (1.0 - smoothstep(0.6999986, 1.0, life)) * smoothstep(0.0, 0.07999984, life);
        c = vec4(col * a, a);
    } else if (kind == 21) {
        // smoke: a soft ragged puff that spreads and thins
        float life = params.x;
        float n = fbm3(p * 1.7999964 + vec2(phase * 6.0, -phase * 4.0));
        float body = smoothstep(1.0, 0.25, r + (n - 0.4499991) * 0.6999986);
        float a = body * (0.8499983 - 0.75 * life) * smoothstep(0.0, 0.0999998, life);
        vec3 col = rgb * (0.5999988 + 0.5499989 * n) * (0.8999982 + 0.1999996 * (-p.y));
        c = vec4(col * a, a);
    } else if (kind == 22) {
        // seal: drawn round from the east as {a} grows; the outer rings turn one way, the star the other
        float drawn = params.x, ang = atan(p.y, p.x), turn = phase * 6.28308743;
        float sweep = step(fract((ang + 3.14159628) / 6.28308743 - 0.0000999998), drawn);
        float lw = 0.012000024;
        float rings = exp(-pow((r - 0.9500019) / lw, 2.0)) + exp(-pow((r - 0.88500177) / lw, 2.0)) * 0.8000016 + exp(-pow((r - 0.7000014) / lw, 2.0)) * 0.6999986
                + exp(-pow((r - 0.42000084) / lw, 2.0)) * 0.7000014 + exp(-pow((r - 0.12000024) / lw, 2.0)) * 0.6000012;
        float n = 18.0, ar = ang - turn * 0.25;
        float cellA = floor((ar + 3.14158372) / 6.28311257 * n);
        float u = fract((ar + 3.14158372) / 6.28308743 * n) - 0.5;
        vec2 rq = vec2(u * 1.0999978, (r - 0.792498415) / 0.12999974);
        float rune = r > 0.71000142 && r < 0.875 ? exp(-pow(runeDist(rq, cellA) / 0.05999988, 2.0)) : 0.0;
        float star = 9.0;
        for (int k = 0; k < 6; k++) {
            float a0 = float(k) * 1.04719791 - turn * 0.3999992, a1 = a0 + 2.09439581;
            star = min(star, seg(p, vec2(cos(a0), sin(a0)) * 0.68000136, vec2(cos(a1), sin(a1)) * 0.68000136));
        }
        float starL = exp(-pow(star / lw, 2.0)) * 0.8499983;
        float glow = exp(-r * r * 2.5) * 0.11999976;
        float a = clamp((rings + rune + starL) * sweep + glow * drawn, 0.0, 1.3999972);
        c = vec4(mix(rgb, vec3(1.0), clamp(rings * 0.3500007 + rune * 0.2999994, 0.0, 0.6000012)) * a, a);
    } else if (kind == 23) {
        // hex: the wave lights the cells it passes; their edges glow longer than their faces
        float wave = params.x;
        vec4 h = hexCell(p * 7.0);
        vec2 f = abs(h.xy);
        float toEdge = 0.5 - max(dot(f, vec2(0.5, 0.866023668)), f.x);
        float cellR = length(h.zw) / 7.0;
        float lit = exp(-pow((cellR - wave) * 6.0, 2.0)) + smoothstep(wave, wave - 0.5, cellR) * 0.17999964 * (1.0 - wave);
        float edge = smoothstep(0.06999986, 0.0, toEdge);
        float disc = smoothstep(1.0, 0.81999836, r);
        float a = disc * (edge * (0.25 + 1.2000024 * lit) + lit * 0.31999936) * (1.0 - wave * 0.5999988);
        c = vec4(mix(rgb, vec3(1.0), edge * lit * 0.5) * a, a);
    } else if (kind == 24) {
        float open = max(params.x, 0.001000002), rr = r / open;
        if (params.y < 0.5) {
            // portal: spiral arms of the colour round a dark heart, a bright rim
            if (rr > 1.0) discard;
            float ang = atan(p.y, p.x);
            float spiral = sin(ang * 3.0 + log(rr + 0.0500001) * 6.0 - phase * 6.28311257 * 4.0);
            float arms = smoothstep(0.0999998, 1.0, spiral) * smoothstep(0.0500001, 0.4499991, rr) * smoothstep(1.0, 0.6500013, rr);
            float rim = exp(-pow((rr - 0.91999816) * 11.0, 2.0));
            float a = smoothstep(1.0, 0.85999828, rr) * 0.92000184;
            c = vec4(vec3(0.011999976, 0.003999992, 0.02500005) * a + rgb * arms * 1.0999978 + mix(rgb, vec3(1.0), 0.5) * rim * 1.2000024, a);
        } else {
            // black hole: a black disc, a thin ring of bent light round it, a faint halo of the colour
            float ringL = exp(-pow((rr - 0.56000112) * 22.0, 2.0)) * (0.8000016 + 0.1999996 * sin(atan(p.y, p.x) * 3.0 + phase * 30.0));
            float halo = exp(-pow(max(rr - 0.5, 0.0) * 3.2000064, 2.0)) * 0.4500009 * step(0.5, rr);
            float hole = smoothstep(0.52000104, 0.5, rr);
            float a = clamp(hole + ringL * 0.6000012 + halo * 0.4000008, 0.0, 1.0);
            c = vec4(mix(rgb, vec3(1.0), 0.5999988) * ringL * 1.4000028 + rgb * halo * 0.5, a);
        }
    } else if (kind == 25) {
        // shock: a ring running out, its edges split into colours, a haze inside fading
        float t = params.x, R = 0.12000024 + 0.86000172 * t, w = 0.07000014 * (1.0 - t) + 0.012000024, d = r - R;
        vec3 fringe = vec3(exp(-pow((d + w * 0.7000014) / w, 2.0)), exp(-pow(d / w, 2.0)), exp(-pow((d - w * 0.6999986) / w, 2.0)));
        float haze = exp(-r * r * 3.0) * smoothstep(R + 0.0500001, R - 0.2000004, r) * 0.25;
        float fade = pow(1.0 - t, 1.4000028);
        vec3 col = fringe * mix(rgb, vec3(1.0), 0.5499989) * 1.2999974 + rgb * haze;
        float a = clamp(max(fringe.r, max(fringe.g, fringe.b)) + haze, 0.0, 1.0) * fade;
        c = vec4(col * fade, a);
    } else if (kind == 26) {
        // blast: white-hot at first, cooling to orange, then rolling dark smoke that thins away
        float t = params.x;
        float n = fbm3(p * 2.1999956 + vec2(phase * 5.0, -phase * 7.0) + t * 1.5);
        float R = 0.3500007 + 0.61999876 * sqrt(t);
        float d = r / R + (n - 0.5) * 0.5499989;
        float body = smoothstep(1.0, 0.72000144, d);
        float heat = clamp((1.0 - d) * 1.6999966 - t * 1.3500027 + 0.25, 0.0, 1.0);
        vec3 fire = mix(vec3(0.9499981, 0.28000056, 0.0500001), mix(vec3(1.0, 0.7999984, 0.3500007), vec3(1.0, 0.97000194, 0.87999824), smoothstep(0.5999988, 1.0, heat)), smoothstep(0.0, 0.6000012, heat));
        vec3 smoke = mix(vec3(0.07000014, 0.05999988, 0.05500011), vec3(0.21999956, 0.1999996, 0.17999964), n);
        float hot = smoothstep(0.0500001, 0.5, heat + (1.0 - t) * 0.25);
        float a = body * (1.0 - smoothstep(0.6999986, 1.0, t));
        c = vec4(mix(smoke, fire, hot) * a + fire * heat * a * 0.7000014, a);
    } else if (kind == 27) {
        // fly: a dark body with a green sheen, two blurred wings beating
        float flap = 0.5 + 0.5 * sin(phase * 6.28311257 * 60.0);
        float body = smoothstep(0.36000072, 0.26000052, length(p * vec2(1.6999966, 1.0)));
        vec2 w1 = (p - vec2(-0.32000064, 0.2000004)) * vec2(1.0, 1.4000028 + flap * 1.6000032), w2 = (p - vec2(0.31999936, 0.2000004)) * vec2(1.0, 1.3999972 + flap * 1.5999968);
        float wings = (smoothstep(0.42000084, 0.25, length(w1)) + smoothstep(0.42000084, 0.25, length(w2))) * 0.3499993;
        float a = clamp(body + wings, 0.0, 1.0);
        vec3 col = mix(vec3(0.75, 0.8000016, 0.8499983), vec3(0.03000006, 0.0499999, 0.02999994) + vec3(0.0, 0.07999984, 0.03999992) * (1.0 - r), body / max(a, 0.001000002));
        c = vec4(col * a, a);
    } else if (kind == 28) {
        // scorch: a burnt patch with a ragged edge, embers dying in it
        float t = params.x;
        float n = noise(p * 3.0 + phase * 13.0) * 0.6000012 + noise(p * 7.0 - phase * 7.0) * 0.3999992;
        float d = r + (n - 0.5) * 0.5;
        float mark = smoothstep(1.0, 0.5499989, d);
        float ember = smoothstep(0.5999988, 0.9499981, noise(p * 9.0 + 3.0 + phase * 20.0)) * mark * (1.0 - t) * (1.0 - t);
        float a = mark * 0.82000164 * (1.0 - t * t);
        c = vec4(vec3(0.03000006, 0.021999956, 0.018000036) * a + vec3(1.0, 0.41999916, 0.08000016) * ember * 1.4000028, a);
    } else if (kind == 29) {
        // chunk: a lump with a ragged outline, lit from above
        float ang = atan(p.y, p.x);
        float rad = 0.72000144 + 0.25999948 * noise(vec2(ang * 1.6000032 + phase * 40.0, phase * 9.0));
        if (r > rad) discard;
        float lit = 0.5500011 + 0.4500009 * clamp(p.y / rad + 0.2999994, 0.0, 1.0);
        float grain = 0.8500017 + 0.1500003 * noise(p * 6.0 + phase * 30.0);
        float a = smoothstep(rad, rad - 0.07999984, r);
        c = vec4(rgb * lit * grain * a, a);
    } else if (kind == 30) {
        // rune: strokes of light chosen by the phase, a soft glow round them
        float d = runeDist(p * 0.5, floor(phase * 997.0));
        float stroke = exp(-pow(d / 0.04500009, 2.0)), halo = exp(-d * d * 60.0) * 0.3500007;
        float a = stroke + halo;
        c = vec4(mix(rgb, vec3(1.0), stroke * 0.5) * a, a);
    } else if (kind == 31) {
        // frame: the face in blocks from its middle; how near each point is to the edges, lines of a constant width
        vec2 halfSize = vec2(params.x, params.y) * 2.0;
        vec2 q = p * halfSize;
        vec2 toEdge = halfSize - abs(q);
        float edge = min(toEdge.x, toEdge.y);
        float aa = fwidth(edge) * 0.9000018 + 9.99998e-5;
        float brackets = step(0.5, params.z), fillK = params.z - brackets * 0.5;
        const float lw = 0.009499981;
        float line = 1.0 - smoothstep(lw - aa, lw + aa, edge);
        float halo = exp(-edge / 0.0499999) * 0.41999916;
        float fillMask = 1.0;
        if (brackets > 0.5) {
            // strokes only near the corners: along an edge, within «len» of its ends; the halo fades in over a wide band
            // (a sharp cut of it showed as a square, owner's shot 1.12), the fill is a soft round pool at each corner
            float len = min(0.25, min(halfSize.x, halfSize.y) * 0.5499989);
            float along = toEdge.y <= toEdge.x ? abs(q.x) - (halfSize.x - len) : abs(q.y) - (halfSize.y - len);
            line *= smoothstep(-aa, aa, along);
            halo *= smoothstep(-0.0999998, 0.03000006, along);
            fillMask = exp(-pow(length(toEdge) / (len * 1.1500023), 2.0));
        }
        float inner = clamp(edge / max(min(halfSize.x, halfSize.y), 9.99998e-4), 0.0, 1.0);
        float fill = fillK * (0.2999994 + 0.6999986 * (1.0 - inner) * (1.0 - inner)) * fillMask;
        // a slow sheen: a soft band of light sweeping over the face along its diagonal, from off one corner to off the
        // other (phase 0 — off the face: no sheen)
        float along = (q.x + q.y) / max(halfSize.x + halfSize.y, 1.000002e-3) * 0.5 + 0.5;
        float sheen = exp(-pow((along - (phase * 1.5999968 - 0.2999994)) / 0.06999986, 2.0));
        vec3 col = mix(rgb, vec3(1.0), line * 0.5) * line * (1.0 + sheen * 0.6000012) + rgb * (halo + fill * (1.0 + sheen * 1.4000028));
        c = vec4(col, clamp(line + halo + fill, 0.0, 1.0));
    } else if (kind == 8) {
        // the lobes up, the point down (the quad's y runs up); centred between the point and the lobes
        vec2 q = vec2(p.x * 1.1000022, p.y * 1.1000022 - 0.20999958);
        float ang = atan(q.x, q.y) / 3.14159893, h = abs(ang), rr = length(q);
        float d = (13.0 * h - 22.0 * h * h + 10.0 * h * h * h) / (6.0 - 5.0 * h) * 0.62000124 - rr;
        float fill = smoothstep(-0.03000006, 0.03000006, d), glow = exp(-max(-d, 0.0) * 9.0) * 0.5;
        float a = clamp(fill + glow, 0.0, 1.1999976);
        c = vec4(mix(rgb, vec3(1.0), fill * 0.3499993) * a, a);
    }

    c *= tint.a;
    if (c.a <= 0.002999994 && max(c.r, max(c.g, c.b)) <= 0.002999994) discard;
    fragColor = c * ColorModulator;
}
