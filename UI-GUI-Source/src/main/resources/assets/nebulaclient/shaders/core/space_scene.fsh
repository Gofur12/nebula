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

void addDrone(inout vec3 col, inout float best, vec3 ro, vec3 rd) {
    float t;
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
}

float noise2(vec2 p) {
    vec2 i = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + vec2(1, 0)), f.x), mix(hash(i + vec2(0, 1)), hash(i + vec2(1, 1)), f.x), f.y);
}
float fbm2(vec2 p) {
    float v = 0.0, a = 0.5;
    for (int i = 0; i < 4; i++) { v += a * noise2(p); p = p * 2.07 + 11.3; a *= 0.5; }
    return v;
}
vec3 starField(vec3 rd, float time, float amount) {
    vec2 q = rd.xy * 230.0;
    float h = hash(floor(q));
    if (h < 1.0 - amount) return vec3(0.0);
    return vec3(0.85, 0.85, 1.0) * smoothstep(0.4, 0.0, length(fract(q) - 0.5)) * (0.6 + 0.4 * sin(time * 1.7 + h * 700.0));
}
// balok bertekstur piksel ala blok Minecraft
void block(inout vec3 col, inout float best, vec3 ro, vec3 rd, vec3 c, vec3 h, vec3 tone, float glow) {
    vec3 n;
    float t = box(ro, rd, c, h, n);
    if (t <= 0.0 || t >= best) return;
    best = t;
    vec3 p = ro + rd * t - c;
    vec2 uv = abs(n.x) > 0.5 ? p.zy : abs(n.y) > 0.5 ? p.xz : p.xy;
    float grain = 0.78 + 0.44 * hash(floor(uv * 9.0 + 0.01) + floor(c.xz * 3.0));
    col = tone * grain * mix(0.3 + 0.75 * max(dot(n, SUN), 0.0), 1.0, glow);
}
void shard(inout vec3 col, inout float best, vec3 ro, vec3 rd, vec3 c, vec2 size, vec3 tone) {
    vec3 n;
    float t = crystal(ro, rd, c, size.x, size.y, n);
    if (t > 0.0 && t < best) {
        best = t;
        col = tone * (0.45 + 0.6 * max(dot(n, SUN), 0.0)) + pow(1.0 + dot(n, rd), 2.0) * 0.5;
    }
    float miss = length(cross(c - ro, rd));
    col += tone * 0.02 / (0.08 + miss * miss * 5.0) * step(length(c - ro) - 0.6, best);
}

