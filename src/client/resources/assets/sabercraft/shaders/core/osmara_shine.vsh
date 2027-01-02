#version 330

// Phase 34: one rectangle of the picture for each lamp: as large as its light reaches there.

layout(std140) uniform Shine {
	mat4 To;        // from the space round the eye to the picture
	mat4 Back;      // and back
	vec4 Frame;     // depth scale and offset, width / height of a pixel in texture space
	vec4 Air;       // how wet the ground is, seconds, how strong all of it is, steps towards the lamp
	vec4 Rect[48];  // where in the picture (0..1)
	vec4 Place[48]; // the lamp in the space round the eye, how far it reaches (blocks)
	vec4 Tone[48];  // its colour, how strong
};

out vec2 texCoord;
flat out int lamp;

void main() {
	int corner = gl_VertexID % 6;
	lamp = gl_VertexID / 6;
	vec4 r = Rect[lamp];
	vec2 at = vec2(corner == 1 || corner == 2 || corner == 4 ? r.z : r.x, corner == 2 || corner == 4 || corner == 5 ? r.w : r.y);
	texCoord = at;
	gl_Position = vec4(at * 2.0 - 1.0, 0.0, 1.0);
}
