#version 330

// Phase 34: the air of the planet, painted over the solid world in one go: the sky (gradient, sun and
// its companion, moons, stars, clouds, curtains of light), the fog sea (a waving surface of billows, thick
// inside, soft where it meets things), salt storms, haze and the shine of lamps in all of it.
// Works from the depth of the picture. Everything it is told stands in the block "Air" (AirFrame.java).

uniform sampler2D DepthSampler;
uniform sampler2D NoiseSampler;

layout(std140) uniform Air {
	mat4 Back;        // from the picture to the space round the eye
	vec4 Eye;         // the eye in the planet's map; seconds (0..1024, runs round)
	vec4 Frame;       // depth scale and offset; size of a pixel (radians); 1: paint the sky
	vec4 Sun;         // the way to it; how much day it is
	vec4 SunScreen;   // where it stands in the picture; how strong its rays are; width / height
	vec4 SunColour;   // brightness of the disc
	vec4 Moon;        // the way to it; its light
	vec4 Zenith;      // stars
	vec4 Horizon;     // haze per block
	vec4 Dawn;        // amount
	vec4 Cloud;       // cover
	vec4 Sea;         // height (0: none), density, softness, height of the billows
	vec4 SeaLit;      // colour in the light of the day; how much it glows by itself
	vec4 SeaDark;     // colour of its troughs; how high the surges go
	vec4 SeaGlow;     // its own light; sparks
	vec4 Storm;       // amount, how far the wind has come (x, z), 1: the eye is in a room
	vec4 StormColour; // curtains of light
	vec4 Counts;      // rooms, lamps, beasts, surges
	vec4 Rooms[24];   // boxes: low corner, high corner
	vec4 Lamps[60];   // place, strength; colour, opening (0: shines all round, else cosine); direction, softness
	vec4 Beasts[8];   // place, size; heading (cos, sin), swing, strength
	vec4 Surges[21];  // middle and way of a line; half its length, hump over it, its breadth, its froth; ring round it: how far, how broad, how high, its froth
};

in vec2 texCoord;

out vec4 fragColor;

const float TURN = 6.2831853 / 1024.0;

uvec3 scramble(uvec3 v) {
	v = v * 1664525u + 1013904223u;
	v.x += v.y * v.z;
	v.y += v.z * v.x;
	v.z += v.x * v.y;
	v ^= v >> 16u;
	v.x += v.y * v.z;
	v.y += v.z * v.x;
	v.z += v.x * v.y;
	return v;
}

vec3 hash(ivec3 cell) {
	return vec3(scramble(uvec3(cell + 65536)) >> 8u) / 16777216.0;
}

float grain() {
	return fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715))));
}

vec4 noise(vec2 at, float lod) {
	return textureLod(NoiseSampler, at, max(lod, 0.0));
}

// --- The surface of the sea of fog ---------------------------------------------------------------------

// The long swell (the same sum as in FogSea.java, things that float ride on it).
float swell(vec2 p) {
	float t = Eye.w * TURN;
	return 0.46 * sin(dot(p, vec2(0.105, 0.052)) + t * 109.0)
			+ 0.32 * sin(dot(p, vec2(-0.061, 0.148)) + t * 151.0)
			+ 0.22 * sin(dot(p, vec2(0.031, -0.057)) + t * 67.0);
}

float billows(vec2 p, float lod) {
	float t = Eye.w / 1024.0;
	float wide = noise(p * 0.0066 + vec2(t * 5.0, t * 3.0), lod - 0.6).r;
	float fine = noise(p * 0.0213 + vec2(-t * 13.0, t * 9.0), lod + 1.1).r;
	return wide * 0.68 + fine * 0.32;
}

// What something great makes of the surface it comes through (the same as in Surge.java): height and froth.
vec2 surges(vec2 p) {
	vec2 sum = vec2(0.0);
	int count = int(Counts.w);

	for (int i = 0; i < count; i++) {
		vec4 line = Surges[i * 3];
		vec4 hump = Surges[i * 3 + 1];
		vec4 ring = Surges[i * 3 + 2];
		vec2 off = p - line.xy;
		float d = length(off - line.zw * clamp(dot(off, line.zw), -hump.x, hump.x));

		// (Out of its reach: most of the sea, and for nothing.)
		if (d > max(hump.z, ring.x + ring.y) + 2.6 * max(hump.z, ring.y)) {
			continue;
		}

		float a = d / hump.z;
		float b = (d - ring.x) / ring.y;
		a = exp(-min(a * a, 30.0));
		b = min(b * b, 30.0);
		sum += vec2(hump.y * a + ring.z * (1.0 - 1.1 * b) * exp(-b), hump.w * a + ring.w * exp(-b * 1.6));
	}

	return sum;
}

// Height of the surface over the mean level.
float surface(vec2 p, float lod, float calm) {
	return (swell(p) * 0.9 + (billows(p, lod) - 0.48) * 2.0 * Sea.w + (Counts.w > 0.0 ? surges(p).x : 0.0)) * calm;
}

