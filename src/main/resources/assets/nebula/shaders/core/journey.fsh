#version 330

// Perjalanan antar planet (loading dunia/server). Seluruhnya prosedural.
layout(std140) uniform Journey {
    vec4 Screen; // lebar, tinggi, waktu linimasa (detik), waktu nyata (detik)
};

out vec4 fragColor;

float hash(vec2 p) {
    vec3 q = fract(vec3(p.xyx) * 0.1031);
    q += dot(q, q.yzx + 33.33);
    return fract((q.x + q.y) * q.z);
}
float noise(vec2 p) {
    vec2 i = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + vec2(1, 0)), f.x),
               mix(hash(i + vec2(0, 1)), hash(i + vec2(1, 1)), f.x), f.y);
}
float fbm(vec2 p) {
    float v = 0.0, a = 0.5;
    for (int i = 0; i < 4; i++) { v += a * noise(p); p = p * 2.03 + 17.1; a *= 0.5; }
    return v;
}
// koordinat ubin referensi (360x162) ke ruang layar
vec2 rp(float x, float y) { return vec2(x - 180.0, 81.0 - y) / 162.0; }
float rs(float s) { return s / 162.0; }

vec3 nebula(vec2 p, float warm) {
    vec2 w = vec2(fbm(p * 1.6 + 3.0), fbm(p * 1.6 + 9.0));
    float n = fbm(p * 2.1 + w * 1.8);
    float m = fbm(p * 3.4 - w * 1.3 + 21.0);
    vec3 col = vec3(0.012, 0.006, 0.035);
    col += vec3(0.17, 0.03, 0.36) * smoothstep(0.34, 0.78, n);
    col += vec3(0.36, 0.02, 0.26) * smoothstep(0.50, 0.80, m) * smoothstep(-0.2, 0.7, abs(p.x) * 0.6 + p.y * 0.5);
    col += vec3(0.02, 0.06, 0.34) * smoothstep(0.40, 0.75, fbm(p * 1.3 + 40.0));
    col += vec3(0.45, 0.02, 0.70) * exp(-length((p - vec2(1.05, -0.45)) * vec2(1.3, 2.2)) * 2.2) * warm;
    col *= 1.0 - 0.55 * exp(-dot(p, p) * 3.0);
    col *= 0.68 * mix(0.45, 1.15, smoothstep(0.25, 0.75, fbm(p * 1.1 + 77.0)));
    vec2 sg = floor(p * 90.0);
    col += vec3(0.75, 0.7, 0.95) * step(0.985, hash(sg)) * hash(sg + 5.0) * 0.6;
    return col;
}

vec3 tint(float h) {
    if (h < 0.34) return vec3(0.45, 0.95, 1.0);
    if (h < 0.62) return vec3(0.86, 0.55, 1.0);
    return vec3(0.93, 0.95, 1.0);
}

// garis bintang radial dari pusat c
vec3 streaks(vec2 p, vec2 c, float count, float speed, float len, float width, float density, float seed) {
    vec2 q = p - c;
    float r = length(q) + 1e-4;
    float a = atan(q.y, q.x) / 6.2831853 + 0.5;
    float cell = floor(a * count);
    float h = hash(vec2(cell, seed));
    if (h > density) return vec3(0.0);
    float h2 = hash(vec2(cell, seed + 7.0));
    float ang = (cell + 0.25 + 0.5 * h2) / count;
    float d = abs(a - ang) * 6.2831853 * r;
    float z = fract(log(r + 0.04) * 0.75 - Screen.w * speed * (0.6 + h2) + h * 13.0);
    float body = smoothstep(1.0 - len, 1.0 - len * 0.55, z) * (1.0 - smoothstep(0.96, 1.0, z));
    float line = exp(-d * d / (width * width * (0.3 + r)));
    return tint(h2) * body * line * smoothstep(0.03, 0.22, r);
}
vec3 dust(vec2 p, vec2 c) {
    return streaks(p, c, 190.0, 0.07, 0.10, 0.0028, 0.45, 1.0)
         + streaks(p, c, 110.0, 0.12, 0.13, 0.0040, 0.35, 2.0)
         + streaks(p, c, 330.0, 0.04, 0.05, 0.0024, 0.40, 3.0) * 0.6;
}

