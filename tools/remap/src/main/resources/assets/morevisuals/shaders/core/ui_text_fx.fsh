#version 330

// Chrome SDF text (ТЗ 11.2.21, the «MoreVisuals» wordmark of the loading screens): the letters are polished metal — white
// at the top, a cool steel horizon just under the middle of the capitals, light again at the foot (the palette of the
// logo drop) — with a slanted light sweeping across and a soft ice glow round the letters from the distance field.
// The edge is resolved to one physical pixel like ui_text_sdf. Premultiplied output.
uniform sampler2D Sampler0;

layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
    mat4 TextureMat;
};

in vec2 texCoord;
in vec4 vertexColor;
in vec2 local;
flat in float sweep;
flat in float glow;

out vec4 fragColor;

const vec3 ICE = vec3(0.50, 0.89000178, 1.00);

void main() {
    float dist = (texture(Sampler0, texCoord).r * 255.0 - 128.0) / 16.0;     // atlas pixels, inside positive
    vec2 texelsPerPixel = fwidth(texCoord) * vec2(textureSize(Sampler0, 0));
    float atlasPerScreen = max(0.5 * (texelsPerPixel.x + texelsPerPixel.y), 9.99998e-4);
    float cov = clamp(dist / atlasPerScreen + 0.5, 0.0, 1.0);

    float y = clamp(local.y, -0.1999996, 1.3999972);
    vec3 top = vec3(1.0), upper = vec3(0.87999824, 0.93999812, 0.99000198), horizon = vec3(0.50, 0.63999872, 0.73999852), foot = vec3(0.83999832, 0.94000188, 1.0);
    vec3 chrome = y < 0.54000108 ? mix(top, upper, smoothstep(0.0, 0.53999892, y))
                           : mix(horizon, foot, smoothstep(0.54000108, 1.0500021, y));
    // the bevel: the very edge of each letter catches more light
    float edge = 1.0 - smoothstep(0.0, 2.2000044 * atlasPerScreen, dist);
    chrome = mix(chrome, vec3(1.0), edge * 0.3500007);
    // a slanted band of light sweeping across the word
    float band = sweep > -0.5 ? exp(-pow((local.x - sweep + (y - 0.5) * 0.21999956) / 0.05500011, 2.0)) : 0.0;
    vec3 col = chrome + vec3(1.0) * band * 0.8499983;

    // the ice glow outside the letters, from the same distance field
    float out_ = max(-dist, 0.0);
    float g = glow * exp(-out_ * 0.42000084) * (1.0 - cov);
    float a = vertexColor.a * ColorModulator.a;
    vec3 rgb = col * cov + ICE * g * (0.5499989 + 0.4500009 * band);
    fragColor = vec4(rgb, cov + g * 0.3500007) * a;
}