// How much fog lies over a point `deep` below the surface (its density grows softly).
float above(float deep) {
	return deep <= 0.0 ? 0.0 : deep - Sea.z * (1.0 - exp(-deep / Sea.z));
}

float wisps(vec3 p, float size, float speed) {
	float t = Eye.w / 1024.0 * speed;
	float a = noise(p.xz * size + vec2(t * 7.0 + p.y * size * 0.45, -t * 4.0), 0.5).g;
	float b = noise(vec2(p.x + p.z, p.y * 1.6 - p.x * 0.35) * size * 0.8 + vec2(t * 5.0, t * 6.0), 0.5).r;
	return a * 0.6 + b * 0.55;
}

// --- Rooms: there the air stays clear ------------------------------------------------------------------

// Where the way through a box begins and ends (x > y: it is missed).
vec2 through(vec3 from, vec3 way, vec3 low, vec3 high) {
	vec3 inv = 1.0 / (way + vec3(lessThan(abs(way), vec3(1.0e-5))) * 1.0e-5);
	vec3 a = (low - from) * inv;
	vec3 b = (high - from) * inv;
	vec3 lo = min(a, b);
	vec3 hi = max(a, b);
	return vec2(max(max(lo.x, lo.y), max(lo.z, 0.0)), min(hi.x, min(hi.y, hi.z)));
}

// --- The sky -------------------------------------------------------------------------------------------

vec3 stars(vec3 way) {
	// (The night turns slowly round a slanted axis.)
	float turn = atan(Moon.y, Moon.x);
	float c = cos(turn);
	float s = sin(turn);
	vec3 d = vec3(way.x * c + way.y * s, way.y * c - way.x * s, way.z);
	d = vec3(d.x, d.y * 0.88 - d.z * 0.475, d.z * 0.88 + d.y * 0.475);
	vec3 a = abs(d);
	int face = a.x > a.y ? (a.x > a.z ? 0 : 2) : (a.y > a.z ? 1 : 2);
	vec3 q = face == 0 ? d.yzx : face == 1 ? d.zxy : d;
	int side = face * 2 + (q.z > 0.0 ? 1 : 0);
	vec2 uv = atan(q.xy / abs(q.z)) * 1.2732395;
	vec3 sum = vec3(0.0);

	for (int layer = 0; layer < 3; layer++) {
		float cells = layer == 0 ? 11.0 : layer == 1 ? 27.0 : 58.0;
		vec2 at = uv * cells;
		ivec2 cell = ivec2(floor(at));
		vec3 h = hash(ivec3(cell, side * 8 + layer));
		vec3 k = hash(ivec3(cell.yx, side * 8 + layer + 97));

		if (h.z > (layer == 0 ? 0.74 : layer == 1 ? 0.70 : 0.72)) {
			vec2 off = (at - vec2(cell) - (0.2 + 0.6 * h.xy)) / (cells * 1.2732395);
			float size = max(Frame.z, 0.0009) * (layer == 0 ? 1.05 : layer == 1 ? 0.78 : 0.66);
			float far = length(off) / size;
			float shine = exp(-far * far * 0.9) + (layer == 0 ? 0.05 * exp(-far * 0.55) : 0.0);
			float twinkle = 0.72 + 0.28 * sin(Eye.w * TURN * floor(200.0 + 420.0 * k.x) + k.y * 6.28);
			vec3 tone = mix(vec3(0.68, 0.82, 1.0), vec3(1.0, 0.86, 0.68), k.z);
			sum += tone * shine * twinkle * (layer == 0 ? 1.0 : layer == 1 ? 0.62 : 0.34) * (0.45 + 0.55 * k.x);
		}
	}

	// A pale band of far stars across it.
	float band = exp(-pow(abs(d.y * 0.8 + d.x * 0.42) * 3.4, 2.0));
	float dust = noise(vec2(atan(d.z, d.x) * 0.9, d.y * 1.3), 1.5).r * 0.6 + noise(vec2(atan(d.z, d.x) * 2.3, d.y * 3.1), 1.0).g * 0.4;
	sum += band * vec3(0.10, 0.13, 0.19) * smoothstep(0.25, 0.95, dust);
	return sum;
}

vec4 moon(vec3 way, vec3 at, float size, float seed) {
	float turn = dot(way, at);
	float rim = cos(size);

	if (turn < rim - 0.0006) {
		return vec4(0.0);
	}

	vec3 side = normalize(cross(at, vec3(0.0, 1.0, 0.01)));
	vec3 up = cross(side, at);
	vec2 p = vec2(dot(way, side), dot(way, up)) / sin(size);
	float r = dot(p, p);
	float edge = smoothstep(1.0, 1.0 - 2.5 * Frame.z / size, sqrt(r));
	vec3 n = vec3(p, sqrt(max(0.0, 1.0 - r)));
	float spots = noise(p * 0.11 + seed, 0.0).r;
	float holes = noise(p * 0.31 + seed * 1.7, 0.0).g;
	float lit = smoothstep(-0.12, 0.5, dot(n, normalize(vec3(0.62, 0.30, 0.55))));
	vec3 c = mix(vec3(0.60, 0.68, 0.74), vec3(0.94, 0.95, 0.90), smoothstep(0.25, 0.75, spots) * 0.8 + holes * 0.2);
	return vec4(c * (0.10 + 0.95 * lit), edge);
}

