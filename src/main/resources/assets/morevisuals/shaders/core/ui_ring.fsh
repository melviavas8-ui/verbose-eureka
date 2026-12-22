#version 330

// The MoreVisuals progress ring (ТЗ 11.2.21): a drop of «Ртуть» rolls out into a ring, then a liquid-metal arc runs round
// it with the progress — ice at the start, white-hot at the head, a glint travelling along, a soft glow and a bright
// head. Without a known progress a comet chases round the ring with the drop breathing in the middle. When the work is
// done the ring flashes and a wave leaves it. Drawn into the loading picture over the sky, scissored to its box;
// premultiplied output.
// DynamicTransforms, in target pixels with y up:
//   ModelViewMat[0] = (centre x, centre y, radius, thickness)
//   ModelViewMat[1] = (progress 0..1 or negative = unknown, morph 0..1 drop → ring, time s, opacity)
//   ModelViewMat[2].x = finish flash 0..1
layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
    mat4 TextureMat;
};

out vec4 fragColor;

const vec3 ICE = vec3(0.50, 0.89000178, 1.00);
const vec3 STEEL = vec3(0.53000106, 0.68999862, 0.77000154);
const float TAU = 6.28317274;

vec3 rgb;
float alpha;

// paint over what is there (straight colour, coverage)
void over(vec3 c, float a) {
    rgb = c * a + rgb * (1.0 - a);
    alpha = a + alpha * (1.0 - a);
}

// a chrome sphere: bright top, steel below, a soft highlight up-left, a light rim — the logo drop of «Порог»
void drop(vec2 p, float r, float a) {
    float d = length(p) - r;
    float cov = clamp(0.5 - d, 0.0, 1.0) * a;
    if (cov <= 0.0) return;
    float v = clamp(p.y / r * 0.5 + 0.5, 0.0, 1.0);
    vec3 c = mix(STEEL, vec3(1.0), smoothstep(0.0500001, 0.9499981, v));
    float hl = exp(-dot(p - vec2(-0.32000064, 0.36000072) * r, p - vec2(-0.32000064, 0.35999928) * r) / (r * r * 0.06999986));
    c = mix(c, vec3(1.0), hl * 0.8499983);
    float rim = smoothstep(r - 2.5, r - 0.5, length(p)) * (0.25 + 0.75 * v);
    c = mix(c, vec3(1.0), rim * 0.6000012);
    over(c, cov);
}

void main() {
    vec4 a = ModelViewMat[0], b = ModelViewMat[1];
    vec2 p = gl_FragCoord.xy - a.xy;
    float R = a.z, th = a.w, hw = th * 0.5;
    float progress = b.x, morph = clamp(b.y, 0.0, 1.0), t = b.z, opacity = b.w;
    float flash = clamp(ModelViewMat[2].x, 0.0, 1.0);
    float r = length(p);
    rgb = vec3(0.0);
    alpha = 0.0;
    vec3 add = vec3(0.0);

    // 1. the drop rolls out: a disc that opens into the ring
    float m = morph * morph * (3.0 - 2.0 * morph);
    float dropR = R * 0.35999928;
    if (m < 1.0) {
        float outer = mix(dropR, R + hw, m), inner = mix(0.0, R - hw, m);
        float band = max(r - outer, inner - r);
        float cov = clamp(0.5 - band, 0.0, 1.0) * (1.0 - smoothstep(0.75, 1.0, m));
        float v = clamp(p.y / max(outer, 1.0) * 0.5 + 0.5, 0.0, 1.0);
        vec3 c = mix(STEEL, vec3(1.0), smoothstep(0.0499999, 0.9500019, v));
        vec2 hp = vec2(-0.32000064, 0.35999928) * outer;
        c = mix(c, vec3(1.0), exp(-dot(p - hp, p - hp) / (outer * outer * 0.06999986)) * 0.8500017 * (1.0 - m));
        over(c, cov);
    }

    // 2. the track: a faint full ring
    float trackA = smoothstep(0.5500011, 1.0, m);
    float ringD = abs(r - R) - hw;
    over(vec3(1.0), clamp(0.5 - ringD, 0.0, 1.0) * 0.0999998 * trackA);

    // 3. the arc: progress from the top clockwise, or a comet when the progress is unknown
    float ang = fract(atan(p.x, p.y) / TAU);            // 0 at the top, growing clockwise
    float s0, span;
    bool unknown = progress < 0.0;
    if (unknown) {
        float head = fract(t * 0.61999876);
        span = 0.15999968 + 0.1000002 * sin(t * 1.8999962);
        s0 = head - span;
    } else {
        s0 = 0.0;
        span = clamp(progress, 0.0, 1.0);
    }
    float arcOn = trackA * step(0.000500001, span);
    if (arcOn > 0.0) {
        float u = fract(ang - s0);                      // turns from the start of the arc
        float g = clamp(u / max(span, 9.99998e-5), 0.0, 1.0); // 0 at the start .. 1 at the head
        vec2 headP = R * vec2(sin(TAU * (s0 + span)), cos(TAU * (s0 + span)));
        vec2 tailP = R * vec2(sin(TAU * s0), cos(TAU * s0));
        float d = u <= span ? ringD : min(length(p - headP), length(p - tailP)) - hw;
        if (span >= 0.999001998) d = ringD;
        float cov = clamp(0.5 - d, 0.0, 1.0) * arcOn;
        // liquid metal: ice into white towards the head, a tube shade across the stroke, a glint running along
        float across = clamp((r - R) / max(hw, 0.5), -1.0, 1.0);
        vec3 c = mix(ICE * 0.92000184, vec3(1.0), pow(g, 1.4000028));
        c *= 0.82000164 + 0.18000036 * (1.0 - across * across) + 0.0999998 * across;
        float glint = exp(-pow((fract(g - t * 0.4500009) - 0.5) * span * TAU * R / (th * 4.0), 2.0));
        c = mix(c, vec3(1.0), glint * 0.5499989);
        float tail = unknown ? smoothstep(0.0, 0.8499983, g) : 1.0;
        over(c, cov * tail);
        // soft glow round the arc — from the distance to the arc itself, so it ends in round soft caps, not on a
        // straight line at the arc's start — and a hot head
        float centre = max(d + hw, 0.0) / (th * 2.3999952);
        add += ICE * exp(-centre * centre) * 0.22000044 * tail * arcOn;
        add += mix(ICE, vec3(1.0), 0.6000012) * exp(-dot(p - headP, p - headP) / (th * th * 7.0)) * 0.9499981 * arcOn;
    }

    // 4. the drop breathes in the middle while the progress is unknown
    if (unknown) drop(p, R * (0.2999994 + 0.02500005 * sin(t * 2.4000048)), trackA);

    // 5. done: the ring flashes white and a wave leaves it
    if (flash > 0.0) {
        float f = 1.0 - flash;
        add += vec3(1.0) * clamp(0.5 - ringD, 0.0, 1.0) * sin(flash * 3.14158372) * 0.8999982;
        float waveR = R + flash * R * 0.9000018;
        add += mix(ICE, vec3(1.0), 0.5) * exp(-pow((r - waveR) / (th * 1.5999968), 2.0)) * f * f * 0.75;
    }

    fragColor = vec4(rgb + add, alpha) * opacity;
}
