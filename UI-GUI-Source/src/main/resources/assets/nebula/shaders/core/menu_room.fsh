#version 330

layout(std140) uniform Room {
    vec4 Res;   // lebar, tinggi, waktu, alpha
};

out vec4 fragColor;

float hash(float a, float b) { return fract(sin(a * 12.9898 + b * 78.233) * 43758.5453); }

float noise(vec2 p) {
    float ix = floor(p.x), iy = floor(p.y), fx = fract(p.x), fy = fract(p.y);
    fx = fx * fx * (3.0 - 2.0 * fx);
    fy = fy * fy * (3.0 - 2.0 * fy);
    return mix(mix(hash(ix, iy), hash(ix + 1.0, iy), fx),
               mix(hash(ix, iy + 1.0), hash(ix + 1.0, iy + 1.0), fx), fy);
}

float fbm(vec2 p) {
    float v = 0.0, a = 0.5;
    for (int i = 0; i < 4; i++) { v += a * noise(p); p = p * 2.03 + vec2(7.1, 3.7); a *= 0.5; }
    return v;
}

vec3 rgb(float r, float g, float b) { return vec3(r / 255.0, g / 255.0, b / 255.0); }

float seg(vec2 p, vec2 a, vec2 b) {
    vec2 pa = p - a, ba = b - a;
    return length(pa - ba * clamp(dot(pa, ba) / dot(ba, ba), 0.0, 1.0));
}

float fill(float d) { return clamp(0.5 - d, 0.0, 1.0); }

// sisi kiri garis a->b (searah jarum jam di layar) bernilai negatif di dalam
float edge(vec2 p, vec2 a, vec2 b) {
    vec2 e = b - a;
    return ((p.x - a.x) * e.y - (p.y - a.y) * e.x) / length(e);
}

float quad(vec2 p, vec2 a, vec2 b, vec2 c, vec2 d) {
    return max(max(edge(p, a, b), edge(p, b, c)), max(edge(p, c, d), edge(p, d, a)));
}

vec3 neon(vec3 col, float d, float width, vec3 tint, float glow) {
    col = mix(col, mix(tint, vec3(1.0, 1.0, 1.0), 0.35), fill(d - width));
    return col + tint * exp(-max(d - width, 0.0) / 6.0) * glow;
}

float windowShape(vec2 p) {
    float x = 640.0 - abs(p.x - 640.0);
    float d = max(max(155.0 - x, 75.0 - p.y), p.y - 388.0);
    d = max(d, edge(vec2(x, p.y), vec2(155.0, 148.0), vec2(232.0, 75.0)));
    d = max(d, edge(vec2(x, p.y), vec2(218.0, 388.0), vec2(155.0, 340.0)));
    return d;
}

vec3 space(vec2 p, float t) {
    float a = fbm(p / 190.0 + vec2(t * 0.012, 0.0));
    float b = fbm(p / 90.0 + vec2(a * 2.0, a));
    float right = smoothstep(300.0, 1100.0, p.x);
    vec3 col = mix(rgb(58.0, 27.0, 72.0), rgb(30.0, 34.0, 92.0), right);
    col = mix(col, rgb(24.0, 22.0, 62.0), smoothstep(0.35, 0.65, a));
    col += mix(rgb(70.0, 18.0, 48.0), rgb(30.0, 30.0, 80.0), right) * smoothstep(0.45, 0.8, b);
    col += rgb(52.0, 22.0, 120.0) * exp(-length((p - vec2(960.0, 390.0)) / vec2(230.0, 110.0)) * 1.6);

    // bintang titik
    float cx = floor((p.x + t * 6.0) / 34.0), cy = floor(p.y / 34.0);
    vec2 s = vec2((cx + 0.15 + 0.7 * hash(cx, cy + 3.0)) * 34.0 - t * 6.0,
                  (cy + 0.15 + 0.7 * hash(cx + 5.0, cy)) * 34.0);
    if (hash(cx, cy) > 0.45) {
        float tw = 0.6 + 0.4 * sin(t * 2.0 + hash(cy, cx) * 30.0);
        col += rgb(215.0, 225.0, 255.0) * fill(length(p - s) - 1.0 - 1.6 * hash(cx + 9.0, cy)) * tw;
    }
    // bintang garis pendek yang melaju ke kiri
    for (int k = 0; k < 2; k++) {
        float speed = k == 0 ? 34.0 : 62.0;
        float gx = floor((p.x + t * speed) / 96.0), gy = floor((p.y + float(k) * 23.0) / 46.0);
        if (hash(gx + float(k) * 17.0, gy) < 0.6) continue;
        float x = (gx + 0.2 + 0.6 * hash(gy, gx)) * 96.0 - t * speed;
        float y = (gy + 0.2 + 0.6 * hash(gx, gy + 11.0)) * 46.0 - float(k) * 23.0;
        float d = seg(p, vec2(x - 6.0, y), vec2(x + 6.0, y)) - 2.4;
        vec3 tint = hash(gx, gy + 2.0) > 0.7 ? rgb(140.0, 220.0, 255.0) : rgb(240.0, 240.0, 255.0);
        col = mix(col, tint, fill(d));
        col += tint * exp(-max(d, 0.0) / 3.0) * 0.12;
    }
    return col;
}

