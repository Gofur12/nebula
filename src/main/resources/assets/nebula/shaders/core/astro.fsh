#version 330

// Astronot Nebula: pakai perlengkapan, tersedot lubang hitam, terbang, mendarat, robekan dimensi.
// Semua koreografi ada di sini; Java hanya mengirim mode dan waktu.
uniform sampler2D Skin;
uniform sampler2D Shot;

layout(std140) uniform Astro {
    vec4 Screen; // lebar, tinggi, waktu adegan, waktu nyata
    vec4 Mode;   // mode, lengan slim, ada tangkapan layar, detik sejak bersorak
    vec4 Rect;   // kaki x, kaki y (dari bawah), tinggi karakter (px), arah hadap
    vec4 CamR;   // kamera dunia: kanan, tan setengah fov x
    vec4 CamU;   // atas, tan setengah fov y
    vec4 CamF;   // depan
    vec4 Feet;   // kaki relatif kamera (blok), arah badan
};

out vec4 fragColor;

#define PI 3.14159265

float hash(vec2 p) {
    vec3 q = fract(vec3(p.xyx) * 0.1031);
    q += dot(q, q.yzx + 33.33);
    return fract((q.x + q.y) * q.z);
}
float noise(vec2 p) {
    vec2 i = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + vec2(1, 0)), f.x), mix(hash(i + vec2(0, 1)), hash(i + vec2(1, 1)), f.x), f.y);
}
float fbm(vec2 p) {
    float v = 0.0, a = 0.5;
    for (int i = 0; i < 3; i++) { v += a * noise(p); p = p * 2.03 + 17.1; a *= 0.55; }
    return v;
}
float ss(float a, float b, float x) { float t = clamp((x - a) / (b - a), 0.0, 1.0); return t * t * (3.0 - 2.0 * t); }
mat2 rot(float a) { float c = cos(a), s = sin(a); return mat2(c, s, -s, c); }
mat3 rx(float a) { float c = cos(a), s = sin(a); return mat3(1, 0, 0, 0, c, s, 0, -s, c); }
mat3 ry(float a) { float c = cos(a), s = sin(a); return mat3(c, 0, -s, 0, 1, 0, s, 0, c); }
mat3 rz(float a) { float c = cos(a), s = sin(a); return mat3(c, s, 0, -s, c, 0, 0, 0, 1); }

// ====================== karakter ======================
struct Pose {
    vec3 pos;            // pusat badan (tengah torso), satuan piksel model
    mat3 basis;          // orientasi badan
    vec2 head;           // angguk, toleh
    vec4 armL, armR;     // ayun depan, rentang samping, siku, 0
    vec3 legL, legR;     // ayun depan, rentang samping, lutut
    float helmet, jet, thrust, panic;
};
struct Hit { float t; vec3 col; vec3 n; float spec; float glow; };

// kotak di ruang lokal; o dan d sudah ditransformasikan
float slab(vec3 o, vec3 d, vec3 h, out vec3 n) {
    vec3 m = 1.0 / d;
    vec3 t1 = (-h - o) * m, t2 = (h - o) * m;
    vec3 lo = min(t1, t2), hi = max(t1, t2);
    float near = max(max(lo.x, lo.y), lo.z), far = min(min(hi.x, hi.y), hi.z);
    n = -sign(d) * step(lo.yzx, lo) * step(lo.zxy, lo);
    return (near > far || near < 0.0) ? -1.0 : near;
}
// tata letak UV skin Minecraft; q dalam piksel, pusat kotak penuh anggota tubuh
vec4 skinAt(vec3 q, vec3 n, vec2 uv0, vec3 size) {
    float w = size.x, h = size.y, d = size.z;
    float v = clamp(h * 0.5 - q.y, 0.01, h - 0.01);
    float x = clamp(q.x + w * 0.5, 0.01, w - 0.01), z = clamp(q.z + d * 0.5, 0.01, d - 0.01);
    vec2 uv;
    if (abs(n.z) > 0.5) uv = n.z > 0.0 ? vec2(d + x, d + v) : vec2(2.0 * d + w + (w - x), d + v);
    else if (abs(n.x) > 0.5) uv = n.x < 0.0 ? vec2(z, d + v) : vec2(d + w + (d - z), d + v);
    else uv = n.y > 0.0 ? vec2(d + x, z) : vec2(d + w + x, d - z);
    return texelFetch(Skin, ivec2(uv0 + uv), 0);
}
// satu ruas tubuh: m orientasi ruas, c pusat ruas, half setengah ukuran,
// off = posisi pusat ruas relatif pusat anggota penuh (untuk UV)
void part(inout Hit hit, vec3 ro, vec3 rd, mat3 m, vec3 c, vec3 half_, float off, vec2 uv0, vec2 uv1, vec3 full) {
    vec3 o = (ro - c) * m, d = rd * m, n;
    float t = slab(o, d, half_ + vec3(0.35), n);
    if (t > 0.0 && t < hit.t) { // lapisan luar skin
        vec4 s = skinAt(o + d * t + vec3(0, off, 0), n, uv1, full);
        if (s.a > 0.5) { hit.t = t; hit.col = s.rgb; hit.n = m * n; hit.spec = 0.06; hit.glow = 0.0; return; }
    }
    t = slab(o, d, half_, n);
    if (t > 0.0 && t < hit.t) {
        vec3 q = o + d * t + vec3(0, off, 0);
        hit.t = t; hit.col = skinAt(q, n, uv0, full).rgb; hit.n = m * n; hit.spec = 0.06; hit.glow = 0.0;
    }
}
// anggota tubuh dua ruas (bahu-siku atau pinggul-lutut)
void limb(inout Hit hit, vec3 ro, vec3 rd, vec3 joint, mat3 upper, float bend, float wide, vec2 uv0, vec2 uv1) {
    vec3 full = vec3(wide, 12.0, 4.0), half_ = vec3(wide * 0.5, 3.05, 2.0);
    part(hit, ro, rd, upper, joint + upper * vec3(0, -3.0, 0), half_, 3.0, uv0, uv1, full);
    vec3 knee = joint + upper * vec3(0, -6.0, 0);
    mat3 lower = upper * rx(bend);
    part(hit, ro, rd, lower, knee + lower * vec3(0, -3.0, 0), half_ * 0.995, -3.0, uv0, uv1, full);
}

// helm dan jetpack disusun dari kotak, sama seperti model Minecraft
vec3 matColor(float m) {
    if (m < 1.5) return vec3(0.86, 0.85, 0.93);
    if (m < 2.5) return vec3(0.44, 0.24, 0.78);
    if (m < 3.5) return vec3(0.35, 0.95, 1.0);
    if (m < 4.5) return vec3(0.17, 0.14, 0.26);
    return vec3(1.0, 0.38, 0.75);
}
void vox(inout Hit hit, vec3 o, vec3 d, vec3 c, vec3 h, float m) {
    vec3 n;
    float t = slab(o - c, d, h, n);
    if (t <= 0.0 || t >= hit.t) return;
    vec3 q = o + d * t - n * 0.05;
    hit.t = t; hit.n = n;
    hit.glow = (m > 2.5 && m < 3.5) || m > 4.5 ? 1.0 : 0.0;
    hit.spec = m > 3.5 ? 0.15 : 0.35;
    // butiran piksel 1x1 seperti tekstur blok
    hit.col = matColor(m) * (hit.glow > 0.0 ? 1.0 : 0.88 + 0.16 * hash(floor(q.xy) + floor(q.z) * 7.13));
}
bool near_(vec3 o, vec3 d, float radius) {
    float b = dot(o, d);
    return b * b - dot(o, o) + radius * radius >= 0.0;
}
void packGear(inout Hit hit, vec3 o, vec3 d, float jet) {
    if (jet <= 0.0 || !near_(o, d, 26.0)) return;
    vec3 q = o + vec3(0, 0, (1.0 - jet) * 22.0);
    vox(hit, q, d, vec3(0, 0.3, -3.4), vec3(2.2, 4.4, 1.3), 1.0);
    vox(hit, q, d, vec3(0, 1.2, -4.8), vec3(0.5, 2.0, 0.2), 3.0);
    for (float x = -1.0; x <= 1.0; x += 2.0) {
        vox(hit, q, d, vec3(3.4 * x, 0.2, -3.9), vec3(1.5, 4.4, 1.5), 1.0);
        vox(hit, q, d, vec3(3.4 * x, 3.0, -3.9), vec3(1.65, 0.5, 1.65), 2.0);
        vox(hit, q, d, vec3(3.4 * x, -2.6, -3.9), vec3(1.65, 0.5, 1.65), 2.0);
        vox(hit, q, d, vec3(3.4 * x, 5.1, -3.9), vec3(1.0, 0.5, 1.0), 2.0);
        vox(hit, q, d, vec3(3.4 * x, -4.8, -3.9), vec3(1.0, 0.6, 1.0), 4.0);
        vox(hit, q, d, vec3(3.4 * x, -5.9, -3.9), vec3(1.45, 0.5, 1.45), 4.0);
        vox(hit, q, d, vec3(5.4 * x, -1.6, -4.2), vec3(0.5, 1.7, 0.9), 2.0);
        vox(hit, q, d, vec3(6.3 * x, -2.6, -4.2), vec3(0.45, 1.1, 0.7), 2.0);
    }
    if (jet <= 0.92) return;
    for (float x = -1.0; x <= 1.0; x += 2.0) {
        vox(hit, o, d, vec3(2.5 * x, 1.6, 2.45), vec3(0.6, 4.6, 0.2), 4.0);
        vox(hit, o, d, vec3(2.5 * x, 6.35, 0.0), vec3(0.6, 0.25, 2.5), 4.0);
    }
    vox(hit, o, d, vec3(0, -3.6, 0), vec3(4.45, 0.8, 2.55), 4.0);
    vox(hit, o, d, vec3(0, 1.6, 2.65), vec3(1.6, 1.2, 0.4), 1.0);
    vox(hit, o, d, vec3(-0.7, 1.9, 3.1), vec3(0.3, 0.25, 0.1), 5.0);
    vox(hit, o, d, vec3(0.7, 1.9, 3.1), vec3(0.3, 0.25, 0.1), 3.0);
    vox(hit, o, d, vec3(0, 1.0, 3.1), vec3(1.0, 0.25, 0.1), 3.0);
}
void helmetGear(inout Hit hit, vec3 o, vec3 d, float helmet) {
    if (helmet <= 0.0) return;
    o.y -= (1.0 - helmet) * 15.0;
    if (!near_(o, d, 12.0)) return;
    vox(hit, o, d, vec3(0, 5.0, 0), vec3(5.6, 0.6, 5.6), 1.0);   // atap
    vox(hit, o, d, vec3(0, 0.0, -5.0), vec3(5.6, 4.4, 0.6), 1.0); // belakang
    vox(hit, o, d, vec3(0, 3.9, 5.0), vec3(4.4, 0.5, 0.6), 2.0);  // bingkai kaca
    vox(hit, o, d, vec3(0, -3.7, 5.0), vec3(4.4, 0.7, 0.6), 2.0);
    for (float x = -1.0; x <= 1.0; x += 2.0) {
        vox(hit, o, d, vec3(5.0 * x, 0.0, 0.0), vec3(0.6, 4.4, 4.4), 1.0);
        vox(hit, o, d, vec3(5.0 * x, 0.0, 5.0), vec3(0.6, 4.4, 0.6), 2.0);
        vox(hit, o, d, vec3(1.6 * x, 5.75, 0.0), vec3(0.5, 0.15, 5.7), 2.0);
        vox(hit, o, d, vec3(6.2 * x, -0.5, -0.4), vec3(0.6, 1.8, 1.8), 4.0);
        vox(hit, o, d, vec3(6.9 * x, -0.5, -0.4), vec3(0.12, 0.8, 0.8), 3.0);
    }
    vox(hit, o, d, vec3(4.0, 7.2, -2.0), vec3(0.3, 1.6, 0.3), 4.0);
    vox(hit, o, d, vec3(4.0, 9.2, -2.0), vec3(0.65), 5.0);
    if (helmet > 0.55) {
        vox(hit, o, d, vec3(0, -4.9, 0), vec3(5.8, 0.55, 5.8), 2.0); // kerah
        for (float x = -1.0; x <= 1.0; x += 1.0) vox(hit, o, d, vec3(2.8 * x, -4.9, 5.85), vec3(0.6, 0.3, 0.1), 3.0);
    }
}

