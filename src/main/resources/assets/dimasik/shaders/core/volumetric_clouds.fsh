#version 330

#moj_import <dimasik:volumetric_clouds.glsl>

in vec2 TexCoord;
out vec4 fragColor;
uniform sampler2D CloudNoiseSampler;
vec3 cloudDrift;
vec2 cachedOrigin = vec2(-100000.0);
vec4 cachedFrames[4];
vec4 cachedShapes[4];
vec4 cachedCoverage;

float cloudNoise3D(vec3 p) {
    vec3 cell = floor(p);
    vec3 f = fract(p);
    f = f * f * f * (f * (f * 6.0 - 15.0) + 10.0);
    cell = mod(cell, 64.0);
    vec2 tile = vec2(mod(cell.z, 8.0), floor(cell.z / 8.0));
    vec2 uv = (tile * 66.0 + cell.xy + f.xy + 1.5) / 528.0;
    vec2 layers = textureLod(CloudNoiseSampler, uv, 0.0).rg;
    return mix(layers.r, layers.g, f.z);
}

vec3 cloudCellSeed(vec2 cell) {
    vec2 wrapped = mod(cell, 512.0);
    vec3 p = fract(vec3(wrapped.x, wrapped.y, wrapped.x) * vec3(0.1031, 0.1030, 0.0973));
    p += dot(p, p.yxz + 33.33);
    return fract((p.xxy + p.yzz) * p.zyx);
}

float cloudSoftUnion(float a, float b) {
    float h = clamp(0.5 + 0.5 * (a - b) / 0.22, 0.0, 1.0);
    return mix(b, a, h) + 0.22 * h * (1.0 - h);
}

float cloudLobe(vec2 offset, float h, vec2 radius, float center, float height) {
    vec3 q = vec3(offset / radius, (h - center) / height);
    return 1.0 - dot(q, q);
}

float cloudCumulusField(vec2 position, float h, out float emptyDistance) {
    vec2 origin = floor(position - 0.5);
    if (any(notEqual(origin, cachedOrigin))) {
        for (int index = 0; index < 4; index++) {
            vec2 cell = origin + vec2(index % 2, index / 2);
            vec3 seed = cloudCellSeed(cell);
            vec2 center = cell + 0.5 + (seed.xy - 0.5) * 0.8;
            vec2 axis = normalize(vec2(seed.y - 0.5, seed.x - 0.5) + vec2(0.01, 0.02));
            float radius = (0.27 + seed.x * 0.18) * (0.9 + Shape.z * 0.18);
            cachedFrames[index] = vec4(center, axis);
            cachedShapes[index] = vec4(radius, 1.0 / (0.65 + 0.35 * fract(seed.x + seed.y * 1.73)),
                    0.30 + seed.y * 0.03, 0.50 + seed.y * 0.09);
            cachedCoverage[index] = smoothstep(seed.z - 0.08, seed.z + 0.08, Shape.z);
        }
        cachedOrigin = origin;
    }
    float field = -1.0;
    emptyDistance = RenderInfo.z;
    for (int index = 0; index < 4; index++) {
        float presence = cachedCoverage[index];
        if (presence < 0.01) continue;
        vec4 frame = cachedFrames[index];
        vec4 shape = cachedShapes[index];
        vec2 delta = position - frame.xy;
        float radius = shape.x;
        float squared = dot(delta, delta);
        if (squared > radius * radius * 2.0) {
            emptyDistance = min(emptyDistance, (sqrt(squared) - radius * 1.41421356237) / Shape.x);
            continue;
        }
        emptyDistance = 0.0;
        vec2 axis = frame.zw;
        vec2 q = vec2(dot(delta, axis), dot(delta, vec2(-axis.y, axis.x))) / radius;
        float height = h * shape.y;
        float body = cloudLobe(q, height, vec2(1.12, 0.82), shape.z, 0.25);
        float crown = cloudLobe(q - vec2(-0.32, 0.07), height, vec2(0.67, 0.61), shape.w, 0.37);
        float shoulder = cloudLobe(q - vec2(0.40, -0.02), height, vec2(0.68, 0.72), 0.43, 0.30);
        float top = cloudLobe(q - vec2(0.03, -0.24), height, vec2(0.49, 0.51), 0.64, 0.30);
        float cluster = cloudSoftUnion(cloudSoftUnion(body, crown), cloudSoftUnion(shoulder, top));
        field = max(field, cluster - (1.0 - presence) * 0.85);
    }
    return field;
}

