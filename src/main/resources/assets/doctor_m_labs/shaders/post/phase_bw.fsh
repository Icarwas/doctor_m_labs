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
    vec2 centered = uv * 2.0 - 1.0;
    float dist = length(centered);

    // 相位轻微色散/扭曲
    vec2 dir = centered * 0.0018 * dist;
    vec3 col;
    col.r = texture(InSampler, uv + dir).r;
    col.g = texture(InSampler, uv).g;
    col.b = texture(InSampler, uv - dir).b;

    // 黑白 + 高对比
    float g = luma(col);
    g = clamp((g - 0.5) * 1.55 + 0.5, 0.0, 1.0);

    // 冷白/灰蓝相位色调
    vec3 phase = mix(vec3(g), vec3(g * 0.88, g * 0.96, g * 1.06), 0.45);

    // 边缘暗角
    float vignette = smoothstep(1.25, 0.35, dist);
    phase *= mix(0.42, 1.0, vignette);

    // 扫描线与轻微闪烁
    float scan = 0.94 + 0.06 * sin(uv.y * 900.0);
    float flicker = 0.98 + 0.02 * sin(uv.y * 40.0 + uv.x * 30.0);
    phase *= scan * flicker;

    fragColor = vec4(phase, 1.0);
}