// ekspresi panik di wajah
void panicFace(inout vec3 col, vec3 q, float amount) {
    vec2 f = q.xy;
    vec2 e = vec2(abs(f.x) - 1.9, f.y + 0.35);
    float eye = 1.0 - ss(0.85, 1.05, length(e * vec2(1.0, 0.82)));
    col = mix(col, vec3(0.97), eye * amount);
    col = mix(col, vec3(0.05, 0.02, 0.08), (1.0 - ss(0.28, 0.42, length(e))) * amount);
    float brow = 1.0 - ss(0.14, 0.24, abs(f.y - 1.15 - (1.9 - abs(f.x)) * 0.38));
    col = mix(col, vec3(0.16, 0.07, 0.08), brow * step(0.9, abs(f.x)) * step(abs(f.x), 2.9) * amount);
    float mouth = 1.0 - ss(0.9, 1.08, length((f - vec2(0, -2.55)) * vec2(0.85, 1.15)));
    col = mix(col, mix(vec3(0.13, 0.01, 0.04), vec3(0.85, 0.25, 0.32), step(f.y, -2.95)), mouth * amount);
    vec2 sw = f - vec2(3.2, 1.2);
    float drop = 1.0 - ss(0.34, 0.46, length(vec2(sw.x, sw.y * (sw.y > 0.0 ? 0.55 : 1.0))));
    col = mix(col, vec3(0.55, 0.88, 1.0), drop * amount);
}

// gambar karakter; kembalikan warna + alpha
vec4 astronaut(vec3 ro, vec3 rd, Pose P, vec3 keyDir, vec3 keyCol, vec3 rimCol) {
    mat3 B = P.basis;
    vec3 o = (ro - P.pos) * B, d = rd * B; // ruang badan, torso di pusat
    float reach_ = P.thrust > 1.2 ? 56.0 : 32.0;
    float b = dot(o, d), disc = b * b - dot(o, o) + reach_ * reach_;
    vec4 out_ = vec4(0.0);
    if (disc < 0.0) return out_;
    Hit hit = Hit(1e5, vec3(0), vec3(0), 0.0, 0.0);
    float arm = Mode.y > 0.5 ? 3.0 : 4.0;
    part(hit, o, d, mat3(1.0), vec3(0), vec3(4, 6, 2), 0.0, vec2(16, 16), vec2(16, 32), vec3(8, 12, 4));
    mat3 hm = ry(P.head.y) * rx(P.head.x);
    vec3 neck = vec3(0, 6, 0), hc = neck + hm * vec3(0, 4, 0);
    float before = hit.t;
    part(hit, o, d, hm, hc, vec3(4), 0.0, vec2(0, 0), vec2(32, 0), vec3(8));
    if (hit.t < before && P.panic > 0.0) {
        vec3 q = (o + d * hit.t - hc) * hm;
        if (q.z > 3.9) panicFace(hit.col, q, P.panic);
    }
    mat3 aL = rz(P.armL.y) * rx(-P.armL.x), aR = rz(-P.armR.y) * rx(-P.armR.x);
    limb(hit, o, d, vec3(4.0 + arm * 0.5, 4.5, 0), aL, -P.armL.z, arm, vec2(32, 48), vec2(48, 48));
    limb(hit, o, d, vec3(-4.0 - arm * 0.5, 4.5, 0), aR, -P.armR.z, arm, vec2(40, 16), vec2(40, 32));
    mat3 lL = rz(P.legL.y) * rx(-P.legL.x), lR = rz(-P.legR.y) * rx(-P.legR.x);
    limb(hit, o, d, vec3(2.0, -6.0, 0), lL, P.legL.z, 4.0, vec2(16, 48), vec2(0, 48));
    limb(hit, o, d, vec3(-2.0, -6.0, 0), lR, P.legR.z, 4.0, vec2(0, 16), vec2(0, 32));
    packGear(hit, o, d, P.jet);
    float beforeHelmet = hit.t;
    helmetGear(hit, (o - hc) * hm, d * hm, P.helmet);
    if (hit.t < beforeHelmet) hit.n = hm * hit.n;

    if (hit.t < 1e4) {
        vec3 n = normalize(B * hit.n);
        float key = max(dot(n, keyDir), 0.0);
        vec3 c = hit.col * (vec3(0.34, 0.30, 0.46) + keyCol * key * 0.85);
        c += keyCol * pow(max(dot(reflect(rd, n), keyDir), 0.0), 24.0) * hit.spec;
        c += rimCol * pow(1.0 - max(dot(n, -rd), 0.0), 3.0) * 0.75;
        c = mix(c, hit.col * 1.25, hit.glow);
        out_ = vec4(c, 1.0);
    }
    // kaca visor: satu bidang datar di dalam bingkai
    if (P.helmet > 0.0) {
        vec3 vo = (o - hc) * hm - vec3(0, (1.0 - P.helmet) * 15.0, 0), vd = d * hm;
        if (vd.z < -0.02) {
            float t = (5.2 - vo.z) / vd.z;
            vec3 p = vo + vd * t;
            if (t > 0.0 && t < hit.t && abs(p.x) < 4.4 && p.y > -3.0 && p.y < 3.4) {
                vec2 px = floor(p.xy * 1.5) / 1.5;
                float streak = step(abs(px.x + px.y - 2.6), 0.4) * 0.4 + step(abs(px.x + px.y - 1.0), 0.2) * 0.25;
                float a = 0.13 + streak;
                vec3 glass = mix(vec3(0.45, 0.20, 0.85), vec3(0.45, 0.90, 1.0), ss(-3.0, 3.4, p.y)) + vec3(streak);
                out_.rgb = out_.a > 0.0 ? mix(out_.rgb, glass, a) : glass;
                out_.a = out_.a + a * (1.0 - out_.a);
            }
        }
    }
    // semburan jetpack
    if (P.thrust > 0.15 && P.jet > 0.9) {
        for (int side = -1; side <= 1; side += 2) {
            vec3 a = vec3(float(side) * 3.4, -6.4, -3.9), axis = vec3(0, -1, 0);
            float len = 17.0 * P.thrust * (0.85 + 0.3 * noise(vec2(Screen.w * 23.0, float(side))));
            vec3 w0 = o - a;
            float da = dot(d, axis), e0 = dot(d, w0), f0 = dot(axis, w0);
            float sc = clamp((f0 - da * e0) / max(1.0 - da * da, 1e-3), 0.0, len);
            float tc = max(da * sc - e0, 0.0);
            if (tc > hit.t) continue;
            float dist = length(o + d * tc - a - axis * sc);
            float k = sc / max(len, 1e-3);
            float step_ = floor(k * 7.0) / 7.0; // warna bertingkat ala piksel
            float r = mix(1.25, 2.3, sin(k * PI)) * (1.0 - k * 0.55);
            float flick = 0.7 + 0.6 * noise(vec2(sc * 0.8 - Screen.w * 30.0, float(side) * 3.0));
            float glow = exp(-dist * dist / (r * r)) * (1.0 - k) * flick;
            float core = exp(-dist * dist / (r * r * 0.18)) * (1.0 - k);
            float halo = exp(-dist / (r * 2.4)) * (1.0 - k) * 0.35 * clamp(P.thrust, 0.0, 1.0) * ss(11.0, 5.0, dist);
            vec3 fc = mix(vec3(0.45, 0.90, 1.0), vec3(0.62, 0.22, 1.0), ss(0.1, 0.75, step_));
            vec3 add = fc * (glow * 1.25 + halo) + vec3(1.0) * core;
            float a2 = clamp(glow + core + halo, 0.0, 1.0);
            out_.rgb = out_.rgb * out_.a + add;
            out_.a = max(out_.a, a2);
            out_.rgb /= max(out_.a, 1e-3);
        }
    }
    return out_;
}

