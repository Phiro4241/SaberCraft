package com.phiro.sabercraft.client.planet.prop;

/** Phase 34: every group of the planet's props as the client draws them. */
public final class PropGroups {
	private PropGroups() {
	}

	public static void init() {
		CommonModels.init();
		TechModels.init();
		HarbourModels.init();
		HomeModels.init();
		WildsModels.init();
		HighlandsModels.init();
		UpperTownModels.init();
		KeelhavenModels.init();
		DockModels.init();
		TownModels.init();
		TownBones.init();
		OldQuayModels.init();
		LighthouseModels.init();
		MistwharfModels.init();
		SaltFlatsModels.init();
		RibValleyModels.init();
		TrenchModels.init();
		CustomsFortModels.init();
		StationDuskModels.init();
		Gauge9Models.init();
		CoveModels.init();
		FoundThings.init();
		LookThings.init();
	}
}
