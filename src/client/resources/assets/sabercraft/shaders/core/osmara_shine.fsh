#version 330

// Phase 34: the light of one lamp on what stands round it. From the depth of the picture comes where everything
// is and which way it faces: near the lamp it is bright, turned away it stays dark, and what stands between it
// and the lamp throws a soft shadow. Grey, smooth things gleam, wood and cloth do not.

uniform sampler2D DepthSampler;
uniform sampler2D SceneSampler;

layout(std140) uniform Shine {
	mat4 To;
	mat4 Back;
	vec4 Frame;
	vec4 Air;
	vec4 Rect[48];
	vec4 Place[48];
	vec4 Tone[48];
};

in vec2 texCoord;
flat in int lamp;

out vec4 fragColor;

vec3 place(vec2 at) {
	float depth = textureLod(DepthSampler, at, 0.0).r;
	vec4 p = Back * vec4(at * 2.0 - 1.0, max(depth, 1.0e-7) * Frame.x + Frame.y, 1.0);
	return p.xyz / p.w;
}

vec3 nearer(vec3 a, vec3 b) {
	return dot(a, a) < dot(b, b) ? a : b;
}

float luma(vec3 c) {
	return dot(c, vec3(0.30, 0.59, 0.11));
}

void main() {
	float depth = textureLod(DepthSampler, texCoord, 0.0).r;

	if (depth <= 0.0) {
		discard;
	}

	vec3 p = place(texCoord);
	vec3 way = Place[lamp].xyz - p;
	float reach = Place[lamp].w;
	float far = length(way);

	if (far > reach) {
		discard;
	}

	vec2 px = vec2(Frame.z, 0.0);
	vec2 py = vec2(0.0, Frame.w);
	vec3 u = nearer(place(texCoord + px) - p, p - place(texCoord - px));
	vec3 v = nearer(place(texCoord + py) - p, p - place(texCoord - py));
	vec3 n = normalize(cross(u, v) + vec3(1.0e-9));
	n = dot(n, p) > 0.0 ? -n : n;
	vec3 scene = texelFetch(SceneSampler, ivec2(gl_FragCoord.xy), 0).rgb;
	float bright = luma(scene);
	float eye = length(p);

	// The grain of the picture catches the light: a groove has a dark and a bright side.
	if (eye < 14.0) {
		vec2 pic = 1.0 / Frame.zw;
		ivec2 most = ivec2(pic) - 1;
		ivec2 at = ivec2(gl_FragCoord.xy);
		float bx = luma(texelFetch(SceneSampler, min(at + ivec2(1, 0), most), 0).rgb) - luma(texelFetch(SceneSampler, max(at - ivec2(1, 0), ivec2(0)), 0).rgb);
		float by = luma(texelFetch(SceneSampler, min(at + ivec2(0, 1), most), 0).rgb) - luma(texelFetch(SceneSampler, max(at - ivec2(0, 1), ivec2(0)), 0).rgb);
		float much = 0.35 * (1.0 - eye / 14.0) / max(bright, 0.06);
		vec3 rough = -(normalize(u + vec3(1.0e-9)) * clamp(bx * much, -0.5, 0.5) + normalize(v + vec3(1.0e-9)) * clamp(by * much, -0.5, 0.5));
		n = normalize(n + rough);
	}

	vec3 l = way / max(far, 0.05);
	float faces = dot(n, l);
	float facing = clamp(faces * 0.86 + 0.14, 0.0, 1.0);
	float edge = 1.0 - far * far / (reach * reach);
	float wide = far * 7.0 / reach;
	float falls = edge * edge / (0.35 + 0.30 * wide * wide) * 1.35;
	float light = falls * facing;

	if (light * Tone[lamp].a < 0.004) {
		discard;
	}

	// Towards the lamp: does anything that is seen stand in between?
	float grain = fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715))));
	int steps = int(Air.w);

	if (steps > 0 && far > 0.45) {
		float run = min(far - 0.35, 3.2);
		float open = 1.0;
		vec3 from = p + n * (0.03 + eye * 0.004);

		for (int i = 0; i < steps; i++) {
			float t = (float(i) + 0.35 + grain * 0.65) / float(steps);
			vec3 q = from + l * run * t * t;
			vec4 s = To * vec4(q, 1.0);

			if (s.w <= 0.05) {
				break;
			}

			vec2 at = s.xy / s.w * 0.5 + 0.5;

			if (at.x <= 0.0 || at.y <= 0.0 || at.x >= 1.0 || at.y >= 1.0) {
				break;
			}

			float there = length(place(at));
			float here = length(q);
			float before = here - there;

			if (before > 0.02 + here * 0.006 && before < 0.75) {
				open -= 1.0 - t * 0.55;

				if (open <= 0.0) {
					break;
				}
			}
		}

		light *= clamp(open, 0.12, 1.0);
	}

	// What it is made of, guessed from its colour: grey and even gleams like metal and wet stone.
	float top = max(scene.r, max(scene.g, scene.b));
	float grey = 1.0 - clamp((top - min(scene.r, min(scene.g, scene.b))) / max(top, 0.02) * 2.2, 0.0, 1.0);
	float wet = Air.x * smoothstep(0.55, 0.9, n.y);
	vec3 half_ = normalize(l - p / max(eye, 0.01));
	float gleam = pow(clamp(dot(n, half_), 0.0, 1.0), mix(18.0, 60.0, max(grey * 0.6, wet))) * (0.10 + 0.42 * grey + 1.1 * wet);

	vec3 own = mix(vec3(0.50, 0.49, 0.47), scene / max(bright, 0.004) * 0.50, smoothstep(0.004, 0.05, bright));
	vec3 add = (scene * 1.25 + own * 0.16 * smoothstep(0.0, 0.10, bright + 0.02)) * light;
	add += vec3(gleam * falls * 0.30) * smoothstep(0.0, 0.2, faces + 0.05);
	// (A strong colour, a blade's, pales where it falls bright: a face beside it keeps its own colours.)
	vec3 tone = Tone[lamp].rgb;
	float most = max(tone.r, max(tone.g, tone.b));
	float strong = smoothstep(0.60, 0.90, 1.0 - min(tone.r, min(tone.g, tone.b)) / max(most, 0.01)) * smoothstep(0.15, 1.3, falls * Tone[lamp].a);
	add *= mix(tone, vec3(most), 0.62 * strong) * (1.0 - 0.48 * strong) * Tone[lamp].a * Air.z;
	// (What shines by itself stays as it is, and nothing burns out.)
	add *= 1.0 - smoothstep(0.55, 0.98, top);
	add = add / (1.0 + luma(add) * 1.6);
	fragColor = vec4(add + (grain - 0.5) / 255.0 * step(0.004, light), 0.0);
}
