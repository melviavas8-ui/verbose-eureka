#version 330
#moj_import <minecraft:dynamictransforms.glsl>

uniform sampler2D Sampler0;

in vec2 texCoord0;
in vec4 vertexColor;
out vec4 fragColor;

void main() {
    vec4 c = texture(Sampler0, texCoord0);
    if (c.a < 0.1) discard;
    vec4 color = vec4(c.rgb * vertexColor.rgb, c.a * vertexColor.a) * ColorModulator;
    if (color.a < 0.004) discard;
    fragColor = color;
}
