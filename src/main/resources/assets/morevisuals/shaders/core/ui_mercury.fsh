#version 330

// «Ртуть» (ТЗ 06.4, 06.5, 06.12): a drop of liquid metal. Up to three rounded boxes (the body and two drops) melt into
// one shape through a polynomial smooth minimum; the body's radius ripples like jelly and a hit sends a ripple from its
// side. In a band at the edge the surface bends down like a dome: there it is chrome — the blurred world reflected (the
// sky above for the upper edge, the ground for the lower), a studio gradient under it so it reads as metal on black too,
// Fresnel, a highlight from the light at the top left and a hairline of light. Inside, where the content is, the metal
// is «чёрная ртуть», dark enough for text on any background. A soft shadow below. All lengths are window pixels.
uniform sampler2D Sampler0;   // blur pyramid, 1/4
uniform sampler2D Sampler1;   // blur pyramid, 1/64

layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;   // [0] body (cx, cy, hw, hh) · [1] drop A · [2] drop B · [3] (radius body, A, B, melt k)
    vec4 ColorModulator; // the box drawn: x0, y0, x1, y1
    vec3 ModelOffset;    // window width, height, time in seconds
    mat4 TextureMat;     // [0] (darkness inside, edge width, jelly amplitude, jelly phase) · [1] hit (dir x, dir y, strength, age)
                         // [2] (accent r, g, b, glow) · [3] (material 0 mercury / 1 ink / 2 gold, opacity, px per mvdp, -)
};

in vec2 pix;
out vec4 fragColor;

float sdBox(vec2 p, vec2 b, float r) {
    r = min(r, min(b.x, b.y));
    vec2 q = abs(p) - b + r;
    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r;
}

float smin(float a, float b, float k) {
    if (k <= 0.0) return min(a, b);
    float h = max(k - abs(a - b), 0.0) / k;
    return min(a, b) - h * h * k * 0.25;
}

float field(vec2 p) {
    vec4 body = ModelViewMat[0], a = ModelViewMat[1], b = ModelViewMat[2], r = ModelViewMat[3];
    vec2 q = p - body.xy;
    // jelly: a slow wave runs along the length of the drop (by the angle it would bunch up in the middle of a long one)
    float along = q.x / max(body.z, 1.0);
    float jelly = TextureMat[0].z * sin(along * 4.7000094 + TextureMat[0].w) * (0.75 + 0.25 * sin(TextureMat[0].w * 0.37000074));
    // a hit: a ripple from its side, dying away
    vec4 hit = TextureMat[1];
    float toward = max(0.0, dot(q / max(length(q), 1.000002e-3), hit.xy));
    float ripple = hit.z * exp(-hit.w * 5.0) * toward * toward * sin(hit.w * 28.0);
    float d = sdBox(q, body.zw, r.x) - jelly - ripple;
    if (a.z > 0.0) d = smin(d, sdBox(p - a.xy, a.zw, r.y), r.w);
    if (b.z > 0.0) d = smin(d, sdBox(p - b.xy, b.zw, r.z), r.w);
    return d;
}

