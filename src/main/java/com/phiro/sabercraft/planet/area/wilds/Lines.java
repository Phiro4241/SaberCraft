package com.phiro.sabercraft.planet.area.wilds;

/** Phase 34: where the ways of the basin run: points {@code {x, z}}, found by looking for the easiest ground between the places. */
final class Lines {
	private Lines() {
	}

	/** From the foot of the slip to the crossing in the red mud. */
	static final double[][] SLIP_CROSS = {{353, 290}, {372.3, 302.6}, {392.8, 314.2}, {404, 312}};
	/** On to the lighthouse. */
	static final double[][] CROSS_LIGHT = {{404, 312}, {404.7, 288.8}, {412.4, 265.8}, {418.5, 243.5}, {431, 226}};
	/** Along the cliffs below the town, to the foot of the north ramp. */
	static final double[][] SLIP_NORTH = {{353, 290}, {355.4, 267.7}, {358, 247.6}, {371.5, 229.4}, {378.1, 207.5}, {378, 196}};
	static final double[][] NORTH_LIGHT = {{378, 196}, {398.7, 198.8}, {413.2, 212.9}, {431, 226}};
	/** The long way north, between the stacks. */
	static final double[][] LIGHT_NORTH = {{431, 226}, {413.7, 211.4}, {420.9, 192.6}, {442.8, 183.8}, {463.6, 175.1}, {483.7, 162.3}, {498.1, 142.9}, {509.1, 121.6}, {516, 112}};
	/** To the foot of the ridge. */
	static final double[][] NORTH_RIDGE = {{516, 112}, {537.4, 101.2}, {555.3, 82.1}, {577.4, 69.6}, {584, 60}};
	static final double[][] BIRDS_NORTH = {{452, 40}, {465, 60.1}, {473.9, 82.2}, {488, 100.3}, {506.4, 108.9}, {516, 112}};
	/** South, below the Old Quay. */
	static final double[][] CROSS_QUAY = {{404, 312}, {389.6, 334.7}, {380.8, 359.5}, {378, 372}};
	/** Down to the salt. */
	static final double[][] QUAY_SALT = {{378, 372}, {381.4, 393.1}, {391.1, 415.6}, {396.6, 440.1}, {399.1, 465.3}, {400, 478}};
	/** To the stilts of the wharf. */
	static final double[][] CROSS_WHARF = {{404, 312}, {429.4, 319}, {450.9, 331.8}, {464.9, 353.4}, {477.9, 377}, {491, 398}};
	/** From the wharf to the old lift. */
	static final double[][] WHARF_LIFT = {{597, 398}, {599.7, 375.4}, {604.4, 353.2}, {611.1, 331.1}, {621.7, 313.5}, {632, 309}};
	/** West of the wharf down to the salt, along its eastern shore. */
	static final double[][] WHARF_SALT = {{491, 398}, {479, 418.8}, {469.9, 441.7}, {466.8, 465.1}, {474.9, 486.7}, {472.4, 509.7}, {471, 534.7}, {471, 560}};
	/** Below the southern cliffs. */
	static final double[][] QUAY_FERRY = {{378, 372}, {380.6, 392.9}, {381.1, 413.6}, {362.2, 423.2}, {338.4, 421.1}, {314.4, 418.6}, {292.7, 415.7}, {270.6, 416.9}, {247.8, 426}, {236, 430}};
	/** To the gauge, past the orchard. */
	static final double[][] FERRY_GAUGE = {{236, 430}, {242.3, 450}, {235.3, 472.7}, {242.1, 493.5}, {246.7, 516.5}, {242.2, 541}, {228.6, 561.9}, {207.4, 574}, {183.9, 583.4}, {172, 588}};
	/** To the smugglers' side. */
	static final double[][] FERRY_COVE = {{236, 430}, {241.5, 449.5}, {224.9, 465.7}, {207.5, 483}, {188.1, 498.7}, {167.6, 514}, {146.1, 526.6}, {120, 528}};
	/** Over the salt between the two pans. */
	static final double[][] SALT_WAY = {{217, 636}, {231.9, 616.3}, {251, 600.4}, {269.6, 583.4}, {289.1, 567.8}, {299, 560}};
	/** South of the salt. */
	static final double[][] GAUGE_SOUTH = {{170, 686}, {194.9, 689.2}, {219.4, 691}, {243.6, 686.9}, {265.5, 691.8}, {287.7, 696.4}, {310, 706}};
	/** To the jetty at the deep. */
	static final double[][] SOUTH_DEEP = {{310, 706}, {331.7, 693}, {351.8, 676.9}, {374.9, 665.8}, {398.8, 656.2}, {424.1, 652.5}, {449.1, 650.8}, {468.2, 663.5}, {480.6, 685.5}, {495.3, 706.1}, {513, 724.5}, {535.8, 736.2}, {560, 742}};
	/** Up to the rim of the valley. */
	static final double[][] SALT_RIBS = {{471, 560}, {475.5, 585.6}, {483, 610.5}, {491.1, 630.5}, {511.3, 638.5}, {521, 640}};
	/** Along the rim. */
	static final double[][] RIM_DEEP = {{521, 640}, {512.9, 656.7}, {510.2, 682}, {512.2, 708.3}, {524.1, 729.6}, {547.5, 740.2}, {560, 742}};
	static final double[][] DEEP_RIM = {{560, 742}, {580.1, 740.8}, {604, 732}};
	/** Round the valley in the south. */
	static final double[][] RIM_EAST = {{604, 732}, {628.4, 736.4}, {653.4, 738.1}, {677.8, 732.4}, {694.7, 721.5}, {697.6, 698}, {692.8, 674.9}, {692, 650}};
	/** To the end of the old railway. */
	static final double[][] WHARF_RAIL = {{597, 398}, {598.2, 422.9}, {600, 446.5}, {612, 466}};
	static final double[][] RAIL_RIBS = {{612, 466}, {604.1, 490.9}, {594.2, 514.4}, {594.2, 537.9}, {601.4, 555.2}, {604, 564}};
	/** Into the empty west. */
	static final double[][] COVE_WEST = {{120, 528}, {107.3, 539.1}, {95.3, 559.4}, {79, 576.9}, {60.4, 589.2}, {40, 600}};
	static final double[][] WEST_GAUGE = {{40, 600}, {62, 612}, {78.1, 631.4}, {98.4, 645.7}, {116.4, 664.5}, {132.3, 682.4}, {157.3, 685.3}, {170, 686}};
	static final double[][] SALT_SOUTH = {{385, 642}, {371.4, 662.5}, {351.1, 676.9}, {331.7, 693.1}, {310, 706}};