// ---------- 4: Badai Nebula ----------
vec3 storm(vec3 ro, vec3 rd, float time, inout float best) {
    float beat = floor(time / 2.6), age = fract(time / 2.6) * 2.6;
    float flash = age < 0.5 ? (1.0 - age * 2.0) * (0.6 + 0.4 * sin(age * 60.0)) : 0.0;
    vec2 q = vec2(rd.x * 2.2 + time * 0.03, rd.y * 3.4);
    float c = fbm2(q * 1.4 + fbm2(q * 2.3 - time * 0.05) * 1.6);
    vec3 col = mix(vec3(0.02, 0.01, 0.06), vec3(0.22, 0.07, 0.40), smoothstep(0.35, 0.75, c));
    col += vec3(0.55, 0.12, 0.45) * smoothstep(0.55, 0.85, fbm2(q * 2.0 + 9.0)) * 0.6;
    col += starField(rd, time, 0.008) * (1.0 - smoothstep(0.35, 0.6, c));
    float bx = (hash(vec2(beat, 1.0)) - 0.5) * 1.1;
    float zig = bx + (noise2(vec2(rd.y * 22.0, beat)) - 0.5) * 0.14 + (noise2(vec2(rd.y * 70.0, beat)) - 0.5) * 0.04;
    col += vec3(0.75, 0.65, 1.0) * flash * (0.004 / (abs(rd.x - zig) + 0.003)) * step(-0.12, rd.y);
    col += vec3(0.35, 0.22, 0.70) * flash * exp(-abs(rd.x - bx) * 3.0) * smoothstep(0.3, 0.75, c);
    if (rd.y < -0.02) { // lautan awan di bawah pulau
        float t = (-5.0 - ro.y) / rd.y;
        vec3 p = ro + rd * t;
        float d = fbm2(p.xz * 0.16 + vec2(time * 0.08, 0.0));
        vec3 sea = mix(vec3(0.04, 0.02, 0.11), vec3(0.34, 0.16, 0.58), smoothstep(0.35, 0.75, d));
        sea += vec3(0.5, 0.4, 0.9) * flash * smoothstep(0.5, 0.8, d) * 0.6;
        col = mix(col, sea, smoothstep(-0.02, -0.14, rd.y));
    }
    vec3 rock = vec3(0.22, 0.16, 0.30);
    block(col, best, ro, rd, vec3(0.65, -0.14, 0.0), vec3(1.85, 0.14, 1.15), vec3(0.34, 0.20, 0.52), 0.0);
    block(col, best, ro, rd, vec3(0.55, -0.50, -0.05), vec3(1.40, 0.22, 0.90), rock, 0.0);
    block(col, best, ro, rd, vec3(0.75, -0.90, 0.0), vec3(0.90, 0.20, 0.60), rock * 0.8, 0.0);
    block(col, best, ro, rd, vec3(0.50, -1.25, 0.0), vec3(0.42, 0.18, 0.35), rock * 0.65, 0.0);
    for (int i = 0; i < 12; i++) {
        float k = float(i), a = k * 0.62 + time * 0.09;
        vec3 at = vec3(0.6 + cos(a) * (3.6 + mod(k, 3.0)), 0.6 + mod(k * 1.37, 3.0) + 0.15 * sin(time + k), -3.0 + sin(a) * 2.6);
        block(col, best, ro, rd, at, vec3(0.10 + 0.07 * mod(k, 3.0)), rock * 1.3, 0.0);
    }
    shard(col, best, ro, rd, vec3(1.45, 0.55, -0.6), vec2(0.17, 0.55), vec3(0.72, 0.42, 1.0));
    shard(col, best, ro, rd, vec3(1.85, 0.25, -0.35), vec2(0.10, 0.27), vec3(0.45, 0.65, 1.0));
    shard(col, best, ro, rd, vec3(-0.95, 0.22, -0.7), vec2(0.11, 0.30), vec3(1.0, 0.45, 0.85));
    return col * (1.0 + flash * 0.25);
}

