#version 330

// Phase 34: the space above the planet: stars, the sun, two moons, and the planet itself, large and
// close below: salt plains, dry basins, the bright line of the Trench, clouds, the glowing fog on its
// night side, the thin shine of its air. Only where nothing else is in the picture. Told what it
// needs in the block "Air" (SpaceSky.java).

uniform sampler2D DepthSampler;
uniform sampler2D NoiseSampler;

layout(std140) uniform Air {
	mat4 Back;    // from the picture to the space round the eye
	vec4 Eye;     // the eye in the arena; seconds (0..1024, runs round)
	vec4 Frame;   // depth scale and offset; size of a pixel (radians); how much haze (0: none)
	vec4 Sun;     // the way to it; brightness
	vec4 Planet;  // its middle in the arena; radius
	vec4 Turn;    // cos and sin of its turning, how far the clouds have come, flash of the whole sky
	vec4 Flash;   // colour of the flash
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


vec4 around(vec3 n, float size, float lod) {
	// A picture on a ball without seams: three pictures, blended.
	vec3 w = pow(abs(n), vec3(4.0));
	w /= w.x + w.y + w.z;
	return noise(n.yz * size, lod) * w.x + noise(n.zx * size + 0.37, lod) * w.y + noise(n.xy * size + 0.71, lod) * w.z;
}

vec3 stars(vec3 way) {
	vec3 d = vec3(way.x, way.y * 0.88 - way.z * 0.475, way.z * 0.88 + way.y * 0.475);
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

		if (h.z > (layer == 0 ? 0.70 : layer == 1 ? 0.62 : 0.60)) {
			vec2 off = (at - vec2(cell) - (0.2 + 0.6 * h.xy)) / (cells * 1.2732395);
			float size = max(Frame.z, 0.0009) * (layer == 0 ? 1.05 : layer == 1 ? 0.78 : 0.66);
			float far = length(off) / size;
			float shine = exp(-far * far * 0.9) + (layer == 0 ? 0.05 * exp(-far * 0.55) : 0.0);
			float twinkle = 1.0;
			vec3 tone = mix(vec3(0.68, 0.82, 1.0), vec3(1.0, 0.86, 0.68), k.z);
			sum += tone * shine * twinkle * (layer == 0 ? 1.0 : layer == 1 ? 0.62 : 0.34) * (0.45 + 0.55 * k.x);
		}
	}

	// A pale band of far stars across it, with dark lanes, and veils of coloured gas.
	float band = exp(-pow(abs(d.y * 0.8 + d.x * 0.42) * 3.0, 2.0));
	float dust = around(d, 0.62, 0.0).r * 0.62 + around(d, 2.1, 0.0).g * 0.38;
	float lane = around(d + 0.31, 1.15, 0.0).r * 0.7 + around(d, 4.3, 0.0).r * 0.3;
	sum += band * mix(vec3(0.05, 0.10, 0.16), vec3(0.20, 0.14, 0.12), smoothstep(0.35, 0.7, dust)) * smoothstep(0.26, 0.85, dust) * (0.20 + 0.80 * smoothstep(0.40, 0.58, lane));
	float gas = around(d + 0.77, 0.47, 0.0).r * 0.65 + around(d + 0.2, 1.7, 0.0).g * 0.35;
	sum += vec3(0.015, 0.085, 0.095) * smoothstep(0.42, 0.74, gas) * smoothstep(-0.5, 0.8, d.x);
	sum += vec3(0.075, 0.025, 0.045) * smoothstep(0.50, 0.80, 1.0 - gas) * smoothstep(0.2, -0.9, d.x);
	return sum;
}

vec4 ball(vec3 way, vec3 at, float size, vec3 tone, float seed) {
	float turn = dot(way, at);

	if (turn < cos(size) - 0.0006) {
		return vec4(0.0);
	}

	vec3 side = normalize(cross(at, vec3(0.0, 1.0, 0.01)));
	vec3 up = cross(side, at);
	vec2 p = vec2(dot(way, side), dot(way, up)) / sin(size);
	float r = dot(p, p);
	float edge = smoothstep(1.0, 1.0 - 2.5 * Frame.z / size, sqrt(r));
	vec3 n = normalize(side * p.x + up * p.y - at * sqrt(max(0.0, 1.0 - r)));
	float spots = noise(p * 0.11 + seed, 0.0).r;
	float holes = noise(p * 0.31 + seed * 1.7, 0.0).g;
	float lit = smoothstep(-0.06, 0.35, dot(n, Sun.xyz));
	return vec4(tone * (0.55 + 0.6 * spots) * (0.8 + 0.35 * holes) * (0.015 + lit), edge);
}

