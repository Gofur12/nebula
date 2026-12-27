#version 330

uniform sampler2D Sampler0;

layout(std140) uniform Glass {
    vec4 Rect;   // x, y, width, height (pixels)
    vec4 Params; // radius, time, alpha, blur
    vec4 Mouse;  // mouseX, mouseY, distortion, chromatic
};

out vec4 fragColor;

float box(vec2 p, vec2 half_, float r) {
    vec2 q = abs(p) - half_ + r;
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
}

// smooth union makes the droplets merge like liquid
float smin(float a, float b, float k) {
    float h = clamp(0.5 + 0.5 * (b - a) / k, 0.0, 1.0);
    return mix(b, a, h) - k * h * (1.0 - h);
}

float shape(vec2 p) {
    vec2 half_ = Rect.zw * 0.5;
    vec2 c = Rect.xy + half_;
    float t = Params.y;
    float k = max(Params.x, 12.0) * 1.4;
    float d = box(p - c, half_, Params.x);
    if (Params.x >= min(Rect.z, Rect.w) * 0.49) return d; // round logo lens stays a clean circle
    d += sin(p.x * 0.025 + t * 2.1) * sin(p.y * 0.031 - t * 1.7) * 2.5;
    // two droplets sliding along the top and bottom edges
    float s = k * 0.55;
    vec2 a = c + vec2(sin(t * 0.55) * half_.x * 0.8, half_.y);
    vec2 b = c + vec2(cos(t * 0.43) * half_.x * 0.8, -half_.y);
    d = smin(d, length(p - a) - s, k);
    d = smin(d, length(p - b) - s * 0.8, k);
    d = smin(d, length(p - Mouse.xy) - s * 0.6, k);
    return d;
}

vec3 frost(vec2 uv, float radius) {
    // Fixed two-ring kernel: 16 bilinear taps + center, no per-tap trig/sqrt.
    // Keeps the same blur footprint while reducing texture reads from 25 to 17.
    const vec2 dirs[8] = vec2[8](
        vec2( 1.0000,  0.0000), vec2( 0.7071,  0.7071),
        vec2( 0.0000,  1.0000), vec2(-0.7071,  0.7071),
        vec2(-1.0000,  0.0000), vec2(-0.7071, -0.7071),
        vec2( 0.0000, -1.0000), vec2( 0.7071, -0.7071)
    );
    vec2 px = radius / vec2(textureSize(Sampler0, 0));
    vec3 sum = texture(Sampler0, uv).rgb * 0.20;
    for (int i = 0; i < 8; ++i) {
        sum += texture(Sampler0, uv + dirs[i] * px * 0.55).rgb * 0.05;
        sum += texture(Sampler0, uv + dirs[i] * px).rgb * 0.05;
    }
    return sum;
}
void main() {
    vec2 p = gl_FragCoord.xy;
    float d = shape(p);
    float shadow = (1.0 - smoothstep(0.0, 28.0, d)) * 0.30;
    if (d > 0.0) {
        if (shadow <= 0.001) discard;
        fragColor = vec4(0.0, 0.0, 0.0, shadow * Params.z);
        return;
    }

    float bevel = max(min(Rect.z, Rect.w) * 0.11, 14.0);
    // Normal hanya dibutuhkan di dekat tepi; bagian tengah dilewati supaya ringan.
    vec2 n = vec2(0.0);
    if (d > -max(bevel, 3.0)) {
        n = vec2(shape(p + vec2(1.0, 0.0)) - shape(p - vec2(1.0, 0.0)),
                 shape(p + vec2(0.0, 1.0)) - shape(p - vec2(0.0, 1.0)));
        n = n / max(length(n), 0.0001);
    }

    float edge = pow(1.0 - clamp(-d / bevel, 0.0, 1.0), 2.0);
    vec2 size = vec2(textureSize(Sampler0, 0));
    vec2 bend = -n * edge * bevel * (0.6 + Mouse.z) / size;
    vec2 uv = p / size + bend;

    float radius = 3.0 + Params.w * 16.0;
    vec3 col = frost(uv, radius);
    vec2 split = n * edge * (2.0 + Mouse.w * 8.0) / size;
    col.r = mix(col.r, texture(Sampler0, uv + split).r, edge * 0.7);
    col.b = mix(col.b, texture(Sampler0, uv - split).b, edge * 0.7);

    col = mix(col, vec3(0.07, 0.06, 0.16), 0.26);            // keeps text readable
    float light = dot(n, normalize(vec2(-0.6, 0.8)));
    float rim = smoothstep(-3.0, -0.5, d);
    col += rim * (0.18 + 0.55 * abs(light));                  // specular rim
    col += edge * max(light, 0.0) * 0.22;
    vec3 rainbow = 0.5 + 0.5 * cos(6.2831 * (light * 0.5 + Params.y * 0.05) + vec3(0.0, 2.1, 4.2));
    col += rainbow * edge * 0.12;

    fragColor = vec4(col, Params.z);
}
