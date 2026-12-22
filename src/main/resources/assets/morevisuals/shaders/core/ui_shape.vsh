#version 330

// «Оптика» shape pipeline (ТЗ 02.8.4): the panel geometry rides in the vertices, so thousands of different panels
// draw in one call. UV0 = position relative to the panel centre (GUI px), UV1 = half size * 8, UV2 = (radius * 8, flags).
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

out vec2 localPos;
out vec4 fillColor;
flat out vec3 shape;
flat out int flags;
flat out float rimAlpha;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    localPos = UV0;
    fillColor = Color;
    shape = vec3(vec2(UV1) / 8.0, float(UV2.x) / 8.0);
    flags = UV2.y & 255;
    rimAlpha = float(UV2.y >> 8) / 127.0;
}