vec3 curtains(vec3 way) {
	vec2 along = vec2(0.299, 0.954);
	vec2 across = vec2(0.954, -0.299);
	float t = Eye.w * TURN;
	vec3 sum = vec3(0.0);
	float toward = dot(way.xz, across);

	for (int i = 0; i < 3; i++) {
		float off = float(i) * 46.0 - 40.0;
		vec2 from = Eye.xz - vec2(664.0, 340.0);
		float start = dot(from, across) - off;
		float far = 0.0;
		float line = 0.0;

		for (int k = 0; k < 5; k++) {
			line = dot(from + way.xz * far, along);
			float bend = 30.0 * sin(line * 0.0185 + t * 9.0 + float(i) * 2.1) + 13.0 * sin(line * 0.049 - t * 17.0 + float(i));
			float next = -(start + bend) / (abs(toward) < 0.12 ? (toward < 0.0 ? -0.12 : 0.12) : toward);
			far = k == 0 ? next : mix(far, next, 0.7);
		}

		if (far <= 0.0) {
			continue;
		}

		float low = 158.0 + 14.0 * sin(line * 0.013 + float(i)) + 8.0 * sin(line * 0.041 + t * 11.0);
		float v = (Eye.y + way.y * far - low) / 170.0;

		if (v < -0.05 || v > 1.4) {
			continue;
		}

		float rays = noise(vec2(line * 0.011 + float(i) * 0.31, t * 1.6 + v * 0.02), 0.0).r;
		float fine = noise(vec2(line * 0.041 - t * 1.1, float(i) * 0.37 + v * 0.03), 0.6).g;
		float shine = smoothstep(-0.02, 0.05, v) * exp(-max(v, 0.0) * (3.0 + 2.0 * fine)) * smoothstep(0.22, 0.85, rays) * (0.45 + 0.75 * fine);
		shine *= smoothstep(360.0, 180.0, abs(line)) * (i == 1 ? 1.0 : 0.6);
		vec3 tone = mix(vec3(0.16, 0.95, 0.72), vec3(0.42, 0.30, 0.95), smoothstep(0.05, 0.75, v));
		sum += tone * shine;
	}

	return sum * 0.62;
}

vec3 dome(vec3 way) {
	float high = way.y;
	vec2 flat2 = normalize(way.xz + vec2(1.0e-5, 0.0));
	float toSun = dot(flat2, normalize(Sun.xz + vec2(1.0e-5, 0.0)));
	vec3 c = mix(Horizon.rgb, Zenith.rgb, 1.0 - exp(-max(high, 0.0) * 4.2));
	// Dawn and dusk: a broad glow on the sun's side, a faint rosy belt on the other.
	float band = exp(-abs(high - 0.02) * 5.5);
	c = mix(c, Dawn.rgb, Dawn.w * band * pow(clamp(0.5 + 0.5 * toSun, 0.0, 1.0), 2.6));
	c += Dawn.rgb * Dawn.w * 0.13 * exp(-pow((high - 0.17) * 9.0, 2.0)) * (0.5 - 0.5 * toSun);
	return c;
}

