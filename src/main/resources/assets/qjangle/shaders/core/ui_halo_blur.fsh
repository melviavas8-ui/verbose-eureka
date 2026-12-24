#version 330

// The halo of the backlit player on «Порог», blur step: a separable gaussian over the silhouette's coverage, two widths
// at once — R a tight rim, G a wide bloom. Pass 1 reads the picture (coverage in alpha, full resolution) and writes a
// smaller target blurred along x; pass 2 blurs that along y.
// DynamicTransforms: ColorModulator.xy = one destination texel along the blur direction in UV,
//   ModelOffset = (rim sigma, bloom sigma in destination texels, 1 when the source is the picture).
uniform sampler2D InSampler;

layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
    mat4 TextureMat;
};

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec2 stepUv = ColorModulator.xy;
    float sn = ModelOffset.x, sw = ModelOffset.y;
    bool picture = ModelOffset.z > 0.5;
    int n = int(min(ceil(sw * 3.0), 40.0));
    float rim = 0.0, bloom = 0.0, wr = 0.0, wb = 0.0;
    for (int i = -n; i <= n; i++) {
        float x = float(i);
        vec4 s = texture(InSampler, texCoord + stepUv * x);
        vec2 v = picture ? vec2(s.a) : s.rg;
        float kr = exp(-x * x / (2.0 * sn * sn)), kb = exp(-x * x / (2.0 * sw * sw));
        rim += v.x * kr;
        bloom += v.y * kb;
        wr += kr;
        wb += kb;
    }
    fragColor = vec4(rim / wr, bloom / wb, 0.0, 1.0);
}
