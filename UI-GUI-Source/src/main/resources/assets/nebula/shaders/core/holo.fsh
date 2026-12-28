#version 330

// Proyektor hologram: cahaya, bingkai, dan partikel di sekitar layar kecil pada title screen.
layout(std140) uniform Holo {
    vec4 Screen; // lebar, tinggi, waktu, hover
    vec4 Box;    // kiri, bawah, lebar, tinggi (px, asal kiri bawah)
    vec4 Zoom;   // kemajuan zoom 0..1, 0, 0, 0
};

out vec4 fragColor;

float hash(float n) { return fract(sin(n * 91.3458) * 47453.5453); }
float box(vec2 p, vec2 b, float r) {
    vec2 q = abs(p) - b + r;
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
}

void main() {
    vec2 f = gl_FragCoord.xy;
    float t = Screen.z, hover = Screen.w, zoom = Zoom.x;
    vec2 half_ = Box.zw * 0.5, centre = Box.xy + half_;
    vec2 p = f - centre;
    float u = Box.w / 58.0; // satu piksel desain
    float d = box(p, half_ + 3.0 * u, 5.0 * u);
    vec3 cyan = vec3(0.35, 0.92, 1.0), violet = vec3(0.68, 0.38, 1.0);
    vec3 tint = mix(cyan, violet, 0.5 + 0.5 * sin(p.x / Box.z * 3.0 + t * 1.3));
    float fade = 1.0 - smoothstep(0.75, 1.0, zoom);
    float flicker = 0.93 + 0.07 * sin(t * 37.0) * sin(t * 13.0);

    vec3 col = vec3(0);
    float a = 0.0;
    // cahaya luar
    float glow = exp(-max(d, 0.0) / (7.0 * u)) * step(0.0, d) * (0.45 + 0.35 * hover);
    col += tint * glow; a += glow;
    // kaca hologram
    if (d < 0.0) {
        float scan = 0.5 + 0.5 * sin(p.y / u * 3.4 - t * 9.0);
        float sweep = exp(-pow((p.y / Box.w + 0.5 - fract(t * 0.45) * 1.4 + 0.2) * 14.0, 2.0));
        float edge = exp(d / (7.0 * u));
        vec3 glass = vec3(0.02, 0.09, 0.19) + tint * (0.08 * scan + 0.35 * sweep + 0.30 * edge);
        float ga = (0.66 + 0.25 * edge + 0.2 * sweep) * (1.0 - a);
        col += glass * ga; a += ga;
    }
    // garis tepi dan siku
    float line = exp(-abs(d) / (0.9 * u));
    col += tint * line * 0.9; a += line * 0.9;
    vec2 c = abs(p) - (half_ + 7.0 * u + 1.5 * u * sin(t * 3.0) + 2.0 * u * hover);
    float corner = exp(-abs(max(c.x, c.y)) / (0.8 * u)) * step(-11.0 * u, c.x) * step(-11.0 * u, c.y);
    col += vec3(0.85, 0.98, 1.0) * corner; a += corner;
    // proyektor di bawah: kerucut cahaya, cincin, dan partikel naik
    float baseY = -half_.y - 11.0 * u;
    float k = (p.y - baseY) / max(-half_.y - 3.0 * u - baseY, 1.0);
    if (k > 0.0 && k < 1.0) {
        float wide = mix(14.0 * u, half_.x, k);
        float x = abs(p.x) / wide;
        float ray = 0.6 + 0.4 * sin(p.x / wide * 17.0 + t * 2.0) * sin(p.x / wide * 7.0 - t * 3.0);
        float cone = (1.0 - smoothstep(0.75, 1.0, x)) * (0.55 - 0.3 * k) * ray * fade;
        col += cyan * cone; a += cone * 0.8;
    }
    vec2 e = vec2(p.x, (p.y - baseY) * 4.0);
    float r = length(e);
    float ring = exp(-abs(r - 17.0 * u) / (1.2 * u)) + exp(-abs(r - (6.0 + 16.0 * fract(t * 0.8)) * u) / u) * (1.0 - fract(t * 0.8))
            + exp(-r / (7.0 * u));
    col += tint * ring * fade; a += ring * fade * 0.8;
    for (int i = 0; i < 14; i++) {
        float n = float(i), life = fract(t * (0.25 + 0.3 * hash(n)) + hash(n + 3.0));
        vec2 at = vec2((hash(n + 7.0) - 0.5) * (Box.z + 16.0 * u) * (0.3 + 0.7 * life), baseY + life * (Box.w + 24.0 * u));
        float dot_ = exp(-length(p - at) / (0.9 * u)) * (1.0 - life) * fade;
        col += vec3(0.8, 0.97, 1.0) * dot_; a += dot_;
    }
    // gelombang dan kilatan saat masuk ke pengaturan
    if (zoom > 0.0) {
        for (int i = 0; i < 3; i++) {
            float grow = fract(zoom * 1.6 + float(i) / 3.0);
            float wave = exp(-abs(d - grow * 70.0 * u) / (1.5 * u)) * (1.0 - grow) * (1.0 - zoom);
            col += tint * wave * 1.4; a += wave;
        }
    }
    a = clamp(a, 0.0, 1.0);
    fragColor = vec4(clamp(col / max(a, 1e-3), 0.0, 1.0), a * flicker);
}
