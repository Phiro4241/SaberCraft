package com.phiro.sabercraft.voyage;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

import org.jspecify.annotations.Nullable;

/**
 * Phase 34: everything people can be told to do for a moment while they talk ({@link Show}): how long it takes, whether it
 * ends by itself or goes on until the next line, and what the hands, the head and the back do at each moment of it.
 * <p>
 * A line is {@code name seconds how > moment > moment ...}. How: {@code once} (it is over then), {@code hold} (it goes on as
 * at its last moment), {@code acts} (one of the figures' everyday acts); {@code ,thing}: done with what they hold;
 * {@code ,crouch}: done close to the floor. A moment begins with its time in seconds; then what is so at that time:
 * {@code F=place} the free hand (or the one with the thing) is there, {@code O=} the other one, {@code B=} both;
 * {@code place+x/y/z} so far from there, {@code ~axis,size,times} moving to and fro so often a second ({@code c}: in a circle);
 * {@code o}: how far the fingers are stretched; {@code back= head= tilt=} degrees (tilt: towards the hand's side);
 * {@code take drop gone laid} what becomes of the thing ({@code lies=x/y/z}: where it stands at first, its foot, if not on a table). The places are in the client's {@code Shows}.
 */
public final class Gestures {
	/** One of them. {@code moments}: for the figures. */
	public record Gesture(String name, float seconds, boolean holds, boolean acts, boolean thing, boolean crouch, String moments) {
		public int ticks() {
			return Math.max(4, Math.round(this.seconds * 20.0F));
		}
	}

	private static final Map<String, Gesture> ALL = new LinkedHashMap<>();

	private Gestures() {
	}

	public static @Nullable Gesture of(String name) {
		return ALL.get(name);
	}

	public static Collection<Gesture> all() {
		return ALL.values();
	}

	private static void read(String text) {
		for (String line : text.lines().toList()) {
			if (line.isBlank() || line.startsWith("#")) {
				continue;
			}

			int first = line.indexOf('>');
			String[] head = (first < 0 ? line : line.substring(0, first)).trim().split("\\s+");
			String moments = first < 0 ? "" : line.substring(first + 1).trim();

			if (head[2].startsWith("like:")) {
				Gesture like = ALL.get(head[2].substring(5));
				ALL.put(head[0], new Gesture(head[0], Float.parseFloat(head[1]), like.holds, like.acts, like.thing, like.crouch, like.moments));
				continue;
			}

			java.util.List<String> how = java.util.List.of(head[2].split(","));
			ALL.put(head[0], new Gesture(head[0], Float.parseFloat(head[1]), how.contains("hold") || how.contains("acts") && how.contains("on"), how.contains("acts"), how.contains("thing"),
					how.contains("crouch"), moments));
		}
	}

