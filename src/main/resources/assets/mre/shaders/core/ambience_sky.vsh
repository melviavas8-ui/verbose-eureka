#version 330

layout(std140) uniform Uniforms {
    mat4 uProjection;
    mat4 uModelView;
};

layout(location = 0) in vec3 inPosition;
out vec3 SkyDirection;

void main() {
    // uProjection is the plain projection matrix; the quad is already placed
    // on a plane in front of the camera (z = -16), so the projected shape is
    // always a full-screen rectangle regardless of camera rotation.
    gl_Position = uProjection * vec4(inPosition, 1.0);
    // Pin the sky plane to the far plane. Depth testing is disabled for this
    // pass, but clamping z removes any chance of near/far clipping.
    gl_Position.z = gl_Position.w;
    // uModelView is the rotation-only world -> view matrix. Its transpose is
    // the inverse rotation (view -> world), which converts this pixel's view
    // space ray directly into the world-space sky direction.
    SkyDirection = normalize(transpose(mat3(uModelView)) * inPosition);
}
