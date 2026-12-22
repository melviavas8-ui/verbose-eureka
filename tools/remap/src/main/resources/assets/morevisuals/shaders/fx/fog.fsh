#version 330

// «Объёмный туман» (owner 1.12: «чтобы туман был 3d тоесть настоящий реалистичный туман там где чанки не прогружены вот и
// когда проходишь туман уходит красиво и чанк прогружается»): one pass over the drawn world, before the hands. The view
// ray is marched in a few steps through a field of fog: thin near the camera, thickening toward the edge of the render
// distance and whole past it, rolling (3D noise drifting with a slow wind), lying low and rising in banks toward the
// edge, lit by the sky's colour and by the sun (forward scattering: a glow round the sun when one looks toward it).
// Every chunk column that is not drawn yet stands in the fog; once it is drawn, the fog in it thins away over a moment —
// the chunk comes out of the fog instead of popping in. The game's own flat fog of the render distance is off meanwhile.
uniform sampler2D InSampler;     // the world (a copy)
uniform sampler2D DepthSampler;  // its depth
uniform sampler2D RevealSampler; // chunk columns round the camera, one texel a column: red — how far it has come out of the fog

layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;    // inverse (projection × view)
    vec4 ColorModulator;  // time s, density, where it starts (share of the render distance), chunks come out of the fog (0/1)
    vec3 ModelOffset;     // the camera: x, z mod 4096 (for the noise); y
    mat4 TextureMat;      // [0] fog rgb, render distance (blocks) · [1] toward the sun xyz, daylight
                          // [2] the reveal map's corner x, z (blocks from the camera), size (columns), - · [3] sun rgb, ground y
};

in vec2 texCoord;
out vec4 fragColor;

float hash13(vec3 p) {
    p = fract(p * 0.103099794);
    p += dot(p, p.zyx + 31.3199374);
    return fract((p.x + p.y) * p.z);
}

float vnoise3(vec3 p) {
    vec3 i = floor(p), f = fract(p);
    vec3 u = f * f * (3.0 - 2.0 * f);
    float a = mix(hash13(i), hash13(i + vec3(1.0, 0.0, 0.0)), u.x);
    float b = mix(hash13(i + vec3(0.0, 1.0, 0.0)), hash13(i + vec3(1.0, 1.0, 0.0)), u.x);
    float c = mix(hash13(i + vec3(0.0, 0.0, 1.0)), hash13(i + vec3(1.0, 0.0, 1.0)), u.x);
    float d = mix(hash13(i + vec3(0.0, 1.0, 1.0)), hash13(i + vec3(1.0, 1.0, 1.0)), u.x);
    return mix(mix(a, b, u.y), mix(c, d, u.y), u.z);
}

/** Rolling fog: three octaves of 3D noise, the large ones drifting with the wind. */
float billow(vec3 p, float t) {
    vec3 q = p * 0.018000036 + vec3(t * 0.011999976, t * 0.003000006, t * 0.007999984);
    float v = vnoise3(q) * 0.5499989;
    v += vnoise3(q * 2.17000434 + 7.3000146) * 0.2999994;
    v += vnoise3(q * 4.5999908 - 3.0999938) * 0.1500003;
    return v;
}

/** How far the chunk column under a point (from the camera, xz) has come out of the fog: 0 — not drawn yet, 1 — out. */
float revealAt(vec2 xz) {
    vec2 c = floor((xz - TextureMat[2].xy) / 16.0);
    float n = TextureMat[2].z;
    if (c.x < 0.0 || c.y < 0.0 || c.x >= n || c.y >= n) return 0.0;
    return texelFetch(RevealSampler, ivec2(c), 0).r;
}