Pose idlePose(float t) {
    Pose P;
    P.pos = vec3(0); P.basis = mat3(1.0);
    float br = sin(t * 1.7);
    P.head = vec2(0.03 * sin(t * 0.9), 0.14 * sin(t * 0.55));
    P.armL = vec4(0.04 * br, 0.07 + 0.02 * br, 0.18, 0);
    P.armR = vec4(-0.04 * br, 0.07 + 0.02 * br, 0.18, 0);
    P.legL = vec3(0, 0.03, 0.02); P.legR = vec3(0, 0.03, 0.02);
    P.helmet = 1.0; P.jet = 1.0; P.thrust = 0.0; P.panic = 0.0;
    return P;
}

// ====================== latar ======================
vec3 nebula(vec2 p) {
    vec2 w = vec2(fbm(p * 1.6 + 3.0), fbm(p * 1.6 + 9.0));
    float n = fbm(p * 2.0 + w * 1.8), m = fbm(p * 3.3 - w * 1.3 + 21.0);
    vec3 col = vec3(0.008, 0.006, 0.028);
    col += vec3(0.15, 0.03, 0.34) * ss(0.36, 0.80, n);
    col += vec3(0.33, 0.04, 0.24) * ss(0.52, 0.82, m);
    col += vec3(0.02, 0.09, 0.30) * ss(0.45, 0.78, fbm(p * 1.3 + 40.0));
    for (int i = 0; i < 2; i++) {
        vec2 g = p * (55.0 + 60.0 * float(i));
        vec2 c = floor(g);
        float h = hash(c + float(i) * 31.0);
        if (h > 0.93) col += vec3(0.85, 0.85, 1.0) * ss(0.32, 0.0, length(fract(g) - 0.3 - 0.4 * hash(c + 5.0))) * (h - 0.93) * 11.0;
    }
    return col;
}
// lubang hitam: pelensaan, piringan depan, busur piringan belakang, cincin foton
vec3 blackHole(vec2 p, vec2 c, float R, float t) {
    vec2 q = p - c;
    float r = length(q) + 1e-4;
    vec2 lens = c + q * (1.0 - 2.6 * R * R / (r * r + R * R * 0.4));
    lens = c + rot(R * R * 2.2 / (r * r + R * R)) * (lens - c);
    vec3 col = nebula(lens);
    if (R < 0.001) return col;
    col *= mix(1.0, ss(0.9, 3.2, r / R), 0.45);
    vec2 d = rot(-0.14) * q;
    float a = atan(d.y, d.x);
    // busur cahaya piringan belakang yang dibelokkan ke atas dan bawah
    float er = r / R;
    float arc = ss(1.02, 1.12, er) * (1.0 - ss(1.35, 2.15, er)) * (d.y > 0.0 ? 1.0 : 0.45);
    float tex = 0.35 + 1.4 * noise(vec2(er * 26.0, a * 2.0 - t * 2.2)) * noise(vec2(er * 9.0, a * 5.0 - t * 3.1));
    float beam = 1.0 - 0.55 * cos(a);
    vec3 hot = mix(vec3(1.0, 0.95, 0.86), vec3(0.96, 0.46, 0.10), ss(1.05, 1.9, er));
    col += hot * arc * tex * (0.45 + 0.55 * beam);
    col = mix(vec3(0.0), col, ss(R * 0.97, R * 1.01, r));
    col += vec3(1.0, 0.86, 0.66) * exp(-pow((r - R * 1.035) / (R * 0.022), 2.0)) * 1.15;
    // piringan depan
    vec2 e = vec2(d.x, d.y / 0.16);
    float fr = length(e) / R, fa = atan(e.y, e.x);
    float lanes = 0.3 + 1.7 * noise(vec2(fr * 15.0, fa * 2.0 - t * 2.6)) * noise(vec2(fr * 43.0, fa * 4.0 - t * 4.4));
    float band = ss(1.05, 1.35, fr) * (1.0 - ss(2.4, 4.3, fr));
    float front = d.y < 0.0 ? 1.0 : ss(R * 0.98, R * 1.06, r);
    vec3 gold = mix(vec3(1.0, 0.94, 0.84), vec3(0.88, 0.38, 0.08), ss(1.2, 2.9, fr));
    col = mix(col, col * 0.3, band * front * 0.7);
    col += gold * band * lanes * front * (1.0 - 0.45 * cos(fa));
    col += vec3(0.50, 0.24, 0.90) * exp(-pow(er - 2.1, 2.0) * 2.0) * 0.22;
    return col;
}
// garis kecepatan dari titik lenyap v
vec3 speedLines(vec2 p, vec2 v, float t, float power) {
    vec3 col = vec3(0);
    vec2 q = p - v;
    float r = length(q) + 1e-4, a = atan(q.y, q.x) / (2.0 * PI) + 0.5;
    for (int i = 0; i < 3; i++) {
        float count = 90.0 + 80.0 * float(i);
        float cell = floor(a * count), h = hash(vec2(cell, float(i) * 9.0));
        if (h > 0.55) continue;
        float h2 = hash(vec2(cell, 3.0 + float(i)));
        float dist = abs(a - (cell + 0.3 + 0.4 * h2) / count) * 2.0 * PI * r;
        float z = fract(log(r + 0.03) * 0.8 - t * (0.9 + h2) + h * 11.0);
        float len = 0.15 + 0.55 * power;
        float body = ss(1.0 - len, 1.0 - len * 0.4, z) * (1.0 - ss(0.95, 1.0, z));
        float line = exp(-dist * dist / (0.000006 * (0.3 + r * 3.0)));
        vec3 tone = h2 < 0.35 ? vec3(0.45, 0.95, 1.0) : h2 < 0.6 ? vec3(0.85, 0.50, 1.0) : vec3(0.95, 0.96, 1.0);
        col += tone * body * line * ss(0.04, 0.35, r);
    }
    return col * power * 1.3;
}
// galaksi spiral yang mendekat lalu lewat di samping
vec3 galaxy(vec2 p, vec2 v, float phase, float seed, float t) {
    float z = fract(phase);
    float depth = z * z;
    vec2 side = normalize(vec2(hash(vec2(seed, 1.0)) - 0.5, hash(vec2(seed, 2.0)) - 0.5) + 0.001);
    vec2 c = v + side * (0.05 + depth * 1.6);
    vec2 q = rot(hash(vec2(seed, 3.0)) * 6.0) * (p - c);
    q.y *= 1.0 + 1.8 * hash(vec2(seed, 4.0));
    float size = 0.015 + depth * 0.55;
    float r = length(q) / size;
    if (r > 3.0) return vec3(0);
    float a = atan(q.y, q.x);
    float arms = pow(0.5 + 0.5 * cos(a * 2.0 - log(r + 0.08) * 6.5 + t * 0.6), 2.0);
    float grain = fbm(vec2(cos(a - t * 0.1 + log(r + 0.1)), sin(a - t * 0.1 + log(r + 0.1))) * r * 3.0 + seed);
    vec3 tone = mix(vec3(0.30, 0.45, 1.0), vec3(1.0, 0.35, 0.75), hash(vec2(seed, 5.0)));
    vec3 col = tone * arms * ss(0.25, 0.7, grain) * exp(-r * 1.4) * 1.8 + vec3(1.0, 0.88, 0.70) * exp(-r * 6.0);
    return col * ss(0.0, 0.15, z) * (1.0 - ss(0.82, 1.0, z));
}
// planet kubus pixel
void cube(inout vec3 col, vec2 p, vec2 c, float s, int id, float yaw) {
    vec2 q = (p - c) / max(s, 1e-4);
    if (abs(q.x) > 2.0 || abs(q.y) > 2.0) return;
    mat3 m = rx(-0.35) * ry(yaw);
    vec3 o = vec3(0, 0, 6) * m, d = normalize(vec3(q, -6.0)) * m, n;
    float t = slab(o, d, vec3(1), n);
    if (t < 0.0) return;
    vec3 h = o + d * t;
    vec2 uv = abs(n.x) > 0.5 ? h.zy : abs(n.y) > 0.5 ? h.xz : h.xy;
    vec2 g = floor((uv * 0.5 + 0.5) * 14.0);
    float v = noise(g * 0.34 + float(id) * 9.0 + n.x * 3.0 + n.y * 5.0) * 0.7 + hash(g + float(id)) * 0.3;
    vec3 c3 = id == 0 ? mix(vec3(0.30, 0.09, 0.03), vec3(0.85, 0.37, 0.13), v)
            : id == 1 ? mix(vec3(0.05, 0.16, 0.55), vec3(0.30, 0.62, 0.95), v)
            : id == 2 ? mix(vec3(0.60, 0.48, 0.30), vec3(0.93, 0.83, 0.60), v)
            : v > 0.54 ? vec3(0.30, 0.62, 0.20) : v > 0.48 ? vec3(0.89, 0.82, 0.54) : vec3(0.14, 0.45, 0.88);
    col = c3 * clamp(0.22 + dot(m * n, normalize(vec3(-0.4, 0.5, 0.75))), 0.12, 1.05);
}
vec3 flightSpace(vec2 p, float t, float power) {
    vec2 v = vec2(0.42, 0.14);
    vec3 col = nebula((p - v) * (1.0 - 0.12 * fract(t * 0.25)) + vec2(t * 0.03, 1.7)) * 0.75;
    for (int i = 0; i < 3; i++) col += galaxy(p, v, t * 0.17 + float(i) * 0.333, float(i) * 7.3 + floor(t * 0.17 + float(i) * 0.333) * 3.1, t);
    col += speedLines(p, v, t, power);
    for (int i = 0; i < 3; i++) {
        float ph = fract(t * 0.13 + float(i) * 0.37 + 0.2);
        float seed = float(i) * 4.0 + floor(t * 0.13 + float(i) * 0.37 + 0.2);
        vec2 side = normalize(vec2(hash(vec2(seed, 8.0)) - 0.5, hash(vec2(seed, 9.0)) - 0.5) + 0.001);
        cube(col, p, v + side * (0.08 + ph * ph * ph * 2.0), 0.004 + ph * ph * ph * 0.16, int(mod(seed, 3.0)), t * 0.4 + seed);
    }
    col += vec3(0.5, 0.6, 1.0) * exp(-length(p - v) * 9.0) * 0.5 * power;
    return col;
}

