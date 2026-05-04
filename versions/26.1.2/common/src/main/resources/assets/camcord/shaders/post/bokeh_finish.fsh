#version 330

uniform sampler2D InSampler;
uniform sampler2D BokehSampler;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
    vec2 BokehSize;
};

in vec2 texCoord;

out vec4 fragColor;

vec4 sqr(vec4 x) {
    return x * x;
}

void main() {
    vec4 bokeh1 = sqr(texture(InSampler, texCoord));
    vec4 bokeh2 = sqr(texture(BokehSampler, texCoord));
    fragColor = vec4(sqrt(min(bokeh1, bokeh2)));
}