// ---------- lubang hitam ----------
vec3 blackHole(vec2 p, vec3 bg, vec2 c, float R, float t) {
    vec2 q = p - c;
    float r = length(q);
    float tilt = 0.10 + 0.55 * smoothstep(3.05, 3.8, t);
    vec2 d = mat2(cos(tilt), sin(tilt), -sin(tilt), cos(tilt)) * q;
    vec3 col = bg;
    // halo lensa berputar
    float a = atan(q.y, q.x);
    float swirl = fbm(vec2(a * 5.0 + r / R * 3.0 - t * 2.0, r / R * 7.0));
    float halo = exp(-pow((r / R - 1.45) * 2.0, 2.0));
    col += mix(vec3(0.55, 0.35, 0.95), vec3(1.0, 0.75, 0.55), swirl) * halo * smoothstep(0.35, 0.75, swirl) * 0.95;
    col += vec3(0.25, 0.14, 0.5) * exp(-pow(r / R - 1.9, 2.0)) * 0.5;
    // bayangan + cincin foton
    col = mix(vec3(0.004, 0.002, 0.004), col, smoothstep(R * 0.985, R * 1.015, r));
    float ring = exp(-pow((r - R * 1.04) / (R * 0.035), 2.0));
    col += vec3(1.0, 0.82, 0.60) * ring * 0.95;
    // piringan akresi
    vec2 e = vec2(d.x, d.y / 0.17);
    float er = length(e) / R;
    float ea = atan(e.y, e.x);
    float lanes = 0.45 + 0.9 * noise(vec2(er * 17.0, ea * 1.5 - t * 3.0)) * noise(vec2(er * 41.0, ea * 3.0 - t * 5.0)) * 1.7;
    float band = smoothstep(0.98, 1.3, er) * (1.0 - smoothstep(2.7, 4.4, er));
    float front = step(d.y, 0.0);
    float visible = max(front, smoothstep(R * 0.98, R * 1.05, r));
    vec3 gold = mix(vec3(1.0, 0.93, 0.80), vec3(0.90, 0.46, 0.12), smoothstep(1.0, 2.2, er));
    col = mix(col, col * 0.4, band * visible * 0.6);
    col += gold * band * lanes * visible * 1.05;
    col += vec3(1.0, 0.85, 0.65) * exp(-length((d + vec2(R * 1.45, 0.0)) / vec2(R * 0.75, R * 0.2)) * 2.0) * 0.8;
    return col;
}

// ---------- planet kubus ----------
vec3 planetTex(int id, vec2 uv, float face) {
    vec2 g = floor((uv * 0.5 + 0.5) * 14.0);
    g = clamp(g, 0.0, 13.0);
    float s = float(id) * 31.0 + face * 7.0;
    float h = hash(g + s);
    float big = noise(g * 0.34 + s);
    float v = big * 0.7 + h * 0.3;
    if (id == 0) return mix(vec3(0.30, 0.09, 0.03), vec3(0.85, 0.37, 0.13), v);
    if (id == 1) return mix(vec3(0.05, 0.16, 0.55), vec3(0.25, 0.55, 0.95), v);
    if (id == 2) return mix(vec3(0.35, 0.66, 0.70), vec3(0.74, 0.96, 0.96), v);
    if (id == 3) return mix(vec3(0.60, 0.48, 0.30), vec3(0.93, 0.83, 0.60), hash(vec2(g.y, s)) * 0.75 + h * 0.25);
    if (id == 4) {
        float row = hash(vec2(floor(g.y * 0.6), 4.0));
        return mix(vec3(0.42, 0.24, 0.14), vec3(0.93, 0.85, 0.70), row * 0.85 + h * 0.15);
    }
    if (id == 5) return mix(vec3(0.98, 0.36, 0.02), vec3(1.0, 0.93, 0.35), smoothstep(0.25, 0.8, v));
    if (id == 6) return mix(vec3(0.62, 0.46, 0.20), vec3(1.0, 0.92, 0.65), v);
    if (id == 7) return mix(vec3(0.24, 0.24, 0.25), vec3(0.76, 0.76, 0.77), v);
    // Bumi
    float land = noise(g * 0.30 + 4.2 + face) * 0.65 + h * 0.15 + 0.32 * (1.0 - length(g - 6.5) / 9.0);
    vec3 c = land > 0.56 ? (h > 0.5 ? vec3(0.33, 0.66, 0.20) : vec3(0.22, 0.50, 0.15))
           : land > 0.49 ? vec3(0.89, 0.82, 0.54)
           : (h > 0.5 ? vec3(0.15, 0.48, 0.90) : vec3(0.12, 0.39, 0.82));
    if (hash(g + s + 91.0) > 0.91) c = vec3(0.95, 0.97, 0.98);
    return c;
}