vec3 planet(vec3 way, vec3 sky) {
	vec3 to = Planet.xyz - Eye.xyz;
	float along = dot(to, way);
	float off2 = dot(to, to) - along * along;
	float r2 = Planet.w * Planet.w;
	float rim = sqrt(max(off2, 0.0)) / Planet.w;

	if (along < 0.0) {
		return sky;
	}

	vec3 colour = sky;
	float day = dot(normalize(way * along - to), Sun.xyz);

	if (off2 < r2) {
		float hit = along - sqrt(r2 - off2);
		vec3 n = normalize(way * hit - to);
		vec3 m = vec3(n.x * Turn.x + n.z * Turn.y, n.y, n.z * Turn.x - n.x * Turn.y);
		float lod = clamp(log2(hit / Planet.w * Frame.z * 900.0 / max(0.12, -dot(n, way))), 0.0, 6.0);
		vec4 wide = around(m, 0.55, lod);
		vec4 middle = around(m, 1.9, lod + 0.6);
		vec4 fine = around(m, 7.3, lod + 1.8);
		float tiny = around(m, 23.0, lod + 3.2).g;
		float high = wide.r * 0.50 + middle.g * 0.29 + fine.r * 0.14 + tiny * 0.07;
		// Dry river beds and ridges, finer the closer one looks.
		float vein = abs(around(m, 4.1, lod + 1.0).r - 0.5) + 0.4 * abs(around(m, 13.0, lod + 2.4).g - 0.5);
		// Basins that were sea, plains of salt, brown highlands.
		vec3 basin = mix(vec3(0.24, 0.27, 0.27), vec3(0.40, 0.38, 0.32), middle.r);
		vec3 salt = mix(vec3(0.74, 0.70, 0.60), vec3(0.88, 0.85, 0.77), fine.g);
		vec3 land = mix(vec3(0.52, 0.41, 0.29), vec3(0.66, 0.53, 0.36), middle.g);
		vec3 ground = mix(basin, salt, smoothstep(0.40, 0.49, high));
		ground = mix(ground, land, smoothstep(0.52, 0.60, high));
		ground *= 0.70 + 0.40 * fine.r + 0.22 * tiny;
		ground *= 0.72 + 0.28 * smoothstep(0.0, 0.045, vein);
		// The coast lines of the old sea stand out as bright steps.
		ground += vec3(0.16, 0.15, 0.12) * smoothstep(0.012, 0.0, abs(high - 0.44)) + vec3(0.08) * smoothstep(0.008, 0.0, abs(high - 0.40));
		float sun = dot(n, Sun.xyz);
		float lit = smoothstep(-0.10, 0.75, sun) * Sun.w;
		// Relief: brighter where the ground rises against the sun.
		float slope = around(normalize(m + 0.004 * vec3(Sun.x * Turn.x + Sun.z * Turn.y, Sun.y, Sun.z * Turn.x - Sun.x * Turn.y)), 1.9, lod + 0.6).g - middle.g;
		ground *= clamp(1.0 + slope * 5.0, 0.6, 1.5);
		// The Trench: a long bright crack with a glow in it, and the fog over the basins at night.
		float crack = abs(m.y * 0.86 + m.x * 0.32 - 0.10 + 0.05 * sin(m.z * 7.0 + 2.0 * middle.r) + 0.035 * (wide.g - 0.5));
		float glow = exp(-crack * crack * 9000.0) + 0.35 * exp(-crack * crack * 700.0);
		glow *= smoothstep(-0.75, -0.2, m.z) * smoothstep(0.95, 0.5, abs(m.x));
		float fog = smoothstep(0.47, 0.36, high) * (0.45 + 0.85 * around(m + vec3(Turn.z * 0.4, 0.0, 0.0), 3.1, lod + 0.9).r);
		vec3 face = ground * lit * vec3(1.32, 1.20, 1.06);
		float night = smoothstep(0.12, -0.22, sun);
		face += vec3(0.05, 0.34, 0.31) * fog * (0.10 + 0.55 * night);
		face += vec3(0.16, 0.95, 0.82) * glow * (0.30 + 0.75 * night);
		// Lamps of the towns.
		float town = smoothstep(0.80, 0.93, around(m, 29.0, lod + 4.0).g) * smoothstep(0.48, 0.60, wide.g);
		face += vec3(1.0, 0.66, 0.30) * town * night * 0.6;
		// Clouds with their shadows.
		vec3 cm = normalize(m + vec3(0.0, 0.0, 0.0));
		float cc = cos(Turn.z);
		float cs = sin(Turn.z);
		cm = vec3(cm.x * cc + cm.z * cs, cm.y, cm.z * cc - cm.x * cs);
		float veil = around(cm * vec3(1.0, 1.9, 1.0), 0.95, lod).r * 0.62 + around(cm * vec3(1.0, 1.6, 1.0), 3.7, lod + 1.0).g * 0.38;
		float cover = smoothstep(0.53, 0.70, veil + 0.10 * (fine.g - 0.5) + 0.08 * (tiny - 0.5));
		face *= 1.0 - 0.35 * smoothstep(0.50, 0.66, around(normalize(cm + Sun.xyz * 0.012) * vec3(1.0, 1.9, 1.0), 0.95, lod).r);
		face = mix(face, vec3(0.96, 0.93, 0.88) * (lit * 1.08 + 0.015) + vec3(0.02, 0.07, 0.07) * night, cover * 0.88);
		// Its air: a haze that thickens to the rim, warm where the day ends.
		float edge = clamp(1.0 + dot(n, way), 0.0, 1.0);
		float shell = pow(edge, 3.2);
		vec3 air = mix(vec3(0.62, 0.86, 0.90), vec3(1.0, 0.58, 0.32), smoothstep(0.30, -0.08, sun));
		face = mix(face, air * smoothstep(-0.28, 0.35, sun) * Sun.w, clamp(shell * 0.85 + 0.10 * smoothstep(-0.1, 0.4, sun), 0.0, 0.92));
		float soft = smoothstep(0.0, 1.0, (Planet.w - sqrt(off2)) / (Planet.w * max(0.0004, Frame.z * 1.2)));
		vec3 edgeShine = mix(vec3(0.42, 0.82, 0.92), vec3(1.0, 0.52, 0.26), smoothstep(0.25, -0.12, day)) * smoothstep(-0.32, 0.30, day) * Sun.w * 1.1;
		colour = mix(colour * 0.0 + edgeShine, face, clamp(soft, 0.0, 1.0));
	}

	// The shine outside of the rim.
	float out1 = max(0.0, rim - 1.0);
	float ring = exp(-out1 * 70.0) * step(1.0, rim) + 0.25 * exp(-out1 * 16.0) * step(1.0, rim);
	// (Close to the ball it would still shine where one looks away from it, and end there in a line.)
	float toward = along / sqrt(max(dot(to, to) - r2, 1.0));
	ring *= smoothstep(0.0, 1.0, toward);
	vec3 shine = mix(vec3(0.42, 0.82, 0.92), vec3(1.0, 0.52, 0.26), smoothstep(0.25, -0.12, day));
	colour += shine * ring * smoothstep(-0.32, 0.30, day) * Sun.w * 0.9;
	return colour;
}

