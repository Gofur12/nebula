#version 330

// Outline 1 piksel: hanya piksel di LUAR siluet yang menempel langsung dengan siluet.
// Semua yang digambar ke target outline (badan + cosmetic) dianggap satu siluet.

uniform sampler2D InSampler;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

in vec2 texCoord;

out vec4 fragColor;

void main() {
    vec2 oneTexel = 1.0 / InSize;
    if (texture(InSampler, texCoord).a > 0.0) {
        fragColor = vec4(0.0);
        return;
    }

    vec4 left = texture(InSampler, texCoord - vec2(oneTexel.x, 0.0));
    vec4 right = texture(InSampler, texCoord + vec2(oneTexel.x, 0.0));
    vec4 up = texture(InSampler, texCoord - vec2(0.0, oneTexel.y));
    vec4 down = texture(InSampler, texCoord + vec2(0.0, oneTexel.y));
    float total = left.a + right.a + up.a + down.a;
    if (total <= 0.0) {
        fragColor = vec4(0.0);
        return;
    }

    vec3 color = (left.rgb * left.a + right.rgb * right.a + up.rgb * up.a + down.rgb * down.a) / total;
    fragColor = vec4(color, 0.9);
}
