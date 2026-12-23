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
    // snap to a coarse grid so the glass edge is stair-stepped like the container art
    vec2 q = (floor((p - c) / 6.0) + 0.5) * 6.0;
    if (Params.x >= min(Rect.z, Rect.w) * 0.49) q = p - c; // round lens: no stair-step
    return box(q, half_, Params.x);
}

vec3 frost(vec2 uv, float radius) {
    vec2 px = radius / vec2(textureSize(Sampler0, 0));
    vec3 sum = texture(Sampler0, uv).rgb;
    for (int i = 1; i <= 24; i++) {
        float a = float(i) * 2.39996;
        float r = sqrt(float(i) / 24.0);
        sum += texture(Sampler0, uv + vec2(cos(a), sin(a)) * r * px).rgb;
    }
    return sum / 25.0;
}

void main() {
    vec2 p = gl_FragCoord.xy;
    float d = shape(p);
    float soft = box(p - Rect.xy - Rect.zw * 0.5, Rect.zw * 0.5, Params.x);
    float shadow = (1.0 - smoothstep(0.0, 28.0, d)) * 0.30;
    if (d > 0.0) {
        if (shadow <= 0.001) discard;
        fragColor = vec4(0.0, 0.0, 0.0, shadow * Params.z);
        return;
    }

    vec2 c = p - Rect.xy - Rect.zw * 0.5;
    vec2 h2 = Rect.zw * 0.5;
    vec2 n = vec2(box(c + vec2(1.0, 0.0), h2, Params.x) - box(c - vec2(1.0, 0.0), h2, Params.x),
                  box(c + vec2(0.0, 1.0), h2, Params.x) - box(c - vec2(0.0, 1.0), h2, Params.x));
    n = n / max(length(n), 0.0001);

    float bevel = max(min(Rect.z, Rect.w) * 0.11, 14.0);
    float edge = pow(1.0 - clamp(-soft / bevel, 0.0, 1.0), 2.0);
    vec2 size = vec2(textureSize(Sampler0, 0));
    vec2 bend = -n * edge * bevel * (0.6 + Mouse.z) / size;
    // slow liquid ripple
    vec2 ripple = vec2(sin(p.y * 0.025 + Params.y * 2.1), cos(p.x * 0.031 - Params.y * 1.7)) * 3.0 / size;
    vec2 uv = p / size + bend + ripple;

    float radius = 3.0 + Params.w * 16.0;
    vec3 col = frost(uv, radius);
    vec2 split = n * edge * (2.0 + Mouse.w * 8.0) / size;
    col.r = mix(col.r, texture(Sampler0, uv + split).r, edge * 0.7);
    col.b = mix(col.b, texture(Sampler0, uv - split).b, edge * 0.7);

    col = mix(col, vec3(0.07, 0.06, 0.16), 0.26);            // keeps text readable
    float light = dot(n, normalize(vec2(-0.6, 0.8)));
    float rim = smoothstep(-3.0, -0.5, soft);
    col += rim * (0.18 + 0.55 * abs(light));                  // specular rim
    col += edge * max(light, 0.0) * 0.22;
    vec3 rainbow = 0.5 + 0.5 * cos(6.2831 * (light * 0.5 + Params.y * 0.05) + vec3(0.0, 2.1, 4.2));
    col += rainbow * edge * 0.12;

    col += exp(-length(p - Mouse.xy) / 90.0) * 0.14;          // highlight follows the cursor
    col += pow(max(sin((p.x + p.y) * 0.006 - Params.y * 0.8), 0.0), 12.0) * 0.08; // moving sheen
    fragColor = vec4(col, Params.z);
}