// ====================== penempatan di layar ======================
const float TANY = 0.5;
vec3 screenRay(vec2 frag) { return normalize(vec3((frag - 0.5 * Screen.xy) / Screen.y * 2.0 * TANY, -1.0)); }
// letakkan pusat badan di piksel c dengan tinggi karakter h piksel
vec3 screenPos(vec2 c, float h) {
    float depth = 32.0 * Screen.y / (max(h, 1.0) * 2.0 * TANY);
    return vec3((c - 0.5 * Screen.xy) / Screen.y * 2.0 * TANY * depth, -depth);
}
void over(inout vec3 col, vec4 top) { col = mix(col, top.rgb, clamp(top.a, 0.0, 1.0)); }

// ---------- mode 0: pasang helm dan jetpack (latar transparan) ----------
vec4 suitUp(vec2 frag) {
    float t = Screen.z;
    Pose P = idlePose(Screen.w);
    P.helmet = ss(0.15, 0.75, t);
    P.jet = ss(0.55, 1.05, t);
    float reach = ss(0.0, 0.3, t) * (1.0 - ss(0.75, 1.05, t)); // tangan menarik helm turun
    P.armL = mix(P.armL, vec4(2.6, 0.45, 0.9, 0), reach);
    P.armR = mix(P.armR, vec4(2.6, 0.45, 0.9, 0), reach);
    P.head.x += 0.18 * reach;
    float bump = sin(clamp((t - 1.02) / 0.35, 0.0, 1.0) * PI); // hentakan saat jetpack terkunci
    float check = ss(1.15, 1.4, t) * (1.0 - ss(1.6, 1.9, t));
    P.armR = mix(P.armR, vec4(1.2, 0.2, 1.4, 0), check);
    P.head.x += 0.25 * check;
    P.thrust = 0.3 * bump;
    float cheer = ss(0.0, 0.2, Mode.w) * (1.0 - ss(1.1, 1.5, Mode.w)); // melambai saat disentuh
    P.armR = mix(P.armR, vec4(0.2, 2.5, 0.5 + 0.4 * sin(Mode.w * 16.0), 0), cheer);
    P.head.x -= 0.12 * cheer;
    P.pos = screenPos(vec2(Rect.x, Rect.y + Rect.z * (0.5625 + 0.02 * bump)), Rect.z);
    P.basis = ry(Rect.w + 0.06 * sin(Screen.w * 0.5));
    vec4 c = astronaut(vec3(0), screenRay(frag), P, normalize(vec3(-0.5, 0.6, 0.7)), vec3(0.95, 0.92, 1.0), vec3(0.45, 0.75, 1.0));
    float flash = exp(-pow((t - 1.05) * 12.0, 2.0));
    float d = length((frag - vec2(Rect.x, Rect.y + Rect.z * 0.55)) / Rect.z);
    float ring = exp(-pow((d - (t - 1.02) * 1.6) * 22.0, 2.0)) * step(1.02, t) * (1.0 - ss(1.05, 1.4, t));
    vec3 add = vec3(0.55, 0.85, 1.0) * (flash * exp(-d * 9.0) * 0.5 + ring * 0.8);
    float aa = clamp(flash * exp(-d * 9.0) * 0.5 + ring * 0.8, 0.0, 1.0);
    return vec4(mix(c.rgb * c.a, add, aa) / max(max(c.a, aa), 1e-3), max(c.a, aa));
}

// ---------- mode 1: kaca pecah, tersedot, keluar, terbang ----------
// keping kaca: sel voronoi yang berputar masuk ke lubang hitam
vec4 glass(vec2 p, vec2 hole, float t) {
    float k = max(t - 0.45, 0.0);
    vec4 res = vec4(0);
    for (int layer = 0; layer < 3; layer++) {
        float fl = float(layer) * 0.33;                  // tiap kelompok lepas bergantian
        float m = max(k - fl * 0.9, 0.0);
        if (m >= 1.55) continue;                         // kelompok ini sudah habis tersedot
        float pull = ss(0.0, 1.55, m);
        float sc = max(1.0 - pull, 1e-3);
        vec2 q = hole + rot(-pull * pull * (2.0 + fl * 2.0)) * (p - hole) / sc; // posisi asal keping
        if (abs(q.x) > 0.5 * Screen.x / Screen.y || abs(q.y) > 0.5) continue;
        vec2 g = q * 5.5, c = floor(g);
        float d1 = 9.0, d2 = 9.0; vec2 id = vec2(0);
        for (int j = -1; j <= 1; j++) for (int i = -1; i <= 1; i++) {
            vec2 o = c + vec2(i, j);
            vec2 pt = o + vec2(hash(o), hash(o + 17.0));
            float d = length(g - pt);
            if (d < d1) { d2 = d1; d1 = d; id = o; } else if (d < d2) d2 = d;
        }
        if (int(floor(hash(id + 3.0) * 3.0)) != layer) continue;
        float edge = d2 - d1;
        float tilt = hash(id + 9.0) - 0.5;
        vec2 uv = q * vec2(Screen.y / Screen.x, 1.0) + 0.5 + tilt * 0.035 * pull;
        vec3 c3 = Mode.z > 0.5 ? texture(Shot, uv).rgb : nebula(q) * 1.4;
        c3 *= 1.0 + tilt * 0.5 * ss(0.0, 0.3, m);
        float shine = ss(0.07, 0.0, edge) * ss(0.0, 0.12, t - 0.12);
        c3 += vec3(0.75, 0.90, 1.0) * shine * (0.9 - 0.4 * pull);
        c3 += vec3(0.8, 0.9, 1.0) * ss(0.08, 0.0, abs(q.x * tilt * 3.0 + q.y - sin(t * 3.0 + id.x))) * 0.25 * pull;
        res = vec4(c3, 1.0 - ss(1.25, 1.55, m));
        break;
    }
    return res;
}
vec3 enter(vec2 frag) {
    float t = Screen.z, wt = Screen.w;
    float asp = Screen.x / Screen.y;
    vec2 p = (frag - 0.5 * Screen.xy) / Screen.y;
    vec2 start = (vec2(Rect.x, Rect.y + Rect.z * 0.5625) - 0.5 * Screen.xy) / Screen.y;
    float startH = Rect.z / Screen.y;
    if (t >= 7.4) { // ---- terbang antar galaksi ----
        float s = t - 7.4;
        vec3 col = flightSpace(p, s, 1.0);
        float shake = 0.006 * sin(wt * 31.0) * sin(wt * 17.0);
        float enterK = ss(0.0, 1.1, s);
        vec2 c = mix(vec2(0.42, 0.14), vec2(-0.08, -0.04), enterK) + vec2(0.035 * sin(wt * 0.9), 0.022 * sin(wt * 1.4) + shake);
        float h = mix(0.03, 0.78, enterK);
        Pose P = idlePose(wt);
        vec3 head = normalize(vec3(0.74, 0.27, -0.62));
        float bank = 0.22 * sin(wt * 0.7);
        vec3 back = normalize(vec3(-0.05, 0.93, 0.36) - head * dot(vec3(-0.05, 0.93, 0.36), head));
        vec3 right = normalize(cross(head, -back));
        vec3 bk = back * cos(bank) + right * sin(bank);
        P.basis = mat3(normalize(cross(head, -bk)), head, -bk);
        float flut = sin(wt * 6.0);
        P.head = vec2(-1.15, 0.12 * sin(wt * 0.8));
        P.armL = vec4(-0.10 + 0.03 * flut, 0.14, 0.12, 0);
        P.armR = vec4(-0.10 - 0.03 * flut, 0.14, 0.12, 0);
        P.legL = vec3(0.05 * flut, 0.02, 0.10 + 0.05 * flut);
        P.legR = vec3(-0.05 * flut, 0.02, 0.10 - 0.05 * flut);
        P.thrust = 1.0;
        P.pos = screenPos(c * Screen.y + 0.5 * Screen.xy, h * Screen.y);
        over(col, astronaut(vec3(0), screenRay(frag), P, normalize(vec3(0.5, 0.5, 0.2)), vec3(0.80, 0.85, 1.0), vec3(0.75, 0.35, 1.0)));
        col += vec3(0.85, 0.90, 1.0) * (1.0 - ss(0.0, 0.5, s));
        return col;
    }
    if (t >= 5.2) { // ---- di dalam lubang: terowongan ruang-waktu ----
        float s = t - 5.2;
        vec2 q = p - vec2(sin(s * 2.0) * 0.06, cos(s * 1.7) * 0.04);
        float r = length(q) + 1e-3, a = atan(q.y, q.x);
        float depth = 0.25 / r + s * 3.2;
        vec2 wall = vec2(cos(a + depth * 0.35), sin(a + depth * 0.35));
        float n = fbm(wall * 3.0 + depth * 1.3);
        vec3 col = mix(vec3(0.05, 0.01, 0.12), vec3(0.55, 0.15, 0.85), ss(0.4, 0.75, n));
        col += vec3(1.0, 0.55, 0.20) * ss(0.62, 0.8, fbm(wall * 5.0 - depth * 0.9)) * 0.8;
        col += vec3(0.3, 0.8, 1.0) * ss(0.9, 1.0, sin(depth * 5.0 + n * 6.0)) * 0.35;
        col *= ss(0.0, 0.45, r);
        col += speedLines(p, vec2(0), s * 1.6, 1.0);
        col += vec3(0.9, 0.92, 1.0) * exp(-r * mix(30.0, 1.0, ss(1.4, 2.2, s))) * ss(0.5, 2.0, s);
        float k = ss(0.15, 1.9, s);
        Pose P = idlePose(wt);
        P.panic = 1.0 - ss(1.2, 1.9, s);
        P.basis = rz(s * 3.6 * (1.0 - ss(1.2, 2.0, s))) * rx(-0.8 + 0.3 * sin(s * 4.0)) * ry(s * 2.4);
        P.armL = vec4(2.1 + 0.6 * sin(wt * 11.0), 0.8, 0.8, 0); P.armR = vec4(2.0 + 0.6 * cos(wt * 12.0), 0.9, 0.7, 0);
        P.legL = vec3(0.6 * sin(wt * 9.0), 0.2, 0.9); P.legR = vec3(-0.6 * sin(wt * 9.0), 0.2, 0.8);
        float h = mix(0.015, 0.52, k * k);
        P.pos = screenPos(q * 0.0 * Screen.y + 0.5 * Screen.xy, h * Screen.y);
        over(col, astronaut(vec3(0), screenRay(frag), P, vec3(0, 0, 1), vec3(1.0, 0.8, 0.9), vec3(0.6, 0.4, 1.0)));
        col = mix(col, vec3(0), 1.0 - ss(0.0, 0.3, s));
        col += vec3(0.92, 0.90, 1.0) * ss(1.85, 2.2, s);
        return col;
    }
    // ---- kaca pecah lalu tarik-menarik ----
    vec2 hole = vec2(-0.20 * asp, 0.10);
    float grow = ss(0.35, 1.8, t);
    float R = 0.11 * grow + 0.05 * ss(2.0, 4.0, t) + 2.0 * pow(ss(4.3, 5.2, t), 3.0);
    float shake = (0.012 * ss(1.0, 3.5, t) + 0.02 * exp(-pow((t - 0.45) * 7.0, 2.0)));
    p += vec2(sin(wt * 47.0), sin(wt * 39.0)) * shake;
    vec3 col = blackHole(p, hole, R, wt);
    // debu terseret melingkar ke lubang
    vec2 dq = p - hole; float dr = length(dq) + 1e-3, da = atan(dq.y, dq.x);
    float spiral = noise(vec2(da * 9.0 + log(dr) * 9.0, dr * 7.0 + t * 5.0));
    col += vec3(0.65, 0.45, 1.0) * ss(0.78, 0.95, spiral) * grow * ss(R * 1.6, R * 3.0, dr) * exp(-dr * 2.2) * 0.8;
    vec4 shard = glass(p, hole, t);
    over(col, shard);
    if (t < 0.45) col = Mode.z > 0.5 ? texture(Shot, frag / Screen.xy).rgb : col;
    col += vec3(1.0) * exp(-pow((t - 0.47) * 14.0, 2.0)) * 0.7;

    // posisi karakter: terhempas, melawan dengan jetpack, lalu kalah tarikan
    float fight = ss(1.5, 2.5, t), lose = ss(2.9, 4.9, t);
    vec2 rest = vec2(min(start.x, 0.30 * asp), -0.04);
    vec2 c = mix(start, rest, ss(0.45, 1.5, t));
    c += vec2(0.05, 0.02) * fight * (1.0 - lose) * sin(t * 4.2);
    vec2 rel = c - hole;
    float l2 = lose * lose;
    vec2 spin = rot(l2 * 3.6) * rel * (1.0 - l2);
    c = hole + spin * vec2(1.0, mix(1.0, 0.38, ss(0.0, 0.15, lose)));
    float h = mix(startH, 0.62, ss(0.45, 1.5, t)) * mix(1.0, 0.045, pow(lose, 1.4));
    // distorsi: ruang di sekitar karakter tertarik memanjang ke arah lubang
    vec2 toHole = normalize(hole - c + 1e-5);
    float stretch = 1.0 + 1.9 * ss(3.2, 4.6, t);
    vec2 rl = p - c;
    float along = dot(rl, toHole), across = dot(rl, vec2(-toHole.y, toHole.x));
    vec2 warped = c + toHole * (along / stretch) + vec2(-toHole.y, toHole.x) * across * mix(1.0, stretch, 0.55);
    Pose P = idlePose(wt);
    float scare = ss(0.45, 0.8, t);
    P.panic = scare;
    float fl = sin(t * 13.0), fl2 = cos(t * 11.0);
    P.armL = mix(P.armL, vec4(1.9 + 0.8 * fl, 0.9 + 0.3 * fl2, 0.8 + 0.4 * fl, 0), scare);
    P.armR = mix(P.armR, vec4(1.9 - 0.8 * fl, 0.9 - 0.3 * fl2, 0.8 - 0.4 * fl, 0), scare);
    P.legL = mix(P.legL, vec3(0.55 * fl2, 0.22, 0.7 + 0.5 * fl), scare);
    P.legR = mix(P.legR, vec3(-0.55 * fl2, 0.22, 0.7 - 0.5 * fl), scare);
    // sigap: tangan kanan menekan tombol sabuk, jetpack menyala
    float press = ss(1.2, 1.45, t) * (1.0 - ss(1.75, 2.0, t));
    P.armR = mix(P.armR, vec4(0.75, -0.25, 1.5, 0), press);
    P.head = mix(P.head, vec2(0.45, -0.25), press);
    P.head.y += -0.7 * ss(0.5, 0.8, t) * (1.0 - press);
    float ignite = ss(1.65, 1.8, t);
    P.thrust = ignite * (1.0 + 0.45 * sin(t * 34.0) * ss(2.9, 3.6, t)) * (1.0 - ss(4.6, 4.9, t));
    // badan condong menjauhi lubang saat melawan, lalu terpelanting
    vec3 away = normalize(vec3(-toHole.x, -toHole.y + 0.55, 0.25));
    float leanK = fight * (1.0 - ss(3.3, 4.2, t));
    vec3 up = normalize(mix(vec3(0, 1, 0), away, leanK * 0.85));
    vec3 fwd = normalize(mix(vec3(0, 0, 1), vec3(away.x * 0.5, -0.2, 0.85), leanK));
    fwd = normalize(fwd - up * dot(fwd, up));
    P.basis = mat3(cross(up, fwd), up, fwd);
    P.basis = rz(l2 * 7.0) * ry(Rect.w * (1.0 - ss(0.45, 1.2, t)) - 0.25 * scare) * P.basis;
    P.pos = screenPos(c * Screen.y + 0.5 * Screen.xy, h * Screen.y);
    if (lose < 0.995) {
        vec4 ch = astronaut(vec3(0), screenRay(warped * Screen.y + 0.5 * Screen.xy), P,
                normalize(vec3(toHole, 0.45)), vec3(1.0, 0.72, 0.45), vec3(0.65, 0.35, 1.0));
        over(col, vec4(ch.rgb, ch.a * (1.0 - ss(4.6, 5.0, t))));
    }
    col *= 1.0 - ss(4.85, 5.2, t);
    return col;
}