vec3 sky(vec3 way, float open) {
	vec3 c = dome(way);
	float high = way.y;
	float clear = open * smoothstep(-0.02, 0.10, high);

	if (Zenith.w > 0.01 && high > -0.02) {
		c += stars(way) * Zenith.w * clear;
	}

	if (StormColour.w > 0.01) {
		c += curtains(way) * StormColour.w * open;
	}

	// The moons.
	if (Moon.w > 0.01) {
		vec3 small = normalize(Moon.xyz + vec3(0.10, 0.16, 0.42));
		vec4 a = moon(way, Moon.xyz, 0.062, 0.37);
		vec4 b = moon(way, small, 0.019, 0.71);
		float shown = Moon.w * open * smoothstep(-0.06, 0.03, high);
		c = mix(c, a.rgb, a.a * shown);
		c = mix(c, b.rgb * vec3(1.0, 0.84, 0.74), b.a * shown);
		float near = max(dot(way, Moon.xyz), 0.0);
		c += vec3(0.30, 0.40, 0.46) * shown * (0.16 * pow(near, 90.0) + 0.05 * pow(near, 9.0));
	}

	// The clouds: high thin ones and a few heavier ones, both moving with the wind.
	float cover = Cloud.w;
	float veil = 0.0;
	vec3 lit = Cloud.rgb;

	if (high > 0.005 && cover > 0.0) {
		vec2 at = way.xz / (high + 0.10);
		vec2 drift = vec2(2.0, 1.0) * Eye.w / 1024.0;
		float lod = log2(1.0 + 0.6 / (high + 0.04));
		float wide = noise(at * 0.047 + drift, lod).r;
		float thin = noise(at * vec2(0.075, 0.13) + drift * 2.0, lod).g;
		float puff = noise(at * 0.155 + drift * 2.0, lod).r;
		float body = wide * 0.72 + puff * 0.28;
		float heavy = smoothstep(1.02 - cover, 1.30 - cover, body);
		vec2 step2 = normalize(Sun.xz - way.xz + 1.0e-4) * 0.016;
		float next = noise(at * 0.047 + drift + step2, lod).r * 0.72 + noise(at * 0.155 + drift * 2.0 + step2 * 3.3, lod).r * 0.28;
		float edge = clamp(0.5 + (body - next) * 3.2, 0.0, 1.2);
		float cirrus = smoothstep(0.42, 1.0, thin * (0.55 + 0.6 * wide)) * 0.42;
		veil = max(heavy, cirrus) * smoothstep(0.005, 0.16, high) * open;
		vec3 shade = mix(dome(vec3(way.x, 0.12, way.z)), Cloud.rgb, 0.35) * 0.86;
		lit = mix(shade, Cloud.rgb * 1.06, mix(0.75, edge, heavy));
		float glow = pow(max(dot(way, Sun.xyz), 0.0), 7.0);
		lit += SunColour.rgb * glow * 0.32 * (1.0 - heavy * 0.7) * smoothstep(-0.12, 0.05, Sun.y);
	}

	// The sun, large and pale, and its small companion.
	float up = smoothstep(-0.10, -0.01, Sun.y) * open;

	if (up > 0.0) {
		vec3 mate = normalize(Sun.xyz + vec3(-0.02, 0.055, 0.135));
		float a = acos(clamp(dot(way, Sun.xyz), -1.0, 1.0));
		float b = acos(clamp(dot(way, mate), -1.0, 1.0));
		float soft = Frame.z * 1.4 + 0.0012;
		float disc = smoothstep(0.047 + soft, 0.047 - soft, a);
		float dot2 = smoothstep(0.013 + soft, 0.013 - soft, b);
		float through2 = 1.0 - veil * 0.82;
		vec3 hot = mix(SunColour.rgb, vec3(1.0), 0.55 * smoothstep(0.0, 0.4, Sun.y) + 0.2);
		c += SunColour.rgb * up * (0.42 * exp(-a * 9.0) + 0.55 * exp(-a * 34.0) + 0.35 * exp(-b * 48.0)) * SunColour.w;
		float limb = 0.86 + 0.14 * sqrt(max(0.0, 1.0 - pow(a / 0.047, 2.0)));
		c = mix(c, hot * limb, disc * up * through2);
		c = mix(c, mix(hot, vec3(1.0, 0.80, 0.62), 0.6), dot2 * up * through2);
	}

	return mix(c, lit, veil);
}

// --- Lamps and beasts in the fog -----------------------------------------------------------------------

// The shine of all lamps in the air between two points of the way.
vec3 lamps(vec3 way, float from, float to, float thick, float jitter) {
	vec3 sum = vec3(0.0);
	int count = int(Counts.y);

	for (int i = 0; i < count; i++) {
		vec4 place = Lamps[i * 3];
		vec4 tone = Lamps[i * 3 + 1];
		vec3 to2 = place.xyz - Eye.xyz;
		float near = dot(to2, way);

		if (tone.w <= 0.0) {
			// All round: the sum of 1 / distance^2 along the way is known.
			float side = sqrt(max(dot(to2, to2) - near * near, 0.0) + 0.09);
			float s = (atan((to - near) / side) - atan((from - near) / side)) / side;
			float dim = exp(-thick * 0.55 * max(0.0, clamp(near, from, to) - from) - side * thick * 0.8);
			sum += tone.rgb * place.w * s * dim;
		} else {
			// A beam: added up in steps.
			vec4 aim = Lamps[i * 3 + 2];
			float reach = min(to, near + 60.0);
			float begin = max(from, near - 60.0);
			float part = (reach - begin) / 14.0;

			if (part > 0.0) {
				float s = 0.0;

				for (int k = 0; k < 14; k++) {
					float at = begin + (float(k) + jitter) * part;
					vec3 v = way * at - to2;
					float far = length(v) + 0.01;
					float in2 = smoothstep(tone.w - aim.w, tone.w + aim.w, dot(v, aim.xyz) / far);
					s += in2 / (far * 1.6 + 1.2) * exp(-thick * (0.35 * far + 0.45 * (at - from)));
				}

				sum += tone.rgb * place.w * s * part * 0.30;
			}
		}
	}

	return sum;
}

// How long the way runs through an egg; z: where its middle is.
vec2 egg(vec3 from, vec3 way, vec3 middle, vec3 size) {
	vec3 o = (from - middle) / size;
	vec3 d = way / size;
	float a = dot(d, d);
	float b = dot(o, d);
	float c = dot(o, o) - 1.0;
	float root = b * b - a * c;
	return root <= 0.0 ? vec2(0.0, 0.0) : vec2(2.0 * sqrt(root) / a, -b / a);
}

