package com.phiro.sabercraft.client.voyage.flight;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.voyage.FilmPlayer;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.client.voyage.VoyageHud;
import com.phiro.sabercraft.client.voyage.vehicle.RideHud;

/**
 * Phase 34: what a gunner or a pilot has before their eyes: the sight with the heat of the guns beside it,
 * brackets round the enemy and where to aim, arrows to what is out of sight, shields and hull, what there
 * is to do. Thin lines only, so that the sky stays free.
 */
final class FlightHud implements HudElement {
	private static final int FOE = 0xFF6A4C;
	private static final int FRIEND = 0x8CF0A8;
	private static final int SHIELD = 0x6CC8F0;
	private static final int KEYS = 190;

	private FlightHud() {
	}

	static void init() {
		HudElementRegistry.addLast(SaberCraft.id("flight"), new FlightHud());
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();
		Battle b = FlightClient.battle;
		Battle.Eye eye = FlightClient.eye;

		if (b == null || eye == null || client.player == null || !VoyageClient.active()) {
			return;
		}

		float partial = FlightClient.partial;
		int width = graphics.guiWidth();
		int height = graphics.guiHeight();

		if (!FilmPlayer.running() && !client.gui.hud.isHidden() && client.gui.screen() == null) {
			SortieBattle sortie = b instanceof SortieBattle s ? s : null;
			boolean live = b.outcome == Battle.Outcome.GOING && b.hull > 0.0F;

			if (live) {
				this.targets(graphics, client, b, sortie, eye, width, height, partial);
				this.sight(graphics, client, b, sortie, eye, width, height, partial);
			}

			if (sortie == null || !sortie.blind()) {
				this.state(graphics, client.font, b, sortie, width, height, partial);
			}

			this.task(graphics, client.font, b, sortie, width, height, partial);

			if (live && sortie != null) {
				this.strayed(graphics, client.font, sortie, width, height, partial);
			}

			this.hurt(graphics, b, eye, width, height, partial);

			if (live) {
				this.keys(graphics, client.options, client.font, width, height, partial);
			}
		}

		float dark = FlightClient.dark(partial);

		if (dark > 0.0F) {
			graphics.fill(0, 0, width, height, Math.round(dark * 255.0F) << 24);
		}
	}

	private static int with(float a, int colour) {
		return RideHud.alpha(a) | colour & 0xFFFFFF;
	}

	private static Vec3 world(Vec3 at, Battle.Eye eye) {
		return FlightClient.base.add(at.subtract(eye.at()));
	}

	private static float @Nullable [] on(Minecraft client, Vec3 at, Battle.Eye eye, int width, int height) {
		return VoyageHud.project(client, world(at, eye), width, height);
	}

	// --- The sight -----------------------------------------------------------------------------------

