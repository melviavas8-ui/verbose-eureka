#version 330

// Dual Kawase, up step (ТЗ 07.2): eight taps around the pixel of the smaller level — four on the axes one source texel
// away (weight 1), four diagonals half a texel away (weight 2).
uniform sampler2D InSampler;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec2 h = 0.5 / vec2(textureSize(InSampler, 0));
    vec3 sum = texture(InSampler, texCoord + vec2(-2.0 * h.x, 0.0)).rgb;
    sum += texture(InSampler, texCoord + vec2(2.0 * h.x, 0.0)).rgb;
    sum += texture(InSampler, texCoord + vec2(0.0, -2.0 * h.y)).rgb;
    sum += texture(InSampler, texCoord + vec2(0.0, 2.0 * h.y)).rgb;
    sum += texture(InSampler, texCoord + vec2(-h.x, h.y)).rgb * 2.0;
    sum += texture(InSampler, texCoord + vec2(h.x, h.y)).rgb * 2.0;
    sum += texture(InSampler, texCoord + vec2(h.x, -h.y)).rgb * 2.0;
    sum += texture(InSampler, texCoord + vec2(-h.x, -h.y)).rgb * 2.0;
    fragColor = vec4(sum / 12.0, 1.0);
}