// ---------- planet kubus voxel dengan relief timbul ----------
// Satuan grid: inti kubus setengah sisi 8; daratan menonjol 1..3 blok, awan melayang di lapis 5.
float cubeNoise(vec3 q) { return (noise(q.xy) + noise(q.yz + 17.3) + noise(q.zx + 41.7)) / 3.0; }

// 0 = kosong, 1..3 = tinggi permukaan, 5 = awan
float voxelAt(vec3 cell, out float height) {
    vec3 ctr = cell + 0.5, a = abs(ctr);
    float m = max(a.x, max(a.y, a.z));
    height = 0.0;
    if (m > 13.0) return 0.0;
    vec3 base = ctr * (8.0 / max(m, 0.5));
    float layer = m - 7.5;
    if (layer >= 4.5) return layer < 5.5 && cubeNoise(base * 0.42 + 31.0) > 0.68 ? 5.0 : 0.0;
    float n = cubeNoise(base * 0.27 + 4.0) * 0.8 + cubeNoise(base * 0.71) * 0.2;
    height = n > 0.66 ? 3.0 : n > 0.58 ? 2.0 : n > 0.49 ? 1.0 : 0.0;
    if (layer <= 0.0) return 1.0;
    return layer <= height ? layer : 0.0;
}

vec4 voxelPlanet(vec2 q, float yaw) { // q: posisi layar relatif pusat, 1 = setengah sisi kubus
    if (abs(q.x) > 2.6 || abs(q.y) > 2.6) return vec4(0.0);
    mat3 m = rx(-0.48) * ry(yaw);
    vec3 ro = vec3(0, 0, 56) * m;
    vec3 rd = normalize(vec3(q * 8.0, -48.0)) * m;
    rd += vec3(equal(rd, vec3(0.0))) * 1e-5;
    vec3 inv = 1.0 / rd;
    vec3 t0 = (-13.0 - ro) * inv, t1 = (13.0 - ro) * inv;
    vec3 lo = min(t0, t1), hi = max(t0, t1);
    float near = max(max(lo.x, lo.y), lo.z), far = min(min(hi.x, hi.y), hi.z);
    if (near > far) return vec4(0.0);
    vec3 pos = ro + rd * (near + 0.001);
    vec3 cell = floor(pos), stp = sign(rd);
    vec3 delta = abs(inv);
    vec3 side = (cell + max(stp, 0.0) - pos) * inv;
    vec3 n = -stp * vec3(equal(lo, vec3(near)));
    float travel = 0.0;
    for (int i = 0; i < 64; i++) {
        float height;
        float kind = voxelAt(cell, height);
        if (kind > 0.0) {
            vec3 hit = pos + rd * travel;
            vec3 f = hit - cell;
            vec2 uv = abs(n.x) > 0.5 ? f.zy : abs(n.y) > 0.5 ? f.xz : f.xy;
            vec2 px = floor(clamp(uv, 0.0, 0.999) * 4.0); // tekstur 4x4 piksel per sisi blok
            float grain = hash(px + cell.xy * 7.0 + cell.z * 13.0);
            vec3 up = abs(cell + 0.5);
            // sisi "atas" blok adalah sisi yang menghadap keluar dari planet
            vec3 outAxis = vec3(greaterThanEqual(up, max(up.yzx, up.zxy)));
            float top = step(0.5, dot(abs(n), outAxis));
            vec3 c;
            if (kind == 5.0) c = vec3(0.90, 0.93, 0.98) + grain * 0.07;
            else if (height < 1.0) c = mix(vec3(0.07, 0.26, 0.66), vec3(0.14, 0.45, 0.86), grain);
            else if (height >= 3.0) c = top > 0.5 ? vec3(0.86, 0.90, 0.95) + grain * 0.1 : vec3(0.38, 0.39, 0.42) + grain * 0.14;
            else {
                vec3 dirt = vec3(0.40, 0.26, 0.15) * (0.8 + grain * 0.45);
                vec3 grass = mix(vec3(0.20, 0.45, 0.13), vec3(0.42, 0.68, 0.22), grain);
                float nearSea = step(cubeNoise(cell * 0.33 + 9.0), 0.44);
                if (height < 2.0 && nearSea > 0.5) c = vec3(0.82, 0.74, 0.48) + grain * 0.12;
                else c = top > 0.5 || (f.x + f.y + f.z > 9.0) ? grass : dirt;
            }
            vec3 wn = m * n;
            float light = 0.24 + 0.95 * max(dot(wn, normalize(vec3(-0.45, 0.55, 0.70))), 0.0);
            // garis tepi blok supaya reliefnya terasa
            vec2 edge = min(uv, 1.0 - uv);
            light *= 0.82 + 0.18 * ss(0.0, 0.09, min(edge.x, edge.y));
            light *= top > 0.5 ? 1.0 : 0.82;
            return vec4(c * light, 1.0);
        }
        if (side.x < side.y && side.x < side.z) { travel = side.x; side.x += delta.x; cell.x += stp.x; n = vec3(-stp.x, 0, 0); }
        else if (side.y < side.z) { travel = side.y; side.y += delta.y; cell.y += stp.y; n = vec3(0, -stp.y, 0); }
        else { travel = side.z; side.z += delta.z; cell.z += stp.z; n = vec3(0, 0, -stp.z); }
        if (travel > far - near) break;
    }
    return vec4(0.0);
}

