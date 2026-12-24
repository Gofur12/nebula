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

// Blur bentuk cakram (spiral) dari dunia di belakang kaca.
vec3 frosted(vec2 center) {
    vec2 px = 1.0 / Screen.xy;
    float radius = Screen.y * 0.018;
    vec3 sum = texture(World, center).rgb;
    for (int i = 1; i < 24; i++) {
        float a = float(i) * 2.39996;
        float d = sqrt(float(i) / 24.0) * radius;
        sum += texture(World, center + vec2(cos(a), sin(a)) * d * px).rgb;
    }
    return sum / 24.0;
}

void main() {
    vec2 screenUv = gl_FragCoord.xy / Screen.xy; // asal kiri bawah
    vec3 color = texture(World, screenUv).rgb;

    mat3 toPanel = mat3(Col0.xyz, Col1.xyz, Col2.xyz);
    vec3 q = toPanel * vec3(screenUv.x, 1.0 - screenUv.y, 1.0);

    // Ketebalan: lapisan di belakang panel digambar dulu sebagai sisi kaca.
    mat3 toBack = mat3(Back0.xyz, Back1.xyz, Back2.xyz);
    vec3 qb = toBack * vec3(screenUv.x, 1.0 - screenUv.y, 1.0);
    if (Screen.z > 0.5 && q.z > 0.0 && qb.z > 0.0) {
        float side = 0.0;
        for (int i = 1; i <= 8; i++) {
            side = max(side, alphaAt(mix(q.xy / q.z, qb.xy / qb.z, float(i) / 8.0)));
        }
        if (side > 0.3) {
            vec3 edge = Screen.w > 0.5 ? frosted(screenUv) * 0.75 + 0.18 : vec3(0.12, 0.10, 0.20);
            color = mix(color, edge, side * (1.0 - alphaAt(q.xy / q.z)));
        }
    }
    vec3 base = color;
    if (Screen.z > 0.5 && q.z > 0.0) {
        vec2 uv = q.xy / q.z;
        if (onPanel(uv)) {
            vec4 gui = layer(uv);
            float liquid = texture(GlassLayer, vec2(uv.x, 1.0 - uv.y)).a;
            vec3 behind = base;
            if (Screen.w > 0.5 && gui.a > 0.04 && liquid < 0.01) {
                // Arah tepi kaca dari perubahan alpha di sekitar piksel.
                vec2 e = vec2(9.0) / Screen.xy;
                vec2 n = vec2(alphaAt(uv + vec2(e.x, 0.0)) - alphaAt(uv - vec2(e.x, 0.0)),
                              alphaAt(uv + vec2(0.0, e.y)) - alphaAt(uv - vec2(0.0, e.y)));
                float rim = clamp(length(n) * 1.6, 0.0, 1.0);
                vec2 bend = vec2(-n.x, n.y) * 0.035; // pembiasan di tepi
                vec3 glass = vec3(
                    frosted(screenUv + bend * 1.12).r,
                    frosted(screenUv + bend).g,
                    frosted(screenUv + bend * 0.88).b);
                behind = glass * 1.06 + 0.04 + rim * 0.22;
                // Panel pekat dibuat sedikit tembus supaya kacanya terasa.
                if (gui.a > 0.55 && gui.a < 0.97) {
                    gui *= 0.82;
                }
            }
            color = gui.rgb + behind * (1.0 - gui.a); // hasil GUI sudah premultiplied
        }
    }
    if (isHud(vec2(screenUv.x, 1.0 - screenUv.y))) {
        vec4 hud = texture(Gui, screenUv);
        color = hud.rgb + color * (1.0 - hud.a);
    }
    fragColor = vec4(color, 1.0);
}