mat3 rotY(float a) { float c = cos(a), s = sin(a); return mat3(c, 0, -s, 0, 1, 0, s, 0, c); }
mat3 rotX(float a) { float c = cos(a), s = sin(a); return mat3(1, 0, 0, 0, c, s, 0, -s, c); }

// s = setengah ukuran di layar
void cube(inout vec3 col, vec2 p, vec2 c, float s, int id, float yaw, float pitch) {
    vec2 q = (p - c) / max(s, 1e-4);
    if (id == 5) col += vec3(1.0, 0.55, 0.08) * exp(-length(q) * 1.6) * 0.75;
    if (abs(q.x) > 3.0 || abs(q.y) > 2.2) return;
    mat3 m = rotX(pitch) * rotY(yaw);
    vec3 ro = m * vec3(0.0, 0.0, 6.0);
    vec3 rd = m * normalize(vec3(q, -6.0));
    vec3 inv = 1.0 / rd;
    vec3 t0 = (-1.0 - ro) * inv, t1 = (1.0 - ro) * inv;
    vec3 lo = min(t0, t1), hi = max(t0, t1);
    float near = max(max(lo.x, lo.y), lo.z), far = min(min(hi.x, hi.y), hi.z);
    float hit = 1e9;
    if (near <= far && far > 0.0) {
        hit = near;
        vec3 h = ro + rd * near;
        vec3 ah = abs(h);
        vec2 uv; float face; vec3 n;
        if (ah.x >= ah.y && ah.x >= ah.z) { uv = h.zy; face = h.x > 0.0 ? 1.0 : 2.0; n = vec3(sign(h.x), 0, 0); }
        else if (ah.y >= ah.z) { uv = h.xz; face = h.y > 0.0 ? 3.0 : 4.0; n = vec3(0, sign(h.y), 0); }
        else { uv = h.xy; face = h.z > 0.0 ? 5.0 : 6.0; n = vec3(0, 0, sign(h.z)); }
        vec3 wn = transpose(m) * n;
        float light = id == 5 ? 1.05 : clamp(0.22 + 0.95 * max(dot(wn, normalize(vec3(-0.35, 0.55, 0.75))), 0.0), 0.0, 1.05);
        col = planetTex(id, uv, face) * light;
    }
    if (id == 3) { // cincin persegi Saturnus
        float tp = (-0.05 - ro.y) / rd.y;
        if (tp > 0.0 && tp < hit) {
            vec3 h = ro + rd * tp;
            float e = max(abs(h.x), abs(h.z));
            if (e > 1.35 && e < 2.15 && !(e > 1.68 && e < 1.80))
                col = mix(vec3(0.62, 0.52, 0.36), vec3(0.90, 0.82, 0.62), hash(vec2(floor(e * 9.0), 3.0)));
        }
    }
}