// ---------- 5: Cyberspace ----------
vec3 cyber(vec3 ro, vec3 rd, float time, inout float best) {
    vec3 col = mix(vec3(0.22, 0.02, 0.28), vec3(0.01, 0.005, 0.05), clamp(rd.y * 3.0 + 0.15, 0.0, 1.0));
    col += starField(rd, time, 0.007) * step(0.06, rd.y);
    vec2 sun = vec2(rd.x - 0.16, rd.y - 0.09);
    float r = length(sun);
    float cut = step(0.32, fract(sun.y * 42.0 - time * 0.3)) + step(0.015, sun.y);
    col += vec3(1.0, 0.25, 0.55) * exp(-r * 9.0) * 0.45;
    if (r < 0.15 && cut > 0.5) col = mix(vec3(1.0, 0.18, 0.62), vec3(1.0, 0.85, 0.30), clamp(sun.y * 4.0 + 0.55, 0.0, 1.0));
    float ridge = 0.035 + 0.075 * fbm2(vec2(rd.x * 7.0, 3.0)) * smoothstep(0.05, 0.4, abs(rd.x - 0.16));
    if (rd.y < ridge) {
        col = vec3(0.05, 0.01, 0.11);
        col += vec3(0.2, 0.9, 1.0) * smoothstep(0.004, 0.0, ridge - rd.y) * 0.8;
    }
    if (rd.y < -0.005) { // lantai kisi neon
        float t = (-1.6 - ro.y) / rd.y;
        vec3 p = ro + rd * t;
        vec2 g = abs(fract(vec2(p.x, p.z - time * 1.4) * 0.6) - 0.5);
        float line = smoothstep(0.47 - t * 0.002, 0.5, max(g.x, g.y));
        float fade = exp(-t * 0.045);
        col = vec3(0.04, 0.005, 0.09) + mix(vec3(0.1, 0.85, 1.0), vec3(1.0, 0.2, 0.75), smoothstep(8.0, 30.0, t)) * line * fade;
    }
    for (int i = 0; i < 14; i++) { // gedung data di kiri dan kanan
        float k = float(i), side = mod(k, 2.0) < 0.5 ? -1.0 : 1.0;
        float z = -4.0 - floor(k / 2.0) * 3.2;
        float tall = 0.5 + 1.3 * hash(vec2(k, 8.0));
        vec3 c = vec3(0.6 + side * (5.2 + 2.6 * hash(vec2(k, 2.0))), -1.6 + tall, z);
        vec3 n;
        float t = box(ro, rd, c, vec3(0.6, tall, 0.6), n);
        if (t > 0.0 && t < best) {
            best = t;
            vec3 p = ro + rd * t - c;
            vec2 cell = floor(vec2(abs(n.x) > 0.5 ? p.z : p.x, p.y) * 5.0);
            float lit = step(0.84, hash(cell + k + floor(time * 0.5 + hash(cell))));
            col = vec3(0.07, 0.03, 0.17) + (side < 0.0 ? vec3(0.1, 0.8, 1.0) : vec3(1.0, 0.25, 0.75)) * lit * 0.75;
            col += vec3(0.5, 0.3, 1.0) * step(tall - 0.05, p.y);
        }
    }
    vec3 n;
    float t = box(ro, rd, vec3(0.65, -0.13, 0.0), vec3(1.85, 0.13, 1.15), n);
    if (t > 0.0 && t < best) { // panggung hologram
        best = t;
        vec3 p = ro + rd * t;
        col = vec3(0.05, 0.03, 0.14);
        if (n.y > 0.5) {
            float ring = abs(fract(length(p.xz) * 2.4 - time * 0.6) - 0.5);
            col += vec3(0.1, 0.55, 0.8) * smoothstep(0.42, 0.5, ring) * smoothstep(1.4, 0.2, length(p.xz));
            float edge = max(abs(p.x - 0.65) - 1.77, abs(p.z) - 1.07);
            col += vec3(0.2, 0.95, 1.0) * step(0.0, edge);
        } else {
            col += vec3(1.0, 0.2, 0.75) * step(abs(p.y + 0.13), 0.025);
        }
    }
    for (int i = 0; i < 5; i++) {
        float k = float(i);
        vec3 at = vec3(k < 2.5 ? -1.7 - k * 0.55 : 2.2 + (k - 3.0) * 0.8, 0.9 + mod(k * 0.83, 1.4) + 0.14 * sin(time * 1.3 + k * 2.0), -1.2 - mod(k, 3.0));
        block(col, best, ro, rd, at, vec3(0.12 + 0.03 * mod(k, 2.0)), mod(k, 2.0) < 0.5 ? vec3(0.2, 0.85, 1.0) : vec3(1.0, 0.3, 0.8), 0.8);
    }
    shard(col, best, ro, rd, vec3(1.6, 0.5, -0.5), vec2(0.15, 0.48), vec3(0.25, 0.9, 1.0));
    return col;
}