void main() {
	float depth = textureLod(DepthSampler, texCoord, 0.0).r;
	vec4 at = Back * vec4(texCoord * 2.0 - 1.0, max(depth, 1.0e-7) * Frame.x + Frame.y, 1.0);
	vec3 way = normalize(at.xyz / at.w);
	vec3 flash = Flash.rgb * Turn.w;

	if (depth > 0.0) {
		fragColor = vec4(flash * 0.30, 0.0);
		return;
	}

	vec3 colour = stars(way);
	vec4 big = ball(way, normalize(vec3(-0.62, 0.34, 0.70)), 0.052, vec3(0.80, 0.84, 0.86), 0.13);
	colour = mix(colour, big.rgb * Sun.w, big.a);
	vec4 small = ball(way, normalize(vec3(-0.80, 0.12, 0.28)), 0.021, vec3(0.86, 0.70, 0.56), 0.67);
	colour = mix(colour, small.rgb * Sun.w, small.a);
	// The sun, and its small companion.
	float toSun = dot(way, Sun.xyz);
	float angle = acos(clamp(toSun, -1.0, 1.0));
	float disc = smoothstep(0.034, 0.030, angle);
	vec3 rays = vec3(1.0, 0.90, 0.74) * (exp(-angle * 26.0) * 0.85 + exp(-angle * 6.5) * 0.26 + exp(-angle * 2.2) * 0.06);
	vec3 second = normalize(Sun.xyz + vec3(0.075, 0.035, -0.02));
	float angle2 = acos(clamp(dot(way, second), -1.0, 1.0));
	rays += vec3(1.0, 0.62, 0.36) * (smoothstep(0.0095, 0.0075, angle2) * 1.4 + exp(-angle2 * 60.0) * 0.5);
	colour += disc * vec3(1.6, 1.5, 1.3) + rays;
	// (The planet hides them: painted over the sun, with the glare on top.)
	vec3 with = planet(way, colour);
	colour = with + rays * 0.22;
	colour += flash;
	colour = colour / (1.0 + max(max(colour.r, max(colour.g, colour.b)) - 1.0, 0.0));
	colour += (grain() - 0.5) / 220.0;
	fragColor = vec4(max(colour, 0.0), 1.0);
}
