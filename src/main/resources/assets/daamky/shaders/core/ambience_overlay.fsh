#version 330

// Screen overlay used by Ambience (world color) and Atmosphere (seasons):
// a flat tint, a vertical haze and optional falling particles.
layout(std140) uniform OverlayData {
    vec4 TintColor;      // rgb, a = tint strength
    vec4 HazeColor;      // rgb, a = haze strength
    vec4 Params;         // x = time (s), y = particle density, z = particle size, w = wind
    vec4 ParticleColor;  // rgb, a = particle opacity
    vec4 Extra;          // x = aspect ratio, y = particle layers, z = fall speed, w = sway
};

in vec2 TexCoord;
out vec4 fragColor;

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453123);
}

float particleLayer(vec2 uv, float layer) {
    float scale = 7.0 + layer * 5.0;
    float speed = Extra.z * (0.55 + layer * 0.25);
    vec2 p = uv * vec2(scale * Extra.x, scale);
    p.y -= Params.x * speed * (1.0 + layer * 0.3);
    p.x += Params.x * Params.w * (0.6 + layer * 0.2);
    p.x += sin(p.y * 0.8 + Params.x * 0.7 + layer * 3.1) * Extra.w;
    vec2 cell = floor(p);
    vec2 local = fract(p) - 0.5;
    float h = hash(cell + layer * 17.0);
    vec2 offset = vec2(hash(cell + 7.3), hash(cell + 3.1)) - 0.5;
    float d = length(local - offset * 0.7);
    float radius = Params.z * (0.05 + 0.10 * h) / (1.0 + layer * 0.35);
    float visible = step(h, Params.y);
    return visible * smoothstep(radius, radius * 0.25, d);
}

vec4 over(vec4 src, vec4 dst) {
    float a = src.a + dst.a * (1.0 - src.a);
    vec3 rgb = (src.rgb * src.a + dst.rgb * dst.a * (1.0 - src.a)) / max(a, 0.0001);
    return vec4(rgb, a);
}

void main() {
    vec2 uv = vec2(TexCoord.x, 1.0 - TexCoord.y);
    vec4 result = vec4(TintColor.rgb, TintColor.a);

    float hazeAmount = HazeColor.a * (0.3 + 0.7 * pow(1.0 - uv.y, 1.6));
    result = over(vec4(HazeColor.rgb, hazeAmount), result);

    if (Params.y > 0.0 && ParticleColor.a > 0.0) {
        float particles = 0.0;
        int layers = int(clamp(Extra.y, 1.0, 4.0));
        for (int i = 0; i < layers; i++) {
            particles = max(particles, particleLayer(uv, float(i)));
        }
        result = over(vec4(ParticleColor.rgb, ParticleColor.a * particles), result);
    }

    fragColor = vec4(result.rgb, clamp(result.a, 0.0, 1.0));
}