vec3 earthTex(float u, float v, float face) {
    float cx = floor(u * 11.0), cy = floor(v * 11.0);
    float n = noise(vec2(cx / 2.6 + face * 5.3, cy / 2.6 + face * 2.1));
    float fine = hash(cx + face * 31.0, cy);
    vec3 col = mix(rgb(34.0, 104.0, 196.0), rgb(52.0, 134.0, 224.0), fine);
    if (n > 0.53) col = mix(rgb(62.0, 122.0, 40.0), rgb(128.0, 172.0, 62.0), fine);
    if (n > 0.50 && n <= 0.53) col = rgb(206.0, 194.0, 120.0);
    if (fine > 0.90) col = rgb(225.0, 236.0, 245.0);
    return col;
}

vec3 cubeTex(int kind, float u, float v, float face) {
    if (kind == 0) return earthTex(u, v, face);
    float fine = hash(floor(u * 10.0) + face * 13.0, floor(v * 10.0));
    if (kind == 2) return mix(rgb(22.0, 66.0, 150.0), rgb(48.0, 108.0, 200.0), fine);
    float band = hash(floor(v * 7.0), 4.0);
    return mix(rgb(160.0, 124.0, 76.0), rgb(232.0, 208.0, 148.0), band * 0.8 + fine * 0.2);
}

// kubus 3D: kind 0 bumi, 1 saturnus bercincin, 2 kubus biru kecil
vec3 cube(vec3 col, vec2 p, vec2 c, float half_, float yaw, float pitch, int kind) {
    vec2 q = (p - c) / half_;
    if (abs(q.x) > 2.6 || abs(q.y) > 2.2) return col;
    float sy = sin(yaw), cyw = cos(yaw), sp = sin(pitch), cp = cos(pitch);
    // sinar dari kamera, diputar ke ruang kubus
    vec3 o = vec3(q.x, q.y * cp + 6.0 * sp, q.y * sp - 6.0 * cp);
    vec3 d = vec3(0.0, -sp, cp);
    o = vec3(o.x * cyw - o.z * sy, o.y, o.x * sy + o.z * cyw);
    d = vec3(d.x * cyw - d.z * sy, d.y, d.x * sy + d.z * cyw);
    d = vec3(abs(d.x) < 0.0001 ? 0.0001 : d.x, abs(d.y) < 0.0001 ? 0.0001 : d.y, abs(d.z) < 0.0001 ? 0.0001 : d.z);

    float tx = (d.x > 0.0 ? -1.0 - o.x : 1.0 - o.x) / d.x;
    float ty = (d.y > 0.0 ? -1.0 - o.y : 1.0 - o.y) / d.y;
    float tz = (d.z > 0.0 ? -1.0 - o.z : 1.0 - o.z) / d.z;
    float fx = (d.x > 0.0 ? 1.0 - o.x : -1.0 - o.x) / d.x;
    float fy = (d.y > 0.0 ? 1.0 - o.y : -1.0 - o.y) / d.y;
    float fz = (d.z > 0.0 ? 1.0 - o.z : -1.0 - o.z) / d.z;
    float near = max(max(tx, ty), tz), far = min(min(fx, fy), fz);
    float depth = 1000.0;
    if (near < far) {
        vec3 h = o + d * near;
        float u, v, face, light;
        if (near == tx)      { u = h.z; v = h.y; face = d.x > 0.0 ? 1.0 : 2.0; light = 0.62; }
        else if (near == ty) { u = h.x; v = h.z; face = d.y > 0.0 ? 3.0 : 4.0; light = d.y > 0.0 ? 1.05 : 0.48; }
        else                 { u = h.x; v = h.y; face = d.z > 0.0 ? 5.0 : 6.0; light = 0.98; }
        col = cubeTex(kind, u * 0.5 + 0.5, v * 0.5 + 0.5, face) * light;
        depth = near;
    }
    if (kind == 1) {
        float tr = -o.y / d.y;
        vec3 h = o + d * tr;
        float r = max(abs(h.x), abs(h.z));
        if (tr < depth && r > 1.35 && r < 1.85 && (r < 1.55 || r > 1.65)) col = rgb(214.0, 190.0, 140.0);
    }
    return col;
}

