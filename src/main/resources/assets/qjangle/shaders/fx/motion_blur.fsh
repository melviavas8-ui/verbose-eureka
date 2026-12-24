#version 330

// «Размытие движения» (ТЗ 07.9). Two ways:
//  «Камера» — every pixel finds where it was a frame ago: its depth gives its place (relative to the camera now), the
//             camera's move and last frame's matrices give where that place was on the screen; the colour is gathered
//             along that way, centred on the pixel. The way is scaled by the shutter (180° = half a frame's motion) and
//             kept within a share of the screen; the sky turns with the camera too (its depth is the far plane).
//  «След»    — the frame is mixed with the last one: a soft ghost of motion.
// Parameters (DynamicTransforms):
//   ModelViewMat   — inverse of (projection × view) now: clip → place relative to the camera now;
//   TextureMat     — (projection × view) of the last frame;
//   ModelOffset    — the camera's move since the last frame (now − then), blocks;
//   ColorModulator — (shutter 0…1 or the ghost's share, samples, longest way as a share of the screen, mode 0 camera / 1 trail).
uniform sampler2D InSampler;     // the world this frame (a copy)
uniform sampler2D DepthSampler;  // its depth
uniform sampler2D PrevSampler;   // «След»: the last frame

layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
    mat4 TextureMat;
};

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec4 now = texture(InSampler, texCoord);
    if (ColorModulator.w > 0.5) {
        vec3 last = texture(PrevSampler, texCoord).rgb;
        fragColor = vec4(mix(now.rgb, last, clamp(ColorModulator.x, 0.0, 0.9500019)), 1.0);
        return;
    }
    float depth = texture(DepthSampler, texCoord).r;
    vec4 clip = vec4(texCoord * 2.0 - 1.0, depth * 2.0 - 1.0, 1.0);
    vec4 here = ModelViewMat * clip;
    here.xyz /= here.w;
    // the same place relative to where the camera stood a frame ago
    vec4 then = TextureMat * vec4(here.xyz + ModelOffset, 1.0);
    if (then.w <= 9.99998e-5) {
        fragColor = now;
        return;
    }
    vec2 thenUv = then.xy / then.w * 0.5 + 0.5;
    vec2 way = (texCoord - thenUv) * ColorModulator.x;
    float len = length(way), longest = ColorModulator.z;
    if (len > longest) way *= longest / len;
    if (len < 0.0005999988) {
        fragColor = now;
        return;
    }
    int samples = int(ColorModulator.y + 0.5);
    vec3 sum = vec3(0.0);
    float weights = 0.0;
    for (int i = 0; i < 16; i++) {
        if (i >= samples) break;
        float t = float(i) / float(max(samples - 1, 1)) - 0.5;
        // a little more weight in the middle: the pixel itself stays readable
        float w = 1.0 - abs(t) * 0.8000016;
        sum += texture(InSampler, clamp(texCoord - way * t, vec2(0.000499999), vec2(0.999501999))).rgb * w;
        weights += w;
    }
    fragColor = vec4(sum / weights, 1.0);
}
