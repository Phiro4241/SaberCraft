package com.phiro.sabercraft.planet.prop;

import com.phiro.sabercraft.planet.PropType;

/** Phase 34: small things a story speaks of, so that what one is asked to look at lies there to be seen. */
final class FoundProps {
	private FoundProps() {
	}

	static void declare() {
		// A blanket folded on a seat; nine lines scratched into a wall; a coffee tin behind a medical case.
		PropType.declare("found_blanket");
		PropType.declare("found_marks");
		PropType.declare("found_tin");
		// A leather cup with its die (variant: what the die shows).
		PropType.declare("found_die");
		// What people leave at the foot of a tower; a paw print in fresh salt.
		PropType.declare("found_gifts");
		PropType.declare("found_paw");
		// In the customs fort: the stew over the fire, a duty log, tax lists, a box with a name on it, the keypad of the cells.
		PropType.declare("found_stew", -0.35, 0, -0.35, 0.35, 0.85, 0.35);
		PropType.declare("found_ledger");
		PropType.declare("found_lists");
		PropType.declare("found_box");
		PropType.declare("found_keypad");
		// Words in chalk on a flat stone set up by the way (variant: what is drawn under them), and the kettle taken off a fire.
		PropType.declare("found_slate", -0.3, 0, -0.16, 0.3, 0.7, 0.1);
		PropType.declare("found_kettle");
		// Of the later missions: a sick person's card, a child's drawing, strokes of chalk, words on a wall, metal shavings, a cart of tapes.
		PropType.declare("found_chart");
		PropType.declare("found_drawing");
		PropType.declare("found_strokes");
		PropType.declare("found_notch");
		PropType.declare("found_words");
		PropType.declare("found_shavings");
		PropType.declare("found_tapes", -0.45, 0, -0.26, 0.45, 0.8, 0.26);
		PropType.declare("found_photo");
		// A letter with a seal and the draft of its answer, one line of it crossed out.
		PropType.declare("found_letter");
		// What one is told on looking closely: a spot worn bright, a bird cut into a post, a sign on two cords, words in a table top,
		// a chisel left lying, a game of cards and the card it lacks, a doormat, a rota on a wall.
		PropType.declare("look_shine");
		PropType.declare("look_bird");
		PropType.declare("look_sign");
		PropType.declare("look_words");
		PropType.declare("look_chisel");
		PropType.declare("look_cards");
		PropType.declare("look_card");
		PropType.declare("look_mat");
		PropType.declare("look_rota");
		// Before the droids' shed: a folding grille, pushed aside or drawn shut.
		PropType.declare("fort_grille", -1.0, 0, -0.05, -0.72, 3.1, 0.05);
		PropType.declare("fort_grille_shut", -1.0, 0, -0.06, 1.0, 3.1, 0.06);
	}
}
