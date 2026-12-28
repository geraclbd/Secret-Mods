#version 110

uniform sampler2D DiffuseSampler;
uniform float Intensity;
uniform float GlitchTime;

varying vec2 texCoord;

float hash12(vec2 p) {
    float h = dot(p, vec2(127.1, 311.7));
    return fract(sin(h) * 43758.5453123);
}

void main() {
    float strength = clamp(Intensity, 0.0, 1.0);
    if (strength <= 0.005) {
        gl_FragColor = vec4(texture2D(DiffuseSampler, clamp(texCoord, 0.001, 0.999)).rgb, 1.0);
        return;
    }

    // Subtle VHS horizontal scanline wobble
    float band = floor(texCoord.y * 42.0 + GlitchTime * 19.0);
    float bandRand = hash12(vec2(band, floor(GlitchTime * 24.0)));
    float wobble = (bandRand > 0.84) ? (bandRand - 0.92) * 0.095 * strength : 0.0;
    float fineWave = sin(texCoord.y * 180.0 + GlitchTime * 35.0) * 0.0018 * strength;
    vec2 uv = clamp(vec2(texCoord.x + wobble + fineWave, texCoord.y), 0.001, 0.999);

    // Chromatic aberration RGB split
    float ca = (0.0015 + 0.0085 * strength) * (0.65 + 0.35 * sin(GlitchTime * 28.0));
    vec2 uvR = clamp(vec2(uv.x + ca, uv.y), 0.001, 0.999);
    vec2 uvB = clamp(vec2(uv.x - ca, uv.y), 0.001, 0.999);

    float r = texture2D(DiffuseSampler, uvR).r;
    float g = texture2D(DiffuseSampler, uv).g;
    float b = texture2D(DiffuseSampler, uvB).b;
    vec3 color = vec3(r, g, b);

    // Dark horror desaturation + slight crimson edge bias
    float luma = dot(color, vec3(0.299, 0.587, 0.114));
    color = mix(color, vec3(luma), strength * 0.42);
    vec2 centered = texCoord - vec2(0.5);
    float edge = clamp(dot(centered, centered) * 2.8, 0.0, 1.0);
    color.r += edge * strength * 0.14;
    color.gb *= 1.0 - edge * strength * 0.22;

    // Subtle high-frequency static grain + dark scanlines
    float grain = (hash12(texCoord * 512.0 + vec2(GlitchTime * 97.0, GlitchTime * 53.0)) - 0.5) * 0.18 * strength;
    float scan = sin(texCoord.y * 360.0 + GlitchTime * 12.0) * 0.04 * strength;
    color = clamp(color + vec3(grain - scan), 0.0, 1.0);

    gl_FragColor = vec4(color, 1.0);
}
