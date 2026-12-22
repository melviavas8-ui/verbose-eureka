#version 330

// «Шейдер рук»: the arm in first person, after the game's entity vertex shader (NO_CARDINAL_LIGHTING: the vertex colour
// is the tint as given — the accent; its alpha 254 asks for the rainbow). Every look is one whole picture over the arm
// (owner 29.11: «с разделениями не делаем — цельный шейдер»): drawn in the screen's own coordinates, so it runs across
// the arm's faces without a seam or a line between them; the faces turned differently are told apart only by a soft
// shading from the slope of the depth. MV_STYLE: 1 chrome — bands of light running over steel; 2 neon — dark glass with
// lines of light flowing over it as one; 3 hologram — translucent light with scanlines and a flicker; 4 flow — the skin
// under a colour flowing across it; 5 galaxy — the arm a window into deep space, nebulae and twinkling stars; 6 lava —
// dark stone cracked into plates, molten light flowing in the cracks; 7 crystal — a cut gem whose facets catch the light
// each its own way; 8 gold — polished gold cut with a fine guilloché, gems of the colour set in it; 9 code — glyphs
// falling in streams down dark glass; 10 plasma — arcs of plasma crawling over a darkened arm.
// MV_BLOCK (owner 1.12: «шейдеры на блок сделай такие же как на руку… ток прозрачность добавь»): the same looks over the
// block under the crosshair, its own model and texture from the block atlas; the vertex alpha then carries the sign in
// its two low bits (0 as is, 1 the rainbow, 2 calm, 3 both) and the opacity in the six high ones (0…63).
#moj_import <minecraft:fog.glsl>
#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:globals.glsl>

uniform sampler2D Sampler0;

in float sphericalVertexDistance;
in float cylindricalVertexDistance;
in vec4 vertexColor;
in vec4 lightMapColor;
in vec4 overlayColor;
in vec2 texCoord0;

out vec4 fragColor;

vec3 rainbow(float h) {
    return 0.5 + 0.5 * cos(6.28317273 * (h + vec3(0.0, 0.32999934, 0.66999866)));
}

float hash1(vec2 p) {
    return fract(sin(dot(p, vec2(127.100254, 311.700623))) * 43758.6328);
}

vec2 hash2(vec2 p) {
    return fract(sin(vec2(dot(p, vec2(127.099746, 311.699377)), dot(p, vec2(269.500539, 183.299633)))) * 43758.6328);
}

float vnoise(vec2 p) {
    vec2 i = floor(p), f = fract(p);
    vec2 u = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash1(i), hash1(i + vec2(1.0, 0.0)), u.x), mix(hash1(i + vec2(0.0, 1.0)), hash1(i + vec2(1.0, 1.0)), u.x), u.y);
}

float fbm(vec2 p) {
    float s = 0.0, a = 0.5;
    for (int i = 0; i < 5; i++) {
        s += a * vnoise(p);
        p = p * 2.03000406 + vec2(17.0999658, 9.3999812);
        a *= 0.5;
    }
    return s;
}

// cells: x — the distance to the nearest border, y — the cell's own random number, z — the distance to its heart
vec3 cells(vec2 x) {
    vec2 n = floor(x), f = fract(x), mg = vec2(0.0), mr = vec2(0.0);
    float md = 8.0;
    for (int j = -1; j <= 1; j++) {
        for (int i = -1; i <= 1; i++) {
            vec2 g = vec2(float(i), float(j)), r = g + hash2(n + g) - f;
            float d = dot(r, r);
            if (d < md) {
                md = d;
                mr = r;
                mg = g;
            }
        }
    }
    md = 8.0;
    for (int j = -2; j <= 2; j++) {
        for (int i = -2; i <= 2; i++) {
            vec2 g = mg + vec2(float(i), float(j)), r = g + hash2(n + g) - f;
            if (dot(mr - r, mr - r) > 0.00001000002) md = min(md, dot(0.5 * (mr + r), normalize(r - mr)));
        }
    }
    return vec3(md, hash1(n + mg), length(mr));
}

// a star of light: a soft round heart and four thin rays
float star(vec2 d, float size) {
    float r = length(d) / size;
    float rays = exp(-abs(d.x) / size * 9.0) * exp(-abs(d.y) / size * 1.3999972) + exp(-abs(d.y) / size * 9.0) * exp(-abs(d.x) / size * 1.3999972);
    return exp(-r * r * 6.0) + rays * 0.5;
}

