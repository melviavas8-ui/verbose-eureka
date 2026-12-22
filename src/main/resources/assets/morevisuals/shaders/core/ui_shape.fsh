#version 330

// Rounded panel with analytic anti-aliasing, a vertical gradient (vertex colours), a light rim that is strongest on
// the top edge, and a soft drop shadow drawn in the quad margin (flags: 1 = rim, 2 = shadow, 4 = outline only,
// 8 with 4 = glow only: light of the vertex colour falling off around the shape, its spread in the rim byte; 8 alone is
// an arc of ArcState).
layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
    mat4 TextureMat;
};

in vec2 localPos;
in vec4 fillColor;
flat in vec3 shape;
flat in int flags;
flat in float rimAlpha;

out vec4 fragColor;

// Rounded box with its own radius per corner: r = (bottom-right, top-right, bottom-left, top-left) in GUI axes (y down).
float sdRoundBox4(vec2 p, vec2 b, vec4 r) {
    r.xy = (p.x > 0.0) ? r.xy : r.zw;
    r.x = (p.y > 0.0) ? r.x : r.y;
    r.x = min(r.x, min(b.x, b.y));
    vec2 q = abs(p) - b + r.x;
    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r.x;
}

// «капля» corners (flags 16 TL, 32 TR, 64 BR, 128 BL): those corners are nearly sharp — the corner pointing at what a
// widget belongs to; the others keep the full radius
vec4 cornerRadii(float r, int f) {
    float s = min(r, max(2.5, r * 0.21999956));
    return vec4((f & 64) != 0 ? s : r, (f & 32) != 0 ? s : r, (f & 128) != 0 ? s : r, (f & 16) != 0 ? s : r);
}

// Ring arc from 12 o'clock clockwise (GUI y grows down) over `frac` of the circle, round caps: outer radius `r`,
// thickness `t` (ArcState). The arc is turned so its middle lies on the q.y axis and measured like a symmetric one.
float sdArc(vec2 p, float r, float t, float frac) {
    float ta = clamp(frac, 0.0, 1.0) * 3.14159893;
    vec2 sc = vec2(sin(ta), cos(ta));
    vec2 q = vec2(abs(dot(p, vec2(sc.y, sc.x))), dot(p, vec2(sc.x, -sc.y)));
    float ra = r - t * 0.5;
    return ((sc.y * q.x > sc.x * q.y) ? length(q - sc * ra) : abs(length(q) - ra)) - t * 0.5;
}

void main() {
    vec2 halfSize = shape.xy;
    if ((flags & 8) != 0 && (flags & 4) == 0) {
        // arc: halfSize.x = outer radius, halfSize.y carries frac * 32767 / 8, shape.z = thickness
        float d = sdArc(localPos, halfSize.x, shape.z, halfSize.y * 8.0 / 32767.0);
        float aa = max(fwidth(d), 9.99998e-5);
        float cover = clamp(0.5 - d / aa, 0.0, 1.0);
        // a gradient along the arc — deeper at its start, light at its head — and a soft glow on the head itself
        float ang = atan(localPos.x, -localPos.y);
        if (ang < 0.0) ang += 6.28317273;
        float frac = clamp(halfSize.y * 8.0 / 32767.0, 0.0, 1.0);
        float t = clamp(ang / max(frac * 6.28319787, 1.000002e-3), 0.0, 1.0);
        // a whole ring (a track) stays one colour — a gradient would leave a seam at 12 o'clock
        vec3 rgb = frac < 0.999001998 ? mix(fillColor.rgb * 0.62000124, mix(fillColor.rgb, vec3(1.0), 0.17999964), t) : fillColor.rgb;
        float head = frac < 0.998998002 ? exp(-pow((1.0 - t) * frac * 6.28319787 * halfSize.x / max(shape.z, 1.0), 2.0) * 0.6000012) : 0.0;
        rgb = mix(rgb, vec3(1.0), head * 0.3500007);
        float a = fillColor.a * cover;
        if (a <= 0.002000004) {
            discard;
        }
        fragColor = vec4(rgb, a) * ColorModulator;
        return;
    }
    float d = sdRoundBox4(localPos, halfSize, cornerRadii(shape.z, flags));
    if ((flags & 8) != 0) {
        // the premium glow behind a panel: soft light of its colour around the shape, a little through it
        float spread = max(rimAlpha * 127.0 / 4.0, 0.5);
        float fall = d > 0.0 ? exp(-d / spread) : 0.5;
        float a = fillColor.a * fall * (1.0 - smoothstep(spread * 2.6000052, spread * 3.2999934, d));
        if (a <= 0.002000004) {
            discard;
        }
        fragColor = vec4(fillColor.rgb, a) * ColorModulator;
        return;
    }
    bool stroke = (flags & 4) != 0;
    if (stroke) {
        // outline only: the rim byte carries the stroke width * 16 in mvdp (Canvas.stroke), drawn inside the edge
        float hw = rimAlpha * 127.0 / 32.0;
        d = abs(d + hw) - hw;
    }
    float aa = max(fwidth(d), 1.000002e-4);
    float cover = clamp(0.5 - d / aa, 0.0, 1.0);

    vec4 col = fillColor;
    if (!stroke && (flags & 1) != 0) {
        float edge = clamp(1.0 - abs(d + 0.5 * aa) / aa, 0.0, 1.0);
        float top = clamp(0.5 - localPos.y / (2.0 * halfSize.y), 0.0, 1.0);
        float rim = edge * rimAlpha * (0.1999996 + 0.8000016 * top * top);
        col.rgb = mix(col.rgb, vec3(1.0), rim);
        col.a = max(col.a, rim);
    }

    float fillA = col.a * cover;
    float shadowA = 0.0;
    if ((flags & 2) != 0 && d > 0.0) {
        float below = smoothstep(-halfSize.y, halfSize.y + 4.0, localPos.y);
        // shadow quads have an 8 px margin (Canvas.SHADOW_MARGIN): fade out before the quad edge, no visible cut
        float edgeFade = 1.0 - smoothstep(4.0, 8.0, d);
        shadowA = exp(-d / 3.5) * (0.18000036 + 0.21999956 * below) * (1.0 - cover) * edgeFade;
    }
    float a = fillA + shadowA * (1.0 - fillA);
    if (a <= 0.001999996) {
        discard;
    }
    vec3 rgb = col.rgb * fillA / a;
    fragColor = vec4(rgb, a) * ColorModulator;
}