// lintasan: (t, x, y, ukuran) dalam koordinat ubin referensi
vec4 track(float t, vec4 k[6], int n) {
    if (t < k[0].x || t > k[n - 1].x) return vec4(0.0);
    for (int i = 0; i < n - 1; i++) {
        if (t <= k[i + 1].x) {
            float f = (t - k[i].x) / (k[i + 1].x - k[i].x);
            return vec4(1.0, mix(k[i].y, k[i + 1].y, f), mix(k[i].z, k[i + 1].z, f),
                        k[i].w * pow(k[i + 1].w / k[i].w, f));
        }
    }
    return vec4(0.0);
}
void planet(inout vec3 col, vec2 p, float t, int id, int n, vec4 k[6]) {
    vec4 v = track(t, k, n);
    if (v.x > 0.5) cube(col, p, rp(v.y, v.z), rs(v.w) * 0.86, id, 0.45 + 0.25 * t + float(id), 0.30);
}

void planets(inout vec3 col, vec2 p, float t) {
    planet(col, p, t, 1, 4, vec4[6](vec4(5.6,156,70,2), vec4(5.75,152,66,4), vec4(6.0,120,58,11), vec4(6.42,-30,20,40), vec4(0.0), vec4(0.0)));
    planet(col, p, t, 2, 5, vec4[6](vec4(5.8,181,80,1.5), vec4(6.25,219,76,8), vec4(6.5,260,72,15), vec4(6.75,335,78,34), vec4(6.95,440,90,60), vec4(0.0)));
    planet(col, p, t, 3, 5, vec4[6](vec4(6.0,194,82,1.5), vec4(6.5,155,92,5), vec4(6.75,127,98,12), vec4(7.0,72,108,22), vec4(7.4,-60,132,55), vec4(0.0)));
    planet(col, p, t, 4, 4, vec4[6](vec4(6.7,196,74,2), vec4(7.0,210,66,7), vec4(7.5,322,44,28), vec4(7.8,440,10,60), vec4(0.0), vec4(0.0)));
    planet(col, p, t, 0, 5, vec4[6](vec4(7.0,168,80,1.5), vec4(7.5,135,80,8), vec4(7.75,82,77,21), vec4(8.0,6,78,38), vec4(8.2,-90,76,62), vec4(0.0)));
    planet(col, p, t, 5, 5, vec4[6](vec4(7.5,192,88,2), vec4(7.75,208,93,6), vec4(8.0,238,100,13), vec4(8.25,308,110,29), vec4(8.55,440,150,60), vec4(0.0)));
    planet(col, p, t, 6, 5, vec4[6](vec4(7.75,170,74,1.5), vec4(8.25,140,64,7), vec4(8.5,97,54,17), vec4(8.75,18,34,34), vec4(9.0,-110,0,64), vec4(0.0)));
    planet(col, p, t, 7, 5, vec4[6](vec4(8.25,190,80,1.5), vec4(8.5,204,80,4), vec4(8.75,233,80,9), vec4(9.0,286,78,20), vec4(9.35,420,70,40), vec4(0.0)));
}

vec4 earthPose(float t) {
    vec4 k[6] = vec4[6](vec4(5.6,180,80,2.0), vec4(9.0,180,80,7), vec4(9.75,180,80,12),
                        vec4(10.0,178,72,30), vec4(10.5,165,62,135), vec4(11.2,120,40,520));
    return track(t, k, 6);
}