// How dark the great swimmers make the fog there.
float beasts(vec3 way, float from, float to) {
	float light = 1.0;
	int count = int(Counts.z);

	for (int i = 0; i < count; i++) {
		vec4 place = Beasts[i * 2];
		vec4 pose = Beasts[i * 2 + 1];
		vec3 o = Eye.xyz - place.xyz;
		float near = -dot(o, way);
		float size = place.w;

		if (near < -size * 1.5 || dot(o, o) - near * near > size * size * 2.4) {
			continue;
		}

		vec3 a = vec3(o.x * pose.x + o.z * pose.y, o.y, o.z * pose.x - o.x * pose.y) / size;
		vec3 d = vec3(way.x * pose.x + way.z * pose.y, way.y, way.z * pose.x - way.x * pose.y);
		float sway = pose.z;
		vec2 body = egg(a, d, vec3(0.0, 0.0, 0.12), vec3(0.155, 0.125, 0.56));
		vec2 head = egg(a, d, vec3(-sway * 0.10, 0.015, 0.66), vec3(0.115, 0.085, 0.27));
		vec2 tail = egg(a, d, vec3(sway * 0.12, 0.01, -0.52), vec3(0.07, 0.06, 0.44));
		vec2 fluke = egg(a, d, vec3(sway * 0.34, 0.02, -0.98), vec3(0.27, 0.022, 0.085));
		vec2 fins = egg(a, d, vec3(0.0, -0.03 + sway * 0.03, 0.30), vec3(0.50, 0.026, 0.095));
		vec2 rear = egg(a, d, vec3(sway * 0.05, 0.0, -0.24), vec3(0.27, 0.02, 0.06));
		float mass = body.x + head.x + tail.x + (fluke.x + fins.x + rear.x) * 1.5;

		if (mass > 0.0) {
			float at = (body.x * body.y + head.x * head.y + tail.x * tail.y + (fluke.x * fluke.y + fins.x * fins.y + rear.x * rear.y) * 1.5) / mass * size;
			float seen = exp(-max(at - from, 0.0) * 0.026) * smoothstep(-2.0, 6.0, at) * (at > to + 4.0 ? 0.0 : 1.0);
			light *= 1.0 - (1.0 - exp(-mass * size * 0.34)) * seen * pose.w;
		}
	}

	return light;
}

// --- All of it -----------------------------------------------------------------------------------------

