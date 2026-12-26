#version 330

uniform sampler2D Video;
uniform sampler2D NextFrame;

layout(std140) uniform Blend {
    vec4 Factor;
};

in vec2 texCoord;
out vec4 fragColor;

void main() {
    // isi layar penuh tanpa gepeng (video 640x288), lalu balik sumbu Y
    float screen = abs(dFdy(texCoord.y)) / max(abs(dFdx(texCoord.x)), 1e-6);
    float video = 640.0 / 288.0;
    vec2 uv = texCoord - 0.5;
    if (screen > video) uv.y *= video / screen;
    else uv.x *= screen / video;
    uv += 0.5;
    vec2 at = vec2(uv.x, 1.0 - uv.y);
    fragColor = vec4(mix(texture(Video, at).rgb, texture(NextFrame, at).rgb, Factor.x), 1.0);
}