// ---------- mode 2: menukik ke planet ----------
vec3 arrive(vec2 frag) {
    float t = Screen.z, wt = Screen.w;
    vec2 p = (frag - 0.5 * Screen.xy) / Screen.y;
    vec3 col = flightSpace(p, wt * 0.6, 1.0 - 0.5 * ss(0.0, 1.5, t));
    vec2 centre = vec2(0.42, 0.14) + vec2(-0.3, -1.25) * ss(0.6, 2.6, t);
    float R = 0.03 + 1.9 * pow(ss(0.0, 2.7, t), 2.2);
    vec2 q = (p - centre) / R;
    float r = length(q);
    col += vec3(0.30, 0.65, 1.0) * exp(-max(r - 1.05, 0.0) * 4.5) * 0.45;
    // berputar pelan sepanjang adegan
    vec4 world = voxelPlanet(q, 0.65 + t * 0.16);
    col = mix(col, world.rgb, world.a);
    Pose P = idlePose(wt);
    float turn = ss(1.3, 2.7, t);
    vec3 head = normalize(mix(vec3(0.74, 0.27, -0.62), vec3(0.05, 1.0, -0.12), turn));
    vec3 front = normalize(mix(vec3(0.05, -0.93, -0.36), vec3(0, 0, 1), turn));
    front = normalize(front - head * dot(front, head));
    P.basis = mat3(cross(head, front), head, front);
    P.head = vec2(mix(-1.15, 0.25, turn), 0);
    P.armL = vec4(mix(-0.1, 0.5, turn), mix(0.14, 1.0, turn), mix(0.12, 0.6, turn), 0);
    P.armR = P.armL;
    P.legL = vec3(0.35 * turn, 0.1, 0.1 + 0.55 * turn); P.legR = vec3(-0.1 * turn, 0.1, 0.1 + 0.3 * turn);
    P.thrust = 1.0;
    vec2 c = mix(vec2(-0.08, -0.04), vec2(0.0, -0.02), turn) + vec2(0.004, 0.006) * sin(wt * 37.0) * turn;
    P.pos = screenPos(c * Screen.y + 0.5 * Screen.xy, mix(0.78, 0.5, turn) * Screen.y);
    // api gesekan atmosfer
    float heat = ss(1.5, 2.3, t);
    vec2 hq = p - c;
    float flame = fbm(vec2(hq.x * 14.0, hq.y * 5.0 - t * 14.0));
    col += vec3(1.0, 0.45, 0.12) * heat * exp(-pow(hq.x * 6.5, 2.0)) * ss(-0.35, 0.0, hq.y) * (1.0 - ss(0.0, 0.55, hq.y)) * flame * 1.8;
    over(col, astronaut(vec3(0), screenRay(frag), P, normalize(vec3(-0.45, 0.55, 0.7)),
            mix(vec3(0.9, 0.92, 1.0), vec3(1.1, 0.7, 0.45), heat), mix(vec3(0.7, 0.4, 1.0), vec3(1.0, 0.45, 0.15), heat)));
    col = mix(col, vec3(0.90, 0.95, 1.0), ss(2.45, 2.9, t)); // menembus awan
    return col;
}

// ---------- mode 3: mendarat di dunia asli (latar transparan) ----------
// tinggi jatuh (piksel model): melesat turun lalu direm jetpack; harus sama dengan Journey.landHeight
float landHeight(float t) {
    if (t < 1.3) return mix(260.0, 55.0, pow(t / 1.3, 1.6));
    return 55.0 * pow(max(1.0 - (t - 1.3) / 0.8, 0.0), 1.8);
}
// tumpuk warna beralpha lurus
void blend(inout vec4 res, vec3 c, float a) {
    float total = a + res.a * (1.0 - a);
    if (total > 1e-4) res = vec4((c * a + res.rgb * res.a * (1.0 - a)) / total, total);
}
// kubus kecil di ruang dunia (puing dan debu)
void block(inout vec4 res, vec3 rd, vec3 c, float size, vec3 tone, float alpha, float spin) {
    mat3 m = ry(spin) * rx(spin * 0.7);
    vec3 n;
    float t = slab(-c * m, rd * m, vec3(size), n);
    if (t < 0.0 || alpha <= 0.0) return;
    float light = 0.55 + 0.55 * max(dot(m * n, normalize(vec3(-0.4, 0.85, 0.35))), 0.0);
    blend(res, tone * light, alpha);
}
vec4 landing(vec2 frag) {
    float t = Screen.z, wt = Screen.w;
    const float PX = 0.05625; // blok per piksel model
    vec2 ndc = frag / Screen.xy * 2.0 - 1.0;
    vec3 rd = normalize(CamF.xyz + CamR.xyz * ndc.x * CamR.w + CamU.xyz * ndc.y * CamU.w);
    vec3 feet = Feet.xyz / PX;
    float height = landHeight(t);
    float brake = ss(1.05, 1.35, t) * (1.0 - ss(2.08, 2.16, t));      // mesin penuh
    float air = 1.0 - ss(1.0, 1.35, t);                               // terjun
    float hit = ss(2.07, 2.14, t) * (1.0 - ss(2.95, 3.5, t));         // benturan
    float after_ = t - 2.1;

    Pose P = idlePose(wt);
    // terjun: badan condong ke depan, tangan ke belakang
    P.head = mix(P.head, vec2(0.35, 0), air);
    P.armL = mix(P.armL, vec4(-0.65, 0.35, 0.15, 0), air);
    P.armR = mix(P.armR, vec4(-0.65, 0.35, 0.15, 0), air);
    P.legL = mix(P.legL, vec3(-0.20, 0.08, 0.30), air);
    P.legR = mix(P.legR, vec3(-0.35, 0.08, 0.55), air);
    // mengerem: tegak, kaki menekuk di depan, tangan menahan keseimbangan
    float sway = sin(wt * 19.0) * 0.07;
    P.armL = mix(P.armL, vec4(0.25 + sway, 1.15, 0.45, 0), brake);
    P.armR = mix(P.armR, vec4(0.25 - sway, 1.15, 0.45, 0), brake);
    P.legL = mix(P.legL, vec3(0.75 + sway, 0.16, 1.15), brake);
    P.legR = mix(P.legR, vec3(0.20 - sway, 0.16, 0.80), brake);
    P.head = mix(P.head, vec2(0.45, 0), brake);
    // satu lutut menghantam tanah, tangan kanan menumpu
    P.legL = mix(P.legL, vec3(1.45, 0.18, 1.70), hit);
    P.legR = mix(P.legR, vec3(-0.20, 0.12, 1.80), hit);
    P.armR = mix(P.armR, vec4(0.95, 0.15, 0.05, 0), hit);
    P.armL = mix(P.armL, vec4(-0.85, 0.95, 0.45, 0), hit);
    P.head = mix(P.head, vec2(0.45 - 0.85 * ss(2.45, 2.75, t), 0), hit); // lalu mendongak
    float wave = ss(3.35, 3.55, t) * (1.0 - ss(3.8, 4.0, t));
    P.armR = mix(P.armR, vec4(0.2, 2.45, 0.5 + 0.35 * sin(t * 18.0), 0), wave);
    P.helmet = 1.0 - ss(3.9, 4.35, t); P.jet = 1.0 - ss(4.0, 4.45, t);
    P.thrust = max(air * 0.45, brake * (2.0 + 0.5 * sin(wt * 43.0)));
    float lean = 0.50 * air - 0.10 * brake + 0.55 * hit;
    mat3 face = ry(Feet.w);
    P.basis = face * rz(sway * 0.6 * brake) * rx(lean);
    float squash = exp(-max(after_, 0.0) * 9.0) * step(0.0, after_);
    float hips = 12.0 - 6.2 * hit - 1.6 * squash;
    vec3 wobble = vec3(sin(wt * 27.0), 0.0, cos(wt * 23.0)) * 0.7 * brake;
    P.pos = feet + wobble + vec3(0, height + hips, 0) + P.basis * vec3(0, 6.0, 0);

    vec4 res = vec4(0);
    float heat = brake * (1.0 - ss(5.0, 60.0, height));
    // tanah: bayangan, cahaya api, retakan energi, gelombang kejut kotak
    if (rd.y < -0.001) {
        float g = (feet.y + 0.15) / rd.y;
        if (g > 0.0) {
            vec2 q = (rd * g - feet).xz;
            float d = length(q);
            float shade = exp(-pow(d / (7.0 + height * 0.08), 2.0)) * 0.55 * (1.0 - ss(4.6, 5.0, t));
            res = vec4(0, 0, 0, shade);
            float burn = exp(-d / (10.0 + height * 0.15)) * P.thrust * 0.6 * (1.0 - ss(20.0, 230.0, height));
            burn = clamp(burn, 0.0, 0.9);
            res = vec4(mix(res.rgb, vec3(0.60, 0.50, 1.0), burn), max(res.a, burn));
            if (after_ > 0.0) {
                vec2 cell = floor(q / 2.0) * 2.0 + 1.0;
                float cd = max(abs(cell.x), abs(cell.y));
                for (int i = 0; i < 2; i++) {
                    float k = clamp((after_ - 0.16 * float(i)) / 0.9, 0.0, 1.0);
                    float ring = step(abs(cd - 62.0 * sqrt(k)), 2.0 + 2.0 * float(1 - i)) * (1.0 - k) * step(0.001, k);
                    res = vec4(mix(res.rgb, i == 0 ? vec3(0.95, 0.90, 1.0) : vec3(0.55, 0.85, 1.0), ring), max(res.a, ring));
                }
                float ang = atan(cell.y, cell.x);
                float crack = step(0.86, noise(vec2(ang * 7.0, cd * 0.11))) * step(cd, 6.0 + 30.0 * ss(0.0, 0.25, after_))
                        * (1.0 - ss(0.7, 2.0, after_));
                res = vec4(mix(res.rgb, vec3(0.70, 0.45, 1.0), crack), max(res.a, crack * 0.9));
            }
        }
    }
    vec4 ch = astronaut(vec3(0), rd, P, normalize(vec3(-0.4, 0.85, 0.35)), vec3(1.05, 1.0, 0.95), vec3(0.45, 0.65, 1.0));
    ch.a *= 1.0 - ss(4.45, 4.75, t);
    blend(res, ch.rgb, ch.a);
    // debu kubus tersapu semburan sebelum menyentuh tanah
    if (heat > 0.01) {
        for (int i = 0; i < 16; i++) {
            float fi = float(i), a = fi * 2.39996, k = fract(wt * 1.7 + hash(vec2(fi, 5.0)));
            vec3 c = feet + vec3(cos(a), 0, sin(a)) * (4.0 + 34.0 * k) + vec3(0, 1.0 + 7.0 * k * k, 0);
            block(res, rd, c, 0.8 + 1.6 * k, vec3(0.82, 0.78, 0.90), (1.0 - k) * heat, a + k * 3.0);
        }
    }
    // puing terlontar dan kepulan debu saat benturan
    if (after_ > 0.0 && after_ < 1.3) {
        for (int i = 0; i < 16; i++) {
            float fi = float(i), a = fi * 2.39996 + 0.7;
            float v = 30.0 + 34.0 * hash(vec2(fi, 1.0)), up = 40.0 + 45.0 * hash(vec2(fi, 2.0));
            float y = max(up * after_ - 75.0 * after_ * after_, 0.8);
            vec3 c = feet + vec3(cos(a) * v * after_, y, sin(a) * v * after_);
            vec3 tone = i % 3 == 0 ? vec3(0.35, 0.62, 0.25) : vec3(0.52, 0.36, 0.24);
            block(res, rd, c, 0.9 + 1.3 * hash(vec2(fi, 3.0)), tone, 1.0 - ss(0.8, 1.3, after_), after_ * 9.0 + fi);
        }
        for (int i = 0; i < 14; i++) {
            float fi = float(i), a = fi * 0.4488, k = clamp(after_ / 1.1, 0.0, 1.0);
            vec3 c = feet + vec3(cos(a), 0, sin(a)) * (6.0 + 34.0 * sqrt(k)) + vec3(0, 2.0 + 8.0 * k * hash(vec2(fi, 4.0)), 0);
            block(res, rd, c, 1.6 + 2.0 * k, vec3(0.86, 0.82, 0.92), (1.0 - k) * 0.95, a);
        }
    }
    // garis angin saat terjun
    float fast = 1.0 - ss(0.9, 1.5, t);
    if (fast > 0.0) {
        float column = floor(ndc.x * 70.0);
        float line = step(0.82, hash(vec2(column, 3.0))) * step(0.35, abs(ndc.x))
                * ss(0.6, 1.0, fract(ndc.y * 0.7 - wt * (3.0 + 3.0 * hash(vec2(column, 4.0))) + hash(vec2(column, 5.0))));
        float a = line * fast * 0.55;
        blend(res, vec3(0.90, 0.94, 1.0), a);
    }
    float flash = step(0.0, after_) * exp(-max(after_, 0.0) * 14.0) * 0.55;
    blend(res, vec3(0.93, 0.90, 1.0), flash);
    res = mix(res, vec4(0.90, 0.95, 1.0, 1.0), 1.0 - ss(0.0, 0.4, t));
    return res;
}

