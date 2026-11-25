#version 150

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
in vec4 vertexColor;
in vec2 texCoord0;
out vec4 fragColor;

void main() {
    // The reused aura has an opaque black background: luminance supplies its transparency.
    vec3 texel = texture(Sampler0, (floor(fract(texCoord0) * 64.0) + 0.5) / 64.0).rgb;
    float energy = dot(texel, vec3(0.299, 0.587, 0.114));
    // Uneven bright ribbons and broad soft bloom, with no opaque band at the texture's dark pixels.
    float crossSection = abs(texCoord0.x - 0.5);
    float edge = 1.0 - smoothstep(0.16, 0.5, crossSection);
    float core = 1.0 - smoothstep(0.03, 0.24, crossSection);
    float alpha = min(1.0, edge * (0.95 + 0.5 * smoothstep(0.12, 0.8, energy)) * vertexColor.a * ColorModulator.a);
    if (alpha < 0.01) discard;
    vec3 hot = mix(vertexColor.rgb, vec3(1.0, 1.0, 0.24), core * (0.25 + energy * 0.35));
    fragColor = vec4(hot * ColorModulator.rgb, alpha);
}