	/**
	 * The three race courses, each closed in itself: a gate at every point, the start at the first one. Round the harbour and the lighthouse; reefs and the rim of
	 * the canyon; at night round the salt and along the valley's rim. No bend is narrower than a speeder can turn at full speed (measured with CourseSurvey).
	 */
	static final double[][] RACE_A = {{364, 292}, {373.5, 309}, {390.5, 315.5}, {417.5, 312.5}, {444, 315}, {465.5, 314.5}, {488, 306}, {515, 281.5}, {524.5, 259}, {518.5, 230.5}, {521, 211.5}, {535, 187}, {534.5, 168.5}, {522, 155.5}, {502.5, 154}, {476, 169},
			{449, 177}, {417.5, 183.5}, {388.5, 196.5}, {369, 213}, {360.5, 235}, {361, 266}};
	static final double[][] RACE_B = {{606.5, 438}, {604.5, 471}, {592, 511}, {574, 535.5}, {551.5, 548}, {526, 549}, {503, 539.5}, {490, 523.5}, {483, 499.5}, {477, 474}, {465, 444}, {457, 417}, {463, 391.5}, {481, 370}, {510, 347.5}, {543.5, 331},
			{564, 315}, {575, 290}, {571, 264}, {557, 235}, {553, 213}, {556.3, 200.5}, {565.5, 191.3}, {578, 188}, {590.5, 191.3}, {599.7, 200.5}, {603.6, 214}, {603.2, 232}, {601, 262}, {602, 304.5}, {602.5, 333}, {603.5, 365.5}, {604, 399}};
	static final double[][] RACE_C = {{420, 460.5}, {387.5, 458}, {355.5, 461.5}, {323.5, 471.5}, {295.5, 487}, {272.5, 510}, {256, 538.5}, {249, 571}, {252.5, 602}, {266, 628.5}, {287.5, 647}, {316.5, 657.5}, {357.5, 662}, {385.5, 667.5}, {407, 676}, {424, 688.5},
			{437, 706}, {456.5, 733}, {478, 741}, {497.5, 735.5}, {511.5, 719}, {516, 694.5}, {512, 665.5}, {507, 639}, {494.5, 614}, {481, 592}, {474.5, 569}, {471, 541.5}, {470.5, 508.5}, {465.5, 487}, {450, 470.5}};
}
