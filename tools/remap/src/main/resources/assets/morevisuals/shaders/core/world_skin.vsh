#version 330

// «Улучшатель скина» (cosmetic.skin): the player's body made round by SkinShape.java, its skin drawn smooth and large
// by world_skin.fsh. Color: the hurt flash (1 − green: how red) and how much light reaches the corner (alpha); UV0: where
// the corner is on the skin, in its pixels; UV1.x: the face's first pixel (7 + 7 bits), UV1.y: its size (7 + 7 bits)
// and whether it is the shell of the second layer (bit 14); UV2.x: how lit the place is (0..32767), UV2.y: the look.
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
in vec4 Color;
in vec2 UV0;
in ivec2 UV1;
in ivec2 UV2;
in vec3 Normal;

out vec3 pos;
out vec4 col;
out vec3 nrm;
out vec2 texel;
flat out ivec4 rect;
flat out int look;
flat out int shell;
out float light;
flat out vec3 eyeDir;
flat out int ortho;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    pos = Position;
    col = Color;
    nrm = Normal;
    texel = UV0;
    int x0 = UV1.x & 127, y0 = (UV1.x >> 7) & 127, w = UV1.y & 127, h = (UV1.y >> 7) & 127;
    rect = ivec4(x0, y0, x0 + max(w, 1) - 1, y0 + max(h, 1) - 1);
    shell = (UV1.y >> 14) & 1;
    light = float(UV2.x) / 32767.0;
    look = UV2.y & 15;
    ortho = abs(ProjMat[3][3] - 1.0) < 1.000002e-4 ? 1 : 0;
    eyeDir = normalize(transpose(mat3(ModelViewMat)) * vec3(0.0, 0.0, 1.0));
}
