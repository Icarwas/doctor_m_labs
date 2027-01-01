#version 330
#extension GL_ARB_separate_shader_objects : require

uniform sampler2D InSampler;

layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;

float luma(vec3 c) {
    return dot(c, vec3(0.299, 0.587, 0.114));
}

// 3 点平均亮度：抹平单像素纹理
float softLuma(vec2 p, vec2 px) {
    return (luma(texture(InSampler, p).rgb)
          + luma(texture(InSampler, p + px * vec2(1.0, 0.0)).rgb)
          + luma(texture(InSampler, p + px * vec2(0.0, 1.0)).rgb)) / 3.0;
}

void main() {
    vec2 uv = texCoord;
    vec2 px = 1.0 / vec2(textureSize(InSampler, 0));

    vec2 centered = uv * 2.0 - 1.0;
    float dist = length(centered);

    // ---- 色散：极轻 ----
    vec2 dir = centered * 0.0004 * dist;

    vec3 col;
    col.r = texture(InSampler, uv + dir).r;
    col.g = texture(InSampler, uv).g;
    col.b = texture(InSampler, uv - dir).b;

    // ---- 重模糊：半径 8 ----
    float r = 8.0;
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

    // ---- 柔和压平：连续曲线，不产生色带 ----
    gb = smoothstep(0.06, 0.94, gb);
    gb = gb * gb * (3.0 - 2.0 * gb) * 0.60 + gb * 0.40;
    gb *= 0.90;

    vec3 darkC  = vec3(0.050, 0.070, 0.110);
    vec3 lightC = vec3(0.720, 0.820, 0.950);
    vec3 phase = mix(darkC, lightC, gb);

    // ---- 亮部掩码：天空和太阳不描边 ----
    float brightMask = 1.0 - smoothstep(0.50, 0.90, gb);

    // ---- 轮廓光：高阈值 ----
    float er = 9.0;
    float e1 = softLuma(uv + px * vec2(-er, 0.0), px);
    float e2 = softLuma(uv + px * vec2( er, 0.0), px);
    float e3 = softLuma(uv + px * vec2( 0.0, -er), px);
    float e4 = softLuma(uv + px * vec2( 0.0,  er), px);

    float edge = length(vec2(e2 - e1, e4 - e3));
    float rim = smoothstep(0.20, 0.50, edge) * brightMask;
    phase += vec3(0.30, 0.62, 1.00) * rim * 0.90;

    // ---- 外层辉光 ----
    float er2 = 20.0;
    float f1 = softLuma(uv + px * vec2(-er2, 0.0), px);
    float f2 = softLuma(uv + px * vec2( er2, 0.0), px);
    float f3 = softLuma(uv + px * vec2( 0.0, -er2), px);
    float f4 = softLuma(uv + px * vec2( 0.0,  er2), px);

    float edge2 = length(vec2(f2 - f1, f4 - f3));
    float halo = smoothstep(0.10, 0.35, edge2) * brightMask;
    phase += vec3(0.16, 0.36, 0.72) * halo * 0.40;

    // ---- 高光：小强度，防止太阳炸白 ----
    float bright = smoothstep(0.93, 1.0, gb);
    phase += vec3(0.50, 0.66, 0.90) * bright * 0.08;

    // ---- 暗角 ----
    float vig = 1.0 - smoothstep(0.45, 1.55, dist);
    phase *= mix(vec3(0.50, 0.56, 0.68), vec3(1.0), vig);

    // ---- 扫描线 ----
    float scan = 0.985 + 0.015 * sin(uv.y * textureSize(InSampler, 0).y * 1.5708);
    phase *= scan;

    fragColor = vec4(phase, 1.0);
}
