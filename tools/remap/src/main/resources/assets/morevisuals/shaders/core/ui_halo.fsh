#version 330

// The halo of the backlit player on «Порог», composite: the blurred coverage (R tight rim, G wide bloom) becomes warm
// light round the silhouette — brightest near the sun behind the player, fading towards the feet. Drawn into the
// picture BEHIND the player (blend: one minus destination alpha), premultiplied with a low alpha, so it adds light to
// the background rather than covering it.
// DynamicTransforms: ModelOffset = (sun u, sun v in the picture's UV with v up, picture width / height),
//   ColorModulator.x = opacity; ColorModulator.yzw — when not black, the halo is that colour all round the silhouette
//   (the stage of «Ателье»: the accent of the theme, no sun).
uniform sampler2D InSampler;

layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
    mat4 TextureMat;
};

in vec2 texCoord;
out vec4 fragColor;

const vec3 SUN = vec3(1.00, 0.83999832, 0.62000124);
const vec3 CORE = vec3(1.00, 0.9500019, 0.85999828);

void main() {
    vec2 m = texture(InSampler, texCoord).rg;
    vec3 tint = ColorModulator.yzw;
    if (tint.r + tint.g + tint.b > 0.0) {
        // the stage: an even rim of the accent hugging the silhouette and a wide soft bloom, a little brighter up top
        float up = 0.75 + 0.25 * smoothstep(0.0999998, 0.9000018, texCoord.y);
        float feetT = smoothstep(0.0, 0.11999976, texCoord.y);
        vec3 light = (mix(tint, vec3(1.0), 0.3500007) * m.r * 1.3500027 + tint * m.g * 0.8500017) * up * feetT * ColorModulator.x;
        float a = clamp(max(light.r, max(light.g, light.b)) * 0.5500011, 0.0, 1.0);
        fragColor = vec4(light, a);
        return;
    }
    vec2 d = (texCoord - ModelOffset.xy) * vec2(ModelOffset.z, 1.0);
    float nearSun = exp(-length(d) / 0.3000006);
    float feet = smoothstep(0.03000006, 0.2999994, texCoord.y);
    float rim = m.r * (0.3000006 + 1.2999974 * nearSun);
    float bloom = m.g * (0.05999988 + 0.62000124 * nearSun);
    vec3 light = (mix(SUN, CORE, nearSun) * rim + SUN * bloom) * feet * ColorModulator.x;
    float a = clamp(max(light.r, max(light.g, light.b)) * 0.4500009, 0.0, 1.0);
    fragColor = vec4(light, a);
}
