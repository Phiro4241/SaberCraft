#version 330

// Phase 34: added light (the entity shader, unlit). In fog it grows weaker instead of taking on the fog's
// colour: black has to stay black here, or the whole square of a glow shows.

#moj_import <minecraft:fog.glsl>
#moj_import <minecraft:dynamictransforms.glsl>

uniform sampler2D Sampler0;

in float sphericalVertexDistance;
in float cylindricalVertexDistance;
in vec4 vertexColor;
in vec2 texCoord0;

out vec4 fragColor;

void main() {
	vec4 color = texture(Sampler0, texCoord0) * vertexColor * ColorModulator;
	float fog = total_fog_value(sphericalVertexDistance, cylindricalVertexDistance, FogEnvironmentalStart, FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd);
	fragColor = vec4(color.rgb * (1.0 - fog * FogColor.a), color.a);
}
