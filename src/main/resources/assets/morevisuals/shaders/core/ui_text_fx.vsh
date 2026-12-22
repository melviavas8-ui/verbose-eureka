#version 330

// SDF text with an effect (ТЗ 02.8.7, 11.2.21 the chrome «MoreVisuals»): glyph quads with atlas UV, the position inside
// the whole run (UV1 / 4096: 0..1 from the left and from the capitals' top to the baseline) and the effect parameters
// (UV2.x / 4096 = where the light sweep is across the run, negative = none; UV2.y / 255 = glow strength).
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
out vec2 local;
flat out float sweep;
flat out float glow;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    texCoord = UV0;
    vertexColor = Color;
    local = vec2(UV1) / 4096.0;
    sweep = float(UV2.x) / 4096.0;
    glow = float(UV2.y) / 255.0;
}
