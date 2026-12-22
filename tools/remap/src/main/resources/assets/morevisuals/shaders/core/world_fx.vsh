#version 330

// MoreVisuals world effects (ТЗ 08.13 «Частицы MV», 09, 10.9): one quad per particle, ring, ribbon or beam. The shape is
// drawn by the fragment shader from the quad's local coordinates — no textures, no vanilla particles.
// UV0 = local coordinates of the quad, Color = tint and opacity (straight alpha),
// UV1.x = kind (low 5 bits) | phase (high 10 bits, 0..1023 → 0..1), UV1.y = a, UV2 = (b, c); a, b, c are 0..32767 → 0..1.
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

out vec2 local;
out vec4 tint;
flat out int kind;
flat out float phase;
flat out vec3 params;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    local = UV0;
    tint = Color;
    kind = UV1.x & 31;
    phase = float((UV1.x >> 5) & 1023) / 1023.0;
    params = vec3(float(UV1.y), float(UV2.x), float(UV2.y)) / 32767.0;
}
