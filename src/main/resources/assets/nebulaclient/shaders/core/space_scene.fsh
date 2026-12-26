#version 330

layout(std140) uniform Space {
    vec4 Screen; // lebar, tinggi, waktu, scene
    vec4 Anchor; // kaki pemain (x, y dari bawah), focal, senang
    vec4 Cam;    // posisi kamera
    vec4 Drone;  // posisi drone
};

out vec4 fragColor;

const vec3 SUN = normalize(vec3(-0.45, 0.8, 0.55));

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(41.3, 289.1))) * 43758.5453);
}

float sphere(vec3 ro, vec3 rd, vec3 c, float r) {
    vec3 oc = ro - c;
    float b = dot(oc, rd);
    float h = b * b - dot(oc, oc) + r * r;
    if (h < 0.0) return -1.0;
    return -b - sqrt(h);
}

float box(vec3 ro, vec3 rd, vec3 c, vec3 half_, out vec3 n) {
    vec3 m = 1.0 / rd;
    vec3 k = abs(m) * half_;
    vec3 t = -m * (ro - c);
    vec3 t1 = t - k, t2 = t + k;
    float near = max(max(t1.x, t1.y), t1.z);
    float far = min(min(t2.x, t2.y), t2.z);
    n = -sign(rd) * step(t1.yzx, t1) * step(t1.zxy, t1);
    return (near > far || far < 0.0) ? -1.0 : near;
}

// Kristal berbentuk oktahedron, dipotong dari 8 bidang.
float crystal(vec3 ro, vec3 rd, vec3 c, float w, float h, out vec3 n) {
    float near = -1e9, far = 1e9;
    vec3 o = ro - c;
    for (int i = 0; i < 8; i++) {
        vec3 s = vec3((i & 1) == 0 ? 1.0 : -1.0, (i & 2) == 0 ? 1.0 : -1.0, (i & 4) == 0 ? 1.0 : -1.0);
        vec3 p = s / vec3(w, h, w);
        float denom = dot(p, rd);
        float dist = 1.0 - dot(p, o);
        if (denom < 0.0) {
            float t = dist / denom;
            if (t > near) { near = t; n = normalize(p); }
        } else {
            far = min(far, dist / max(denom, 1e-6));
        }
    }
    return near > far ? -1.0 : near;
}

vec3 sky(vec3 rd, float time, int look) {
    vec3 low = look == 1 ? vec3(0.01, 0.09, 0.13) : look == 2 ? vec3(0.13, 0.05, 0.12) : vec3(0.08, 0.03, 0.17);
    vec3 col = mix(low, vec3(0.010, 0.006, 0.045), clamp(rd.y * 2.2 + 0.3, 0.0, 1.0));
    col += vec3(0.30, 0.08, 0.55) * pow(max(dot(rd, normalize(vec3(-0.3, 0.12, -1.0))), 0.0), 40.0) * 0.55;
    col += vec3(0.55, 0.10, 0.38) * pow(max(dot(rd, normalize(vec3(0.28, -0.04, -1.0))), 0.0), 55.0) * 0.40;
    if (look == 1) {
        float wave = 0.10 + 0.04 * sin(rd.x * 14.0 + time * 0.6) + 0.02 * sin(rd.x * 37.0 - time);
        float band = smoothstep(0.0, 0.015, rd.y - wave) * exp(-(rd.y - wave) * 16.0);
        col += mix(vec3(0.1, 0.9, 0.6), vec3(0.6, 0.35, 1.0), 0.5 + 0.5 * sin(rd.x * 9.0)) * band * 0.55;
    }
    // Bintang menempel di arah pandang, jadi ikut bergeser secara 3D.
    vec2 cell = floor(rd.xy * 260.0);
    float star = hash(cell);
    if (star > 0.988) {
        vec2 f = fract(rd.xy * 260.0) - 0.5;
        float tw = 0.6 + 0.4 * sin(time * 1.7 + star * 500.0);
        col += vec3(0.85, 0.8, 1.0) * smoothstep(0.34, 0.0, length(f)) * tw;
    }
    return col;
}

