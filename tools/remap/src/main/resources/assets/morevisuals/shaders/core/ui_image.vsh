#version 330

// Rounded image (ТЗ 11.2.19 «кадр 128×72 со скруглением 10»): a texture drawn through a rounded-rectangle mask.
// UV0 = texture coordinates, UV1 = half size * 8 (GUI px), UV2 = (radius * 8, corner bits x | y << 1 | fade * 1000 << 2):
// the fade is the share of the width over which the picture comes in from nothing at its left edge.
layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
    mat4 TextureMat;
};
layout(std140) uniform Projection {
    mat4 ProjMat;
};

in vec3 Position;
in vec2 UV0;
in vec4 Color;
in ivec2 UV1;
in ivec2 UV2;

out vec2 texCoord;
out vec4 vertexColor;
out vec2 maskUv;
flat out vec3 shape;
flat out float fadeLeft;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    texCoord = UV0;
    vertexColor = Color;
    maskUv = vec2(float(UV2.y & 1), float((UV2.y >> 1) & 1));
    shape = vec3(vec2(UV1) / 8.0, float(UV2.x) / 8.0);
    fadeLeft = float((UV2.y >> 2) & 1023) / 1000.0;
}
