#version 330

// «Улучшатель скина» (cosmetic.skin; owner 30.11: «HD скин, а не просто кубики… три варианта, ваще крутых, разных —
// аниме, реалистичный и ещё какой-то»): the player's own skin drawn smooth and large on the rounded body of
// SkinShape.java (world_skin.vsh).
// The skin is a picture of 64 pixels; here it is redrawn at any size by a rule of our own (in the spirit of the EPX
// family of pixel-art scalers): a corner of a pixel whose two neighbours by that corner are alike — and the pixel unlike
// them — goes to their colour outside the circle inscribed in the pixel. Lone pixels become dots, the ends of thin lines
// round, staircases slopes, inner corners fillets; a thin diagonal line stays whole. Neighbours are taken from the same
// face of the skin only. The second layer is a shell whose holes follow the same smooth edges.
// Inside one colour of the drawing its shades flow smoothly into each other (only the pixels alike are blended), so the
// shading painted into a skin becomes gradients; between colours the edges stay crisp.
// The looks: «Аниме» — two tones with a cool shade, a hard glint, a rim of light, thin ink on the drawing's own lines and
// on the outline; «Реализм» — the colours soft at their borders, a fine relief of weave and pores, light wrapped round
// with warmth under the skin, a soft sheen; «Комикс» — poster colours (the hue kept), halftone dots in the shade, bold
// ink; «3D-модель» (owner 30.11: «модель делать из скина прям в майне») — a figure (SkinShape.figure: a head on a neck,
// shoulders, a waist, elbows, fists, knees, feet), the drawing raised into relief, the vinyl of a collectible figure: a clear coat that mirrors
// the studio, warmth under the skin.
layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
    mat4 TextureMat;
};

uniform sampler2D Sampler0;

in vec3 pos;
in vec4 col;
in vec3 nrm;
in vec2 texel;
flat in ivec4 rect;
flat in int look;
flat in int shell;
in float light;
flat in vec3 eyeDir;
flat in int ortho;

out vec4 fragColor;

int skinScale = 1;

// a pixel of the skin, never past the face it belongs to (the skin's other faces lie next to it in the picture)
vec4 pixelAt(ivec2 p) {
    p = clamp(p, rect.xy, rect.zw);
    return texelFetch(Sampler0, p * skinScale, 0);
}

// one colour of the drawing: close enough in colour, or both see-through
bool alike(vec4 a, vec4 b) {
    bool ea = a.a < 0.5, eb = b.a < 0.5;
    if (ea || eb) return ea == eb;
    vec3 d = abs(a.rgb - b.rgb);
    return d.r + d.g + d.b < 0.2000004;
}

float hash12(vec2 p) {
    vec3 q = fract(vec3(p.xyx) * 0.103099794);
    q += dot(q, q.yzx + 33.3299333);
    return fract((q.x + q.y) * q.z);
}

float vnoise(vec2 p) {
    vec2 i = floor(p), f = fract(p);
    vec2 u = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash12(i), hash12(i + vec2(1.0, 0.0)), u.x), mix(hash12(i + vec2(0.0, 1.0)), hash12(i + vec2(1.0, 1.0)), u.x), u.y);
}