// ---------- mode 4: keluar dunia, sobekan kosmik di langit ----------
#define CLOSE_AT 3.6
// sejauh mana karakter sudah terangkat; harus sama dengan LeaveScreen.body
float liftAmount(float t) { return 0.8 * pow(clamp((t - 1.6) / 2.0, 0.0, 1.0), 2.2); }

vec4 skyRift(vec2 frag) {
    float t = Screen.z, wt = Screen.w;
    const float PX = 0.05625;
    vec2 ndc = frag / Screen.xy * 2.0 - 1.0;
    vec3 rd = normalize(CamF.xyz + CamR.xyz * ndc.x * CamR.w + CamU.xyz * ndc.y * CamU.w);
    vec3 feet = Feet.xyz / PX;
    vec3 fwd = vec3(sin(Feet.w), 0.0, cos(Feet.w));
    vec3 R = feet + (fwd * 14.0 + vec3(0, 12.0, 0)) / PX;
    float slash = ss(0.15, 0.65, t), widen = ss(0.6, 1.9, t);

    vec4 res = vec4(0);
    // langit menggelap keunguan
    blend(res, vec3(0.10, 0.02, 0.20), widen * (0.28 + 0.22 * dot(ndc, ndc) * 0.5));

    // bidang sobekan menghadap ke tempat pemain berdiri, tetap di dunia
    vec3 N = normalize(feet - R);
    vec3 X = normalize(cross(vec3(0, 1, 0), N)), Y = cross(N, X);
    float facing = dot(rd, N);
    float along = dot(R, N) / min(facing, -1e-3);
    if (facing < -0.02 && along > 0.0) {
        vec3 w3 = (rd * along - R) * PX; // blok
        vec2 q = vec2(dot(w3, X), dot(w3, Y));
        vec2 dir = normalize(vec2(0.62, 0.78));
        float u = dot(q, dir), v = dot(q, vec2(dir.y, -dir.x));
        v += (noise(vec2(u * 0.9, 3.0)) - 0.5) * 1.4 + (noise(vec2(u * 3.0, 8.0)) - 0.5) * 0.45;
        float len = 11.0 * slash;
        float profile = max(1.0 - pow(abs(u) / max(len, 1e-3), 2.0), 0.0);
        float w = (0.12 * slash + 3.6 * widen) * profile * (1.0 + 0.07 * sin(wt * 20.0 + u * 2.0));
        float sd = abs(v) - w;
        float r = length(q), ang = atan(q.y, q.x);
        // pusaran energi yang tersedot ke dalam
        float swirl = ss(0.62, 0.9, noise(vec2(ang * 5.0 + r * 0.55, r * 0.9 + wt * 3.5)));
        blend(res, mix(vec3(0.55, 0.25, 1.0), vec3(0.35, 0.85, 1.0), noise(vec2(ang * 3.0, r))),
                swirl * widen * exp(-max(r - 4.0, 0.0) * 0.16) * 0.75);
        blend(res, vec3(0.70, 0.22, 1.0), exp(-max(sd, 0.0) * 0.9) * profile * slash * 0.85);
        blend(res, vec3(0.25, 0.85, 1.0), exp(-abs(sd - 0.7) * 2.4) * profile * widen * 0.6);
        if (sd < 0.0 && profile > 0.0) {
            vec3 inner = nebula(rot(wt * 0.5) * q * 0.14 + 9.0) * 1.8 + speedLines(q / 9.0, vec2(0), wt * 0.9, 0.8);
            blend(res, inner, 1.0);
        }
        blend(res, vec3(1.0, 0.93, 1.0), exp(-abs(sd) * 4.0) * step(0.001, profile) * slash);
        for (int i = 0; i < 7; i++) { // petir retakan di langit
            float fi = float(i);
            vec2 rq = rot(-fi * 0.9 - 0.3) * q;
            float zig = (noise(vec2(rq.x * 1.3, fi)) - 0.5) * 1.1;
            float reach = (5.0 + 8.0 * hash(vec2(fi, 4.0))) * widen;
            blend(res, vec3(0.80, 0.62, 1.0), exp(-abs(rq.y + zig) * 7.0) * step(0.0, rq.x) * step(rq.x, reach)
                    * (1.0 - rq.x / max(reach, 1e-3)));
        }
    }
    // blok dan rumput beterbangan ke sobekan
    for (int i = 0; i < 22; i++) {
        float fi = float(i), a = fi * 2.39996, k = fract(t * 0.45 + hash(vec2(fi, 7.0)));
        float grab = ss(0.9, 1.8, t - hash(vec2(fi, 8.0)) * 0.8);
        if (grab <= 0.0) continue;
        vec3 from = feet + vec3(cos(a), 0.05, sin(a)) * (25.0 + 120.0 * hash(vec2(fi, 9.0)));
        vec3 c = mix(from, R, k * k) + vec3(sin(a + k * 7.0), 0.0, cos(a + k * 7.0)) * 14.0 * k * (1.0 - k);
        vec3 tone = i % 3 == 0 ? vec3(0.35, 0.62, 0.25) : i % 3 == 1 ? vec3(0.52, 0.36, 0.24) : vec3(0.55, 0.55, 0.60);
        block(res, rd, c, 2.0 + 3.5 * hash(vec2(fi, 3.0)), tone, grab * ss(0.0, 0.1, k) * (1.0 - ss(0.8, 1.0, k)), wt * 3.0 + fi);
    }

    // karakter asli (skin pemain, tanpa perlengkapan) di posisi berdirinya
    float lift = liftAmount(t), air = ss(1.55, 2.1, t);
    float notice = ss(0.45, 0.8, t), brace = ss(1.0, 1.35, t) * (1.0 - air);
    Pose P = idlePose(wt);
    P.helmet = 0.0; P.jet = 0.0; P.thrust = 0.0;
    P.panic = ss(0.7, 1.0, t);
    P.head = mix(P.head, vec2(-0.65, 0.0), notice * (1.0 - air));
    P.armR = mix(P.armR, vec4(1.7, 0.35, 1.5, 0), notice * (1.0 - ss(1.0, 1.3, t))); // silau, menutup muka
    // menahan diri: kuda-kuda, badan condong menjauh
    P.armL = mix(P.armL, vec4(-0.7, 0.9, 0.5, 0), brace);
    P.armR = mix(P.armR, vec4(-0.7, 0.9, 0.5, 0), brace);
    P.legL = mix(P.legL, vec3(0.85, 0.15, 0.55), brace);
    P.legR = mix(P.legR, vec3(-0.65, 0.15, 0.35), brace);
    // terangkat: tangan menggapai tanah, kaki menendang
    float f1 = sin(t * 12.0), f2 = cos(t * 10.0);
    P.armL = mix(P.armL, vec4(2.4 + 0.5 * f1, 0.7, 0.4 + 0.3 * f2, 0), air);
    P.armR = mix(P.armR, vec4(0.9 - 0.8 * f1, 1.6 + 0.4 * f2, 0.6, 0), air);
    P.legL = mix(P.legL, vec3(0.7 * f2, 0.25, 0.7 + 0.4 * f1), air);
    P.legR = mix(P.legR, vec3(-0.7 * f2, 0.25, 0.7 - 0.4 * f1), air);
    P.head = mix(P.head, vec2(0.35 + 0.2 * f1, 0.5 * sin(t * 6.0)), air);
    vec3 target = R - vec3(0, 1.0 / PX, 0);
    vec3 base = mix(feet, target, lift) + vec3(0, ss(1.3, 1.8, t) * 1.2 / PX, 0);
    mat3 face = ry(Feet.w);
    float tumble = max(t - 1.7, 0.0);
    P.basis = face * rz(0.35 * sin(tumble * 3.0) * air + tumble * tumble * 0.5) * rx(-0.45 * brace + 1.1 * air) * ry(tumble * 1.3);
    P.pos = base + vec3(0, 12.0, 0) + P.basis * vec3(0, 6.0, 0);
    // meregang ke arah sobekan
    vec3 pull = normalize(R - P.pos);
    float stretch = 1.0 + 0.45 * ss(2.7, 3.6, t);
    vec3 toChar = rd * max(dot(P.pos, rd), 0.0) - P.pos;
    vec3 warped = normalize(P.pos + toChar - pull * dot(toChar, pull) * (1.0 - 1.0 / stretch));
    vec4 ch = astronaut(vec3(0), warped, P, normalize(vec3(-0.4, 0.85, 0.35)), vec3(0.92, 0.82, 1.05), vec3(0.75, 0.40, 1.0));
    // bayangan di tanah memudar saat terangkat
    if (rd.y < -0.001) {
        float g = (feet.y + 0.15) / rd.y;
        if (g > 0.0) blend(res, vec3(0), exp(-pow(length((rd * g - feet).xz) / 8.0, 2.0)) * 0.5 * (1.0 - air));
    }
    blend(res, ch.rgb, ch.a * ss(0.45, 0.75, t)); // muncul setelah kamera keluar dari mata
    blend(res, vec3(0.92, 0.88, 1.0), exp(-pow((t - 0.45) * 12.0, 2.0)) * 0.5);
    blend(res, vec3(1.0), ss(3.4, CLOSE_AT, t));
    return res;
}

