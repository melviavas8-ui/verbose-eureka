#version 330

// Cosmetics of MoreVisuals (ТЗ 10.9): small models built in code, lit by world_model.fsh.
// Position is relative to the camera (world axes), Normal is in world axes,
// UV1.x = material (low 4 bits) | animation phase (11 bits, 0..2047 → 0..1), UV1.y = light 0..32767.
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
in vec3 Normal;
in ivec2 UV1;

out vec3 pos;
out vec4 col;
out vec3 nrm;
flat out int material;
flat out float phase;
out float light;
// a picture in the GUI is drawn with an orthographic projection: the eye looks the same way at every point
flat out vec3 eyeDir;
flat out int ortho;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    pos = Position;
    col = Color;
    nrm = Normal;
    material = UV1.x & 15;
    phase = float((UV1.x >> 4) & 2047) / 2048.0;
    light = float(UV1.y) / 32767.0;
    ortho = abs(ProjMat[3][3] - 1.0) < 9.99998e-5 ? 1 : 0;
    eyeDir = normalize(transpose(mat3(ModelViewMat)) * vec3(0.0, 0.0, 1.0));
}
