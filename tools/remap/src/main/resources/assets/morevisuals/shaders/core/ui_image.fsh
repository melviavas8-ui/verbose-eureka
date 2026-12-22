#version 330

uniform sampler2D Sampler0;

layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
    mat4 TextureMat;
};

in vec2 texCoord;
in vec4 vertexColor;
in vec2 maskUv;
flat in vec3 shape;
flat in float fadeLeft;

out vec4 fragColor;

float sdRoundBox(vec2 p, vec2 b, float r) {
    r = min(r, min(b.x, b.y));
    vec2 q = abs(p) - b + r;
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
}

void main() {
    vec2 local = (maskUv * 2.0 - 1.0) * shape.xy;
    float d = sdRoundBox(local, shape.xy, shape.z);
    float aa = max(fwidth(d), 9.99998e-5);
    float cover = clamp(0.5 - d / aa, 0.0, 1.0);
    vec4 col = texture(Sampler0, texCoord) * vertexColor;
    float a = col.a * cover;
    if (fadeLeft > 0.0) {
        float t = clamp(maskUv.x / fadeLeft, 0.0, 1.0);
        a *= t * t * (3.0 - 2.0 * t);
    }
    if (a <= 0.002000004) {
        discard;
    }
    fragColor = vec4(col.rgb, a) * ColorModulator;
}
