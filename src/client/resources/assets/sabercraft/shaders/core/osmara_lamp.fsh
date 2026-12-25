#version 330

// Phase 34: the hand lamp. What lies within its reach is painted again as a warm light would show it:
// the picture's own colours, brighter and warmer the nearer they are and the more they face the lamp.

uniform sampler2D DepthSampler;
uniform sampler2D SceneSampler;

layout(std140) uniform Lamp {
	mat4 Back;    // from the picture to the space round the eye
	vec4 Place;   // the lamp in the space round the eye, its strength
	vec4 Tone;    // its colour, how far it reaches (blocks)
	vec4 Frame;   // depth scale and offset, width / height of a pixel in texture space
};

in vec2 texCoord;

out vec4 fragColor;

vec3 place(vec2 at) {
	float depth = textureLod(DepthSampler, at, 0.0).r;
	vec4 p = Back * vec4(at * 2.0 - 1.0, max(depth, 1.0e-7) * Frame.x + Frame.y, 1.0);
	return p.xyz / p.w;
}

// The smaller of two steps: the one that does not run over an edge.
vec3 nearer(vec3 a, vec3 b) {
	return dot(a, a) < dot(b, b) ? a : b;
}

void main() {
	float depth = textureLod(DepthSampler, texCoord, 0.0).r;

	if (depth <= 0.0) {
		discard;
	}

	vec3 p = place(texCoord);
	vec3 way = Place.xyz - p;
	float far = length(way);

	if (far > Tone.w) {
		discard;
	}

	vec2 px = vec2(Frame.z, 0.0);
	vec2 py = vec2(0.0, Frame.w);
	vec3 u = nearer(place(texCoord + px) - p, p - place(texCoord - px));
	vec3 v = nearer(place(texCoord + py) - p, p - place(texCoord - py));
	vec3 n = normalize(cross(u, v) + vec3(1.0e-9));
	n = dot(n, p) > 0.0 ? -n : n;
	float facing = clamp(dot(n, way / max(far, 0.05)) * 0.75 + 0.25, 0.0, 1.0);
	float edge = 1.0 - far / Tone.w;
	float light = Place.w * edge * edge * (0.12 + 1.9 / (1.0 + 0.16 * far * far)) * (0.22 + 0.78 * facing);

	vec3 scene = texelFetch(SceneSampler, ivec2(gl_FragCoord.xy), 0).rgb;
	float bright = dot(scene, vec3(0.30, 0.59, 0.11));
	// (In deep shadow the picture has hardly any colour left: then a plain stone colour is taken in part.)
	vec3 own = mix(vec3(0.55, 0.53, 0.50), scene / max(bright, 0.004) * 0.52, smoothstep(0.004, 0.05, bright));
	vec3 add = (scene * 2.1 + own * 0.24 * smoothstep(0.0, 0.10, bright + 0.02)) * Tone.rgb * light;
	add *= 1.0 - smoothstep(0.35, 0.95, bright);
	// (A wall right beside the lamp keeps its face: over the middle the light only creeps up.)
	vec3 lit = scene + add;
	float sum = dot(lit, vec3(0.30, 0.59, 0.11));
	lit *= sum > 0.34 ? (0.34 + 0.32 * (1.0 - exp((0.34 - sum) / 0.75))) / sum : 1.0;
	add = max(lit - scene, vec3(0.0));
	float grain = fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715))));
	fragColor = vec4(min(add, vec3(0.85)) + (grain - 0.5) / 255.0, 0.0);
}
