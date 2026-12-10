#version 330

#moj_import <dimasik:volumetric_clouds.glsl>

uniform sampler2D CloudSampler;
in vec2 TexCoord;
out vec4 fragColor;

void main() {
    vec3 ray;
    float start;
    float finish;
    float reference;
    if (!cloudSegment(TexCoord, ray, start, finish, reference)) discard;
    vec2 position = TexCoord * RenderInfo.xy - 0.5;
    vec2 base = floor(position);
    vec2 fraction = fract(position);
    fraction = mix(fraction, fraction * fraction * (3.0 - 2.0 * fraction), 0.35);
    vec4 cloud = vec4(0.0);
    float totalWeight = 0.0;
    for (int y = 0; y <= 1; y++) {
        for (int x = 0; x <= 1; x++) {
            vec2 samplePosition = base + vec2(x, y);
            vec2 uv = (samplePosition + 0.5) / RenderInfo.xy;
            uv = clamp(uv, 0.5 / RenderInfo.xy, 1.0 - 0.5 / RenderInfo.xy);
            float distance = cloudSurfaceDistance(uv);
            float difference = abs(distance - reference) / max(2.0, reference * 0.02);
            vec2 weights = mix(vec2(1.0) - fraction, fraction, vec2(x, y));
            float spatial = weights.x * weights.y;
            float weight = spatial * exp2(-min(difference * difference, 64.0));
            cloud += texture(CloudSampler, uv) * weight;
            totalWeight += weight;
        }
    }
    if (totalWeight < 0.00001) discard;
    fragColor = cloud / totalWeight;
}