// ---------- peta saat menukik ----------
float seg(vec2 p, vec2 a, vec2 b) {
    vec2 pa = p - a, ba = b - a;
    return length(pa - ba * clamp(dot(pa, ba) / dot(ba, ba), 0.0, 1.0));
}
vec3 terrain(vec2 m) {
    vec2 cell = floor(m / 6.0) * 6.0 + 3.0;
    vec2 w = cell + (vec2(noise(cell / 23.0), noise(cell / 23.0 + 31.0)) - 0.5) * 16.0;
    float d = seg(w, vec2(80, -20), vec2(125, 55)) - 34.0;
    d = min(d, seg(w, vec2(125, 55), vec2(180, 92)) - 17.0);
    d = min(d, seg(w, vec2(195, 110), vec2(245, 140)) - 38.0);
    d = min(d, seg(w, vec2(245, 135), vec2(292, 98)) - 16.0);
    d = min(d, seg(w, vec2(292, 98), vec2(348, 62)) - 12.0);
    d = min(d, seg(w, vec2(318, -10), vec2(372, 10)) - 16.0);
    d = min(d, seg(w, vec2(70, 205), vec2(140, 185)) - 22.0);
    d = min(d, seg(w, vec2(-80, 60), vec2(-10, 10)) - 30.0);
    d = min(d, seg(w, vec2(410, 130), vec2(470, 190)) - 34.0);
    float h = hash(cell);
    if (d > 10.0) return mix(vec3(0.15, 0.40, 0.73), vec3(0.19, 0.46, 0.80), h);
    if (d > 4.0) return vec3(0.22, 0.56, 0.90) + h * 0.03;
    if (d > -3.0) return mix(vec3(0.83, 0.77, 0.50), vec3(0.93, 0.87, 0.60), h);
    float stone = min(length((w - vec2(124, 44)) / vec2(1.45, 1.0)), length((w - vec2(246, 140)) / vec2(1.5, 1.0)));
    if (stone < 17.0) return mix(vec3(0.42, 0.43, 0.42), vec3(0.50, 0.51, 0.49), h);
    if (stone < 27.0 || d > -11.0 && h > 0.6) return mix(vec3(0.21, 0.44, 0.13), vec3(0.24, 0.50, 0.15), h);
    return mix(vec3(0.33, 0.62, 0.20), vec3(0.39, 0.69, 0.23), h);
}
vec3 mapView(vec2 p, float t) {
    float zoom = t < 12.0 ? mix(0.47, 0.75, (t - 11.3) / 0.7) : mix(0.75, 1.27, (t - 12.0) / 1.2);
    vec2 ref = vec2(p.x * 162.0 + 180.0, 81.0 - p.y * 162.0);
    vec2 m = (ref - vec2(180, 81)) / zoom + vec2(180, 81);
    vec3 col = terrain(m);
    // awan kotak
    float cz = 1.0 + (t - 11.3) * 1.6;
    vec2 cp = (ref - vec2(180, 81)) / cz + vec2(180, 81);
    vec2 cc = floor(cp / 38.0);
    float cloud = step(0.70, noise(cc * 0.73 + 5.0) * 0.6 + hash(cc) * 0.4);
    col = mix(col, vec3(0.93, 0.96, 0.99), cloud * 0.78 * (1.0 - smoothstep(12.0, 12.6, t)));
    vec3 sky = vec3(0.49, 0.73, 0.87) + 0.025 * hash(floor(ref / 46.0));
    return mix(col, sky, 1.0 - smoothstep(11.25, 11.75, t));
}