	private void sight(GuiGraphicsExtractor g, Minecraft client, Battle b, @Nullable SortieBattle sortie, Battle.Eye eye, int width, int height, float partial) {
		if (sortie != null && sortie.blind()) {
			return;
		}

		int cx = width / 2;
		int cy = height / 2;
		int colour = b.hot ? FOE : 0xF4EFE4;
		var pose = g.pose();

		// A ring of short strokes round a point.
		for (int i = 0; i < 4; i++) {
			pose.pushMatrix();
			pose.translate(cx + 0.5F, cy + 0.5F);
			pose.rotate((float) (Math.PI / 2.0 * i + Math.PI / 4.0));
			g.fill(-1, -11, 1, -7, 0x500A1018);
			g.fill(0, -11, 1, -7, with(0.9F, colour));
			pose.popMatrix();
		}

		g.fill(cx, cy, cx + 1, cy + 1, with(1.0F, colour));

		// The guns' heat on the left, what is left to boost with on the right.
		this.arc(g, cx, cy, 24, true, b.heat / 100.0F, b.hot ? (b.time / 3 % 2 == 0 ? 0xFFFFFF : FOE) : b.heat > 70.0F ? 0xFF9A50 : 0xFFD08A);

		if (sortie != null) {
			this.arc(g, cx, cy, 24, false, sortie.energy / 100.0F, sortie.energy < 25.0F ? 0xFF9A50 : SHIELD);
			// Where the ship itself points as long as it has not come round.
			float[] nose = on(client, sortie.me.pos(partial).add(sortie.nose(partial).scale(190.0)), eye, width, height);

			if (nose != null && Math.hypot(nose[0] - cx, nose[1] - cy) > 8.0) {
				int x = Math.round(nose[0]);
				int y = Math.round(nose[1]);
				g.fill(x - 6, y, x - 2, y + 1, with(0.8F, 0xF4EFE4));
				g.fill(x + 3, y, x + 7, y + 1, with(0.8F, 0xF4EFE4));
				g.fill(x, y - 4, x + 1, y - 1, with(0.8F, 0xF4EFE4));
			}
		}

		// A hit.
		if (sortie != null && sortie.brushed < 14) {
			// Missed by a hair: the ring opens for a moment.
			float t = (sortie.brushed + partial) / 14.0F;

			for (int i = 0; i < 12; i++) {
				pose.pushMatrix();
				pose.translate(cx + 0.5F, cy + 0.5F);
				pose.rotate((float) (Math.PI / 6.0 * i));
				int r = 30 + Math.round(t * 16.0F);
				g.fill(0, -r - 4, 1, -r, with((1.0F - t) * 0.8F, SHIELD));
				pose.popMatrix();
			}
		}

		if (b.scored < 7) {
			float a = 1.0F - (b.scored + partial) / 7.0F;
			int far = b.scoredKill ? 9 : 6;
			int hit = b.scoredKill ? 0xFF5038 : b.scoredFine ? 0xFFD050 : 0xFFFFFF;

			for (int i = 0; i < 4; i++) {
				pose.pushMatrix();
				pose.translate(cx + 0.5F, cy + 0.5F);
				pose.rotate((float) (Math.PI / 2.0 * i));
				g.fill(-1, -far - 5, 2, -far + 2, with(a * 0.55F, 0x0A1018));
				g.fill(0, -far - 4, 1, -far + 1, with(a, hit));
				pose.popMatrix();
			}
		}
	}

	/** A quarter of a ring that fills from below; left or right of the sight. */
	private void arc(GuiGraphicsExtractor g, int cx, int cy, int r, boolean left, float value, int colour) {
		int parts = 15;
		var pose = g.pose();

		for (int i = 0; i < parts; i++) {
			double a = Math.toRadians(-38.0 + 76.0 * i / (parts - 1));
			pose.pushMatrix();
			pose.translate(cx + 0.5F, cy + 0.5F);
			pose.rotate((float) (left ? Math.PI + a : -a));
			boolean lit = i < Math.round(value * parts);
			g.fill(r, -1, r + 3, 1, lit ? with(0.9F, colour) : 0x38C8D0DA);
			pose.popMatrix();
		}
	}

	// --- Who is there --------------------------------------------------------------------------------