void main() {
    float time = Screen.z;
    int look = int(Screen.w + 0.5);
    vec3 ro = Cam.xyz;
    // Titik tengah diatur supaya titik (0,0,0) selalu jatuh tepat di kaki pemain.
    vec2 center = Anchor.xy + Anchor.z * ro.xy / ro.z;
    vec3 rd = normalize(vec3((gl_FragCoord.xy - center) / Anchor.z, -1.0));

    vec3 col = sky(rd, time, look);
    float best = 1e9;
    vec3 n;

    // Planet bercincin.
    vec3 planet = vec3(9.0, 4.2, -16.0);
    float t = sphere(ro, rd, planet, 2.1);
    if (t > 0.0) {
        best = t;
        vec3 p = ro + rd * t;
        vec3 pn = normalize(p - planet);
        float stripe = 0.5 + 0.5 * sin(pn.y * 17.0 + sin(pn.x * 5.0 + time * 0.1));
        col = mix(vec3(0.24, 0.12, 0.50), vec3(0.62, 0.40, 0.90), stripe) * (0.18 + 0.82 * max(dot(pn, SUN), 0.0));
        col += vec3(0.5, 0.3, 1.0) * pow(1.0 - max(dot(pn, -rd), 0.0), 3.0) * 0.6;
    }
    vec3 ringN = normalize(vec3(0.12, 1.0, 0.28));
    float ringT = dot(planet - ro, ringN) / dot(rd, ringN);
    if (ringT > 0.0 && ringT < best) {
        float d = length(ro + rd * ringT - planet);
        if (d > 2.7 && d < 3.9) col = mix(col, vec3(0.82, 0.68, 1.0), 0.35 + 0.3 * step(0.5, fract(d * 3.1)));
    }

    // Asteroid melayang.
    if (look == 2) {
        for (int i = 0; i < 6; i++) {
            float k = float(i);
            vec3 c = vec3(mod(k * 3.7 + time * (0.12 + 0.03 * k), 16.0) - 6.0,
                          0.4 + mod(k * 1.9, 3.4), -3.0 - mod(k * 2.3, 7.0));
            float a = sphere(ro, rd, c, 0.16 + 0.07 * mod(k, 3.0));
            if (a > 0.0 && a < best) {
                best = a;
                vec3 an = normalize(ro + rd * a - c);
                float rough = hash(floor(an.xy * 6.0) + k);
                col = vec3(0.26, 0.19, 0.31) * (0.2 + 0.8 * max(dot(an, SUN), 0.0)) * (0.7 + 0.5 * rough);
            }
        }
    }

    vec3 glowAt = vec3(1.35, 0.55, -0.55);

    // Dek observatorium: lempeng tebal dengan garis lantai dan lampu tepi.
    t = box(ro, rd, vec3(0.65, -0.17, 0.0), vec3(1.95, 0.17, 1.25), n);
    if (t > 0.0 && t < best) {
        best = t;
        vec3 p = ro + rd * t;
        vec3 base = vec3(0.13, 0.09, 0.25);
        float light = 0.45 + 0.55 * max(dot(n, SUN), 0.0);
        col = base * light;
        vec2 rel = abs(vec2(p.x - 0.65, p.z));
        if (n.y > 0.5) {
            vec2 grid = abs(fract(p.xz * 1.6) - 0.5);
            col += vec3(0.10, 0.07, 0.20) * step(0.47, max(grid.x, grid.y));
            float edge = max(rel.x - 1.83, rel.y - 1.13);
            col += mix(vec3(0.65, 0.4, 1.0), vec3(1.0, 0.4, 0.8), step(0.65, p.x)) * step(0.0, edge) * 0.75;
            // Bayangan lembut di bawah pemain.
            col *= 1.0 - 0.55 * smoothstep(0.55, 0.0, length(p.xz));
        } else {
            col += vec3(0.60, 0.32, 1.0) * smoothstep(0.03, 0.0, abs(p.y + 0.12)) * 0.9;
        }
        float near = length(p - glowAt);
        col += vec3(0.75, 0.30, 1.0) * (0.45 / (1.0 + near * near * 3.0));
    }

    // Lunas di bawah dek supaya terlihat melayang.
    t = crystal(ro, rd, vec3(0.65, -0.55, 0.0), 1.15, 0.7, n);
    if (t > 0.0 && t < best && (ro + rd * t).y < -0.34) {
        best = t;
        col = vec3(0.10, 0.06, 0.20) * (0.5 + max(dot(n, SUN), 0.0)) + vec3(0.25, 0.10, 0.45) * pow(1.0 + dot(n, rd), 3.0);
    }

    // Kristal energi.
    float flicker = 0.85 + 0.15 * sin(time * 7.3) * sin(time * 3.1);
    for (int i = 0; i < 3; i++) {
        vec3 c = i == 0 ? glowAt : i == 1 ? vec3(1.05, 0.25, -0.35) : vec3(1.68, 0.20, -0.4);
        vec2 size = i == 0 ? vec2(0.17, 0.55) : i == 1 ? vec2(0.11, 0.30) : vec2(0.10, 0.23);
        t = crystal(ro, rd, c, size.x, size.y, n);
        if (t > 0.0 && t < best) {
            best = t;
            vec3 tone = i == 2 ? vec3(1.0, 0.45, 0.85) : vec3(0.72, 0.45, 1.0);
            col = tone * (0.45 + 0.55 * max(dot(n, SUN), 0.0)) * flicker + pow(1.0 + dot(n, rd), 2.0) * 0.5;
        }
    }
    // Pendar kristal di udara.
    float miss = length(cross(glowAt - ro, rd));
    col += vec3(0.55, 0.20, 0.95) * flicker * 0.10 / (0.12 + miss * miss * 4.0) * step(length(glowAt - ro) - 0.6, best);

    // Drone teman.
    vec3 drone = Drone.xyz;
    t = sphere(ro, rd, drone, 0.17);
    if (t > 0.0 && t < best) {
        best = t;
        vec3 dn = normalize(ro + rd * t - drone);
        col = vec3(0.86, 0.83, 0.96) * (0.35 + 0.65 * max(dot(dn, SUN), 0.0));
        col += pow(max(dot(reflect(rd, dn), SUN), 0.0), 24.0);
        vec3 eye = mix(vec3(0.35, 0.9, 1.0), vec3(1.0, 0.45, 0.85), Anchor.w);
        if (dn.z > 0.55 && abs(dn.y - 0.05) < 0.34) {
            col = vec3(0.09, 0.05, 0.18);
            if (length(vec2(abs(dn.x) - 0.24, dn.y - 0.05)) < 0.11) col = eye;
        }
    }
    float halo = length(cross(drone - ro, rd));
    col += mix(vec3(0.2, 0.6, 0.9), vec3(0.9, 0.3, 0.7), Anchor.w) * 0.012 / (0.05 + halo * halo * 3.0)
            * step(length(drone - ro) - 0.2, best);

    fragColor = vec4(col, 1.0);
}
