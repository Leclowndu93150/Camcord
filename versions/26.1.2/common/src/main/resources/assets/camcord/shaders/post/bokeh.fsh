#version 330

#moj_import <minecraft:globals.glsl>

uniform sampler2D InSampler;
uniform sampler2D DepthSampler;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
    vec2 DepthSize;
};

layout(std140) uniform BokehConfig {
    vec2 BlurNormal;
    float FirstPass;
    float NearPlane;
    float FarPlane;
    float BlurAmount;
};

in vec2 texCoord;

out vec4 fragColor;

vec3 sqr(vec3 x) {
    return x * x;
}

float linearizedDepth(vec2 uv) {
    float n = NearPlane;
    float f = FarPlane;
    float z = texture(DepthSampler, uv).x;
    return (2.0 * n) / (f + n - z * (f - n));
}

float random(vec2 uv) {
    uv = fract(uv * vec2(5.3987, 5.4421));
    uv += dot(uv.yx, uv.xy + vec2(21.5351, 14.3137));
    return fract(uv.x * uv.y * 95.4307);
}

void main() {
    float depth = linearizedDepth(texCoord) / 2.0;
    float blurDepth = depth * BlurAmount;

    vec2 uv1 = texCoord - 0.5 * blurDepth * (normalize(BlurNormal) / OutSize);
    vec2 uv2 = texCoord + 0.5 * blurDepth * (normalize(BlurNormal) / OutSize);
    vec2 uv3 = (uv2 - uv1) / 16.0;
    vec2 uv4 = uv1 + (random(texCoord) - 0.5) * uv3;

    vec3 color = vec3(0.0);
    for (int i = 0; i < 16; ++i) {
        if (FirstPass >= 1.0) {
            vec3 smp = sqr(texture(InSampler, uv4).xyz);
            color += smp * smp;
        } else {
            color += sqr(texture(InSampler, uv4).xyz);
        }
        uv4 += uv3;
    }
    color /= 16.0;

    if (FirstPass >= 1.0) {
        color = max(color, 0.0);
        fragColor = vec4(sqrt(color * 4.0), 1.0);
    } else {
        fragColor = vec4(sqrt(color), 1.0);
    }
}