	private void targets(GuiGraphicsExtractor g, Minecraft client, Battle b, @Nullable SortieBattle sortie, Battle.Eye eye, int width, int height, float partial) {
		for (Ship ship : b.ships) {
			if (ship.dead || ship.dying > 0) {
				continue;
			}

			Vec3 at = ship.pos(partial);
			double far = at.distanceTo(eye.at());
			float[] p = on(client, at, eye, width, height);
			boolean in = p != null && p[0] > 8 && p[0] < width - 8 && p[1] > 8 && p[1] < height - 8;

			if (ship.kind == Ship.Kind.BOAT) {
				if (ship.number >= 3 || ship.mode == Ship.Mode.SCRIPT || ship.mode == Ship.Mode.HOLD) {
					continue;
				}

				boolean struck = ship.hit < 24;

				if (in && far < 460.0) {
					int x = Math.round(p[0]);
					int y = Math.round(p[1]) - Math.round((float) (1000.0 / Math.max(30.0, far))) - 6;
					this.bar(g, x - 14, y, 28, ship.health / ship.most, struck && b.time / 3 % 2 == 0 ? FOE : FRIEND);

					if (far < 240.0) {
						g.centeredText(client.font, VoyageClient.text("flight.boat." + ship.number), x, y - 11, with((float) Mth.clamp(1.4 - far / 200.0, 0.0, 0.75), FRIEND));
					}
				} else if (ship.hit < 70 && far < 700.0) {
					this.arrow(g, at, eye, width, height, FRIEND, 1.0F, b, partial);
				}

				continue;
			}

			if (!ship.foe) {
				if (ship.kind == Ship.Kind.MATE && in && far > 24.0 && far < 300.0) {
					int x = Math.round(p[0]);
					int y = Math.round(p[1]);
					g.fill(x - 3, y - 9, x + 4, y - 8, with(0.6F, FRIEND));
					g.fill(x - 1, y - 8, x + 2, y - 7, with(0.6F, FRIEND));
				}

				continue;
			}

			// What stands still and is to be shot; what is only in the way; the rest is after one.
			boolean thing = ship.kind == Ship.Kind.LOCK || ship.kind == Ship.Kind.WINCH || ship.kind == Ship.Kind.REED;
			boolean mine = ship.kind == Ship.Kind.MINE;

			if (sortie != null && ship.kind == Ship.Kind.REED && ship.number < 9 && !sortie.blind() && !sortie.open(ship) && sortie.hall() && in) {
				// (Shut: it is there, but nothing gets through; its brackets lie closed round it.)
				float size = Mth.clamp((float) (ship.kind.radius * 1.2 * height / far), 5.0F, 40.0F);
				this.bracket(g, p[0], p[1], size, with(ship.hit < 6 ? 0.9F : 0.45F, 0x9CB4C4));
				g.fill(Math.round(p[0]) - 4, Math.round(p[1]), Math.round(p[0]) + 5, Math.round(p[1]) + 1, with(0.6F, 0x9CB4C4));
				continue;
			}

			if (sortie != null && (sortie.blind() || !sortie.open(ship) || ship.kind == Ship.Kind.CLEANER) || mine && far > 150.0 || far > 460.0) {
				continue;
			}

			boolean caught = sortie != null && ship == sortie.lock;
			boolean urgent = ship.kind == Ship.Kind.RAM || ship.kind == Ship.Kind.NETTER || ship.kind == Ship.Kind.WINCH;

			if (in) {
				float size = Mth.clamp((float) (ship.kind.radius * 1.5 * height / far), 5.0F, 40.0F);
				float a = (float) Mth.clamp(1.25 - far / 460.0, 0.35, 1.0);
				int colour = urgent ? b.time / 4 % 2 == 0 ? 0xFFD060 : FOE : thing || mine ? 0xFFD060 : FOE;

				if (mine) {
					this.diamond(g, p[0], p[1], Math.round(Math.min(9.0F, size)), with(a * 0.8F, colour));
					continue;
				}

				// (Just hit: the brackets light up and spring apart.)
				boolean hit = ship.hit < 6;
				this.bracket(g, p[0], p[1], hit ? size + 3.0F - ship.hit * 0.5F : size, hit ? with(1.0F, 0xFFFFFF) : with(a, colour));

				if (ship.hit < 50 && ship.kind != Ship.Kind.SPRAT && ship.most > 0.0F) {
					this.bar(g, Math.round(p[0]) - 12, Math.round(p[1] - size) - 6, 24, ship.health / ship.most, hit ? 0xFFFFFF : colour);
				}

				if (caught) {
					this.caught(g, client.font, sortie, ship, p, size, far, partial);
				}

				// Where to aim to meet it.
				if (!thing && far < 260.0) {
					Vec3 from = sortie == null ? Vec3.ZERO : sortie.me.pos(partial);
					float[] lead = on(client, Battle.meet(from, at, ship.moved(), sortie == null ? 15.0 : PilotBattle.GUN), eye, width, height);

					if (lead != null && Math.hypot(lead[0] - p[0], lead[1] - p[1]) > 4.0) {
						this.diamond(g, lead[0], lead[1], 3, with(a, 0xFFD8A0));
					}
				}
			} else if (far < 330.0 && !mine) {
				// (Of a school only the first few, or the arrows would stand in each other's way.)
				boolean one = ship.kind != Ship.Kind.SPRAT || ship.number % 4 == 0;

				if (one) {
					this.arrow(g, at, eye, width, height, urgent || thing ? 0xFFD060 : FOE, (float) Mth.clamp(1.3 - far / 330.0, 0.3, 1.0), b, partial);
				}
			}
		}

		if (sortie == null) {
			return;
		}

		SortieBattle.Mark mark = sortie.mark();

		if (mark != null) {
			float[] p = on(client, mark.at(), eye, width, height);
			double far = mark.at().distanceTo(sortie.me.pos(partial));

			if (p != null && p[0] > 14 && p[0] < width - 14 && p[1] > 14 && p[1] < height - 14) {
				int x = Math.round(p[0]);
				int y = Math.round(p[1]);

				if (far > 45.0) {
					this.diamond(g, x, y, 5, with(0.9F, mark.colour()));
					String words = Math.round(far) + " m";
					Component name = VoyageClient.text("flight.mark." + mark.key());
					g.centeredText(client.font, name, x, y - 20, with(0.95F, mark.colour()));
					g.centeredText(client.font, words, x, y + 9, with(0.7F, 0xF4EFE4));
				}
			} else {
				float[] tip = this.arrow(g, mark.at(), eye, width, height, mark.colour(), 1.0F, b, partial);

				if (tip != null) {
					// (Its name on the inner side of the arrow, so that it never leaves the picture.)
					int x = Math.round(tip[0] - tip[2] * 34.0F);
					int y = Math.round(tip[1] - tip[3] * 18.0F);
					g.centeredText(client.font, VoyageClient.text("flight.mark." + mark.key()), x, y - 9, with(0.95F, mark.colour()));
					g.centeredText(client.font, Math.round(far) + " m", x, y + 1, with(0.8F, 0xF4EFE4));
				}
			}
		}
	}

