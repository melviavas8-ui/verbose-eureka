#version 330

// «Сияние» (ui_aurora.fsh): the shape data of ui_glass (mvdp), the screen position for the blur pyramid behind the panel,
// and the time in seconds riding in Position.z (the GUI draws everything flat at z = 0, so z is free).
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
in vec3 Normal;

out vec2 localPos;
out vec2 screenUV;
out vec4 tint;
flat out vec3 shape;
flat out vec3 params;
flat out int flags;
flat out float time;

void main() {
    vec4 clip = ProjMat * ModelViewMat * vec4(Position.xy, 0.0, 1.0);
    gl_Position = clip;
    screenUV = clip.xy / clip.w * 0.5 + 0.5;
    localPos = UV0;
    tint = Color;
    shape = vec3(vec2(UV1) / 8.0, float(UV2.x) / 8.0);
    params = Normal;
    flags = UV2.y & 255;
    time = Position.z;
}