	static {
		read("""
				# --- The face, the head, the back
				listen 1.5 acts,on
				still 1.6 hold > .3 look=1
				nod 1.8 acts
				shakehead 2.0 acts
				almost 1.9 once > .3 F=near+.05/.05/.05 o.7 back=3 brow=.5 mouth=1 > .9 F=near+.05/.08/.06 o.8 back=4 brow=.6 mouth=1 > 1.15 F=near o.4 back=2 mouth=0 > 1.6 head=5 smile=-.2
				upright 1.4 hold > .5 back=-6 head=-3 shrug=.012 > 1.1 back=-4 head=-1
				straighten 1.8 once > .5 back=-9 head=-5 shrug=.03 > 1.2 back=-6 head=-2
				lower 1.7 once > .5 head=22 back=6 smile=-.2 > 1.3 head=22 back=6
				sigh 2.4 once > .7 shrug=.05 back=-5 head=-6 > 1.5 shrug=-.012 back=6 head=9 lids=1 mouth=1 > 2 back=4 head=6
				startle 1.4 once > .14 shrug=.06 back=-8 head=-8 brow=1 mouth=1 B=near+.05/.12/.04 o1 > .6 shrug=.05 back=-6 head=-4 brow=1 mouth=1 B=near+.05/.1/.03 o1 > .9 shrug=.01 back=-2 brow=.5
				smile 1.9 once > .35 smile=1 brow=.3 tilt=0/0/4 > 1.4 smile=1 brow=.3 tilt=0/0/4
				wink 1.1 once > .2 lids=1 smile=.8 tilt=3/0/7 > .42 lids=1 smile=.8 tilt=3/0/7 > .5 smile=.9 tilt=0/0/5
				shuteyes 2.2 once > .4 lids=1 head=6 > 1.8 lids=1 head=7
				nodoff 2.8 once > 1.1 head=26 lids=1 back=6 > 2 head=33 lids=1 back=9 > 2.15 head=-7 back=-3 shrug=.03 brow=.8 > 2.5 brow=.4
				bask 2.4 hold > .6 head=-15 back=-4 lids=1 smile=.4
				roar 1.7 once > .3 back=-8 head=-12 mouth=1 brow=-1 B=fists o0 > 1.2 back=9 head=-4 mouth=1 brow=-1 B=fists+0/-.04/.06 o0
				mumble 2.0 hold > .3 head=15 look=.5 lips brow=-.2
				hum 2.6 acts,on
				sing 2.6 acts,on
				laugh 2.6 acts
				# --- One hand
				shrug 2.2 acts
				present 1.7 once > .4 F=open o1 tilt=0/6/2 > 1.25 F=open+.02/.03/.02 o1 tilt=0/6/2
				openhand 1.7 once > .4 F=out+.08/-.03/-.08 o1 > 1.25 F=out+.08/-.02/-.06 o1
				showhand 2.0 once > .45 F=out+.02/.02/-.1 o1 head=4 > 1.5 F=out+.02/.02/-.1 o1 head=4
				showfist 1.5 once > .35 F=fist o0 brow=-.7 back=3 > 1.1 F=fist~y,.012,3 o0 brow=-.7 back=3
				fingerup 1.6 once > .35 F=finger o.6 brow=.4 > 1.2 F=finger~y,.012,2 o.6 brow=.4
				hush 1.5 once > .35 F=lips o.6 brow=.3 back=3 > 1.15 F=lips o.6 brow=.3 back=3
				hark 2.6 hold > .5 F=ear o1 tilt=2/-10/9 brow=.4 back=4
				heart 1.9 once > .4 F=heart o1 head=5 > 1.5 F=heart o1 head=5
				pointself 1.5 once > .35 F=heart+.02/.02/.01 o.5 back=-2 > 1.1 F=heart~z,.012,3 o.5 back=-2
				halfwave 1.3 once > .3 F=wavelow o1 > .95 F=wavelow~x,.02,2 o1
				wave 2.6 acts
				beckon 1.9 acts
				point 1.9 acts
				salute 1.9 acts
				raisearm 1.8 hold > .5 F=high o1 back=-3
				bow 1.7 once > .55 back=26 head=10 F=heart o1 > 1.1 back=26 head=10 F=heart o1
				facepalm 2.4 once > .45 F=eyes+0/.05/.01 o1 lids=1 head=15 back=5 > 1.9 F=eyes+0/.05/.01 o1 lids=1 head=17 back=6
				rubeyes 2.4 once > .45 F=eyes~x,.016,2.2 o.4 lids=1 head=11 > 1.9 F=eyes~x,.016,2.2 o.4 lids=1 head=11
				wipenose 1.4 once > .35 F=nose~x,.02,2 o.3 head=5 > 1 F=nose~x,.02,2 o.3 head=5
				wipebrow 1.6 once > .4 F=brow+.05/0/0 o.6 lids=1 head=6 > 1.2 F=brow+-.04/0/0 o.6 lids=1 head=6
				feelface 3.0 hold > .5 O=eyes+.06/-.03/.02 o.9 head=5 back=3 brow=.4 > 1.4 O=eyes+.07/-.08/.02~y,.02,1 o.9 head=7 back=3 brow=.4 > 2.4 O=near o.6 head=12 look=.5 back=3
				rubneck 2.4 once > .5 F=neck~y,.018,1.8 o.8 tilt=9/0/7 > 1.9 F=neck~y,.018,1.8 o.8 tilt=9/0/7
				scratchhead 2.0 once > .45 F=crown~z,.018,3 o.6 tilt=5/0/-5 brow=.4 > 1.6 F=crown~z,.018,3 o.6 tilt=5/0/-5 brow=.4
				collar 1.8 once > .4 F=collar~y,.012,2 o.3 head=-4 > 1.4 F=collar~y,.012,2 o.3 head=-4
				unbutton 1.8 once > .4 F=collar+0/-.05/0~y,.015,2.2 o.3 head=14 look=.4 > 1 F=collar+0/-.16/0~y,.015,2.2 o.3 head=14 look=.4 > 1.4 F=collar+0/-.2/0 o.4 head=8
				brush 1.6 once > .35 F=sleeve~x,.05,2.4 o1 head=12 look=.4 > 1.3 F=sleeve~x,.05,2.4 o1 head=12 look=.4
				rubfingers 1.7 once > .35 F=near+0/.12/0~x,.008,4 o.4 head=10 look=.5 > 1.35 F=near+0/.12/0~x,.008,4 o.4 head=10 look=.5
				crumble 1.6 once > .35 F=near+0/.04/.04~x,.01,5 o.3 head=12 look=.4 > 1.3 F=near+0/.04/.04~x,.01,5 o.3 head=12 look=.4
				pat 1.5 once > .3 F=table~y,.035,2.4 o1 back=4 > 1.15 F=table~y,.035,2.4 o1 back=4
				feel 2.0 once > .4 F=table~x,.05,.8 o1 head=11 look=.5 back=5 > 1.6 F=table~x,.05,.8 o1 head=11 look=.5 back=5
				skim 4.6 once > .6 F=table+.02/.09/-.04 o1 back=4 head=12 look=.5 > 3.5 F=table+.34/.1/.04 o1 back=6 head=10 look=.7 tilt=0/-9/-4 > 4.1 F=table+.42/.02/.02 o1 back=6 head=9 look=.7 tilt=0/-11/-5
				drum 2.0 once > .35 F=table~y,.018,5 o.8 > 1.7 F=table~y,.018,5 o.8
				pressdown 1.4 once > .35 F=table o1 back=9 > .9 F=table o1 back=9 look=.6
				nudge 1.3 once > .3 F=beside o.3 back=0/0/0 tilt=0/12/4 > .55 F=beside+.07/0/0 o.3 tilt=0/14/6 smile=.4 > .8 F=beside o.3 tilt=0/12/4 smile=.4
				takehand 2.2 hold > .5 F=out+-.02/-.06/-.03 o.6 back=6 head=4
				touch 1.8 once > .5 F=out+0/.05/0 o.9 back=5 > 1.4 F=out+0/.05/0 o.9 back=5
				yank 1.2 once > .3 F=grab o0 > .52 F=grab+.04/0/-.24 o0 back=-10 brow=-.5 > .8 F=grab+.04/0/-.2 o0 back=-7 brow=-.5
				tug 1.6 once > .3 F=grab o0 > .5 F=grab+.02/0/-.12 o0 back=-5 > .75 F=grab o0 > .95 F=grab+.02/0/-.12 o0 back=-5 > 1.2 F=grab o0
				turnkey 1.5 once > .35 F=grab+-.05/-.1/-.05~y,.012,2 o0 head=10 look=.4 > 1.15 F=grab+-.05/-.1/-.05~y,.012,2 o0 head=10 look=.4
				search 2.6 once > .4 F=pocket~y,.02,2.5 o.3 tilt=16/14/0 look=.3 > 1 F=pocket~y,.02,2.5 o.3 tilt=16/14/0 look=.3 > 1.4 F=collar+-.06/-.14/0~y,.012,2.5 o.3 head=16 look=.3 > 2.1 F=collar+-.06/-.14/0~y,.012,2.5 o.3 head=16 look=.3
				# --- Both hands
				crossed 2.4 acts,on
				hips 2.4 acts,on
				halt 2.4 acts
				loom 2.4 acts,on
				ease 2.4 acts,on
				think 2.6 acts,on
				talk 2.4 acts,on
				explain 2.4 acts,on
				count 2.4 acts,on
				warm 2.4 acts,on
				hug 2.4 acts,on
				cry 2.8 acts,on
				rubhands 2.0 once > .3 B=clasp~z,.03,2.4 o1 > 1.65 B=clasp~z,.03,2.4 o1
				cold 2.6 hold > .4 B=arms~y,.02,1.8 o1 shrug=.04 back=7 head=7
				palmsdown 1.7 once > .4 B=palms~y,.02,1.6 o1 > 1.3 B=palms~y,.02,1.6 o1
				leanin 1.7 hold > .5 back=14 head=-9
				leanon 2.2 hold > .5 F=table o1 back=11 head=-6
				rail 2.6 hold > .5 B=table+.03/0/0 o.7 back=13 head=-8
				rest 1.8 hold > .5 B=table+-.02/0/-.04 o.8 back=4
				shove 1.5 once > .4 B=table o1 back=6 > .95 B=table+0/0/.2 o1 back=16 head=-6 > 1.2 B=table+0/0/.2 o1 back=16 head=-6
				smoothe 2.2 once > .4 B=table~x,.06,.9 o1 head=15 look=.4 back=6 > 1.8 B=table~x,.06,.9 o1 head=15 look=.4 back=6
				arrange 2.3 once > .4 B=table~z,.03,1.3 o.5 head=15 look=.4 back=6 > 1.9 B=table+.05/0/0~z,.03,1.3 o.5 head=15 look=.4 back=6
				clear 1.9 once > .45 B=table+-.04/0/0 o1 back=6 head=10 > 1.3 B=table+.16/0/0 o1 back=6 head=10
				gather 2.1 once > .4 B=table+.16/0/0 o1 back=7 head=12 > 1.1 B=table+-.06/.02/0 o.6 back=7 head=12 > 1.6 B=near+-.08/0/0 o.3 head=8
				wash 2.6 hold > .4 B=table+-.05/0/0~z,.03,1.8 o.5 head=15 look=.4 back=8
				tie 2.6 hold > .4 B=near+-.09/-.05/.04~y,.018,1.8 o.2 head=16 look=.4 back=4
				tighten 1.5 once > .4 B=near+-.08/-.03/.04 o0 head=10 > .75 B=near+.05/0/.04 o0 back=-3 brow=-.4 head=6 > 1.1 B=near+.05/0/.04 o0 back=-3 brow=-.4 head=6
				twist 1.8 once > .35 F=near+-.05/.07/0~y,.014,2 o.2 O=near+-.05/-.03/.03 o.2 head=14 look=.4 > 1.4 F=near+-.05/.07/0~y,.014,2 o.2 O=near+-.05/-.03/.03 o.2 head=14 look=.4
				level 1.9 once > .45 B=near+.02/.03/.08~y,.015,1.1 o1 head=12 look=.5 > 1.5 B=near+.02/.03/.08~y,.015,1.1 o1 head=12 look=.5
				tally 2.5 once > .35 O=near+0/0/.04 o1 F=near+-.05/.05/.02~x,.03,2 o.5 head=13 look=.5 lips > 2.1 O=near+0/0/.04 o1 F=near+-.05/.05/.02~x,.03,2 o.5 head=13 look=.5 lips
				gloves 2.2 once > .4 O=near+0/0/.03 o1 F=near+-.07/0/0 o0 head=14 look=.4 > 1.1 O=near+0/0/.06 o1 F=near+-.02/-.02/-.06 o0 head=14 look=.4 > 1.4 O=near o0 F=near+-.05/0/.04 o0 head=8 > 1.8 O=near o0 F=near+-.05/0/.04 o0
				openbox 1.8 once > .45 B=table+.05/0/-.04 o.4 head=16 look=.4 back=9 > 1 B=table+.05/.15/-.08 o.4 head=16 look=.4 back=5 > 1.4 B=table+.05/.15/-.08 o.4 head=16 look=.4 back=7
				# --- With something
				putdown 1.6 once,thing > .5 F=table+0/.05/0 back=8 head=9 look=.6 > .75 F=table back=9 head=11 look=.5 drop > 1.1 F=table+.02/.07/-.06 o1 back=4 head=4
				lay 1.8 once,thing > .55 F=table+0/.05/0 back=8 head=12 look=.5 > .9 F=table back=9 head=13 look=.4 drop > 1.35 F=table+.02/.06/-.05 o1 back=5 head=8
				slide 1.6 once,thing > .4 F=table+0/0/-.08 back=5 head=6 > 1 F=table+0/0/.16 back=11 head=4 drop > 1.3 F=table+0/.05/.05 o1 back=6
				countout 2.4 once,thing > .4 F=table~y,.035,1.7 back=6 head=13 look=.4 > 1.9 F=table+-.05/0/0~y,.035,1.7 back=6 head=13 look=.4 drop > 2.1 F=table+0/.06/-.05 o1
				pickup 1.4 hold,thing > 0 laid > .45 F=table o1 back=8 head=11 look=.5 > .6 F=table back=8 head=11 look=.5 take > 1.15 F=near
				take 1.6 hold,thing > 0 gone > .55 F=out o1 back=5 > .75 F=out take back=5 > 1.3 F=near
				give 2.0 once,thing > .55 F=out back=6 > 1.1 F=out back=6 gone > 1.4 F=out o1 back=4
				offer 2.4 hold,thing > .5 F=out back=4 brow=.2
				overhang 3.0 hold,thing > .5 F=out+.02/.06/.1 back=3 brow=-.3
				letslip 2.2 hold,thing > 0 F=out+.02/.06/.1 back=3 brow=-.3 > .14 F=out+.02/-.1/.12 back=7 brow=.6 > .5 F=out+.02/-.08/.12~x,.02,1 back=6 brow=-.2 > 1.3 F=out+.02/.04/.1 back=3 brow=-.5
				takecore 3.6 hold,thing > 0 laid lies=0/.965/.62 > .7 B=socket+.07/.05/-.08 o.9 back=8 head=12 look=.5 > 1.05 B=socket o.5 back=11 head=14 look=.5 > 1.8 B=socket o.5 back=11 head=13 look=.5 take > 2.0 B=socket+0/.045/-.01 o.5 back=7 head=12 look=.5 > 2.2 B=socket+0/.035/-.01 o.5 back=8 head=12 look=.5 > 2.8 B=socket+0/.2/-.08 o.5 back=2 head=4 look=.6 > 3.5 B=load+-.06/.1/0 o.5 back=0 head=6
				pulllever 2.0 hold > .45 F=lever+0/.329/.146 o.6 tilt=6/16/0 look=.5 back=5 > .6 F=lever+0/.329/.146 o0 tilt=6/16/0 look=.5 back=5 > .82 F=lever+0/.332/-.14 o0 tilt=6/18/0 look=.5 back=1 > 1.05 F=lever+0/.123/-.338 o0 tilt=8/16/0 look=.6 back=-3 > 1.5 F=lever+0/.123/-.338 o.3 back=0 > 1.9 F=low
				askhand 3.0 hold > .5 F=out+.02/-.07/.03 o1 back=3 brow=.2 > 1.4 F=out+.02/-.06/.05 o1 back=4 head=2
				layfloor 2.0 once,thing,crouch > .8 B=floor o.6 head=16 look=.4 > 1.15 B=floor o.6 head=16 look=.4 gone > 1.5 B=floor+0/.12/-.04 o.8 head=10
				takefloor 2.0 once,thing,crouch > 0 gone > .7 B=floor o.7 head=15 look=.4 > 1.0 B=floor o.6 head=15 look=.4 take > 1.7 B=load o.6
				raise 1.9 once,thing > .5 F=toast head=-4 smile=.4 > 1.4 F=toast head=-4 smile=.4
				sip 2.0 once,thing > .5 F=sip head=2 > .85 F=sip head=-9 lids=1 > 1.3 F=sip head=-9 lids=1 > 1.6 F=near
				smell 1.9 once,thing > .5 F=sip+0/.05/.04 head=5 lids=1 > 1.4 F=sip+0/.05/.04 head=3 lids=1 back=-3
				pocket 1.6 once,thing > .5 F=pocket tilt=9/6/0 look=.6 > .72 F=pocket+0/-.06/0 tilt=9/6/0 look=.6 gone > 1.05 F=pocket o.2
				pocketout 1.6 hold,thing > 0 gone > .4 F=pocket o.2 tilt=9/6/0 look=.6 > .62 F=pocket+0/-.06/0 tilt=9/6/0 look=.6 take > 1.2 F=near head=5
				stowsleeve 1.4 once,thing > .45 F=sleeve look=.6 head=8 > .75 F=sleeve look=.6 head=8 gone > 1 F=sleeve o.6
				stow 2.0 once,thing > .6 F=low back=20 head=10 look=.4 > .95 F=low back=24 head=10 look=.4 gone > 1.4 F=low+0/.1/0 o.8 back=10
				shut 1.6 once,thing > .35 B=near+-.02/0/.02 head=8 look=.6 swap:tome > .6 B=near+-.02/0/0 head=5 > 1.2 F=near+-.02/0/0
				fold 2.6 once,thing > .5 B=near+-.02/0/.04 o.3 head=14 look=.4 > 1.1 F=near+-.15/.03/.05 O=near+-.02/0/.04 o.3 head=14 look=.4 > 1.6 B=near+-.02/0/.04 o.3 head=14 look=.4 > 2.1 F=near+-.12/0/.05~x,.02,1.5 O=near+-.02/0/.04 o.3 head=14 look=.4
				shuffle 1.9 once,thing > .35 B=near+-.02/0/.02~y,.03,2.2 o.2 head=12 look=.5 > 1.5 B=near+-.02/0/.02~y,.03,2.2 o.2 head=12 look=.5
				showpage 2.2 hold,thing > .5 F=show back=3
				cradle 2.8 hold,thing > .45 F=cradle O=cradle+.01/-.02/.05 o.4 head=7 look=.8
				twiddle 2.8 hold,thing > .4 F=near+-.03/.02/0~x,.012,2.4 O=near+-.06/.05/.05 o.3 head=13 look=.5
				wipe 3.0 hold,thing > .45 F=table~c,.085,.8 o.4 back=9 head=14 look=.4
				polish 3.0 hold,thing > .45 O=near+-.04/0/.05 o.2 F=near+-.06/.05/.02~c,.022,1.6 head=14 look=.4
				carve 3.0 hold,thing > .45 O=near+-.05/-.02/.05 o0 F=near+-.02/.05/-.02~z,.04,1.6 head=16 look=.4 back=5
				stir 2.6 hold,thing > .4 F=table+-.02/.09/-.04~c,.03,1.1 head=11 look=.5
				wind 2.6 hold,thing > .4 F=near+0/0/.02 O=near+-.07/.02/.06~c,.06,1.1 o.2 head=11 look=.5
				tamp 1.8 once,thing > .3 F=pole > .5 F=pole+0/.07/0 > .7 F=pole > .9 F=pole+0/.07/0 > 1.1 F=pole
				shake 1.4 once,thing > .3 F=near+.04/.12/.06~y,.045,3.6 head=6 > 1 F=near+.04/.12/.06~y,.045,3.6 head=6
				toss 1.7 once,thing > .3 F=near+.04/-.06/.05 > .5 F=near+.04/.1/.05 > .8 F=near+.04/-.05/.05 > 1 F=near+.04/.1/.05 > 1.3 F=near+.04/-.04/.05
				dangle 2.0 once,thing > .45 F=near+.02/.24/.1 head=-2 > 1.5 F=near+.02/.24/.1~x,.012,1 head=-2
				blow 1.7 once > .4 F=sip+0/-.04/.06 o1 head=4 > .7 F=sip+0/-.04/.06 o1 back=7 mouth=1 head=6 > 1.1 F=sip+0/-.04/.06 o1 back=7 mouth=1 head=6
				peer 2.2 hold,thing > .45 F=near+-.05/.22/.02 head=8 back=6 brow=-.5 look=.4
				beam 2.4 hold,thing > .45 F=ahead look=1
				shoulder 3.0 hold,thing > .5 back=2 look=.6
				unhelm 1.9 once,thing > 0 gone > .45 B=temples o.6 head=6 > .8 B=temples+.01/.22/.06 o.6 take > 1.4 B=load o.6
				puton 1.8 once,thing > .5 B=temples+.01/.22/.06 o.6 > .95 B=temples o.6 head=5 gone > 1.4 B=temples+0/-.06/0 o.6 head=-3
				takeoff 3.1 once,thing > .25 B=temples+0/-.06/0 o.6 head=4 > 1.15 B=temples+0/-.06/0 o.6 head=6 > 1.65 B=temples+.01/.24/.07 o.6 head=-4 > 2.25 B=load+0/.2/.05 o.6 head=6 > 2.8 B=load+0/.08/0 o.6 head=9
				turnhelmet 2.8 hold,thing > .45 B=load+0/.08/0~y,.012,.7 o.6 head=17 look=.4
				dice 2.3 once > .35 B=clasp~x,.02,4.5 o.4 smile=.3 > 1 B=clasp~x,.02,4.5 o.4 smile=.3 > 1.25 F=table+0/.1/.1 o1 back=8 head=9 > 1.9 F=table+0/.12/.06 o1 back=7 head=13 look=.5
				# --- With the legs
				stamp 1.2 once > .25 foot=.14 back=-2 > .42 foot=0 back=5 brow=-.7 > .8 back=3 brow=-.7
				kick 1.3 once > .3 foot=.1/-.1 > .5 foot=.16/.3 back=-5 > .75 foot=.1/.1
				crouch 2.4 hold,crouch > .55 F=floor o1 head=14 look=.4
				pickfloor 1.8 once,crouch > .5 F=floor o1 head=14 look=.4 > 1.1 F=floor o0 head=14 look=.4
				stumble 1.2 once > .2 back=20 head=-10 B=near+.12/.02/.12 o1 > .5 back=9 B=near+.1/0/.08 o1 > .8 back=2
				pant 2.6 hold > .4 back=17 head=-8 B=knees o.7 mouth=1 heave
				sway 2.6 hold > .5 rock
				# --- Everyday acts
				read 2.8 acts,on,thing
				write 2.8 acts,on
				type 2.6 acts,on
				eat 2.8 acts,on
				drink 2.8 acts,on
				cook 2.8 acts,on
				pour 2.8 acts,on
				mend 2.8 acts,on
				paint 2.8 acts,on
				fish 2.8 acts,on
				play 3.0 acts,on
				light 2.6 acts,on
				tinker 2.8 acts,on
				hammer 2.8 acts,on
				repair 2.8 acts,on
				sweep 2.8 acts,on
				scrub 2.8 acts,on
				smoke 2.6 acts,on
				stretch 2.4 acts
				lookout 2.4 acts,on
				trade 2.4 acts,on
				ready 2.0 acts,on
				# --- Others that are the same
				sleeve 1.6 like:brush
				peel 3.0 like:carve
				scrape 2.0 like:carve
				oil 2.4 like:polish
				pluck 1.4 like:crumble
				stringsnap 2.6 hold,thing > .1 F=near+.12/.1/.1 o1 back=-7 head=-5 tilt=0/-16/5 lids=1 brow=1 mouth=1 shrug=.05 > .5 F=near+.12/.09/.08 o.8 back=-6 head=-4 tilt=0/-14/4 lids=1 brow=1 mouth=1 shrug=.05 > .95 F=near+.08/.04/.06 o.6 back=-2 head=6 brow=.8 mouth=0 shrug=.03 > 1.5 F=near+.05/0/.05 o.5 back=3 head=19 tilt=0/6/0 brow=.6 look=0 > 2.4 F=clasp+.05/-.05/0 o.8 back=5 head=23 tilt=0/6/2 brow=.3 smile=-.3 look=0
				hang 2.0 like:dangle
				turnover 1.9 like:level
				roll 2.6 like:wind
				tune 2.4 like:twiddle
				""");
	}
}