float cloudDensityAt(vec3 local, bool detailed, out float emptyDistance) {
    emptyDistance = 0.0;
    float h = (CameraPosition.y + local.y) / Shape.y;
    if (h <= 0.0 || h >= 1.0) return 0.0;
    vec3 p = vec3(CameraPosition.x + local.x * Shape.x + Wind.x, h,
                  CameraPosition.z + local.z * Shape.x + Wind.y);
    float field = cloudCumulusField(p.xz, h, emptyDistance);
    if (field < -0.08) return 0.0;
    vec3 detailPosition = vec3(p.x, h * 0.7, p.z);
    float billows = cloudNoise3D(detailPosition * 8.0 + cloudDrift + 17.0);
    float erosion = (1.0 - billows) * 0.7;
    if (detailed) {
        float fine = cloudNoise3D(detailPosition * 15.0 - cloudDrift + 41.0) * 0.65
                   + cloudNoise3D(detailPosition * 23.0 + cloudDrift * 1.5 + 73.0) * 0.35;
        erosion += (1.0 - fine) * 0.22;
    }
    float body = smoothstep(-0.04, 0.24, field - erosion);
    return body * smoothstep(0.025, 0.12, h) * (1.0 - smoothstep(0.88, 1.0, h));
}

float cloudDensityAt(vec3 local, bool detailed) {
    float emptyDistance;
    return cloudDensityAt(local, detailed, emptyDistance);
}

float cloudCellExit(vec3 position, vec3 ray) {
    vec2 p = CameraPosition.xz + position.xz * Shape.x + Wind.xy;
    vec2 edge = floor(p - 0.5) + 0.5 + step(vec2(0.0), ray.xz);
    vec2 distance = vec2(RenderInfo.z);
    if (abs(ray.x) > 0.00001) distance.x = (edge.x - p.x) / (ray.x * Shape.x);
    if (abs(ray.z) > 0.00001) distance.y = (edge.y - p.y) / (ray.z * Shape.x);
    return max(0.0, min(distance.x, distance.y));
}

void main() {
    fragColor = vec4(0.0);
    vec3 ray;
    float start;
    float finish;
    if (!cloudSegment(TexCoord, ray, start, finish)) return;
    cloudDrift = vec3(sin(Wind.z * 3.0), cos(Wind.z * 2.0), sin(Wind.z * 5.0 + 1.0)) * 0.16;
    float steps = RenderInfo.w;
    float jitter = fract(52.9829189 * fract(dot(floor(gl_FragCoord.xy), vec2(0.06711056, 0.00583715)))) - 0.5;
    vec3 sun = normalize(SunDirection.xyz);
    float facingSun = max(dot(ray, sun), 0.0);
    float silverLining = pow(facingSun, 12.0) * 0.22;
    vec3 accumulated = vec3(0.0);
    float transmission = 1.0;
    vec3 directLight = vec3(0.0);
    float shadowTravel = -4096.0;
    float shadowSpacing = Wind.w > 1.5 ? 10.0 : 18.0;
    float travel = start;
    for (int i = 0; i < 96; i++) {
        if (float(i) >= steps || travel >= finish || transmission < 0.012) break;
        float stride = max((finish - travel) / (steps - float(i)), clamp(3.5 + travel * 0.002, 4.0, 11.0));
        stride = min(stride, finish - travel);
        float sampleTravel = travel + (0.5 + jitter * 0.25) * stride;
        vec3 position = ray * sampleTravel;
        float emptyDistance;
        float density = cloudDensityAt(position, true, emptyDistance);
        density *= 1.0 - smoothstep(RenderInfo.z * 0.55, RenderInfo.z, sampleTravel);
        travel += stride;
        if (density < 0.002) {
            float skip = min(emptyDistance, cloudCellExit(position, ray));
            travel = max(travel, min(finish, sampleTravel + max(0.0, skip - 0.01)));
            continue;
        }
        if (sampleTravel - shadowTravel >= shadowSpacing) {
            float shadow = cloudDensityAt(position + sun * 22.0, false) * 42.0;
            if (Wind.w > 0.5) shadow += cloudDensityAt(position + sun * 68.0, false) * 68.0;
            else shadow *= 1.8;
            if (Wind.w > 1.5) shadow = shadow * 0.8 + cloudDensityAt(position + sun * 116.0, false) * 25.0;
            float opticalDepth = shadow * Shape.w;
            directLight = SunColor.rgb * (exp(-opticalDepth) * 0.72 + exp(-opticalDepth * 0.24) * 0.28);
            shadowTravel = sampleTravel;
        }
        float h = clamp((CameraPosition.y + position.y) / Shape.y, 0.0, 1.0);
        float powder = 1.0 - exp(-density * 4.0);
        vec3 ambient = AmbientColor.rgb * mix(0.64, 1.0, h);
        vec3 direct = directLight * (0.78 + powder * 0.22 + silverLining);
        vec3 color = vec3(1.0) - exp(-(ambient + direct) * 1.8);
        float opacity = 1.0 - exp(-density * Shape.w * stride);
        accumulated += transmission * opacity * color;
        transmission *= 1.0 - opacity;
    }
    fragColor = vec4(accumulated, 1.0 - transmission);
}
