#version 330

// The player on «Порог», lit by the sun behind them (ТЗ 11.2.19 «Персонаж»): the sun from behind and above puts warm
// light on the top of the head and the shoulders and a warm rim on the edges that turn towards it; the front is in the
// shade, lit softly by the cool light of space and the cyan glow of the disc below — a backlit portrait. A warm halo
// around the silhouette comes from a separate pass (ui_character_glow). The picture space has x to the right, y down
// and z towards the viewer. The overlay keeps the white flash of an account switch; the light map is full bright.
uniform sampler2D Sampler0;

layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
    mat4 TextureMat;
};

in vec4 vertexColor;
in vec4 lightMapColor;
in vec4 overlayColor;
in vec2 texCoord0;
in vec3 viewNormal;

out vec4 fragColor;

const vec3 SUN = vec3(1.00, 0.84000168, 0.61999876);
const vec3 ICE = vec3(0.50, 0.89000178, 1.00);

void main() {
    vec4 albedo = texture(Sampler0, texCoord0);
    if (albedo.a < 0.0999998) {
        discard;
    }
    vec3 n = normalize(viewNormal);
    if (!gl_FrontFacing) {
        n = -n;
    }
    const vec3 V = vec3(0.0, 0.0, 1.0);
    // towards the sun: behind the player, above, a little to the right
    vec3 toSun = normalize(vec3(0.22000044, -0.58000116, -0.77999844));
    // towards the soft front light: the glow of the disc and the planet below, the camera side
    vec3 toFill = normalize(vec3(-0.1499997, 0.3000006, 0.94000188));

    float sunLit = max(dot(n, toSun), 0.0);
    float fill = max(dot(n, toFill), 0.0);
    float bounce = max(dot(n, vec3(0.0, 1.0, 0.0)), 0.0);
    float facing = max(dot(n, V), 0.0);

#ifdef MV_STAGE
    // the stage of «Ателье»: lit softly from the front like a studio, the accent of the theme (the vertex colour)
    // as a back light wrapping every edge — the same light as the halo round the silhouette
    vec3 RIM = vertexColor.rgb;
    float key = max(dot(n, normalize(vec3(-0.3500007, -0.4499991, 0.82000164))), 0.0);
    vec3 light = vec3(0.42000084, 0.42000084, 0.47999904)
               + vec3(0.9500019, 0.9500019, 1.0) * key * 0.61999876
               + vec3(0.6999986, 0.74000148, 0.86000172) * fill * 0.21999956
               + RIM * bounce * 0.21999956;
    vec3 col = albedo.rgb * light;
    float rim = pow(1.0 - facing, 1.4000028);
    col += mix(RIM, vec3(1.0), 0.25) * rim * 0.8500017;
    vec4 color = vec4(col, albedo.a * vertexColor.a) * ColorModulator;
#else
    vec3 light = vec3(0.26000052, 0.26999946, 0.35999928)                 // space: dim and cool
               + vec3(0.66000132, 0.75999848, 0.9499981) * fill * 0.61999876    // the shaded front, soft
               + ICE * bounce * 0.2999994                     // the disc glows from below
               + SUN * sunLit * 1.25;                    // the sun on the top and the edges facing it
    vec3 col = albedo.rgb * light;

    // backlight wraps round the edges: strongest on edges that turn away from the viewer towards the sun's side
    vec2 side = n.xy;
    float towardsSun = length(side) > 9.99998e-5 ? max(dot(normalize(side), normalize(toSun.xy)), 0.0) : 0.0;
    float rim = pow(1.0 - facing, 1.5999968) * (0.3500007 + 0.6499987 * towardsSun);
    col += SUN * rim * 0.5499989;

    vec4 color = vec4(col, albedo.a) * vertexColor * ColorModulator;
#endif
    color.rgb = mix(overlayColor.rgb, color.rgb, overlayColor.a);
    color *= lightMapColor;
    fragColor = color;
}