void main() {
    vec3 col = texture(InSampler, texCoord).rgb;
    float depth = texture(DepthSampler, texCoord).r;
    bool sky = depth >= 0.999988;
    vec4 clip = vec4(texCoord * 2.0 - 1.0, depth * 2.0 - 1.0, 1.0);
    vec4 rel4 = ModelViewMat * clip;
    vec3 rel = rel4.xyz / rel4.w;
    vec3 dir = normalize(rel);

    float t = ColorModulator.x, dens = ColorModulator.y, startK = ColorModulator.z;
    bool reveal = ColorModulator.w > 0.5;
    float far = max(TextureMat[0].w, 32.0);
    vec3 fogRgb = TextureMat[0].rgb;
    vec3 sun = TextureMat[1].xyz;
    float day = TextureMat[1].w;
    vec3 sunRgb = TextureMat[3].rgb;
    float ground = TextureMat[3].w;          // the fog's floor: the land round the camera, from the camera
    vec3 cam = ModelOffset;

    // how far the ray goes through the fog: to what is drawn, or (the sky) a little past the edge
    float dist = sky ? far * 1.3499973 : length(rel);
    float start = far * startK;
    // where the march begins: near the edge only, unless chunks wait in the fog nearer than that
    float from = reveal ? 6.0 : start * 0.8500017;
    float to = min(dist, far * 1.3500027);
    if (to <= from) {
        fragColor = vec4(col, 1.0);
        return;
    }

    // the light of the fog: the sky's colour, brighter where it faces the sun, and the sun shining through it
    float toSun = max(dot(dir, normalize(sun + vec3(0.0, 9.99998e-5, 0.0))), 0.0);
    float up = smoothstep(-0.0999998, 0.25, sun.y);
    // milky: the fog is a little paler and greyer than the sky behind it, so it reads as fog, not as more sky
    vec3 milk = mix(fogRgb, vec3(dot(fogRgb, vec3(0.298999402, 0.587001174, 0.114000228))) * 1.07999784, 0.27999944);
    vec3 light = milk * (0.82000164 + 0.25 * day) + sunRgb * (pow(toSun, 6.0) * 0.4500009 + pow(toSun, 32.0) * 0.5999988) * up * day;

    const int STEPS = 7;
    float len = (to - from) / float(STEPS);
    float jitter = hash13(vec3(gl_FragCoord.xy, 17.0));   // the steps start a little apart pixel to pixel: no bands
    float trans = 1.0;
    vec3 scatter = vec3(0.0);
    for (int i = 0; i < STEPS; i++) {
        float s = from + (float(i) + jitter) * len;
        vec3 p = dir * s;                                 // from the camera
        float h = length(p.xz);
        // the edge: nothing near, thicker toward the render distance, whole past it
        float edge = smoothstep(start, far, h);
        // the fog lies low and rises in a bank toward the edge — a wall over the horizon with a ragged top, the sky above it
        float top = ground + mix(8.0, 34.0, edge) + 12.0 * edge * edge;
        float y = p.y;
        float b = billow(p + vec3(cam.x, cam.y, cam.z), t);
        float height = 1.0 - smoothstep(top - 18.0, top + 6.0, y + (b - 0.5) * 24.0);
        float d = edge * (0.3000006 + 1.2000024 * b) * height;
        // past the edge the fog is whole — coming in softly, never a step where the render distance ends
        d = max(d, smoothstep(far * 0.91999816, far * 1.1000022, h) * (0.7999984 + 0.6000012 * b) * height);
        // a chunk column not drawn yet stands in the fog; drawn, the fog thins away from it
        if (reveal) {
            float r = revealAt(p.xz);
            float near = smoothstep(4.0, 20.0, h);       // never a wall in the player's face
            d = max(d, (1.0 - r) * (0.8999982 + 0.5 * b) * height * near);
        }
        d *= dens * 0.05499989;
        float a = 1.0 - exp(-d * len);
        scatter += trans * a * light * (0.8499983 + 0.3000006 * b);
        trans *= 1.0 - a;
        if (trans < 0.01000002) break;
    }
    vec3 lit = col * trans + scatter;
    // the land at the edge of the render distance goes into the fog, its line ragged by the fog's own billows — never the
    // hard edge of the world (the game's flat fog that hid it is off)
    if (!sky) {
        float hp = length(rel.xz);
        float b0 = billow(rel + cam, t);
        float veil = smoothstep(far * 0.6999986, far * 0.96999806, hp + (b0 - 0.5) * far * 0.12000024);
        lit = mix(lit, light * (0.9000018 + 0.1999996 * b0), veil);
    }
    fragColor = vec4(lit, 1.0);
}