	/** Four corners round something. */
	private void bracket(GuiGraphicsExtractor g, float px, float py, float size, int argb) {
		int x = Math.round(px);
		int y = Math.round(py);
		int r = Math.round(size);
		int l = Math.max(2, r / 3);

		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sy = -1; sy <= 1; sy += 2) {
				int ex = x + sx * r;
				int ey = y + sy * r;
				g.fill(Math.min(ex, ex - sx * l), ey, Math.max(ex, ex - sx * l) + 1, ey + 1, argb);
				g.fill(ex, Math.min(ey, ey - sy * l), ex + 1, Math.max(ey, ey - sy * l) + 1, argb);
			}
		}
	}

	private void diamond(GuiGraphicsExtractor g, float px, float py, int r, int argb) {
		var pose = g.pose();
		pose.pushMatrix();
		pose.translate(px + 0.5F, py + 0.5F);
		pose.rotate((float) (Math.PI / 4.0));
		g.outline(-r, -r, r * 2, r * 2, argb);
		pose.popMatrix();
	}

	/** The one the torpedoes are laid on: how far off, how whole, and the ring that closes round it. */
	private void caught(GuiGraphicsExtractor g, Font font, SortieBattle sortie, Ship ship, float[] p, float size, double far, float partial) {
		int x = Math.round(p[0]);
		int y = Math.round(p[1]);
		this.bar(g, x - 12, Math.round(p[1] - size) - 5, 24, ship.health / ship.most, FOE);
		g.centeredText(font, Math.round(far) + " m", x, Math.round(p[1] + size) + 4, with(0.8F, 0xF4EFE4));

		if (sortie.rockets <= 0 || sortie.locked <= 0.02F) {
			return;
		}

		boolean ready = sortie.locked >= 1.0F;
		float r = size + 3.0F + (1.0F - sortie.locked) * 26.0F;
		var pose = g.pose();
		pose.pushMatrix();
		pose.translate(x + 0.5F, y + 0.5F);
		pose.rotate((float) (Math.PI / 4.0 + (1.0F - sortie.locked) * 1.6F));
		int argb = ready ? with(sortie.time / 3 % 2 == 0 ? 1.0F : 0.6F, 0xFFE08A) : with(0.7F, 0xFFE08A);

		for (int i = 0; i < 4; i++) {
			pose.rotate((float) (Math.PI / 2.0));
			g.fill(Math.round(r) - 1, -3, Math.round(r), 4, argb);
			g.fill(Math.round(r) - 4, 0, Math.round(r), 1, argb);
		}

		pose.popMatrix();
	}

	private void bar(GuiGraphicsExtractor g, int x, int y, int wide, float value, int colour) {
		g.fill(x - 1, y - 1, x + wide + 1, y + 3, 0x700A1018);
		g.fill(x, y, x + Math.round(wide * Mth.clamp(value, 0.0F, 1.0F)), y + 2, with(0.95F, colour));
	}

	/** Which way something out of the picture is: an arrow on an oval round the sight. Where it is, and which way it points. */
	private float @Nullable [] arrow(GuiGraphicsExtractor g, Vec3 at, Battle.Eye eye, int width, int height, int colour, float a, Battle b, float partial) {
		var sides = eye.sides();
		var d = at.subtract(eye.at()).toVector3f();
		double x = d.dot(sides[0]);
		double y = d.dot(sides[1]);
		double l = Math.hypot(x, y);

		if (l < 1.0E-3) {
			return null;
		}

		x /= l;
		y /= l;
		var pose = g.pose();
		pose.pushMatrix();
		pose.translate((float) (width / 2.0 + x * width * 0.30), (float) (height / 2.0 - y * height * 0.34));
		pose.rotate((float) Math.atan2(-y, x));
		int argb = with(a * (0.8F + 0.2F * (float) Math.sin((b.time + partial) * 0.4)), colour);

		for (int i = 0; i < 5; i++) {
			g.fill(4 - i, -i, 6 - i, -i + 1, argb);
			g.fill(4 - i, i, 6 - i, i + 1, argb);
		}

		pose.popMatrix();
		return new float[] {(float) (width / 2.0 + x * width * 0.30), (float) (height / 2.0 - y * height * 0.34), (float) x, (float) -y};
	}

	/** The wrong way: said so that nobody can miss it, with how long it is until one is taken back. */
	private void strayed(GuiGraphicsExtractor g, Font font, SortieBattle sortie, int width, int height, float partial) {
		if (!sortie.leash.strayed()) {
			return;
		}

		int middle = width / 2;
		int y = height / 4 - 6;
		int left = sortie.leash.seconds();
		float a = 0.8F + 0.2F * (float) Math.sin((sortie.time + partial) * 0.3);
		SortieBattle.Mark mark = sortie.mark();
		RideHud.big(g, font, VoyageClient.text("flight.stray"), middle, y, 1.5F, with(a, 0xFFB060));

		if (left > 0) {
			g.centeredText(font, RideHud.words("flight.stray.count", left), middle, y + 18, with(0.95F, 0xF4EFE4));
		} else if (mark != null) {
			g.centeredText(font, VoyageClient.text("flight.stray.turn." + mark.key()), middle, y + 18, with(0.95F, 0xF4EFE4));
		}
	}

	// --- The ship ------------------------------------------------------------------------------------

	private void state(GuiGraphicsExtractor g, Font font, Battle b, @Nullable SortieBattle sortie, int width, int height, float partial) {
		int middle = width / 2;
		int y = height - 14;
		boolean low = b.hull < 35.0F;
		int hull = low ? b.time / 5 % 2 == 0 ? FOE : 0xFFB0A0 : VoyageHud.LAMP;
		this.lamps(g, middle - 70, y, 35, b.hull / 100.0F, hull, b.hurt < 6 && b.hull < 100.0F && (sortie == null || sortie.shield <= 0.0F));
		g.text(font, VoyageClient.text("flight.hull"), middle - 74 - font.width(VoyageClient.text("flight.hull")), y - 1, with(0.75F, VoyageHud.TEXT));

		if (sortie == null) {
			return;
		}

		this.lamps(g, middle - 70, y - 11, 35, sortie.shield / 100.0F, SHIELD, sortie.hurt < 6);
		g.text(font, VoyageClient.text("flight.shield"), middle - 74 - font.width(VoyageClient.text("flight.shield")), y - 12, with(0.75F, VoyageHud.TEXT));

		// Torpedoes, one each, and the speed.
		for (int i = 0; i < PilotBattle.ROCKETS; i++) {
			int x = middle + 78 + i * 6;
			boolean there = i < sortie.rockets;
			g.fill(x, y - 8, x + 3, y - 1, there ? with(0.95F, 0xFFE08A) : 0x40C8D0DA);
			g.fill(x + 1, y - 10, x + 2, y - 8, there ? with(0.95F, 0xFFE08A) : 0x40C8D0DA);
		}

		String speed = Integer.toString((int) Math.round(sortie.pace() * 72.0) * 10);
		g.text(font, speed, middle + 78, y + 1, with(0.85F, VoyageHud.TEXT));
		g.text(font, "km/h", middle + 80 + font.width(speed), y + 1, with(0.5F, VoyageHud.TEXT));
	}

	private void lamps(GuiGraphicsExtractor g, int x, int y, int count, float value, int colour, boolean struck) {
		int lit = value <= 0.0F ? 0 : Math.max(1, Math.round(value * count));
		g.fill(x - 2, y - 2, x + count * 4 + 1, y + 7, 0x600A1018);

		for (int i = 0; i < count; i++) {
			g.fill(x + i * 4, y, x + i * 4 + 3, y + 5, i < lit ? with(1.0F, struck ? 0xFFFFFF : colour) : 0x38C8D0DA);
		}
	}

	// --- What there is to do ---------------------------------------------------------------------------

	private void task(GuiGraphicsExtractor g, Font font, Battle b, @Nullable SortieBattle sortie, int width, int height, float partial) {
		int middle = width / 2;
		Component words;
		String more = "";
		float share = -1.0F;
		int colour = VoyageHud.LAMP;

		if (sortie == null) {
			TurretBattle guns = (TurretBattle) b;
			words = RideHud.words("flight.wave", Math.min(guns.wave + 1, guns.waves()), guns.waves());
			int left = guns.left + b.count(s -> s.foe);
			more = guns.rest > 0 ? "" : Integer.toString(left);
		} else {
			String task = sortie.task();
			words = VoyageClient.text("flight.task." + task);

			share = sortie.through();

			switch (task) {
				case "convoy" -> more = Integer.toString(sortie.boats);
				case "clear" -> more = Integer.toString(sortie.close());
				case "locks" -> more = Integer.toString(b.count(s -> s.kind == Ship.Kind.LOCK));
				case "reeds" -> more = Integer.toString(b.count(s -> s.kind == Ship.Kind.REED && s.number < 9));
				case "hook" -> colour = 0xFF7A50;
				case "mate", "tow" -> colour = FRIEND;
				default -> {
				}
			}

			if (sortie.clung() > 0) {
				// Shake them off: that is the most urgent now.
				words = VoyageClient.text("flight.task.clung");
				more = "";
				share = -1.0F;
				colour = b.time / 5 % 2 == 0 ? FOE : 0xFFD060;
			}

			if (sortie.blind()) {
				return;
			}
		}

		int wide = font.width(words) + (more.isEmpty() ? 0 : font.width(more) + 8);
		float in = Mth.clamp((FlightClient.since + partial - 6.0F) / 12.0F, 0.0F, 1.0F);
		int y = 7 - Math.round((1.0F - in) * 16.0F);
		int half = Math.max(56, wide / 2 + 10);
		g.fillGradient(middle - half, 0, middle + half, y + 14, 0x900A1018, 0x200A1018);
		g.text(font, words, middle - wide / 2, y, with(in, VoyageHud.TEXT));

		if (!more.isEmpty()) {
			g.text(font, more, middle - wide / 2 + font.width(words) + 8, y, with(in, VoyageHud.LAMP));
		}

		g.fill(middle - half, y + 13, middle + half, y + 14, share < 0.0F ? with(0.6F * in, colour) : 0x50C8D0DA);

		if (share >= 0.0F) {
			g.fill(middle - half, y + 12, middle - half + Math.round(half * 2 * share), y + 15, with(in, colour));
		}

		// The beginning of a wave stands large in the sky for a moment.
		if (b instanceof TurretBattle guns && guns.rest > 0 && guns.rest < 60 && b.hull > 0.0F && b.outcome == Battle.Outcome.GOING) {
			float t = (60 - guns.rest + partial) / 60.0F;
			float a = Mth.clamp(Math.min(t * 6.0F, (1.0F - t) * 5.0F), 0.0F, 1.0F);
			RideHud.big(g, font, words, middle, height / 4, 1.9F + 0.15F * t, with(a, 0xF4EFE4));
		}
	}

	/** Red at the side the hit came from. */
	private void hurt(GuiGraphicsExtractor g, Battle b, Battle.Eye eye, int width, int height, float partial) {
		float a = Mth.clamp(1.0F - (b.hurt + partial) / 14.0F, 0.0F, 1.0F);
		boolean low = b.hull > 0.0F && b.hull < 35.0F;
		float all = Math.max(a * 0.22F, low ? 0.10F + 0.06F * (float) Math.sin((b.time + partial) * 0.25) : 0.0F);

		if (all > 0.02F) {
			int argb = Math.round(all * 255.0F) << 24 | 0xC02818;
			g.fillGradient(0, 0, width, height / 4, argb, 0x00C02818);
			g.fillGradient(0, height * 3 / 4, width, height, 0x00C02818, argb);
		}

		if (a <= 0.02F || b.hurtFrom == null) {
			return;
		}

		var sides = eye.sides();
		var d = b.hurtFrom.subtract(eye.at()).toVector3f();
		double x = d.dot(sides[0]);
		double y = d.dot(sides[1]);
		var pose = g.pose();
		pose.pushMatrix();
		pose.translate(width / 2.0F, height / 2.0F);
		pose.rotate((float) Math.atan2(-y, x));

		for (int i = -7; i <= 7; i++) {
			pose.pushMatrix();
			pose.rotate(i * 0.055F);
			g.fill(38, -1, 42, 2, with(a * (1.0F - Math.abs(i) / 9.0F), 0xFF4030));
			pose.popMatrix();
		}

		pose.popMatrix();
	}

	private void keys(GuiGraphicsExtractor g, Options o, Font font, int width, int height, float partial) {
		// (First what one cannot do without, then the rest: few at a time.)
		float t = FlightClient.age + partial - 30.0F;
		int part = (int) Math.floor(t / KEYS);
		t -= part * KEYS;

		if (part < 0 || part > (FlightClient.turret ? 0 : 1)) {
			return;
		}

		float in = Mth.clamp(Math.min(t / 12.0F, (KEYS - t) / 14.0F), 0.0F, 1.0F);

		if (FlightClient.turret) {
			RideHud.card(g, font, width - 12, height - 40, in, new Object[] {"flight.mouse", "flight.key.aim"}, new Object[] {o.keyAttack, "flight.key.fire"});
		} else if (part == 0) {
			RideHud.card(g, font, width - 12, height - 40, in, new Object[] {"flight.mouse", "flight.key.steer"}, new Object[] {o.keyUp, o.keyDown, "flight.key.speed"}, new Object[] {o.keyAttack, "flight.key.fire"},
					new Object[] {o.keySprint, "flight.key.boost"});
		} else {
			RideHud.card(g, font, width - 12, height - 40, in, new Object[] {o.keyUse, "flight.key.torpedo"}, new Object[] {o.keyJump, "flight.key.roll"}, new Object[] {o.keyLeft, o.keyRight, "flight.key.slide"},
					new Object[] {o.keyTogglePerspective, "flight.key.view"});
		}
	}
}
