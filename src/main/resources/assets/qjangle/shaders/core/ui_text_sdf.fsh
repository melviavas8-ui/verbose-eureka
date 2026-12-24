#version 330

// Decodes the atlas written by SdfAtlasBuilder: value = 128 + 16 * distance in atlas pixels, inside positive.
// The edge is resolved to exactly one physical pixel at any size, so text stays sharp on every screen and GUI scale.
uniform sampler2D Sampler0;

layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
    mat4 TextureMat;
};

in vec2 texCoord;
in vec4 vertexColor;

out vec4 fragColor;

void main() {
    float dist = (texture(Sampler0, texCoord).r * 255.0 - 128.0) / 16.0;
    vec2 texelsPerPixel = fwidth(texCoord) * vec2(textureSize(Sampler0, 0));
    float atlasPerScreen = max(0.5 * (texelsPerPixel.x + texelsPerPixel.y), 9.99998e-4);
    // small text gets a slightly heavier edge so thin stems do not wash out (stem darkening)
    float darken = clamp((atlasPerScreen - 1.5) * 0.0500001, 0.0, 0.2000004);
    float alpha = clamp(dist / atlasPerScreen + 0.5 + darken, 0.0, 1.0);
    if (alpha <= 0.0) {
        discard;
    }
    fragColor = vec4(vertexColor.rgb, vertexColor.a * alpha) * ColorModulator;
}
