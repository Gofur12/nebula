#version 330

uniform sampler2D World;
uniform sampler2D Gui;

layout(std140) uniform Panel {
    vec4 Col0;
    vec4 Col1;
    vec4 Col2;
    vec4 Screen; // lebar, tinggi, panel terlihat
};

out vec4 fragColor;

void main() {
    vec2 screenUv = gl_FragCoord.xy / Screen.xy; // asal kiri bawah
    vec3 color = texture(World, screenUv).rgb;

    mat3 toPanel = mat3(Col0.xyz, Col1.xyz, Col2.xyz);
    vec3 q = toPanel * vec3(screenUv.x, 1.0 - screenUv.y, 1.0);
    if (Screen.z > 0.5 && q.z > 0.0) {
        vec2 uv = q.xy / q.z;
        if (all(greaterThanEqual(uv, vec2(0.0))) && all(lessThanEqual(uv, vec2(1.0)))) {
            vec4 gui = texture(Gui, vec2(uv.x, 1.0 - uv.y));
            color = gui.rgb + color * (1.0 - gui.a); // hasil GUI sudah premultiplied
        }
    }
    fragColor = vec4(color, 1.0);
}