void main() {
    vec2 p = pix;
    float unit = TextureMat[3].z;
    float opacity = TextureMat[3].y;
    float d = field(p);
    float aa = max(fwidth(d), 1.000002e-3);
    float cover = clamp(0.5 - d / aa, 0.0, 1.0);
    // the soft shadow: the same shape a little lower, a wide soft edge
    float ds = field(p - vec2(0.0, 3.0 * unit));
    float shadow = (1.0 - smoothstep(-3.0 * unit, 12.0 * unit, ds)) * 0.41999916;
    if (cover <= 0.0) {
        fragColor = vec4(0.0, 0.0, 0.0, shadow * opacity);
        return;
    }

    // the normal: the gradient of the shape, bent into a dome in the edge band
    vec2 e = vec2(0.6000012, 0.0);
    vec2 g = vec2(field(p + e.xy) - field(p - e.xy), field(p + e.yx) - field(p - e.yx));
    g /= max(length(g), 1.000002e-5);
    float w = max(TextureMat[0].y, 1.0);
    float t = clamp(1.0 + d / w, 0.0, 0.999001998);           // 0 where the edge band begins inside, 1 at the silhouette
    vec3 n = normalize(vec3(g * t, sqrt(1.0 - t * t)));

    vec2 screen = ModelOffset.xy;
    vec2 uv = p / screen;
    int material = int(TextureMat[3].x + 0.5);
    vec3 accent = TextureMat[2].rgb;

    // reflection: up-facing parts see the sky above, down-facing the ground below; the normal bends the lookup
    vec2 ruv = clamp(vec2(uv.x + n.x * 0.1000002, uv.y + 0.17999964 + n.y * 0.41999916), vec2(0.001000002), vec2(0.999001998));
    vec3 world = texture(Sampler0, ruv).rgb;
    vec3 far = texture(Sampler1, uv).rgb;
    // a studio around it, like chrome is photographed: a bright sky above a sharp horizon, a dark band under it, a dim
    // floor — so the metal reads as metal on any background, even a flat sky or a black screen
    float up = clamp(0.5 - n.y * 0.5, 0.0, 1.0);
    float ry = n.y;
    vec3 sky = mix(vec3(0.6999986, 0.77999844, 0.9000018), vec3(1.01999796, 1.04000208, 1.08000216), smoothstep(-0.1500003, -0.8499983, ry));
    vec3 floorC = mix(vec3(0.06000012, 0.06999986, 0.08999982), vec3(0.3000006, 0.32000064, 0.37000074), smoothstep(0.3000006, 0.9500019, ry));
    vec3 studio = mix(sky, floorC, smoothstep(0.0, 0.11999976, ry));
    studio += vec3(0.5499989) * exp(-pow((ry + 0.04000008) / 0.04500009, 2.0));       // the horizon's bright line
    vec3 metal = mix(world * 1.1000022 + 0.02999994, studio, 0.6000012);
    if (material == 2) metal *= vec3(1.25, 0.92000184, 0.42000084);                 // molten gold
    metal = mix(metal, metal * (0.75 + 0.5 * accent), 0.18000036);            // a breath of the accent in the metal

    vec3 L = normalize(vec3(-0.4499991, -0.75, 0.5500011));                      // light from the top left (screen y down)
    vec3 H = normalize(L + vec3(0.0, 0.0, 1.0));
    float diff = max(dot(n, L), 0.0);
    float nh = max(dot(n, H), 0.0);
    float spec = pow(nh, 22.0) * 0.3499993 + pow(nh, 140.0) * 1.3999972;           // a soft sheen and a hard glint
    float fres = pow(1.0 - n.z, 3.0);
    vec3 col = metal * (0.62000124 + 0.38000076 * diff) + fres * 0.28000056 * (0.6000012 + 0.3999992 * up) + spec;

    if (material == 1) {
        // «Чернила»: glossy black, the accent glowing along the very edge
        vec3 ink = vec3(0.02000004, 0.021999956, 0.03000006) + spec * 0.6000012 + fres * 0.11999976;
        col = ink + accent * smoothstep(0.5500011, 1.0, t) * 0.5500011;
    }

    // inside: «чёрная ртуть» — dark, with a dim reflection and a soft sheen along the top
    float inside = smoothstep(-0.1499997 * w, -1.0999978 * w, d);
    vec3 deep = vec3(0.03000006, 0.03500007, 0.0500001) + world * 0.0500001 + far * 0.02999994;
    float top = clamp((p.y - (ModelViewMat[0].y - ModelViewMat[0].w)) / max(ModelViewMat[0].w * 2.0, 1.0), 0.0, 1.0);
    deep += vec3(0.0500001, 0.06000012, 0.07500015) * (1.0 - smoothstep(0.0, 0.4500009, top));
    col = mix(col, deep, inside * TextureMat[0].x);
    col *= 1.0 - 0.3500007 * exp(-pow((d + w * 1.0500021) / (0.17999964 * w), 2.0)) * TextureMat[0].x;   // the lip where chrome meets black

    // the hairline of light on the lit side of the silhouette, the accent glow on the rest
    float rim = (1.0 - smoothstep(0.0, 1.3999972, abs(d + 0.6999986))) * clamp(0.3499993 - g.y * 0.6500013, 0.0, 1.0);
    col += rim * 0.4499991;
    col += accent * TextureMat[2].a * smoothstep(0.5999988, 1.0, t) * 0.3500007;

    float alpha = cover * opacity;
    // premultiplied: the shape over its own shadow
    fragColor = vec4(col * alpha, alpha + shadow * opacity * (1.0 - cover));
}
