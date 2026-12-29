#version 330

layout(std140) uniform Nebula {
    vec4 Res;    // lebar, tinggi, waktu, mode
    vec4 Touch;  // kursor x, y, ketukan x, y (piksel, asal kiri bawah)
    vec4 Age;    // detik sejak ketukan
    vec4 ColorA;
    vec4 ColorB;
};

out vec4 fragColor;

float hash(vec2 p) { return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453); }

float noise(vec2 p) {
    vec2 i = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + vec2(1, 0)), f.x),
               mix(hash(i + vec2(0, 1)), hash(i + vec2(1, 1)), f.x), f.y);
}

float fbm(vec2 p) {
    float v = 0.0, a = 0.5;
    for (int i = 0; i < 4; i++) { v += a * noise(p); p = p * 2.03 + 7.1; a *= 0.5; }
    return v;
}

float stars(vec2 p, float density) {
    vec2 c = floor(p * density), f = fract(p * density) - 0.5;
    float h = hash(c);
    return step(0.93, h) * smoothstep(0.18, 0.0, length(f)) * (0.6 + 0.4 * sin(Res.z * 3.0 + h * 40.0));
}

void main() {
    vec2 uv = (gl_FragCoord.xy - 0.5 * Res.xy) / Res.y;
    // Keep the backdrop independent of the cursor position.
    vec2 m = vec2(0.0);
    vec2 t = (Touch.zw - 0.5 * Res.xy) / Res.y;
    float time = Res.z, age = Age.x;
    int mode = int(Res.w + 0.5);

    // gelombang kejut dari titik ketukan
    float d = length(uv - t);
    float ring = exp(-pow((d - age * 0.9) * 14.0, 2.0)) * exp(-age * 1.8);
    vec2 p = uv + normalize(uv - t + 1e-4) * ring * 0.08;

    vec3 col = vec3(0.025, 0.012, 0.06);

    if (mode == 0) {            // awan nebula yang berputar menjauhi kursor
        vec2 q = p + (p - m) * 0.10 / (1.0 + 12.0 * dot(p - m, p - m));
        float w = fbm(q * 2.0 + time * 0.05);
        float c = fbm(q * 3.0 + w * 2.0 - time * 0.04);
        col += ColorA.rgb * pow(c, 3.0) * 2.2 + ColorB.rgb * pow(w, 4.0) * 1.8;
        col += vec3(stars(p - m * 0.03, 26.0) + stars(p - m * 0.08, 14.0));
    } else if (mode == 1) {     // cyberspace: lantai grid menuju horizon
        float horizon = 0.02 + m.y * 0.08;
        if (p.y < horizon) {
            float z = 0.25 / (horizon - p.y);
            vec2 g = vec2((p.x - m.x * 0.15) * z, z + time * 0.6) * 4.0;
            vec2 line = abs(fract(g) - 0.5);
            float l = smoothstep(0.44, 0.5, max(line.x, line.y));
            col += mix(ColorA.rgb, ColorB.rgb, fract(z * 0.25)) * l * exp(-z * 0.25) * 1.3;
        } else {
            col += ColorA.rgb * pow(fbm(p * 3.0 + time * 0.03), 3.0) * 1.2;
            col += vec3(stars(p - m * 0.04, 22.0));
            float sun = length(p - vec2(m.x * 0.1, horizon + 0.17));
            col += ColorB.rgb * smoothstep(0.17, 0.165, sun) * (0.6 + 0.4 * step(0.35, fract(p.y * 26.0 - time)));
        }
        col += ColorB.rgb * exp(-abs(p.y - horizon) * 40.0) * 0.6;
    } else {                    // pusaran galaksi yang miring mengikuti kursor
        vec2 q = p - m * 0.12;
        q.y *= 1.7 + m.y * 0.6;
        float r = length(q), a = atan(q.y, q.x);
        float arm = pow(0.5 + 0.5 * cos(a * 3.0 - r * 16.0 + time * 0.8), 3.0);
        float dust = fbm(vec2(a * 3.0, r * 8.0 - time * 0.3));
        col += mix(ColorB.rgb, ColorA.rgb, smoothstep(0.0, 0.7, r)) * arm * dust * exp(-r * 2.2) * 3.2;
        col += vec3(1.0, 0.9, 1.0) * exp(-r * 14.0);
        float s = sin(time * 0.05), c = cos(time * 0.05);
        col += vec3(stars(mat2(c, -s, s, c) * q, 30.0) + stars(p, 16.0));
    }

    col += mix(ColorA.rgb, vec3(1.0), 0.4) * ring * 1.4;
    fragColor = vec4(col, 1.0);
}
