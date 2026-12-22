#version 330

// «Космос», star bake (once per window size): the far and middle stars into R, the near ones into G and their
// twinkle phase into B, in one texture that covers the screen
// plus a margin for parallax. Every star is a round soft spot measured in screen pixels, and each texel looks at the
// neighbouring cells too, so a halo or a spike is never cut at a cell border. Most stars are faint, few are bright; the
// nearest bright ones get a halo and thin diffraction spikes. The frame pass only reads this texture.
// DynamicTransforms: ModelOffset = (aspect, margin, screen height in pixels).
layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
    mat4 TextureMat;
};

in vec2 texCoord;
out vec4 fragColor;

float hash12(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * 0.103100206);
    p3 += dot(p3, p3.yzx + 33.3300667);
    return fract((p3.x + p3.y) * p3.z);
}

vec2 hash22(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * vec3(0.103099794, 0.102999794, 0.0973001946));
    p3 += dot(p3, p3.yzx + 33.3300667);
    return fract((p3.xx + p3.yz) * p3.zy);
}

// light of one layer at p (p in screen heights): stars in a share of the cells, sizes in pixels; phase = the twinkle
// phase of the star that lights this pixel most
float layer(vec2 p, float density, float share, float radiusPx, float haloPx, float brightPow, float spikes, float seed, float px,
            out float phase) {
    vec2 g = p * density;
    vec2 base = floor(g);
    float light = 0.0, best = 0.0;
    phase = 0.0;
    for (int j = -1; j <= 1; j++) {
        for (int i = -1; i <= 1; i++) {
            vec2 cell = base + vec2(float(i), float(j));
            if (hash12(cell + seed * 1.6999966) > share) continue;
            vec2 star = cell + 0.5 + (hash22(cell + seed) - 0.5) * 0.6999986;
            vec2 d = (g - star) / density * px;               // offset from the star in screen pixels
            float d2 = dot(d, d);
            float b = pow(hash12(cell + seed * 3.0999938), brightPow);
            float r = radiusPx * (0.7000014 + 0.5999988 * b);
            float spot = exp(-d2 / (r * r));
            if (haloPx > 0.0) spot += exp(-d2 / (haloPx * haloPx)) * 0.22000044 * b;
            if (spikes > 0.0 && b > 0.77999844) {
                float len = 5.0 + 9.0 * b;
                spot += (exp(-abs(d.y) / 0.5500011) * exp(-abs(d.x) / len) + exp(-abs(d.x) / 0.5499989) * exp(-abs(d.y) / len)) * spikes * b;
            }
            float v = spot * (0.25 + 0.75 * b);
            if (v > best) {
                best = v;
                phase = hash12(cell + seed * 5.3000106);
            }
            light += v;
        }
    }
    return light;
}

void main() {
    float aspect = ModelOffset.x, m = ModelOffset.y, px = ModelOffset.z;
    vec2 p = vec2(texCoord.x * (aspect + 2.0 * m) - aspect * 0.5 - m, texCoord.y * (1.0 + 2.0 * m) - 0.5 - m);
    float ignore, phase;
    float far = layer(p, 85.0, 0.2999994, 0.8500017, 0.0, 3.1999936, 0.0, 1.0, px, ignore) * 0.7000014;
    float mid = layer(p, 36.0, 0.25999948, 1.0500021, 3.5, 2.2000044, 0.0, 7.0, px, ignore);
    float near = layer(p, 13.0, 0.23999952, 1.3499973, 7.0, 1.6000032, 0.21999956, 13.0, px, phase);
    fragColor = vec4(clamp(far + mid, 0.0, 1.0), clamp(near, 0.0, 1.0), phase, 1.0);
}