// close-up ekspresif setelah dekat dengan sobekan
vec3 closeUp(vec2 frag) {
    float s = Screen.z - CLOSE_AT, wt = Screen.w;
    float asp = Screen.x / Screen.y;
    vec2 p = (frag - 0.5 * Screen.xy) / Screen.y;
    float beat = s < 0.85 ? 0.0 : s < 1.7 ? 1.0 : 2.0;
    float shake = beat == 0.0 ? 0.012 : 0.007;
    p += vec2(sin(wt * 53.0), cos(wt * 47.0)) * shake;

    // isi sobekan yang berputar dan tepi robeknya
    float r = length(p) + 1e-4, a = atan(p.y, p.x);
    vec3 col = nebula(rot(wt * 0.8 + 0.3 / r) * p * 1.7 + 9.0) * 1.5;
    col += speedLines(p, vec2(0), wt * (beat == 0.0 ? 1.8 : 1.2), 1.0);
    float rim = r - (0.62 + 0.14 * noise(vec2(a * 9.0, wt * 3.0))) * (beat == 2.0 ? 1.0 - ss(1.7, 2.5, s) * 0.7 : 1.15);
    col = mix(col, vec3(0.04, 0.0, 0.09), ss(0.0, 0.01, rim) * 0.75);
    col += vec3(0.90, 0.70, 1.0) * exp(-abs(rim) * 45.0);

    Pose P = idlePose(wt);
    P.panic = 1.0; P.helmet = 0.0; P.jet = 0.0; P.thrust = 0.0;
    float f1 = sin(wt * 17.0), f2 = cos(wt * 14.0);
    vec2 c; float h;
    if (beat == 0.0) { // wajah: kaget, mata membelalak
        h = mix(1.6, 1.95, ss(0.0, 0.85, s));
        P.head = vec2(0.04 * f1, 0.07 * f2);
        P.armL = vec4(1.9, 0.55, 2.1, 0); P.armR = vec4(1.9, 0.55, 2.1, 0);
        c = vec2(0.0, -0.02 - h * 0.31);
        P.basis = ry(0.12 * sin(wt * 3.0));
    } else if (beat == 1.0) { // meraih ke arah penonton, helm dan jetpack terpasang
        float k = s - 0.85;
        h = mix(1.0, 0.82, ss(0.0, 0.85, k));
        P.armR = vec4(1.15 + 0.1 * f1, 0.45, 0.05, 0);
        P.armL = vec4(2.6 + 0.4 * f1, 0.8, 0.5, 0);
        P.legL = vec3(0.6 * f2, 0.2, 0.9); P.legR = vec3(-0.6 * f2, 0.2, 0.7);
        P.head = vec2(-0.1, 0.1 * f1);
        P.helmet = ss(0.28, 0.45, k); P.jet = ss(0.45, 0.65, k);
        P.panic = 1.0 - 0.3 * ss(0.5, 0.8, k);
        P.basis = rz(0.32 + 0.08 * sin(wt * 5.0)) * rx(0.25) * ry(-0.35);
        c = vec2(-0.05, -0.12);
    } else { // tertelan: berputar mengecil ke pusat
        float k = ss(0.0, 0.8, s - 1.7);
        h = mix(0.8, 0.02, k * k);
        P.helmet = 1.0; P.jet = 1.0; P.thrust = 1.0;
        P.panic = 0.7;
        P.armL = vec4(2.8 + 0.2 * f1, 0.3, 0.2, 0); P.armR = vec4(2.8 + 0.2 * f2, 0.3, 0.2, 0);
        P.legL = vec3(0.3 * f1, 0.1, 0.4); P.legR = vec3(-0.3 * f1, 0.1, 0.4);
        P.basis = rz(k * k * 9.0) * rx(-1.1 * k) * ry(3.14159 * ss(0.0, 0.5, k));
        c = mix(vec2(0.0, -0.1), vec2(0.0), k);
    }
    P.pos = screenPos(c * Screen.y + 0.5 * Screen.xy, h * Screen.y);
    over(col, astronaut(vec3(0), screenRay(p * Screen.y + 0.5 * Screen.xy), P, normalize(vec3(-0.3, 0.4, 0.85)),
            vec3(0.72, 0.64, 0.80), vec3(0.65, 0.35, 1.0)));

    if (beat == 0.0) { // tanda seru kotak
        vec2 e = rot(-0.2) * (p - vec2(0.44, 0.22));
        float pop = ss(0.1, 0.25, s);
        float mark = max(step(abs(e.x), 0.028 * pop) * step(abs(e.y - 0.04), 0.09 * pop),
                         step(abs(e.x), 0.028 * pop) * step(abs(e.y + 0.11), 0.028 * pop));
        float edge = max(step(abs(e.x), 0.042 * pop) * step(abs(e.y - 0.04), 0.104 * pop),
                         step(abs(e.x), 0.042 * pop) * step(abs(e.y + 0.11), 0.042 * pop));
        col = mix(col, vec3(0.20, 0.02, 0.35), edge);
        col = mix(col, vec3(1.0, 0.85, 0.25), mark);
    }
    // kilatan di tiap pergantian bidikan dan di akhir
    float flash = exp(-s * 9.0) + exp(-pow((s - 0.85) * 16.0, 2.0)) + exp(-pow((s - 1.7) * 16.0, 2.0)) + ss(2.25, 2.5, s);
    return mix(col, vec3(0.95, 0.90, 1.0), clamp(flash, 0.0, 1.0));
}

void main() {
    // Java membuat satu pipeline per adegan dengan MODE tetap, jadi adegan lain dibuang oleh
    // compiler dan tiap program jauh lebih cepat dibuat di HP.
#ifdef MODE
    int mode = MODE;
#else
    int mode = int(Mode.x + 0.5);
#endif
    vec2 frag = gl_FragCoord.xy;
    if (mode == 0) fragColor = suitUp(frag);
    else if (mode == 1) fragColor = vec4(enter(frag), 1.0);
    else if (mode == 2) fragColor = vec4(arrive(frag), 1.0);
    else if (mode == 3) fragColor = landing(frag);
    else fragColor = Screen.z < CLOSE_AT ? skyRift(frag) : vec4(closeUp(frag), 1.0);
    fragColor.rgb = clamp(fragColor.rgb, 0.0, 1.0);
}
