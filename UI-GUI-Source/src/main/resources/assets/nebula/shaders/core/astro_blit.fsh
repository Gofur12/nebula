#version 330

// Memperbesar hasil astro.fsh yang digambar pada resolusi rendah.
uniform sampler2D Source;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    fragColor = texture(Source, texCoord);
}
