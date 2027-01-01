#version 330
#extension GL_ARB_separate_shader_objects : require

uniform sampler2D InSampler;

layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;

float luma(vec3 c) {
    return dot(c, vec3(0.299, 0.587, 0.114));
}

// 3 点平均亮度：抹掉单像素纹理，只保留物体轮廓
float softLuma(vec2 p, vec2 px) {
    return (luma(texture(InSampler, p).rgb)
          + luma(texture(InSampler, p + px * vec2(1.0, 0.0)).rgb)
          + luma(texture(InSampler, p + px * vec2(0.0, 1.0)).rgb)) / 3.0;
}

void main() {
    vec2 uv = texCoord;
    vec2 px = 1.0 / vec2(textureSize(InSampler, 0));

    // ---- 色散：轻微，避免画面发脏 ----
    vec2 centered = uv * 2.0 - 1.0;
    float dist = length(centered);
    vec2 dir = centered * 0.0015 * dist;

    vec3 col;
    col.r = texture(InSampler, uv + dir).r;
    col.g = texture(InSampler, uv).g;
    col.b = texture(InSampler, uv - dir).b;

    // ---- 预模糊：半径 3，把草方块纹理彻底糊掉 ----
    float r = 3.0;
    float gSum = luma(col);
    gSum += luma(texture(InSampler, uv + px * vec2(-r, -r)).rgb);
    gSum += luma(texture(InSampler, uv + px * vec2( 0.0, -r)).rgb);
    gSum += luma(texture(InSampler, uv + px * vec2( r, -r)).rgb);
    gSum += luma(texture(InSampler, uv + px * vec2(-r,  0.0)).rgb);
    gSum += luma(texture(InSampler, uv + px * vec2( r,  0.0)).rgb);
    gSum += luma(texture(InSampler, uv + px * vec2(-r,  r)).rgb);
    gSum += luma(texture(InSampler, uv + px * vec2( 0.0,  r)).rgb);
    gSum += luma(texture(InSampler, uv + px * vec2( r,  r)).rgb);
    float gb = gSum / 9.0;

    // ---- 色调：对比度降下来，保留中间调 ----
    gb = smoothstep(0.06, 0.94, gb);
    gb = clamp((gb - 0.5) * 1.10 + 0.5, 0.0, 1.0);

    vec3 darkC  = vec3(0.070, 0.095, 0.135);   // 深靛蓝，不是黑
    vec3 lightC = vec3(0.870, 0.935, 1.000);   // 冷青白
    vec3 phase = mix(darkC, lightC, gb);

    // ---- 轮廓光：大半径 + 高阈值，只留物体外轮廓 ----
    float er = 4.0;
    float e1 = softLuma(uv + px * vec2(-er, 0.0), px);
    float e2 = softLuma(uv + px * vec2( er, 0.0), px);
    float e3 = softLuma(uv + px * vec2( 0.0, -er), px);
    float e4 = softLuma(uv + px * vec2( 0.0,  er), px);

    float edge = length(vec2(e2 - e1, e4 - e3));
    float rim = smoothstep(0.45, 1.15, edge);
    phase += vec3(0.28, 0.50, 0.82) * rim * 0.60;

    // ---- 高光：只提亮真正的亮部，避免天空死白 ----
    float bright = smoothstep(0.85, 1.0, gb);
    phase += vec3(0.55, 0.72, 0.95) * bright * 0.12;

    // ---- 暗角：参数顺序已修正 ----
    float vig = 1.0 - smoothstep(0.40, 1.55, dist);
    phase *= mix(vec3(0.52, 0.58, 0.70), vec3(1.0), vig);

    // ---- 扫描线：弱，4 像素周期 ----
    float scan = 0.985 + 0.015 * sin(uv.y * textureSize(InSampler, 0).y * 1.5708);
    phase *= scan;

    fragColor = vec4(phase, 1.0);
}
