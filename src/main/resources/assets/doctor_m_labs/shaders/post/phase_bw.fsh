#version 330
#extension GL_ARB_separate_shader_objects : require

uniform sampler2D InSampler;

layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;

float luma(vec3 c) {
    return dot(c, vec3(0.299, 0.587, 0.114));
}

void main() {
    vec2 uv = texCoord;
    vec2 px = 1.0 / vec2(textureSize(InSampler, 0));

    // ---- 轻微色散 ----
    vec2 centered = uv * 2.0 - 1.0;
    float dist = length(centered);
    vec2 dir = centered * 0.0022 * dist;
    vec3 col;
    col.r = texture(InSampler, uv + dir).r;
    col.g = texture(InSampler, uv).g;
    col.b = texture(InSampler, uv - dir).b;

    // ---- 保留暗部，只做对比度拉伸 ----
    float g = luma(col);
    g = smoothstep(0.06, 0.92, g);
    g = clamp((g - 0.5) * 1.25 + 0.5, 0.0, 1.0);

    // ---- 深海军蓝 → 冷白：相位配色 ----
    vec3 darkC  = vec3(0.045, 0.075, 0.130);
    vec3 lightC = vec3(0.860, 0.930, 1.000);
    vec3 phase = mix(darkC, lightC, g);

    // ---- Sobel 边缘 → 亮青色轮廓光 ----
    float tl = luma(texture(InSampler, uv + px * vec2(-1.0, -1.0)).rgb);
    float tc = luma(texture(InSampler, uv + px * vec2( 0.0, -1.0)).rgb);
    float tr = luma(texture(InSampler, uv + px * vec2( 1.0, -1.0)).rgb);
    float ml = luma(texture(InSampler, uv + px * vec2(-1.0,  0.0)).rgb);
    float mr = luma(texture(InSampler, uv + px * vec2( 1.0,  0.0)).rgb);
    float bl = luma(texture(InSampler, uv + px * vec2(-1.0,  1.0)).rgb);
    float bc = luma(texture(InSampler, uv + px * vec2( 0.0,  1.0)).rgb);
    float br = luma(texture(InSampler, uv + px * vec2( 1.0,  1.0)).rgb);

    float gx = -tl - 2.0 * ml - bl + tr + 2.0 * mr + br;
    float gy = -tl - 2.0 * tc - tr + bl + 2.0 * bc + br;
    float edge = clamp(length(vec2(gx, gy)), 0.0, 1.0);

    float rim = smoothstep(0.12, 0.60, edge);
    phase += vec3(0.35, 0.55, 0.85) * rim * 0.80;

    // ---- 高光外扩 ----
    float bright = smoothstep(0.62, 1.0, g);
    phase += vec3(0.55, 0.75, 1.00) * bright * 0.30;

    // ---- 蓝色暗角 ----
    float vig = smoothstep(1.50, 0.30, dist);
    phase *= mix(vec3(0.35, 0.42, 0.55), vec3(1.0), vig);

    // ---- 扫描线（按实际分辨率）----
    float scan = 0.97 + 0.03 * sin(uv.y * textureSize(InSampler, 0).y * 3.14159);
    phase *= scan;

    fragColor = vec4(phase, 1.0);
}
