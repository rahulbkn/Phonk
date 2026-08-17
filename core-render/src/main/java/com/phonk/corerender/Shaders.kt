package com.phonk.corerender

object Shaders {
    const val VERTEX_SHADER = """
        attribute vec3 aPosition;
        attribute vec2 aTexCoord;
        varying vec2 vTexCoord;
        void main() {
            gl_Position = vec4(aPosition, 1.0);
            vTexCoord = aTexCoord;
        }
    """

    const val FRAGMENT_SHADER = """
        precision mediump float;
        varying vec2 vTexCoord;
        uniform float uTime;
        uniform float uBeatStrength;
        uniform vec2 uResolution;

        float random(vec2 st) {
            return fract(sin(dot(st.xy, vec2(12.9898, 78.233))) * 43758.5453123);
        }

        float noise(vec2 st) {
            vec2 i = floor(st);
            vec2 f = fract(st);
            float a = random(i);
            float b = random(i + vec2(1.0, 0.0));
            float c = random(i + vec2(0.0, 1.0));
            float d = random(i + vec2(1.0, 1.0));
            vec2 u = f * f * (3.0 - 2.0 * f);
            return mix(a, b, u.x) + (c - a) * u.y * (1.0 - u.x) + (d - b) * u.x * u.y;
        }

        void main() {
            vec2 uv = vTexCoord;
            float aspect = uResolution.x / uResolution.y;
            vec2 p = (uv - 0.5) * vec2(aspect, 1.0);

            float beat = uBeatStrength;
            float t = uTime * 0.5;

            vec2 q = vec2(0.0);
            q.x = noise(p + vec2(0.0, t * 0.1));
            q.y = noise(p + vec2(1.0, t * 0.1));

            vec2 r = vec2(0.0);
            r.x = noise(p + 1.0 * q + vec2(1.7, 9.2) + 0.15 * t);
            r.y = noise(p + 1.0 * q + vec2(8.3, 2.8) + 0.126 * t);

            float f = noise(p + r);

            vec3 color = mix(
                vec3(0.05, 0.0, 0.1),
                vec3(0.8, 0.1, 0.4),
                clamp(f * f * 4.0, 0.0, 1.0)
            );

            color = mix(
                color,
                vec3(0.0, 0.5, 1.0),
                clamp(length(q), 0.0, 1.0)
            );

            color = mix(
                color,
                vec3(1.0, 0.2, 0.5),
                clamp(length(r.x), 0.0, 1.0)
            );

            float scanline = sin(uv.y * 800.0 + uTime * 10.0) * 0.04;
            color -= scanline;

            float grain = random(uv * uTime) * 0.08;
            color += grain;

            if (beat > 0.1) {
                float glitch = step(0.9, random(vec2(floor(uTime * 20.0), floor(uv.y * 50.0)))) * beat;
                color.r += glitch * 0.3;
                color.b -= glitch * 0.2;
            }

            color = clamp(color * (1.0 + beat * 0.3), 0.0, 1.0);
            gl_FragColor = vec4(color, 1.0);
        }
    """

    const val AUDIO_REACTIVE_FRAGMENT = FRAGMENT_SHADER
}