void main() {
    vec4 skin = texture(Sampler0, texCoord0);
    if (skin.a < 0.1000002) discard;
    float lum = dot(skin.rgb, vec3(0.299000598, 0.586998826, 0.113999772));
    vec2 sp = gl_FragCoord.xy / max(ScreenSize, vec2(1.0));
    vec2 sq = gl_FragCoord.xy / max(ScreenSize.y, 1.0);
    // the faces of the arm turned differently: the slope of the depth across the screen (a soft shading, not a line)
    vec2 slope = vec2(dFdx(gl_FragCoord.z), dFdy(gl_FragCoord.z)) * ScreenSize.y * 60.0;
    float face = clamp(0.82000164 + 0.17999964 * (slope.x - slope.y) / (1.0 + length(slope)), 0.5999988, 1.0);
    float t = GameTime * 1200.0;                       // seconds (GameTime is the share of a 20-minute day)
#ifdef MV_BLOCK
    float a8 = floor(vertexColor.a * 255.0 + 0.5);
    float signBits = mod(a8, 4.0);
    float opacity = floor(a8 / 4.0) / 63.0;
    bool flowColour = signBits == 1.0 || signBits == 3.0;
    bool calm = signBits >= 2.0;
#else
    // the alpha is a sign: 254 the rainbow, 253 calm, 252 the rainbow and calm («Без вспышек»: no flicker)
    bool flowColour = abs(vertexColor.a - 254.0 / 255.0) < 0.002000004 || abs(vertexColor.a - 252.0 / 255.0) < 0.002000004;
    bool calm = abs(vertexColor.a - 253.0 / 255.0) < 0.002000004 || abs(vertexColor.a - 252.0 / 255.0) < 0.002000004;
#endif
    vec3 accent = flowColour ? rainbow(sp.x * 0.6999986 + sp.y * 0.3499993 - t * 0.12000024) : vertexColor.rgb;
    vec3 light = lightMapColor.rgb;
    vec4 col;

#if MV_STYLE == 1
    // chrome: steel with bands of light running over it, the skin's shading kept as relief
    float band = sin((sp.y * 2.6000052 + sp.x * 1.4000028 - t * 0.5500011) * 6.28317273);
    vec3 steel = mix(vec3(0.0999998, 0.10999978, 0.12999974), vec3(0.9499981, 0.96999806, 1.0), smoothstep(-0.25, 0.8500017, band));
    steel = mix(steel, steel * (0.6000012 + 0.5999988 * accent), 0.3499993);
    float glint = pow(max(band, 0.0), 24.0);
    col = vec4((steel * (0.5499989 + 0.6000012 * lum) + glint * 0.5999988) * mix(vec3(1.0), light, 0.6000012), 1.0);
#elif MV_STYLE == 2
    // neon: the skin darkens into a body of glass; lines of light — the level lines of a slow field of waves — flow over
    // the whole arm as one, a white core in a halo of the colour, a pulse running along them; the skin's darker details
    // glow softly
    vec2 q2 = sq * 3.4000068;
    float field = sin(q2.x * 3.0999938 + sin(q2.y * 2.3000046 + t * 0.5500011) * 1.3999972) + sin(q2.y * 2.6999946 - t * 0.3999992 + cos(q2.x * 1.8999962 - t * 0.1999996) * 1.1999976);
    float iso = abs(fract(field * 1.0999978) - 0.5);
    float aa = fwidth(field * 1.1000022) + 1.000002e-4;
    float core2 = 1.0 - smoothstep(0.0, aa * 1.2000024, iso);
    float line2 = 1.0 - smoothstep(aa, aa * 4.0 + 0.03000006, iso);
    float halo2 = exp(-iso * iso * 70.0);
    float pulse2 = calm ? 0.5 : smoothstep(0.7000014, 1.0, sin(field * 2.2000044 - t * 3.0));
    float seams = smoothstep(0.42000084, 0.12000024, lum) * 0.3500007;
    vec3 body2 = (skin.rgb * 0.12999974 + accent * 0.0500001) * light * face;
    vec3 glow2 = accent * (line2 * (0.75 + 0.5500011 * pulse2) + halo2 * 0.3500007 + seams) + vec3(1.0) * core2 * (0.4500009 + 0.3999992 * pulse2);
    col = vec4(body2 + glow2, 1.0);
#elif MV_STYLE == 3
    // hologram: light of the accent, brighter where the skin is light, scanlines and a soft flicker
    float scan = 0.77999844 + 0.22000044 * sin(gl_FragCoord.y * 1.3500027 - t * 9.0);
    float flicker = calm ? 1.0 : 0.91999816 + 0.07999984 * sin(t * 37.0) * sin(t * 11.0);
    float sweep = calm ? 0.0 : smoothstep(0.95999808, 1.0, sin(sp.y * 3.0 - t * 1.6999966));
    vec3 holo = accent * (0.4499991 + 0.8000016 * lum) * scan * flicker + vec3(0.8999982, 1.0, 1.0) * sweep * 0.3500007;
    col = vec4(holo, 0.71999856);
#elif MV_STYLE == 4
    // flow: two colours — the accent and its neighbour on the colour wheel — flow across the arm over the skin's
    // shading, with a soft sheen running the other way
    float wave = 0.5 + 0.5 * sin((sp.x * 1.5999968 + sp.y * 0.8999982 - t * 0.3499993) * 6.28319787);
    vec3 second = accent.gbr * 0.8499983 + 0.1499997;
    vec3 flow = mix(accent, second, wave);
    vec3 base = skin.rgb * light;
    float sheen = pow(max(sin((sp.x - sp.y * 0.5999988 - t * 0.22000044) * 6.28319787), 0.0), 18.0);
    col = vec4(mix(base, flow * (0.4500009 + 0.8999982 * lum) * mix(vec3(1.0), light, 0.5), 0.72000144) + sheen * 0.4000008, 1.0);
#elif MV_STYLE == 5
    // galaxy: a window into deep space — clouds of the accent and its neighbour drifting over the dark, two layers of
    // stars (the far ones twinkle, a few near ones shine with rays)
    vec2 q = sq * 3.0;
    float n1 = fbm(q * 1.1000022 + vec2(t * 0.02999994, -t * 0.01999996));
    float n2 = fbm(q * 2.2999954 - vec2(t * 0.0499999, t * 0.011999976) + 5.0);
    vec3 other = accent.brg * 0.8499983 + vec3(0.0500001, 0.0, 0.1500003);
    vec3 space = vec3(0.007999984, 0.00999998, 0.03000006) + accent * pow(n1, 2.5999948) * 1.5 + other * pow(n2, 3.1999936) * 1.1000022;
    space += accent * 0.25 * pow(max(0.0, fbm(q * 0.6000012 - t * 0.01000002) - 0.3500007), 2.0);
    float stars = 0.0;
    for (int layer = 0; layer < 2; layer++) {
        float dens = layer == 0 ? 26.0 : 9.0;
        vec2 g = q * dens, cell = floor(g), fr = fract(g) - 0.5;
        vec2 h = hash2(cell + float(layer) * 37.0);
        float keep = layer == 0 ? 0.65999868 : 0.9000018;
        if (h.x > keep) {
            vec2 d = fr - (h - 0.5) * 0.5500011;
            float tw = calm ? 0.8500017 : 0.5499989 + 0.4500009 * sin(t * (1.5 + h.y * 4.0) + h.x * 40.0);
            stars += layer == 0 ? exp(-dot(d, d) * 420.0) * tw : star(d, 0.07000014) * (0.7000014 + 0.2999994 * tw);
        }
    }
    vec3 c5 = space * (0.7999984 + 0.3499993 * lum) * face + vec3(0.9499981, 0.96999806, 1.0) * stars;
    col = vec4(c5 * mix(vec3(1.0), light, 0.2000004), 1.0);
#elif MV_STYLE == 6
    // lava: dark stone cracked into plates, molten light in the cracks flowing slowly up, the rims of the plates soaking
    // in its heat; the glow is its own light, the stone takes the world's
    vec2 tp = sq * 6.5;
    vec2 wob = vec2(fbm(tp * 1.2999974 + 4.0), fbm(tp * 1.3000026 - 9.0)) - 0.5;
    vec3 c6 = cells(tp + wob * 0.4499991);
    float flow6 = fbm(tp * 0.7999984 + vec2(0.0, -t * 0.3500007));
    float crack = 1.0 - smoothstep(0.007999984, 0.07499985, c6.x);
    float soak = (1.0 - smoothstep(0.0, 0.41999916, c6.x)) * 0.31999936;
    float heat = clamp(crack * (0.5499989 + 0.75 * flow6) + soak * flow6, 0.0, 1.2000024);
    float throb = calm ? 1.0 : 0.88000176 + 0.11999976 * sin(t * 2.1999956 + c6.y * 6.28311257);
    vec3 glow6 = mix(vec3(1.0, 0.36000072, 0.06000012), accent, 0.38000076);
    vec3 molten = mix(glow6 * 0.5999988, mix(glow6, vec3(1.0, 0.92999814, 0.7000014), 0.6000012), smoothstep(0.5499989, 1.0, heat)) * heat * throb * 1.5999968;
    float grain = fbm(tp * 3.6999926 + 11.0);
    vec3 rock = mix(vec3(0.04500009, 0.036000072, 0.034000068), vec3(0.1499997, 0.11000022, 0.09500019), c6.y * 0.5 + grain * 0.5) * (0.6000012 + 0.5500011 * lum) * face;
    col = vec4(rock * light + molten, 1.0);
#elif MV_STYLE == 7
    // crystal: a cut gem — each facet tilted its own way catches the light at its own place and turns bright or deep as
    // the light moves; fine bright edges, a sparkle now and then
    vec2 tp = sq * 11.0;
    vec3 c7 = cells(tp);
    vec2 tilt = (hash2(vec2(c7.y * 91.6998166, c7.y * 13.2999734)) - 0.5) * 2.0;
    float catchLight = 0.5 + 0.5 * sin(dot(tilt, sq * 6.0) + t * 0.5 + c7.y * 6.28311257);
    vec3 deep = accent * 0.17999964 + vec3(0.00999998, 0.01499997, 0.03000006);
    vec3 facet = mix(deep, mix(accent, vec3(0.8499983, 0.9499981, 1.0), 0.25), pow(catchLight, 1.5999968));
    facet += vec3(1.0) * pow(catchLight, 14.0) * 0.8999982;
    facet *= 0.72000144 + 0.4499991 * c7.z;
    float edge = 1.0 - smoothstep(0.0, 0.0500001, c7.x);
    vec2 sg = tp * 1.6999966, sc = floor(sg);
    vec2 sh = hash2(sc + 3.0);
    float spark = 0.0;
    if (sh.x > 0.8000016) {
        float life = fract(t * (0.25 + sh.y * 0.4000008) + sh.x * 7.0);
        float on = calm ? 0.3499993 : smoothstep(0.0, 0.1499997, life) * (1.0 - smoothstep(0.1500003, 0.5, life));
        spark = star(fract(sg) - 0.5 - (sh - 0.5) * 0.3999992, 0.09000018) * on;
    }
    vec3 gem = facet * (0.8000016 + 0.3500007 * lum) * face + mix(accent, vec3(1.0), 0.6500013) * edge * 0.5500011 + vec3(1.0) * spark;
    col = vec4(gem * mix(vec3(1.0), light, 0.4499991), 0.94000188);
#elif MV_STYLE == 8
    // gold: polished gold cut with a fine guilloché, a gem of the colour set here and there, warm light running over it
    // and a glint where it peaks
    // guilloché: two families of fine waves woven across each other, as cut into a watch's case
    vec2 q8 = sq;
    float g1 = sin(q8.y * 52.0 + sin(q8.x * 7.0) * 2.6000052 + q8.x * 9.0);
    float g2 = sin(q8.y * 52.0 - sin(q8.x * 7.0 + 1.6000032) * 2.5999948 - q8.x * 9.0);
    float engraved = (smoothstep(0.5499989, 1.0, g1) + smoothstep(0.5500011, 1.0, g2)) * 0.5;
    float bevel = g1 * 0.5 + g2 * 0.5;
    float bandL = sin((sp.y * 2.2999954 + sp.x * 1.2999974 - t * 0.42000084) * 6.28319787);
    vec3 goldC = vec3(1.0, 0.76999846, 0.34000068);
    vec3 metal8 = mix(vec3(0.31999936, 0.16999966, 0.04000008), goldC, smoothstep(-0.7000014, 0.5499989, bandL));
    metal8 = mix(metal8, vec3(1.0, 0.96999806, 0.85999828), pow(max(bandL, 0.0), 14.0));
    metal8 *= (0.71999856 + 0.4000008 * lum) * face;
    metal8 *= (1.0 - 0.5 * engraved) * (0.94000188 + 0.1000002 * bevel);
    vec2 gq = sq * 5.0, gc = floor(gq), gf = fract(gq) - 0.5;
    vec2 gh = hash2(gc + 17.0);
    vec2 gd = gf - (gh - 0.5) * 0.5;
    float gemD = gh.x > 0.5500011 ? length(gd) / 0.11000022 : 9.0;
    float gemIn = 1.0 - smoothstep(0.8500017, 1.0, gemD);
    vec3 gemC = mix(accent * 0.4500009, mix(accent, vec3(1.0), 0.3500007), smoothstep(0.9000018, 0.0, gemD))
            + vec3(1.0) * exp(-dot(gd - vec2(-0.03499993, 0.03500007), gd - vec2(-0.03500007, 0.03499993)) * 900.0) * 0.9000018;
    vec3 gold8 = mix(metal8, gemC, gemIn) + (1.0 - smoothstep(1.0, 1.3499973, gemD)) * smoothstep(0.9499981, 1.0, gemD) * goldC * 0.5;
    col = vec4(gold8 * mix(vec3(1.0), light, 0.6999986), 1.0);
#elif MV_STYLE == 9
    // code: dark glass, streams of glyphs falling down at their own speeds — a white head, a trail of the colour fading
    // behind it, each glyph changing now and then
    vec2 cg = sq * vec2(34.0, 22.0);
    float colId = floor(cg.x);
    float speed = 2.0 + hash1(vec2(colId, 1.0)) * 4.0, offs = hash1(vec2(colId, 7.0)) * 50.0;
    float y9 = cg.y + t * speed;
    float rowId = floor(y9);
    vec2 cu = vec2(fract(cg.x), fract(y9));
    vec2 bit = floor(cu * vec2(4.0, 5.0));
    float flip = calm ? 0.0 : floor(t * (2.0 + 5.0 * hash1(vec2(colId, rowId))));
    float on = step(0.4499991, hash1(bit + vec2(colId * 7.0 + 3.0, rowId * 13.0 + flip)));
    float inside = step(0.13999972, cu.x) * step(cu.x, 0.85999828) * step(0.1000002, cu.y) * step(cu.y, 0.8999982);
    float trail = fract(rowId * 0.036999926 + offs);
    float head = smoothstep(0.93999812, 1.0, trail);
    float lit9 = pow(trail, 2.6000052);
    vec3 glyph = mix(accent, vec3(0.92000184, 1.0, 0.96000192), head);
    vec3 glass = (skin.rgb * 0.0999998 * light + accent * 0.03500007) * face;
    col = vec4(glass + glyph * (on * inside * lit9 * 1.5 + lit9 * 0.07999984), 1.0);
#else
    // plasma: the arm darkened, two webs of arcs (thin ridges of moving noise) crawling over it in the colour, white at
    // their hearts, a soft halo round them; they flicker unless calm
    vec2 tp = sq * 4.2000084;
    float a1 = fbm(tp + vec2(t * 0.37999924, -t * 0.26999946));
    float a2 = fbm(tp * 1.6000032 - vec2(t * 0.31000062, t * 0.47000094) + 3.0999938);
    float arc1 = 1.0 - smoothstep(0.0, 0.04499991, abs(a1 - 0.5));
    float arc2 = 1.0 - smoothstep(0.0, 0.03500007, abs(a2 - 0.5));
    float halo10 = (1.0 - smoothstep(0.0, 0.15999968, abs(a1 - 0.5))) * 0.4000008 + (1.0 - smoothstep(0.0, 0.12000024, abs(a2 - 0.5))) * 0.25;
    float flick = calm ? 1.0 : 0.78000156 + 0.22000044 * sin(t * 29.0 + a1 * 11.0) * sin(t * 7.0 + a2 * 5.0);
    vec3 body10 = (skin.rgb * 0.16000032 * light + accent * 0.0500001) * face;
    vec3 arcs = (accent * (arc1 + arc2 * 0.75) * 1.3000026 + vec3(1.0) * (pow(arc1, 4.0) + pow(arc2, 4.0) * 0.6000012) * 0.9000018) * flick;
    col = vec4(body10 + arcs + accent * halo10 * flick, 1.0);
#endif

    col.rgb = mix(overlayColor.rgb, col.rgb, overlayColor.a);
#ifdef MV_BLOCK
    col.a *= opacity;
    if (col.a <= 0.003999992) discard;
#endif
    fragColor = apply_fog(col, sphericalVertexDistance, cylindricalVertexDistance, FogEnvironmentalStart, FogEnvironmentalEnd,
            FogRenderDistanceStart, FogRenderDistanceEnd, FogColor);
}