void main() {
	float depth = textureLod(DepthSampler, texCoord, 0.0).r;
	bool open = depth <= 0.0;
	vec4 at = Back * vec4(texCoord * 2.0 - 1.0, max(depth, 1.0e-7) * Frame.x + Frame.y, 1.0);
	vec3 way = at.xyz / at.w;
	float far = length(way);
	way /= far;

	if (open) {
		far = 6000.0;
	}

	float rough = grain();
	vec3 colour = vec3(0.0);
	float left = 1.0;

	// Rooms: the way through the outer air starts at their door and ends at their wall.
	float begin = 0.0;
	float end = far;
	int rooms = int(Counts.x);

	for (int i = 0; i < rooms; i++) {
		vec2 part = through(Eye.xyz, way, Rooms[i * 2].xyz, Rooms[i * 2 + 1].xyz);

		if (part.x < part.y) {
			if (part.x <= 0.0) {
				begin = max(begin, part.y);
			} else if (part.y >= far - 0.6 || open) {
				end = open ? end : min(end, part.x);
			}
		}
	}

	float air = max(0.0, end - begin);
	vec3 mist = dome(vec3(way.x, 0.012, way.z));

	// Where the way enters and leaves the fog sea.
	float in0 = 1.0e9;
	float out0 = 1.0e9;
	bool under = false;
	float calm = 1.0;

	if (Sea.x > 0.0 && air > 0.0) {
		float high = 0.9 + Sea.w * 1.04 + SeaDark.w;
		float low = -0.9 - Sea.w * 0.96 - SeaDark.w * 0.3;
		vec3 start = Eye.xyz + way * begin;
		float lift = start.y - Sea.x;
		float over0 = lift < high ? surface(start.xz, 0.0, 1.0) - lift : 0.0;
		under = over0 > 0.0;

		if (under) {
			// (With the eyes just below the billows: out of them, or there would be an edge at the horizon.)
			float mean0 = swell(start.xz) * 0.5 - lift;
			float up = mean0 > over0 ? mean0 : mix(over0, mean0, clamp(mean0, 0.0, 1.0));
			in0 = begin;
			out0 = way.y > 1.0e-4 ? min(end, begin + up / way.y) : end;
		} else if (way.y < -0.0005 || lift < high) {
			float t0 = lift > high ? (lift - high) / -way.y : 0.0;
			float t1 = way.y < -0.0005 ? (lift - low) / -way.y : 70.0;
			t1 = min(t1, t0 + 420.0);
			bool close = lift < high;

			if (close) {
				// (Just over the billows: what stands nearby decides how far it has to look.)
				t1 = min(t1, end - begin);
			}

			calm = 1.0 / (1.0 + pow(t0 / 230.0, 2.0));

			if (begin + t0 < end) {
				float before = t0;
				float over = 1.0;
				bool hit = false;

				int steps = Counts.w > 0.0 ? 16 : 9;

				for (int i = 1; i <= steps; i++) {
					float f = (float(i) - 0.6 + 0.6 * rough) / float(steps);
					float t = mix(t0, t1, close ? f * f : f);
					vec3 p = start + way * t;
					float gap = p.y - Sea.x - surface(p.xz, log2(1.0 + t * 0.012), calm);

					if (gap < 0.0) {
						if (Counts.w > 0.0) {
							// (Steep waves: the place itself is looked for, or their edges are ragged.)
							float far = t;

							for (int k = 0; k < 5; k++) {
								float mid = (before + far) * 0.5;
								vec3 m = start + way * mid;
								float g = m.y - Sea.x - surface(m.xz, log2(1.0 + mid * 0.012), calm);

								if (g < 0.0) {
									far = mid;
									gap = g;
								} else {
									before = mid;
									over = g;
								}
							}

							t = far;
						}

						in0 = begin + mix(before, t, over / max(over - gap, 1.0e-4));
						hit = true;
						break;
					}

					before = t;
					over = gap;
				}

				if (!hit && way.y < -0.0005 && t1 < 1.0e6) {
					in0 = begin + t1;
				}

				if (in0 < end) {
					out0 = end;
				}
			}
		}
	}

	bool sea = in0 < end;
	float first = sea ? in0 : end;

	// The air in front of the fog: haze, mist over the sea, dust.
	{
		float length1 = max(0.0, first - begin);
		// (The sky's own colours have the haze in them.)
		float amount = open && !sea ? 0.0 : Horizon.w * length1;

		if (Sea.x > 0.0 && !under) {
			float y0 = max(0.0, Eye.y + way.y * begin - Sea.x);
			float y1 = max(0.0, Eye.y + way.y * min(first, 6000.0) - Sea.x);
			float slope = way.y * length1 / 7.0;
			amount += 0.0085 * exp(-y0 / 7.0) * length1 * (abs(slope) < 0.001 ? 1.0 : (1.0 - exp(-clamp(y1 - y0, -y0, 1.0e5) / 7.0)) / ((y1 - y0) / 7.0 + (abs(y1 - y0) < 0.001 ? 0.001 : 0.0)));
		}

		vec3 tone = mist;

		if (Storm.x > 0.0 && !under) {
			float dust = Storm.x * Storm.x * 0.078;
			float gust = 0.0;

			for (int i = 0; i < 3; i++) {
				float s = i == 0 ? 7.0 : i == 1 ? 18.0 : 42.0;
				vec3 p = Eye.xyz + way * min(begin + s * (0.96 + 0.06 * rough), first);
				vec2 wind = Storm.yz;
				float a = noise(vec2(dot(p.xz, vec2(0.8, 0.6)) * 0.016 - wind.x * 0.016, dot(p.xz, vec2(-0.6, 0.8)) * 0.034 + p.y * 0.055), 0.6).g;
				float b = noise(vec2(dot(p.xz, vec2(0.8, 0.6)) * 0.009 - wind.x * 0.012, dot(p.xz, vec2(-0.6, 0.8)) * 0.02 + p.y * 0.035), 0.6).r;
				gust += (a * 0.7 + b * 0.8) * (i == 0 ? 0.26 : 0.37);
			}

			float veil = dust * length1 * (0.40 + 1.25 * gust);
			tone = mix(mist, StormColour.rgb * (0.84 + 0.30 * gust), veil / max(veil + amount, 1.0e-5));
			amount += veil;
		}

		// Light that the haze takes from the sun.
		float a = 1.0 - exp(-amount);
		float glow = pow(max(dot(way, Sun.xyz), 0.0), 6.0) * smoothstep(-0.10, 0.10, Sun.y);
		tone += SunColour.rgb * glow * 0.18 * (1.0 - Storm.x * 0.6);
		colour += tone * a;
		left *= 1.0 - a;
	}

	float glowing = SeaLit.w;

	if (sea) {
		vec3 p = Eye.xyz + way * in0;
		float lod = log2(1.0 + in0 * 0.010) + (under ? 0.0 : log2(1.0 + in0 * Frame.z * 1.5 / max(abs(way.y), 0.02)));
		float mean = surface(p.xz, lod, calm);
		float lastIn = under ? out0 : end;
		vec3 q = Eye.xyz + way * min(lastIn, in0 + 400.0);
		float d0 = max(0.0, Sea.x + mean - p.y);
		float d1 = max(0.0, Sea.x + (open ? 0.0 : swell(q.xz) * 0.5 * calm) - q.y);
		float run = min(lastIn, in0 + 400.0) - in0;
		float deep = abs(d1 - d0) < 0.02 ? 1.0 - exp(-max(d0, d1) / Sea.z) : (above(d1) - above(d0)) / (d1 - d0);
		float thick = Sea.y;
		float white = 0.0;
		vec3 tone;

		if (under) {
			// Inside: drifting wisps, light from above, the glow from below.
			float w0 = wisps(Eye.xyz + way * min(in0 + 3.5 + 0.8 * rough, lastIn), 0.036, 1.7);
			float w1 = wisps(Eye.xyz + way * min(in0 + 8.0 + 1.4 * rough, lastIn), 0.021, 1.3);
			float w2 = wisps(Eye.xyz + way * min(in0 + 17.0 + 2.5 * rough, lastIn), 0.012, 1.0);
			float w = w0 * 0.25 + w1 * 0.35 + w2 * 0.40;
			thick *= 0.55 + 0.85 * w;
			float down = max(0.0, Sea.x - Eye.y);
			float top = exp(-down * 0.045);
			vec3 day = mix(SeaDark.rgb, SeaLit.rgb, clamp(0.36 + 0.30 * way.y + 0.42 * top * smoothstep(-0.3, 0.9, way.y) + (w - 0.5) * 0.55, 0.0, 1.15));
			day *= 0.45 + 0.55 * top;
			float patch2 = noise(vec2(atan(way.z, way.x) * 0.3183, way.y * 0.42 + 0.13) + Eye.xz * 0.004 + Eye.w / 1024.0 * 3.0, 0.0).r;
			vec3 night = SeaGlow.rgb * (0.10 + 0.50 * smoothstep(0.35, 1.05, w) + 0.30 * smoothstep(0.45, 0.95, patch2) * smoothstep(0.75, -0.35, way.y) + 0.10 * smoothstep(0.2, -0.8, way.y));
			tone = day + night * glowing;
		} else {
			// From outside: billows in the light.
			float e = 1.4 + in0 * 0.012;
			float hx = surface(p.xz + vec2(e, 0.0), lod, calm) - mean;
			float hz = surface(p.xz + vec2(0.0, e), lod, calm) - mean;
			vec3 n = normalize(vec3(-hx * 1.25, e, -hz * 1.25));
			float crest = clamp((mean / max(calm, 0.05) + 0.9 + Sea.w) / (1.8 + 2.0 * Sea.w), 0.0, 1.0);
			vec3 sun = Sun.xyz;
			float wrap = clamp(dot(n, sun) * 0.62 + 0.42, 0.0, 1.0) * smoothstep(-0.08, 0.12, sun.y);
			float back = pow(clamp(dot(way, sun) * 0.5 + 0.5, 0.0, 1.0), 5.0) * smoothstep(-0.05, 0.15, sun.y);
			vec3 day = mix(SeaDark.rgb, SeaLit.rgb, clamp(crest * 0.62 + wrap * 0.55 - 0.08, 0.0, 1.1));
			day += SunColour.rgb * back * (0.10 + 0.24 * crest) * Sun.w;
			float moonlit = clamp(dot(n, Moon.xyz) * 0.6 + 0.35, 0.0, 1.0) * Moon.w;
			float trough = 1.0 - crest;
			float vein = noise(p.xz * 0.031 + vec2(Eye.w / 1024.0 * 8.0, 0.0), lod + 1.0).g;
			vec3 night = SeaGlow.rgb * (0.10 + 0.95 * trough * trough + 0.34 * vein * trough) + vec3(0.12, 0.17, 0.20) * moonlit * (0.35 + 0.65 * crest);
			tone = day + night * glowing;

			// Glowing plankton: sparks in the troughs near by.
			if (SeaGlow.w > 0.0 && in0 < 56.0) {
				vec2 grid = p.xz * 0.9;
				ivec2 cell = ivec2(floor(grid));
				vec3 h = hash(ivec3(cell, 5));
				float blink = max(0.0, sin(Eye.w * TURN * floor(80.0 + 190.0 * h.z) + h.x * 40.0) - 0.72) * 3.6;
				blink *= step(0.5, fract(h.x * 7.0 + h.y * 3.0));
				float d = length(grid - vec2(cell) - 0.25 - 0.5 * h.xy);
				tone += vec3(0.55, 1.0, 0.86) * smoothstep(0.09 + in0 * 0.0022, 0.0, d) * blink * SeaGlow.w * smoothstep(56.0, 14.0, in0);
			}

			// Torn by whatever has come through it: white, in rags that run along with the waves.
			if (Counts.w > 0.0) {
				float froth = min(surges(p.xz).y, 1.0);

				if (froth > 0.01) {
					float rags = noise(p.xz * 0.062 + vec2(Eye.w / 1024.0 * 31.0, 0.0), lod).g * 0.6 + noise(p.xz * 0.17 - vec2(0.0, Eye.w / 1024.0 * 47.0), lod).r * 0.55;
					white = smoothstep(0.60, 1.05, froth * 0.95 + rags * 0.62);
					vec3 foam = SeaLit.rgb * 1.36 + vec3(0.16, 0.20, 0.205) + SeaGlow.rgb * glowing * 0.42;
					tone = mix(tone, foam * (0.80 + 0.35 * wrap + 0.12 * moonlit), white * 0.88);
				}
			}

			// Far away the sea becomes one with the haze.
			tone = mix(tone, mist, 1.0 - exp(-in0 * (Horizon.w * 1.0 + 0.0002)));
		}

		float a = 1.0 - exp(-thick * run * deep);
		// (Froth lies on top and hides what is under it, however thin the fog is there.)
		a = mix(a, 1.0, white * 0.78 * smoothstep(0.0, 0.7, run));

		if (Counts.z > 0.0) {
			tone *= mix(1.0, beasts(way, in0, lastIn), 0.80);
		}

		colour += tone * a * left;

		if (Counts.y > 0.0 && in0 < 140.0) {
			colour += lamps(way, in0, min(lastIn, in0 + 60.0), thick, rough) * left * thick * 2.0;
		}

		left *= 1.0 - a;

		// Above the fog again: a little haze up to what is behind.
		if (under && out0 < end) {
			float b = open ? 0.0 : 1.0 - exp(-Horizon.w * (end - out0));
			colour += mist * b * left;
			left *= 1.0 - b;
		}
	} else if (Counts.y > 0.0) {
		// Dry air shows lamps too, very little; dust shows them well.
		float dusty = 0.0045 + 0.05 * Storm.x + (Sea.x > 0.0 ? 0.004 : 0.0);
		colour += lamps(way, 0.0, min(far, 90.0), dusty, rough) * dusty * 2.4 * (1.0 - 0.8 * Sun.w * (1.0 - Storm.x));
	}

	// Tongues of fog that creep over the ground at the shore (not over the walls of the room the eye is in).
	// (A room begins right in the face of its wall: what lies hardly behind that still has them, or the wall would flicker.)
	float outside = 1.0 - smoothstep(0.25, 0.9, far - end);

	if (Sea.x > 0.0 && !open && outside > 0.0 && begin < far - 0.6) {
		vec3 p = Eye.xyz + way * far;
		float rise = p.y - Sea.x - swell(p.xz) * 0.6;

		if (rise > -2.5 && rise < 5.0) {
			float t = Eye.w / 1024.0;
			float finger = noise(p.xz * 0.017 + vec2(t * 4.0, -t * 3.0), 0.0).r * 0.7 + noise(p.xz * 0.047 + vec2(-t * 9.0, t * 7.0) + p.y * 0.02, 0.6).g * 0.45;
			float reach = smoothstep(0.34, 0.95, finger) * 4.6;
			float a = smoothstep(reach, reach * 0.25 - 0.6, rise) * smoothstep(0.30, 0.62, finger) * 0.72 * smoothstep(0.4, 6.0, far) * outside;
			vec3 tone = mix(SeaDark.rgb, SeaLit.rgb, 0.62) + SeaGlow.rgb * glowing * 0.55;
			tone = mix(tone, mist, 1.0 - exp(-far * Horizon.w));
			colour += tone * a * left;
			left *= 1.0 - a;
		}
	}

	// Heat over the flats: by day the far ground shines like water that is not there, and wavers.
	float heat = Sun.w * smoothstep(0.22, 0.50, Sun.y) * (1.0 - Storm.x) * (1.0 - Storm.x) * smoothstep(59.0, 55.0, Eye.y + way.y * far);

	if (!open && !sea && heat > 0.01 && way.y < 0.004 && way.y > -0.07 && far > 40.0) {
		float t = Eye.w / 1024.0;
		float turn = atan(way.z, way.x) * 0.3183099;
		float low = -way.y;
		float waver = noise(vec2(turn * 9.0, low * 3.0 - t * 190.0), 0.0).r - 0.5;
		float ripple = noise(vec2(turn * 26.0 + t * 40.0, low * 24.0 + t * 330.0), 0.0).g - 0.5;
		// Long lakes that lie on the ground's edge, thin at their ends, with a trembling shore.
		float lake = smoothstep(0.36, 0.60, noise(vec2(turn * 2.3, 0.31), 0.0).r + (noise(vec2(turn * 7.0, 0.77), 0.0).g - 0.5) * 0.35);
		float shore = 0.036 * lake + (waver * 0.014 + ripple * 0.009) * lake;
		float a = heat * smoothstep(shore, shore * 0.55, low) * smoothstep(-0.004, 0.002, low) * lake * smoothstep(40.0, 90.0, far) * 0.78;
		vec3 tone = dome(normalize(vec3(way.x, 0.16 + low * 7.0 + waver * 0.10, way.z))) * (0.97 + ripple * 0.12);
		colour += tone * a * left;
		left *= 1.0 - a;
	}

	if (open && Frame.w > 0.0) {
		float clear = 1.0 - Storm.x;
		colour += sky(way, clamp(clear * 1.2, 0.0, 1.0)) * left;
		left = 0.0;
	}

	// Rays of the low sun between the things that stand in its way.
	if (SunScreen.z > 0.0) {
		vec2 to = SunScreen.xy - texCoord;
		float toward = length(to * vec2(SunScreen.w, 1.0));
		float s = 0.0;

		for (int i = 0; i < 16; i++) {
			vec2 p = texCoord + to * ((float(i) + rough) / 16.0) * min(1.0, 0.75 / max(toward, 0.01));
			s += p.x < 0.0 || p.y < 0.0 || p.x > 1.0 || p.y > 1.0 ? 0.35 : textureLod(DepthSampler, p, 0.0).r <= 0.0 ? 1.0 : 0.0;
		}

		s /= 16.0;
		colour += SunColour.rgb * s * s * SunScreen.z * exp(-toward * 2.6) * (under ? 0.35 : 1.0);
	}

	colour += (rough - 0.5) / 255.0;
	fragColor = vec4(max(colour, 0.0), 1.0 - left);
}
