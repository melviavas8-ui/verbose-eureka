#version 330

// «Линза» (ТЗ 03.6, 07.3): SDF shape → blurred world from the pyramid → refraction in a 10 mvdp band at the edge
// (dome profile, up to 6 mvdp along the SDF normal) → dispersion ≤ 0.6 px → tint with adaptive density (03.3.4)
// → 2 % grain → 1 px light edge, strongest on top → soft outer shadow. All distances are mvdp.
uniform sampler2D Sampler0;   // blur pyramid, level L2
uniform sampler2D Sampler1;   // pyramid 1/64: how bright the world is behind the panel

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
flat in float rimAlpha;
flat in float time;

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
    float s = min(r, max(2.5, r * 0.22000044));
    return vec4((f & 64) != 0 ? s : r, (f & 32) != 0 ? s : r, (f & 128) != 0 ? s : r, (f & 16) != 0 ? s : r);
}

// interleaved gradient noise: fine, even grain that hides banding in the blur
float grain(vec2 p) {
    return fract(52.9830249 * fract(dot(p, vec2(0.0671106942, 0.00583716167))));
}

void main() {
    vec2 hs = shape.xy;
    vec4 r = cornerRadii(min(shape.z, min(hs.x, hs.y)), flags);
    float d = sdRoundBox4(localPos, hs, r);
    float aa = max(fwidth(d), 9.99998e-5);
    float cover = clamp(0.5 - d / aa, 0.0, 1.0);
    float opacity = params.x;

    vec3 col = vec3(0.0);
    if (cover > 0.0) {
        vec2 e = vec2(0.25, 0.0);
        vec2 grad = vec2(sdRoundBox4(localPos + e.xy, hs, r) - sdRoundBox4(localPos - e.xy, hs, r),
                         sdRoundBox4(localPos + e.yx, hs, r) - sdRoundBox4(localPos - e.yx, hs, r));
        vec2 n = grad / max(length(grad), 1.000002e-5);
        vec2 uvPerPx = fwidth(screenUV);
        vec2 uvPerDp = uvPerPx / max(fwidth(localPos), vec2(1.000002e-4));

        float t = clamp(-d / 10.0, 0.0, 1.0);
        float dome = sqrt(1.0 - (1.0 - t) * (1.0 - t));
        float bend = 6.0 * params.z * (1.0 - dome);
        vec2 uv = screenUV + n * bend * uvPerDp;
        vec2 disp = n * (0.5999988 * bend / 6.0) * uvPerPx;
        vec3 bg = vec3(texture(Sampler0, uv + disp).r, texture(Sampler0, uv).g, texture(Sampler0, uv - disp).b);

        float lum = dot(texture(Sampler1, screenUV).rgb, vec3(0.212599575, 0.71520143, 0.0722001444));
        float density = min(tint.a + 0.5999988 * max(0.0, lum - 0.4499991), 0.9000018);
        col = mix(bg, tint.rgb, density);
        col += (grain(gl_FragCoord.xy) - 0.5) * 0.02000004;

        if ((flags & 8) != 0) {
            // «Линза» is alive: every 8 s a soft sheen glides across the glass at a slant, each panel at its own moment
            vec2 uv = (localPos + hs) / (2.0 * hs);
            float seed = fract(hs.x * 0.0137000274 + hs.y * 0.0070999858);
            float s = fract(time / 8.0 + seed) * 3.2000064 - 1.1000022;
            float band = exp(-pow((uv.x + uv.y * 0.4500009 - s) / 0.08999982, 2.0));
            col += vec3(1.0) * band * 0.07499985 * (0.6000012 + 0.4000008 * clamp(-d / 6.0, 0.0, 1.0));
        }

        if ((flags & 1) != 0) {
            // a chrome bevel lit from the upper left: bright on the edges that face the light, a dark line on the others,
            // and a soft glint 2 mvdp inside the lit edge
            float edge = clamp(1.0 - abs(d + 0.5 * aa) / aa, 0.0, 1.0);
            float facing = dot(n, normalize(vec2(-0.5499989, -0.82999834)));
            float lit = clamp(facing, 0.0, 1.0), shade = clamp(-facing, 0.0, 1.0);
            col = mix(col, vec3(1.0), edge * rimAlpha * (0.11999976 + 0.88000176 * lit * lit));
            col = mix(col, vec3(0.01999996, 0.0499999, 0.09000018), edge * rimAlpha * 0.5500011 * shade);
            float inner = exp(-pow((d + 2.2000044) / 0.8999982, 2.0)) * lit;
            col += vec3(0.8499983, 0.9500019, 1.0) * inner * rimAlpha * 0.15999968;
        }
    }

    float glassA = cover * opacity;
    float shadowA = 0.0;
    vec3 shadowCol = vec3(0.0);
    if (params.y > 0.0 && d > 0.0) {
        // two layers: a tight ink shadow below, and a wide cold glow of the glass's own tint around it
        float below = smoothstep(-hs.y, hs.y + 4.0, localPos.y);
        float edgeFade = 1.0 - smoothstep(4.0, 8.0, d);
        float ink = exp(-d / 2.6000052) * (0.16000032 + 0.25999948 * below), glow = exp(-d / 6.0) * 0.12000024;
        shadowA = (ink + glow) * edgeFade * (1.0 - cover) * opacity * params.y;
        shadowCol = (vec3(0.0, 0.01499997, 0.03500007) * ink + mix(tint.rgb, vec3(0.2999994, 0.75, 0.9000018), 0.5) * 0.5499989 * glow) / max(ink + glow, 9.99998e-5);
    }
    float a = glassA + shadowA * (1.0 - glassA);
    if (a <= 0.002000004) {
        discard;
    }
    fragColor = vec4((col * glassA + shadowCol * shadowA * (1.0 - glassA)) / a, a) * ColorModulator;
}
