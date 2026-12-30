package com.phiro.sabercraft.planet.prop;

/** Phase 34: every group of props, declared once (before the first area is built). */
public final class Props {
	private static boolean declared;

	private Props() {
	}

	public static synchronized void declare() {
		if (declared) {
			return;
		}

		declared = true;
		CommonProps.declare();
		TechProps.declare();
		HarbourProps.declare();
		HomeProps.declare();
		WildsProps.declare();
		HighlandsProps.declare();
		UpperTownProps.declare();
		KeelhavenProps.declare();
		DockProps.declare();
		TownProps.declare();
		OldQuayProps.declare();
		LighthouseProps.declare();
		MistwharfProps.declare();
		SaltFlatsProps.declare();
		RibValleyProps.declare();
		TrenchProps.declare();
		CustomsFortProps.declare();
		StationDuskProps.declare();
		Gauge9Props.declare();
		CoveProps.declare();
		FoundProps.declare();
	}
}
