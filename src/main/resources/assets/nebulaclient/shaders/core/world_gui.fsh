#version 330

uniform sampler2D World;
uniform sampler2D Gui;
uniform sampler2D GlassLayer;

layout(std140) uniform Panel {
    vec4 Col0;
    vec4 Col1;
    vec4 Col2;
    vec4 Screen; // lebar, tinggi, panel terlihat, liquid glass
    vec4 Back0;
    vec4 Back1;
    vec4 Back2;
    vec4 Hud; // setengah lebar HUD, tinggi HUD, setengah lebar panel, aktif
};

out vec4 fragColor;

bool inside(vec2 uv) {
    return all(greaterThanEqual(uv, vec2(0.0))) && all(lessThanEqual(uv, vec2(1.0)));
}

// uv dengan asal kiri atas
bool isHud(vec2 uv) {
    return Hud.w > 0.5 && abs(uv.x - 0.5) < Hud.x && uv.y > 1.0 - Hud.y;
}

// Bagian GUI yang boleh ditempel ke panel.
bool onPanel(vec2 uv) {
    return inside(uv) && !isHud(uv) && (Hud.w < 0.5 || abs(uv.x - 0.5) < Hud.z);
}

// GUI ditumpuk di atas lapisan liquid glass (keduanya premultiplied).
vec4 layer(vec2 uv) {
    vec4 top = texture(Gui, vec2(uv.x, 1.0 - uv.y));
    return top + texture(GlassLayer, vec2(uv.x, 1.0 - uv.y)) * (1.0 - top.a);
}

float alphaAt(vec2 uv) {
    return onPanel(uv) ? layer(uv).a : 0.0;
}

void main() {
    vec2 screenUv = gl_FragCoord.xy / Screen.xy; // asal kiri bawah
    vec3 color = texture(World, screenUv).rgb;

    mat3 toPanel = mat3(Col0.xyz, Col1.xyz, Col2.xyz);
    vec3 q = toPanel * vec3(screenUv.x, 1.0 - screenUv.y, 1.0);

    // Kedalaman 3D: bayangan, lalu sisi tebal di belakang muka panel. Tanpa blur.
    mat3 toBack = mat3(Back0.xyz, Back1.xyz, Back2.xyz);
    vec3 qb = toBack * vec3(screenUv.x, 1.0 - screenUv.y, 1.0);
    vec3 qs = toBack * vec3(screenUv.x - 0.008, 1.0 - screenUv.y - 0.028, 1.0);
    if (Screen.z > 0.5 && q.z > 0.0 && qb.z > 0.0 && qs.z > 0.0) {
        color *= 1.0 - 0.35 * smoothstep(0.3, 0.9, alphaAt(qs.xy / qs.z));
        float side = 0.0;
        float layerAt = 0.0;
        for (int i = 1; i <= 10; i++) {
            float k = float(i) / 10.0;
            if (alphaAt(mix(q.xy / q.z, qb.xy / qb.z, k)) > 0.5) {
                side = 1.0;
                layerAt = k;
                break;
            }
        }
        // Makin ke belakang makin gelap, seperti sisi lempengan kaca.
        color = mix(color, mix(vec3(0.62, 0.48, 0.95), vec3(0.14, 0.08, 0.28), layerAt), side);
    }

    vec3 base = color;
    if (Screen.z > 0.5 && q.z > 0.0) {
        vec2 uv = q.xy / q.z;
        if (onPanel(uv)) {
            vec4 gui = layer(uv);
            vec3 behind = base;
            color = gui.rgb + behind * (1.0 - gui.a); // hasil GUI sudah premultiplied
            // Garis cahaya di tepi atas panel.
            if (gui.a > 0.5 && alphaAt(uv - vec2(0.0, 4.0 / Screen.y)) < 0.5) {
                color += vec3(0.35, 0.30, 0.45);
            }
        }
    }
    if (isHud(vec2(screenUv.x, 1.0 - screenUv.y))) {
        vec4 hud = texture(Gui, screenUv);
        color = hud.rgb + color * (1.0 - hud.a);
    }
    fragColor = vec4(color, 1.0);
}
