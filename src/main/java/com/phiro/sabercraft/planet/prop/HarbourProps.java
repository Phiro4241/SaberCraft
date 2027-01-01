package com.phiro.sabercraft.planet.prop;

import com.phiro.sabercraft.planet.PropType;

/**
 * Phase 34: Props of quays, docks and yards: moorings, boats, cranes, bells, nets, fuel, containers, fish.
 * Names and collision; the client draws them ({@code client.planet.prop.HarbourModels}).
 *
 * <p>Placed like all props: foot's middle at the origin, front (bows, doors, faces) to +z, things on walls with
 * their back at z = -0.5. Railings, walkways, nets on poles and gantry beams run along x and end at the
 * block's edge, so that pieces of 2 and 4 join.
 */
public final class HarbourProps {
	private HarbourProps() {
	}

	static void declare() {
		// Moorings.
		PropType.declare("bollard", -0.24, 0, -0.24, 0.24, 0.62, 0.24);
		PropType.declare("bollard_pair", -0.6, 0, -0.22, 0.6, 0.6, 0.22);
		PropType.declare("mooring_ring");
		PropType.declare("anchor", -0.5, 0, -0.05, 0.5, 0.6, 0.2, -0.15, 0.65, -0.3, 0, 1.2, 0.15);
		PropType.declare("anchor_big", -0.8, 0, -1.15, 0.8, 0.3, -0.25, -0.35, 0, -0.2, 0.35, 0.3, 1);
		PropType.declare("chain_big");
		PropType.declare("winch", -0.7, 0, -0.38, 0.75, 0.85, 0.42);
		PropType.declare("capstan", -0.78, 0, -0.78, 0.78, 0.4, 0.78, -0.45, 0.4, -0.45, 0.45, 1.05, 0.45);
		PropType.declare("fenders");
		PropType.declare("lifebuoy");

		// Buoys and bells, signals.
		PropType.declare("buoy_small", -0.3, 0, -0.3, 0.3, 0.5, 0.3);
		PropType.declare("buoy_big", -0.85, 0, -0.8, 0.85, 1.1, 0.85, -0.45, 1.1, -0.45, 0.45, 2, 0.45, -0.2, 2, -0.15, 0.25, 2.6, 0.3)
				.form(3, 2, -0.9, 0, -0.85, 0.9, 1.9, 0.6, -0.45, 0.85, 0.6, 0.45, 1.8, 1.8);
		PropType.declare("buoys_hung");
		PropType.declare("tide_bell_small", -0.14, 0, -0.14, 0.14, 2.4, 0.14);
		PropType.declare("tide_bell_large",
				-1.25, 0, -1, -0.9, 1.4, 1.05, 0.9, 0, -1, 1.25, 1.4, 1.05, -1.25, 1.4, -0.6, -0.9, 3, 0.65, 0.9, 1.4, -0.6, 1.25, 3, 0.65,
				-0.55, 0, -0.4, 0.55, 0.25, 0.4);
		PropType.declare("bell_hung");
		PropType.declare("fog_horn", -0.25, 0, -0.2, 0.25, 1.1, 0.2, -0.3, 1.05, -0.6, 0.25, 1.7, 0.6);
		PropType.declare("tide_gauge", -0.2, 0, -0.18, 0.2, 4.2, 0.12);
		PropType.declare("tide_mark");
		PropType.declare("harbour_board", -1.35, 0, -0.15, 1.35, 2.5, 0.15);

		// Railings, walkways.
		for (int n : new int[] {1, 2, 4}) {
			PropType.declare("railing_" + n, -n / 2.0, 0, -0.06, n / 2.0, 1.0, 0.06);
		}

		PropType.declare("railing_rope_2", -1.0, 0, -0.06, 1.0, 1.0, 0.06);
		PropType.declare("railing_rope_4", -2.0, 0, -0.06, 2.0, 1.0, 0.06);
		PropType.declare("catwalk_2", -1.0, -0.17, -0.7, 1.0, 0, 0.7);
		PropType.declare("catwalk_4", -2.0, -0.17, -0.7, 2.0, 0, 0.7);
		PropType.declare("catwalk_leg", -0.1, 0, 0.5, 0.1, 3.8, 0.72, -0.1, 0, -0.72, 0.1, 3.8, -0.5);
		PropType.declare("gangway", -0.5, 0, 1.5, 0.5, 0.25, 2.2, -0.5, 0, 0.75, 0.5, 0.5, 1.5, -0.5, 0.2, 0.0, 0.5, 0.75, 0.75, -0.5, 0.45, -0.75, 0.5, 1.0, 0.0,
				-0.5, 0.7, -1.5, 0.5, 1.25, -0.75, -0.5, 0.95, -2.25, 0.5, 1.5, -1.5);

		// Boats and what is left of ships.
		PropType.declare("boat_row", -0.62, 0, -1.8, 0.62, 0.6, 1.3);
		PropType.declare("boat_row_upturned", -0.65, 0, -1.75, 0.65, 0.75, 1.35);
		PropType.declare("boat_row_broken", -0.55, 0, -1.7, 0.55, 0.45, 1.2);
		PropType.declare("boat_fishing", -1.2, 0, -3.6, 1.2, 1.75, 2.0, -0.7, 0, 2.0, 0.7, 2.0, 3.0, -0.72, 1.75, -2.0, 0.72, 3.4, -0.5);
		PropType.declare("boat_fishing_broken", -1.3, 0, -3.5, 1.2, 1.3, 2.2, -0.7, 0, 2.2, 0.7, 1.5, 3.1, -1.1, 1.3, -2.0, 0.4, 2.8, -0.5);
		PropType.declare("boat_launch", -0.95, 0, -2.75, 0.95, 1.45, 1.5, -0.5, 0, 1.5, 0.5, 1.6, 2.4, -0.75, 1.45, -0.55, 0.75, 2.4, 1.1);
		PropType.declare("boat_launch_broken", -0.95, 0, -2.75, 0.95, 0.8, 1.5, -0.5, 0, 1.5, 0.5, 1.0, 2.4, -0.7, 0.8, -0.55, 0.8, 1.75, 1.1);
		PropType.declare("hull_segment", -1.75, 0, -0.45, 1.55, 0.45, 0.7, -2, 0.6, -0.15, 1.7, 3.35, 0.15)
				.form(3, 1, -1.7, 0, -0.55, 1.55, 0.45, 0.8, -2.05, 0.65, -0.5, 1.85, 2.5, -0.15, -1.9, 1.95, -0.8, 1.5, 3.05, -0.5)
				.form(3, 2, -2, 0, -1.75, 1.8, 0.25, 1.9, -1.6, 0.3, -1.8, 1.6, 0.5, -0.7, -1.3, 0.3, 1.25, 1.5, 0.5, 1.9);
		PropType.declare("hull_ribs", -1.1, 0, -2.9, 1.35, 0.45, 2.6, -1.45, 0.45, -2.8, -1.2, 2.4, 1.7, 1.45, 0.45, -2.8, 1.8, 2.1, 1.7);
		PropType.declare("hull_bow",
				-1.4, 0, -1.8, 1.7, 0.3, 0.75, -1.65, 0.3, -1.4, -1.2, 2.4, -0.3, 1.2, 0.3, -1.4, 1.65, 2.4, -0.3, -1.45, 0.3, -0.3, -1, 2.6, 0.4,
				1, 0.3, -0.3, 1.5, 2.6, 0.4, -0.9, 0.3, 0.4, 0.9, 2.8, 1, -0.35, 0.9, 1, 0.35, 3.5, 1.7);
		PropType.declare("keel_block", -0.6, 0, -0.45, 0.6, 0.35, 0.45, -0.5, 0.35, -0.25, 0.5, 0.9, 0.25);
		PropType.declare("shore_prop", -0.12, 0, 0.1, 0.12, 1.2, 0.7);
		PropType.declare("figurehead");
		PropType.declare("porthole");
		PropType.declare("porthole_lit");
		PropType.declare("propeller", -0.45, 0, -0.4, 0.5, 1.5, 0.2);
		PropType.declare("mast", -0.2, 0, -0.2, 0.2, 7.5, 0.2);
		PropType.declare("mast_rigging", -0.2, 0, -0.2, 0.2, 7.5, 0.2);
		PropType.declare("oars");

		// Cranes and gantries.
		PropType.declare("crane_base", -1.6, 0, -1.6, 1.6, 0.35, 1.6, -1.25, 0.35, -1.25, 1.25, 1.5, 1.25);
		PropType.declare("crane_tower_4", -0.9, 0, 0.75, 0.9, 4, 0.9, -0.9, 0, -0.9, -0.75, 4, 0.9, 0.75, 0, -0.9, 0.9, 4, 0.9, -0.9, 0, -0.9, 0.9, 4, -0.75);
		PropType.declare("crane_top", -0.8, 0, -3.3, 0.8, 1.75, 1.0);
		PropType.declare("crane_hook");
		PropType.declare("crane_quay", -0.35, 0, -0.45, 0.35, 1.6, 0.35, -0.15, 1.6, -0.3, 0.15, 3.6, 0.35);
		PropType.declare("gantry_leg", -0.42, 0, 0.9, 0.42, 1.9, 1.7, -0.42, 0, -1.7, 0.42, 1.9, -0.9, -0.4, 1.9, -1.0, 0.4, 5.0, 1.0);
		PropType.declare("gantry_beam_4", -2.0, 0, -0.3, 2.0, 0.85, 0.3);

		// Cargo and fuel, engines.
		PropType.declare("container", -1.22, 0, -3.0, 1.22, 2.5, 3.0);
		PropType.declare("container_open", -1.22, 0, -3.0, -1.1, 2.5, 3.0, 1.1, 0, -3.0, 1.22, 2.5, 3.0, -1.22, 0, -3.0, 1.22, 2.5, -2.88, -1.22, 2.42, -3.0, 1.22, 2.5, 3.0,
				-1.22, 0, -3.0, 1.22, 0.1, 3.0, -1.05, 0.1, -2.85, 1.05, 0.9, -1.85);
		PropType.declare("cargo_pallet", -0.7, 0, -0.68, 0.7, 0.95, 0.68);
		PropType.declare("fuel_pump", -0.4, 0, -0.3, 0.45, 1.5, 0.3);
		PropType.declare("fuel_hose", -0.45, 0, -0.45, 0.45, 0.25, 0.45);
		PropType.declare("fuel_tank", -1.7, 0.4, -0.75, 1.7, 2.0, 0.75, -1.2, 0, -0.65, 1.2, 0.4, 0.65);
		PropType.declare("engine_nacelle", -0.6, 0, -1.5, 0.6, 1.7, 1.4);

		// Lights and marks.
		for (String off : new String[] {"", "_off"}) {
			PropType.declare("landing_light" + off);
			PropType.declare("landing_post" + off, -0.1, 0, -0.1, 0.1, 1.35, 0.1);
			PropType.declare("floodlight" + off, -0.32, 0, -0.32, 0.32, 6.0, 0.32);
		}

		PropType.declare("pad_arrow");
		PropType.declare("pad_corner");
		PropType.declare("pad_number");
		PropType.declare("pad_line_4");
		PropType.declare("pad_ring");

		// Nets, traps, fish.
		PropType.declare("net_hung");
		PropType.declare("net_heap", -0.7, 0, -0.5, 0.7, 0.4, 0.5);
		PropType.declare("net_torn");
		PropType.declare("net_poles", -2.05, 0, -0.1, -1.85, 2.6, 0.1, 1.85, 0, -0.1, 2.05, 2.6, 0.1);
		PropType.declare("fog_net", -2.55, 0, -0.1, -2.35, 4.8, 0.1, 2.35, 0, -0.1, 2.55, 4.8, 0.1);
		PropType.declare("crab_pots", -0.65, 0, -0.25, 0.7, 0.5, 0.3, -0.35, 0.5, -0.25, 0.35, 0.85, 0.25)
				.form(3, 1, -0.65, 0, -0.25, 0.7, 0.45, 0.35)
				.form(3, 2, -1.3, 0, -0.25, 0.65, 0.5, 0.35, -0.35, 0.5, -0.25, 0.4, 1.2, 0.25);
		PropType.declare("fish_crate", -0.44, 0, -0.3, 0.44, 0.32, 0.3);
		PropType.declare("fish_table", -0.92, 0, -0.42, 0.92, 0.9, 0.38);
		PropType.declare("fish_rack", -1.25, 0, -0.5, 1.3, 1.35, 0.5, -1.25, 1.4, -0.2, 1.3, 1.95, 0.2);
		PropType.declare("smoke_rack", -0.82, 0, -0.4, 0.82, 2.06, 0.4);
		PropType.declare("scale_floor", -0.42, 0, -0.44, 0.42, 0.16, 0.5, -0.28, 0.16, -0.44, 0.28, 1.65, -0.26);
		PropType.declare("scale_tripod", -0.3, 0.7, -0.35, 0.3, 1.9, 0.3);
	}
}