vec3 wall(vec3 col, vec2 p) {
    float left = p.x < 640.0 ? 1.0 : 0.0;
    vec2 m = vec2(640.0 - abs(p.x - 640.0), p.y);
    float d = quad(m, vec2(0.0, 18.0), vec2(142.0, 94.0), vec2(142.0, 410.0), vec2(0.0, 512.0));
    col = mix(col, mix(rgb(33.0, 40.0, 56.0), rgb(38.0, 46.0, 63.0), left), fill(d));
    col = mix(col, rgb(70.0, 80.0, 102.0), fill(seg(m, vec2(140.0, 94.0), vec2(140.0, 402.0)) - 3.0));
    col = mix(col, rgb(52.0, 62.0, 82.0), fill(seg(m, vec2(0.0, 16.0), vec2(142.0, 93.0)) - 1.5));
    float door = quad(m, vec2(30.0, 146.0), vec2(114.0, 178.0), vec2(114.0, 434.0), vec2(30.0, 464.0));
    col = mix(col, rgb(17.0, 22.0, 36.0), fill(door));
    col = mix(col, rgb(46.0, 56.0, 78.0), fill(abs(door) - 1.5));
    col = neon(col, seg(m, vec2(41.0, 154.0), vec2(105.0, 176.0)), 3.2, rgb(40.0, 205.0, 255.0), 0.55);
    col = neon(col, seg(m, vec2(70.0, 166.0), vec2(70.0, 432.0)), 1.0, rgb(30.0, 110.0, 235.0), 0.35);
    return col;
}

vec3 floorArea(vec3 col, vec2 p, float t) {
    if (p.y < 396.0) return col;
    col = mix(rgb(27.0, 33.0, 49.0), rgb(18.0, 22.0, 35.0), smoothstep(400.0, 576.0, p.y));
    // grid perspektif menuju titik hilang
    float z = (p.y - 300.0);
    float gx = (p.x - 640.0) / z * 2.55;
    float gy = 900.0 / z;
    float lx = abs(fract(gx + 0.5) - 0.5) * z / 2.55;
    float ly = abs(fract(gy) - 0.5) * z * z / 900.0;
    col = mix(col, rgb(56.0, 68.0, 94.0), max(fill(lx - 0.9), fill(ly - 0.8)) * 0.75);

    // konsol kiri dan kanan
    vec2 m = vec2(640.0 - abs(p.x - 640.0), p.y);
    float plate = quad(m, vec2(200.0, 455.0), vec2(398.0, 455.0), vec2(419.0, 500.0), vec2(181.0, 500.0));
    col = mix(col, mix(rgb(62.0, 74.0, 104.0), rgb(40.0, 48.0, 72.0), smoothstep(455.0, 500.0, p.y)), fill(plate));
    col = neon(col, seg(m, vec2(183.0, 501.0), vec2(417.0, 501.0)), 1.6, rgb(50.0, 200.0, 255.0), 0.4);

    // garis neon cyan di belakang dan magenta di samping
    col = neon(col, seg(p, vec2(197.0, 409.0), vec2(1085.0, 409.0)), 2.2, rgb(40.0, 205.0, 255.0), 0.6);
    col = neon(col, seg(m, vec2(196.0, 410.0), vec2(-10.0, 554.0)), 2.6, rgb(205.0, 80.0, 245.0), 0.55);

    // cincin di bawah kubus kecil
    vec2 e = (p - vec2(640.0, 427.0)) / vec2(76.0, 17.0);
    float d = abs(length(e) - 1.0) * 17.0;
    float arc = smoothstep(-0.3, 0.3, sin(atan(e.y, e.x) - t * 2.2) + 0.55);
    col = neon(col, d + (1.0 - arc) * 8.0, 1.6, rgb(45.0, 190.0, 255.0), 0.5);
    float inner = abs(length((p - vec2(640.0, 427.0)) / vec2(52.0, 11.0)) - 1.0) * 11.0;
    col = neon(col, inner, 1.0, rgb(45.0, 190.0, 255.0), 0.35);
    // cincin lantai depan
    float front = abs(length((p - vec2(640.0, 500.0)) / vec2(115.0, 25.0)) - 1.0) * 25.0;
    col = neon(col, front, 0.9, rgb(60.0, 215.0, 255.0), 0.4);
    return col;
}

