#version 330

// The HD cosmetics of MoreVisuals (ТЗ 10.9, owner 28.11 «реалистика, HD-модели»): meshes modelled in Blender
// (tools/cosmetics), drawn by CosmeticModel.java and lit by world_cosmetic.fsh — the materials of world_model.fsh with the
// atlas of textures laid on and the light of the creases baked into every corner.
// Color: the material's colour (with the chosen colour mixed in) and, in alpha, the light that reaches the corner;
// UV0: where the corner is on its texture (repeating); UV1.x = material (4 bits) | animation phase (11 bits), UV1.y = the
// tile of the atlas; UV2.x = how lit the place is (0..32767).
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
flat out int material;
flat out float phase;
out float light;
flat out vec3 eyeDir;
flat out int ortho;
out vec2 texUV;
flat out int tile;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    pos = Position;
    col = Color;
    nrm = Normal;
    material = UV1.x & 15;
    phase = float((UV1.x >> 4) & 2047) / 2048.0;
    tile = UV1.y & 15;
    light = float(UV2.x) / 32767.0;
    texUV = UV0;
    ortho = abs(ProjMat[3][3] - 1.0) < 9.99998e-5 ? 1 : 0;
    eyeDir = normalize(transpose(mat3(ModelViewMat)) * vec3(0.0, 0.0, 1.0));
}
