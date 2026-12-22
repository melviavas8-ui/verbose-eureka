#version 330

// «Ртуть» (ТЗ 06.12): one quad around the island and its drops, from the box in ColorModulator (window pixels, y down).
layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
    mat4 TextureMat;
};

out vec2 pix;

void main() {
    int i = gl_VertexID % 6;
    vec2 c = i == 0 ? vec2(0.0, 0.0) : i == 1 ? vec2(1.0, 0.0) : i == 2 ? vec2(1.0, 1.0)
           : i == 3 ? vec2(0.0, 0.0) : i == 4 ? vec2(1.0, 1.0) : vec2(0.0, 1.0);
    pix = mix(ColorModulator.xy, ColorModulator.zw, c);
    vec2 ndc = pix / ModelOffset.xy * 2.0 - 1.0;
    gl_Position = vec4(ndc.x, -ndc.y, 0.0, 1.0);
}