vec3 bars(vec3 col, vec2 p, float t) {
    for (int side = 0; side < 2; side++) {
        float x0 = side == 0 ? 230.0 : 910.0;
        float i = floor((p.x - x0) / 12.0);
        if (p.y < 396.0 || p.y > 462.0 || p.x < x0 - 12.0 || p.x > x0 + 156.0) continue;
        col += rgb(40.0, 170.0, 255.0) * 0.10 * exp(-abs(p.y - 432.0) / 22.0);
        if (i < 0.0 || i > 11.0) continue;
        float s = t * 5.0, a = floor(s), f = fract(s);
        float id = i + float(side) * 20.0;
        float height = 7.0 + 35.0 * mix(hash(id, a), hash(id, a + 1.0), f * f * (3.0 - 2.0 * f));
        float cx = x0 + i * 12.0 + 4.0;
        float d = max(abs(p.x - cx) - 3.6, abs(p.y - (450.0 - height * 0.5)) - height * 0.5);
        col = mix(col, rgb(105.0, 228.0, 255.0), fill(d));
    }
    return col;
}

float travel(float start, float speed, float t) { return mod(start - speed * t + 180.0, 1780.0) - 180.0; }

vec3 room(vec2 p, float t) {
    vec3 col = mix(rgb(17.0, 21.0, 33.0), rgb(24.0, 29.0, 44.0), smoothstep(0.0, 90.0, p.y));
    vec2 top = vec2(640.0 - abs(p.x - 640.0), p.y);
    col = mix(col, rgb(26.0, 34.0, 52.0), fill(quad(top, vec2(0.0, 0.0), vec2(230.0, 70.0), vec2(152.0, 92.0), vec2(0.0, 16.0))));
    col = mix(col, rgb(54.0, 66.0, 92.0), fill(seg(top, vec2(0.0, 0.0), vec2(230.0, 70.0)) - 2.5));
    col = floorArea(col, p, t);
    col = wall(col, p);

    float w = windowShape(p);
    // bingkai
    col = mix(col, rgb(38.0, 52.0, 78.0), fill(w - 13.0));
    col = mix(col, rgb(98.0, 126.0, 166.0), fill(w - 8.0));
    col += rgb(70.0, 160.0, 230.0) * exp(-abs(w - 9.0) / 4.0) * 0.28;
    if (w < 1.0) {
        vec3 sky = space(p, t) * 0.92;
        sky = cube(sky, p, vec2(travel(712.0, 178.0, t), 190.0 + 4.0 * sin(t * 0.63)), 61.0,
                   0.55 + t * 0.6283, 0.42, 0);
        sky = cube(sky, p, vec2(travel(1596.0, 176.0, t), 134.0), 25.0, 0.7 + t * 0.6283, 0.40, 1);
        sky = cube(sky, p, vec2(travel(1156.0, 177.0, t), 296.0), 16.0, 0.4 + t * 0.6283, 0.36, 2);
        col = mix(col, sky, fill(w));
        col += rgb(120.0, 190.0, 255.0) * exp(-abs(w) / 2.0) * 0.45;
    }
    // tiang pemisah jendela
    float post = min(abs(p.x - 450.0), abs(p.x - 830.0));
    if (w < 6.0) {
        col = mix(col, rgb(52.0, 72.0, 104.0), fill(post - 7.0));
        col = mix(col, rgb(100.0, 140.0, 185.0), fill(abs(post - 5.0) - 1.4));
    }

    // lampu plafon
    vec2 m = vec2(640.0 - abs(p.x - 640.0), p.y);
    float lamp = min(seg(m, vec2(332.0, 9.0), vec2(470.0, 59.0)), seg(p, vec2(562.0, 30.0), vec2(718.0, 30.0)));
    col = mix(col, rgb(238.0, 246.0, 255.0), fill(lamp - 5.5));
    col += rgb(100.0, 160.0, 255.0) * exp(-max(lamp - 5.5, 0.0) / 7.0) * 0.55 * (1.0 - fill(lamp - 5.5));

    col = bars(col, p, t);
    col = cube(col, p, vec2(640.0, 423.0 + 3.0 * sin(t * 1.8)), 27.0, 0.5 + t * 0.9, 0.38, 0);
    return col;
}

void main() {
    float scale = max(Res.x / 1280.0, Res.y / 576.0);
    vec2 screen = vec2(gl_FragCoord.x, Res.y - gl_FragCoord.y);
    vec2 p = (screen - Res.xy * 0.5) / scale + vec2(640.0, 288.0);
    fragColor = vec4(room(p, Res.z), Res.w);
}
