#ifndef DIMASIK_DEPTH_TO_CLIP
#define DIMASIK_DEPTH_TO_CLIP(value) ((value) * 2.0 - 1.0)
#endif
layout(std140) uniform VolumetricClouds {
    mat4 InverseProjection;
    mat4 InverseView;
    vec4 CameraPosition;
    vec4 Shape;
    vec4 Wind;
    vec4 SunDirection;
    vec4 SunColor;
    vec4 AmbientColor;
    vec4 RenderInfo;
};

uniform sampler2D DepthSampler;

vec3 cloudViewPosition(vec2 uv, float depth) {
    vec4 p = InverseProjection * vec4(uv * 2.0 - 1.0, DIMASIK_DEPTH_TO_CLIP(max(depth, 0.000001)), 1.0);
    return p.xyz / max(p.w, 0.000001);
}

float cloudSurfaceDistance(vec2 uv) {
    float depth = texture(DepthSampler, uv).r;
    if (depth <= 0.000001) return RenderInfo.z;
    return min(length(cloudViewPosition(uv, depth)), RenderInfo.z);
}

bool cloudSegment(vec2 uv, out vec3 ray, out float start, out float finish, out float surface) {
    ray = normalize(mat3(InverseView) * cloudViewPosition(uv, 0.000001));
    start = 0.0;
    surface = cloudSurfaceDistance(uv);
    finish = surface;
    if (abs(ray.y) < 0.00001) {
        return CameraPosition.y >= 0.0 && CameraPosition.y <= Shape.y && finish > 0.01;
    }
    float a = -CameraPosition.y / ray.y;
    float b = (Shape.y - CameraPosition.y) / ray.y;
    start = max(0.0, min(a, b));
    finish = min(finish, max(a, b));
    return finish > start + 0.01;
}

bool cloudSegment(vec2 uv, out vec3 ray, out float start, out float finish) {
    float surface;
    return cloudSegment(uv, ray, start, finish, surface);
}