// ---------- 6: Pusaran Galaksi ----------
vec3 galaxy(vec3 ro, vec3 rd, float time, inout float best) {
    vec3 col = vec3(0.006, 0.004, 0.022) + vec3(0.10, 0.03, 0.22) * smoothstep(0.4, 0.8, fbm2(rd.xy * 3.0 + 5.0));
    col += starField(rd, time, 0.02);
    vec3 center = vec3(1.2, 0.5, -15.0);
    vec3 axis = normalize(vec3(-0.18, 0.86, 0.47));
    float t = dot(center - ro, axis) / dot(rd, axis);
    if (t > 0.0) {
        vec3 d = ro + rd * t - center;
        vec3 ax = normalize(cross(axis, vec3(0.0, 0.0, 1.0))), ay = cross(axis, ax);
        vec2 q = vec2(dot(d, ax), dot(d, ay));
        float r = length(q), a = atan(q.y, q.x);
        float arms = pow(0.5 + 0.5 * cos(a * 3.0 - log(r + 0.2) * 7.0 + time * 0.35), 2.0);
        float spin = a - time * 0.12 + log(r + 0.2) * 1.6;
        float clumps = fbm2(vec2(cos(spin), sin(spin)) * r * 1.3);
        float fade = exp(-r * 0.22);
        col += mix(vec3(0.20, 0.35, 1.0), vec3(0.95, 0.30, 0.80), clumps) * arms * fade * smoothstep(0.25, 0.7, clumps) * 2.0;
        col += vec3(0.8, 0.75, 1.0) * step(0.978, hash(floor(q * 16.0))) * arms * fade * 1.5;
        col += vec3(1.0, 0.85, 0.65) * exp(-r * 1.3) * 1.3;
        col = mix(col, vec3(0.0), smoothstep(0.55, 0.45, r));
        col += vec3(1.0, 0.8, 0.55) * exp(-pow((r - 0.58) * 9.0, 2.0));
    }
    // panggung bundar dengan cincin rune berputar
    float tt = (0.0 - ro.y) / rd.y;
    if (tt > 0.0 && tt < best) {
        vec3 p = ro + rd * tt;
        vec2 q = p.xz - vec2(0.45, 0.0);
        float r = length(q * vec2(0.8, 1.0));
        if (r < 1.35) {
            best = tt;
            float a = atan(q.y, q.x);
            col = vec3(0.07, 0.04, 0.17) * (1.0 - 0.5 * smoothstep(0.55, 0.0, length(p.xz)));
            col += vec3(0.75, 0.45, 1.0) * smoothstep(0.035, 0.0, abs(r - 1.31));
            col += vec3(0.35, 0.75, 1.0) * smoothstep(0.03, 0.0, abs(r - 0.95)) * step(0.4, fract(a * 3.82 + time * 0.3));
            col += vec3(1.0, 0.45, 0.85) * smoothstep(0.06, 0.0, abs(r - 0.68)) * step(0.55, hash(floor(vec2(a * 7.0 - time * 1.4, 1.0))));
        }
    }
    block(col, best, ro, rd, vec3(0.45, -0.20, 0.0), vec3(1.05, 0.18, 0.80), vec3(0.17, 0.10, 0.34), 0.0);
    shard(col, best, ro, rd, vec3(0.45, -0.95, 0.0), vec2(0.55, 0.60), vec3(0.34, 0.18, 0.66));
    for (int i = 0; i < 4; i++) { // planet kubus mengorbit
        float k = float(i), a = time * (0.10 + 0.025 * k) + k * 1.9;
        vec3 at = vec3(0.8 + cos(a) * (3.0 + k * 1.1), 1.1 + k * 0.55 + sin(a) * 0.35, -5.0 + sin(a) * 2.5);
        vec3 tone = i == 0 ? vec3(0.85, 0.38, 0.15) : i == 1 ? vec3(0.30, 0.60, 0.95) : i == 2 ? vec3(0.95, 0.83, 0.55) : vec3(0.40, 0.75, 0.30);
        block(col, best, ro, rd, at, vec3(0.20 + 0.07 * k), tone, 0.0);
    }
    for (int i = 0; i < 12; i++) {
        float k = float(i), a = time * 0.22 + k * 0.5236;
        vec3 at = vec3(0.45 + cos(a) * 2.45, -0.25 + 0.12 * sin(a * 3.0), sin(a) * 1.5);
        block(col, best, ro, rd, at, vec3(0.045 + 0.02 * mod(k, 3.0)), vec3(0.55, 0.45, 0.75), 0.0);
    }
    shard(col, best, ro, rd, vec3(1.5, 0.55, -0.45), vec2(0.13, 0.42), vec3(0.75, 0.50, 1.0));
    return col;
}

void main() {
    float time = Screen.z;
    int look = int(Screen.w + 0.5);
    vec3 ro = Cam.xyz;
    // Titik tengah diatur supaya titik (0,0,0) selalu jatuh tepat di kaki pemain.
    vec2 center = Anchor.xy + Anchor.z * ro.xy / ro.z;
    vec3 rd = normalize(vec3((gl_FragCoord.xy - center) / Anchor.z, -1.0));

    float best = 1e9;
    if (look >= 4) {
        vec3 world = look == 4 ? storm(ro, rd, time, best) : look == 5 ? cyber(ro, rd, time, best) : galaxy(ro, rd, time, best);
        addDrone(world, best, ro, rd);
        fragColor = vec4(world, 1.0);
        return;
    }
    vec3 col = sky(rd, time, look);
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

    addDrone(col, best, ro, rd);

    fragColor = vec4(col, 1.0);
}
