package com.phiro.sabercraft.planet.prop;

import com.phiro.sabercraft.planet.PropType;

/**
 * Phase 34: The props of one place only ({@link com.phiro.sabercraft.planet.area.CustomsFort}; the station uses some of them too). Names and collision; the
 * client draws them ({@code client.planet.prop.CustomsFortModels}). Mounting as in {@link CommonProps}: what hangs on a wall has its back at z = -0.5.
 */
public final class CustomsFortProps {
	private CustomsFortProps() {
	}

	static void declare() {
		// The yard: the crane's magnet (its foot is the disc's lower side, the cables go up 6), the couplings, plates one hides behind.
		PropType.declare("fort_magnet", -1.6, 0, -1.6, 1.6, 0.9, 1.6);
		PropType.declare("fort_magnet_cable");
		PropType.declare("fort_magnet_fallen", -1.5, 0, -1.3, 1.5, 0.9, 1.3);
		PropType.declare("fort_coupling", -0.62, 0, -0.62, 0.62, 2.4, 0.62);
		PropType.declare("fort_coupling_off", -0.62, 0, -0.62, 0.62, 2.4, 0.62);
		PropType.declare("fort_coupling_burst", -0.62, 0, -0.62, 0.62, 0.9, 0.62);
		PropType.declare("fort_barricade", -1.1, 0, -0.2, 1.1, 1.25, 0.2);
		PropType.declare("fort_barricade_broken", -0.8, 0, -0.2, 0.8, 0.3, 0.2);
		PropType.declare("fort_floor_cable");
		PropType.declare("fort_lift", -1.2, 0, -1.2, 1.2, 0.16, 1.2, -1.2, 0.16, -1.2, 1.2, 1.3, -1.08, -1.2, 0.16, -1.08, -1.08, 1.3, 1.2, 1.08, 0.16, -1.08, 1.2, 1.3, 1.2);
		PropType.declare("fort_lever", -0.35, 0, -0.25, 0.35, 1.1, 0.25);

		// Signs and lamps.
		PropType.declare("fort_banner");
		PropType.declare("fort_wheel");
		PropType.declare("fort_arms");
		PropType.declare("fort_spot");
		PropType.declare("fort_spot_off");
		PropType.declare("fort_tube");
		PropType.declare("fort_tube_off");
		PropType.declare("fort_alarm");
		PropType.declare("fort_alarm_off");
		PropType.declare("fort_searchlight", -0.45, 0, -0.45, 0.45, 1.7, 0.45);
		PropType.declare("fort_searchlight_off", -0.45, 0, -0.45, 0.45, 1.7, 0.45);

		// The gate, the walls.
		PropType.declare("fort_sentry", -0.75, 0, -0.75, 0.75, 2.6, -0.65, -0.75, 0, -0.75, -0.65, 2.6, 0.7, 0.65, 0, -0.75, 0.75, 2.6, 0.7);
		PropType.declare("fort_boom", -0.25, 0, -0.25, 0.25, 1.15, 0.25, 0.25, 0.9, -0.08, 4.6, 1.1, 0.08);
		PropType.declare("fort_boom_up", -0.25, 0, -0.25, 0.25, 1.15, 0.25);
		PropType.declare("fort_turret", -0.95, 0, -0.95, 0.95, 1.9, 0.95);
		PropType.declare("fort_cannon", -0.5, 0, -1.1, 0.5, 1.0, 1.0);
		PropType.declare("fort_net");

		// Where the soldiers live.
		PropType.declare("fort_bunk", -0.5, 0, -1.03, 0.5, 0.46, 1.03, -0.5, 1.3, -1.03, 0.5, 1.46, 1.03);
		PropType.declare("fort_locker", -0.75, 0, -0.5, 0.75, 2.0, -0.02);
		PropType.declare("fort_rack", -0.85, 0, -0.5, 0.85, 1.4, -0.15);
		PropType.declare("fort_helmets");
		PropType.declare("fort_table", -1.3, 0, -0.42, 1.3, 0.78, 0.42, -1.2, 0, -0.92, 1.2, 0.45, -0.58, -1.2, 0, 0.58, 1.2, 0.45, 0.92);
		PropType.declare("fort_things");
		PropType.declare("fort_papers");
		PropType.declare("fort_roster");

		// Where they work.
		PropType.declare("fort_desk", -0.95, 0, -0.45, 0.95, 0.78, 0.35);
		PropType.declare("fort_chair", -0.25, 0, -0.25, 0.25, 0.46, 0.25);
		PropType.declare("fort_screen");
		PropType.declare("fort_console", -1.0, 0, -0.5, 1.0, 0.95, 0.25);
		PropType.declare("fort_skimmer", -0.4, 0, -0.75, 0.4, 0.5, 1.05, -0.3, 0.5, -1, 0.3, 0.95, 1.05);
		PropType.declare("fort_transformer", -1, 0, -0.75, 1, 0.65, 0.75, -0.8, 0.65, -0.75, 0.8, 1.65, 0.8, -0.65, 1.65, -0.1, 0.65, 2.05, 0.1);
		PropType.declare("fort_cradle", -0.6, 0, -0.65, 0.6, 0.25, 0.35, -0.5, 0.25, -0.65, 0.5, 1.2, 0.3);
		PropType.declare("fort_duct");
		PropType.declare("fort_tray");

		// The cells and what the customs left.
		PropType.declare("fort_cot", -1.0, 0.3, -0.5, 1.0, 0.48, 0.35);
		PropType.declare("fort_tally");
		PropType.declare("fort_scratch");
		PropType.declare("fort_question", -0.4, 0, -0.45, 0.4, 0.55, 0.4, -0.4, 0.5, -0.5, 0.4, 1.6, -0.3);
		PropType.declare("fort_evidence", -0.95, 0, -0.5, 0.95, 2.0, -0.02);
		PropType.declare("fort_balance", -0.4, 0, -0.4, 0.4, 0.4, 0.4, -0.1, 0.4, -0.1, 0.1, 2.2, 0.1);
		PropType.declare("fort_lens", -0.75, 0, -0.75, 0.75, 0.25, 0.75, -0.65, 0.25, -0.7, 0.7, 1.85, 0, -0.15, 0.25, 0, 0.15, 1.15, 0.2);
		PropType.declare("fort_hammer", -0.8, 0, -0.5, 0.8, 0.5, 0, -0.8, 0.5, -0.5, 0.8, 1.7, -0.3);

		// After the fight.
		PropType.declare("fort_scorch");
		PropType.declare("fort_soot");
		PropType.declare("fort_beam", -2.4, 0, -0.25, 2.4, 0.5, 0.25);
	}
}