void main() {
    float t = Screen.z;
    vec2 p = (gl_FragCoord.xy - 0.5 * Screen.xy) / Screen.y;
    vec3 col;

    if (t < 0.0) {                        // latar saat rakitan karakter
        col = nebula(p + vec2(Screen.w * 0.008, 0.0), 0.7) + dust(p, vec2(0.0)) * 0.7;
        fragColor = vec4(clamp(col, 0.0, 1.0), 1.0);
        return;
    }
    if (t < 4.05) {                       // nebula, Mars, lubang hitam
        col = nebula(p + vec2(t * 0.008, 0.0), 1.0);
        float R = 0.0;
        if (t > 0.85) R = t < 1.3 ? mix(0.01, 0.095, smoothstep(0.85, 1.3, t))
                        : t < 2.75 ? mix(0.095, 0.14, (t - 1.3) / 1.45)
                        : t < 3.0 ? mix(0.14, 0.25, (t - 2.75) / 0.25)
                        : 0.25 * pow(11.0, clamp((t - 3.0) / 0.55, 0.0, 1.0));
        float warp = smoothstep(1.5, 2.9, t);
        col += dust(p, vec2(0.0)) * (1.0 - 0.4 * warp);
        col += (streaks(p, vec2(0.0), 170.0, 0.45, 0.45, 0.0042, 0.62, 11.0)
              + streaks(p, vec2(0.0), 90.0, 0.65, 0.55, 0.0062, 0.45, 12.0)) * warp * 1.15;
        vec2 c = mix(vec2(0.0), vec2(-0.25, 0.42), smoothstep(3.0, 3.55, t));
        if (R > 0.0) col = blackHole(p, col, c, R, t);
        vec4 k[6] = vec4[6](vec4(0.0,46,112,21), vec4(1.0,70,110,22), vec4(1.75,65,111,22),
                            vec4(2.5,82,121,19), vec4(3.0,100,142,16), vec4(3.3,120,185,12));
        vec4 v = track(t, k, 6);
        if (v.x > 0.5) cube(col, p, rp(v.y, v.z), rs(v.w), 0, 0.55 + t * 0.35, 0.32);
        if (t > 3.3) {
            float go = smoothstep(3.3, 3.5, t);
            vec2 q = p - vec2(0.78 + (t - 3.3) * 0.35, -0.3);
            float along = dot(q, vec2(0.80, 0.60));
            float across = dot(q, vec2(-0.60, 0.80)) + along * along * 0.08;
            float wide = 0.30 - 0.10 * clamp(t - 3.5, 0.0, 1.0);
            float lanes = 0.25 + 1.5 * noise(vec2(across * 75.0, along * 1.2 - t * 2.0)) * noise(vec2(across * 180.0, along * 2.0));
            vec3 band = mix(vec3(0.95, 0.52, 0.15), vec3(1.0, 0.92, 0.72), noise(vec2(across * 30.0, 3.0)))
                      * lanes * exp(-pow(across / wide, 4.0));
            col = mix(col, band, go);
        }
        col *= 1.0 - smoothstep(3.7, 4.05, t);
    } else if (t < 5.55) {                // warp
        float s = t - 4.05;
        float a = atan(p.y, p.x);
        float r = length(p);
        col = vec3(0.015, 0.004, 0.028);
        float wedge = smoothstep(0.45, 0.8, noise(vec2(a * 3.2 + s * 1.3, 2.0)));
        col += vec3(0.45, 0.17, 0.60) * wedge * smoothstep(0.04, 0.75, r) * (0.65 + 0.7 * exp(-pow(a - 0.05, 2.0) * 5.0) * smoothstep(0.6, 1.0, s));
        col += streaks(p, vec2(0.0), 200.0, 0.9, 0.72, 0.0026, 0.55, 21.0) * 1.3;
        col += streaks(p, vec2(0.0), 120.0, 1.25, 0.62, 0.0038, 0.40, 22.0) * 1.2;
        col += streaks(p, vec2(0.0), 60.0, 0.7, 0.78, 0.0065, 0.40, 23.0);
        col *= smoothstep(0.01, 0.16, r);
        col *= smoothstep(0.0, 0.2, s) * (1.0 - smoothstep(1.3, 1.45, s));
    } else if (t < 11.2) {                // deretan planet menuju Bumi
        col = nebula(p * 0.8 + vec2(2.3, 5.1), 0.0) * 0.5;
        col += vec3(0.09, 0.0, 0.015) * exp(-length(p - vec2(-1.05, 0.5)) * 2.0);
        col += dust(p, vec2(0.0));
        vec4 e = earthPose(t);
        if (e.x > 0.5) {
            float pitch = mix(0.30, 0.55, smoothstep(9.8, 10.3, t)) * (1.0 - smoothstep(10.4, 10.9, t) * 0.8);
            float yaw = mix(0.35 + 0.12 * sin(t), 0.04, smoothstep(9.7, 10.4, t));
            col += vec3(0.1, 0.35, 0.6) * exp(-length(p - rp(e.y, e.z)) / rs(e.w) * 2.2) * 0.35 * (1.0 - smoothstep(10.0, 10.6, t));
            cube(col, p, rp(e.y, e.z), rs(e.w), 8, yaw, pitch);
        }
        planets(col, p, t);
        col *= smoothstep(5.55, 5.9, t);
        col = mix(col, vec3(0.49, 0.73, 0.87) + 0.03 * hash(floor(p * 3.5)), smoothstep(10.8, 11.2, t));
    } else {
        col = mapView(p, t);
        col *= 1.0 - smoothstep(13.05, 13.5, t) * 0.92;
    }
    col *= smoothstep(0.0, 0.3, t);
    fragColor = vec4(clamp(col, 0.0, 1.0), 1.0);
}