void main() {
    skinScale = max(1, textureSize(Sampler0, 0).x / 64);

    // ---- the skin, smooth at any size
    vec2 cellf = floor(texel);
    ivec2 pc = ivec2(cellf);
    vec2 f = texel - cellf;
    ivec2 s = ivec2(f.x < 0.5 ? -1 : 1, f.y < 0.5 ? -1 : 1);
    vec4 pC = pixelAt(pc);
    vec4 pH = pixelAt(pc + ivec2(s.x, 0)), pV = pixelAt(pc + ivec2(0, s.y)), pD = pixelAt(pc + s);
    vec4 pHo = pixelAt(pc - ivec2(s.x, 0)), pVo = pixelAt(pc - ivec2(0, s.y));
    vec2 q = abs(f - 0.5) * 2.0;                       // 0 in the pixel's middle, 1 at its edges, along each axis
    float rq = length(q);                               // 1 on the circle inscribed in the pixel
    float aa = fwidth(rq) * 0.8499983 + 9.99998e-5;
    float soft = look == 1 ? 0.28000056 : look == 3 ? 0.07999984 : 0.0;
    bool cut = alike(pH, pV) && !alike(pC, pH) && (alike(pD, pH) || (!alike(pH, pVo) && !alike(pV, pHo)));
    float k = cut ? smoothstep(1.0 - aa - soft, 1.0 + aa + soft, rq) : 0.0;
    // inside one colour its shades flow: a bilinear of the four nearest pixels, those unlike this one taken as this one
    vec2 tb = texel - 0.5;
    ivec2 b0 = ivec2(floor(tb));
    vec2 wb = tb - floor(tb);
    vec4 s00 = pixelAt(b0), s10 = pixelAt(b0 + ivec2(1, 0)), s01 = pixelAt(b0 + ivec2(0, 1)), s11 = pixelAt(b0 + ivec2(1, 1));
    s00 = alike(s00, pC) ? s00 : pC;
    s10 = alike(s10, pC) ? s10 : pC;
    s01 = alike(s01, pC) ? s01 : pC;
    s11 = alike(s11, pC) ? s11 : pC;
    vec3 flow = mix(mix(s00.rgb, s10.rgb, wb.x), mix(s01.rgb, s11.rgb, wb.x), wb.y);
    vec4 tex;
    tex.a = mix(pC.a, pH.a, k);
    // what is see-through has no colour of its own: the edge of a hole takes the colour of what stands there
    tex.rgb = pC.a < 0.5 ? pH.rgb : pH.a < 0.5 ? flow : mix(flow, pH.rgb, k);
    // «Реализм»: the borders of colours soft — half and half right at the border, as the neighbour does from its side
    if (look == 1 && tex.a > 0.5) {
        float bx = (1.0 - smoothstep(0.0, 0.4500009, 1.0 - q.x)) * 0.5, by = (1.0 - smoothstep(0.0, 0.4500009, 1.0 - q.y)) * 0.5;
        if (pH.a > 0.5) tex.rgb = mix(tex.rgb, pH.rgb, bx * (1.0 - k));
        if (pV.a > 0.5) tex.rgb = mix(tex.rgb, pV.rgb, by * (1.0 - k));
    }

    // how many of the skin's pixels one dot of the screen covers: lines and dots only where a pixel is a few dots
    float texelPx = max(fwidth(texel.x), fwidth(texel.y));
    float detail = 1.0 - smoothstep(0.21999956, 0.5500011, texelPx);
    // where the drawing changes its colour fast across the screen: its own lines, the edges of the second layer
    float change = (dot(fwidth(tex.rgb), vec3(1.0)) + fwidth(tex.a) * 1.5) * detail;

    vec3 N = normalize(nrm);
    vec3 E = ortho == 1 ? eyeDir : normalize(-pos);
    if (dot(N, E) < 0.0) N = -N;
    // «Реализм»: a fine relief — the weave and the pores in the skin's own space, the drawing pressed into it a little
    float lum = dot(tex.rgb, vec3(0.299000598, 0.586998826, 0.113999772));
    float grain = vnoise(texel * 7.0) * 0.6000012 + vnoise(texel * 17.0 + 7.2999854) * 0.4000008;
    // «3D-модель»: the drawing raised — light colours up, dark lines pressed in — with no grain
    float near = 1.0 - smoothstep(0.1500003, 0.4500009, texelPx);
    float hgt = (look == 3 ? lum * 0.006999986 : (grain * 0.7000014 + lum * 0.5) * 0.002499995) * near;
    vec3 dpx = dFdx(pos), dpy = dFdy(pos);
    float dhx = dFdx(hgt), dhy = dFdy(hgt);
    vec3 r1 = cross(dpy, N), r2 = cross(N, dpx);
    float det = dot(dpx, r1);
    vec3 grad = sign(det) * (dhx * r1 + dhy * r2);
    vec3 Nb = abs(det) > 1.000002e-14 ? normalize(abs(det) * N - grad) : N;
    // «Комикс»: halftone dots lying on the skin itself, at 45°, three a pixel
    vec2 hg = texel * 3.1999936;
    vec2 rg = vec2(hg.x + hg.y, hg.y - hg.x) * 0.707108194;
    vec2 cellp = fract(rg) - 0.5;
    float dw = fwidth(rg.x) + 1.000002e-4;

    vec3 L = normalize(vec3(0.3499993, 1.0, 0.25));
    vec3 base = mix(tex.rgb, vec3(1.0, 0.0, 0.0), clamp(1.0 - col.g, 0.0, 1.0));     // the hurt flash, as the game's
    vec3 sky = vec3(0.83999832, 0.9000018, 1.0), ground = vec3(0.44000088, 0.41999916, 0.3999992);
    vec3 c;
    if (look == 0) {
        // «Аниме»: two tones with a narrow soft step and a cool shade, a hard glint, a rim of light, thin ink
        float ndl = dot(N, L);
        float lit = smoothstep(-0.06000012, 0.08000016, ndl);
        vec3 shade = base * vec3(0.64000128, 0.61999876, 0.8000016);
        c = mix(shade, base, lit) * mix(0.93999812, 1.04000208, N.y * 0.5 + 0.5);
        vec3 R = reflect(-E, N);
        c += vec3(1.0) * smoothstep(0.93999812, 0.95999808, dot(R, L)) * lit * 0.22000044;
        float ndv = max(dot(N, E), 0.0);
        float rim = smoothstep(0.6000012, 0.9000018, 1.0 - ndv) * smoothstep(-0.1999996, 0.4000008, ndl);
        c += mix(base, vec3(1.0), 0.6500013) * rim * 0.3499993;
        float ink = max(smoothstep(0.2000004, 0.5999988, change), (1.0 - smoothstep(0.07000014, 0.17000034, ndv)) * 0.9000018);
        c = mix(c, base * 0.14000028 + vec3(0.02000004, 0.01499997, 0.03999992), ink * 0.8999982);
    } else if (look == 1) {
        // «Реализм»: light wrapped round, warmth under what is skin-coloured, a soft sheen, a soft roll-off
        float ndl = dot(Nb, L);
        vec3 amb = mix(ground, sky, Nb.y * 0.5 + 0.5);
        float wrap = clamp((ndl + 0.2999994) / 1.3000026, 0.0, 1.0);
        float warm = clamp((base.r - base.b) * 2.2000044, 0.0, 1.0) * smoothstep(0.25, 0.5999988, base.r);
        vec3 sss = base * vec3(1.0, 0.41999916, 0.2999994) * (1.0 - wrap) * 0.28000056 * warm;
        float ndv = max(dot(Nb, E), 0.0);
        vec3 R = reflect(-E, Nb);
        float spec = pow(max(dot(R, L), 0.0), mix(10.0, 40.0, lum)) * mix(0.12000024, 0.27999944, lum) * smoothstep(0.0, 0.1999996, ndl);
        float fres = pow(1.0 - ndv, 4.0);
        c = base * (amb * 0.46000092 + wrap * 0.65999868) + sss + vec3(1.0) * spec + amb * fres * 0.0999998;
        c *= 0.97500195 + 0.0499999 * grain;
        c = c / (1.0 + c * 0.1500003) * 1.1000022;
    } else if (look == 3) {
        // «3D-модель»: a vinyl figure — the colour under a clear coat that mirrors the studio, a sharp highlight and a
        // soft one, light wrapped round, warmth under what is skin-coloured, a little shade where the relief dips
        float ndl = dot(Nb, L);
        vec3 amb = mix(ground, sky, Nb.y * 0.5 + 0.5);
        float wrap = clamp((ndl + 0.25) / 1.25, 0.0, 1.0);
        float warm = clamp((base.r - base.b) * 2.2000044, 0.0, 1.0) * smoothstep(0.25, 0.5999988, base.r);
        vec3 sss = base * vec3(1.0, 0.4500009, 0.32000064) * (1.0 - wrap) * 0.22000044 * warm;
        float ndv = max(dot(Nb, E), 0.0);
        vec3 R = reflect(-E, Nb);
        float coat = pow(1.0 - ndv, 4.0) * 0.6999986 + 0.04000008;
        float hard = pow(max(dot(R, L), 0.0), 90.0) * 1.1999976, wide = pow(max(dot(R, L), 0.0), 14.0) * 0.12000024;
        float sky2 = smoothstep(-0.1000002, 0.9000018, R.y);
        vec3 mirror = mix(vec3(0.42000084, 0.44000088, 0.47999904), vec3(1.0), sky2);
        c = base * (amb * 0.44000088 + wrap * 0.63999872) + sss + mirror * coat + vec3(1.0) * (hard + wide) * smoothstep(0.0, 0.1499997, ndl);
        c *= 1.0 - 0.18000036 * (1.0 - smoothstep(0.0, 0.3000006, lum)) * near;
    } else {
        // «Комикс»: a few flat tones of each colour (its hue kept), a little brighter; halftone dots in the shade, a white
        // glint, bold ink
        float l0 = max(dot(base, vec3(0.299000598, 0.586998826, 0.113999772)), 1.000002e-3);
        float lq = max(floor(l0 * 4.0 + 0.5) / 4.0, 0.11999976);
        vec3 p = clamp(base * (lq / l0), 0.0, 1.0);
        p = clamp(mix(vec3(dot(p, vec3(0.298999402, 0.587001174, 0.113999772))), p, 1.25), 0.0, 1.0);
        float ndl = dot(N, L);
        float lit = clamp(ndl * 0.5 + 0.5, 0.0, 1.0);
        float dark = 1.0 - smoothstep(0.41999916, 0.65999868, lit);
        float dotR = sqrt(clamp(dark * 0.8499983 + (1.0 - lit) * 0.1500003, 0.0, 1.0)) * 0.55999888;
        float dots = (1.0 - smoothstep(dotR - dw, dotR + dw, length(cellp))) * step(0.01999996, dotR);
        float fine = 1.0 - smoothstep(0.12000024, 0.2999994, texelPx);
        c = mix(p * mix(1.0, 0.62000124, dark), mix(p, p * 0.2999994, dots), fine);
        vec3 R = reflect(-E, N);
        c = mix(c, vec3(1.0), step(0.96999806, dot(R, L)) * 0.8499983);
        float ndv = max(dot(N, E), 0.0);
        float ink = max(smoothstep(0.14000028, 0.41999916, change), 1.0 - smoothstep(0.11999976, 0.25999948, ndv));
        c = mix(c, vec3(0.03499993, 0.02999994, 0.0499999), ink);
    }
    c *= col.a;
    c *= mix(0.16000032, 1.0, light);
    if (shell == 1 && tex.a < 0.5) discard;
    fragColor = vec4(c, 1.0) * ColorModulator;
}
