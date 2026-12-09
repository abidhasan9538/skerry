import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

import javax.imageio.ImageIO;

/**
 * Generates pixel art for Skerry. Themes: "grimdark" (default: grimdark folk-horror
 * forest, medieval Europe) and "spooky" (purple night).
 *
 * Run from the project root:   java tools/SkerryArt.java [grimdark|spooky]
 *
 * Writes (same names, sizes and grid layouts the game code expects):
 *   resources/outside_sprites.png        level tiles   384x128 (12x4 tiles of 32x32)
 *   resources/water_atlas_animation.png  water surface 128x32  (4 frames)
 *   resources/water.png                  deep water    32x32
 *   resources/grass_atlas.png            grass tufts   64x32   (2 frames)
 *   resources/player_sprites.png         player        512x280 (8x7 frames of 64x40), oathbreaker knight
 * and review sheets in tools/preview/.
 *
 * The tile SHAPES (which pixels are edge/corner/surface) come from the original
 * tileset, kept in tools/source/, so every autotile index still lines up with the
 * level maps. All pixels are repainted. Restore the originals with:
 *   git checkout resources/
 */
public class SkerryArt {

	static final String RES = "resources/";
	static final String SRC = "tools/source/";
	static final String PREVIEW = "tools/preview/";

	public static void main(String[] args) throws IOException {
		String theme = args.length > 0 ? args[0] : "grimdark";
		switch (theme) {
		case "grimdark", "forest" -> forestTheme();
		case "spooky" -> { /* defaults */ }
		default -> throw new IllegalArgumentException("Unknown theme '" + theme + "'. Use: grimdark | spooky");
		}
		System.out.println("theme: " + theme);
		new File(SRC).mkdirs();
		new File(PREVIEW).mkdirs();

		File originalTiles = new File(SRC + "outside_sprites_original.png");
		if (!originalTiles.exists())
			Files.copy(new File(RES + "outside_sprites.png").toPath(), originalTiles.toPath(), StandardCopyOption.REPLACE_EXISTING);

		BufferedImage tiles = Terrain.tiles(ImageIO.read(originalTiles));
		BufferedImage waterTop = Terrain.waterTop();
		BufferedImage waterBottom = Terrain.waterBottom();
		BufferedImage grass = Terrain.grass();
		BufferedImage player = PlayerArt.sheet();

		write(tiles, "outside_sprites.png", 384, 128);
		write(waterTop, "water_atlas_animation.png", 128, 32);
		write(waterBottom, "water.png", 32, 32);
		write(grass, "grass_atlas.png", 64, 32);
		write(player, "player_sprites.png", 512, 280);

		BufferedImage sky = Backdrop.sky(), fog = Backdrop.fogBank(), wisp = Backdrop.wisp();
		BufferedImage treeOne = Backdrop.hollowTree(), treeTwo = Backdrop.gallowsTree();
		BufferedImage rootHorror = Enemies.rootHorrorSheet(), wicker = Enemies.wickerSheet(), lurker = Enemies.lurkerSheet();
		write(sky, "playing_bg_img.png", 384, 128);
		write(fog, "big_clouds.png", 448, 101);
		write(wisp, "small_clouds.png", 74, 24);
		write(treeOne, "tree_one_atlas.png", 156, 92);
		write(treeTwo, "tree_two_atlas.png", 248, 54);
		write(rootHorror, "crabby_sprite.png", 648, 160);
		write(wicker, "pinkstar_atlas.png", 272, 150);
		write(lurker, "shark_atlas.png", 272, 150);
		BufferedImage wreck = Props.wreck(), tinctures = Props.tinctures(), containers = Props.containers();
		BufferedImage stakes = Props.stakes(), ballista = Props.ballistaSheet(), stone = Props.pitchStone();
		write(wreck, "ship.png", 312, 72);
		write(tinctures, "potions_sprites.png", 84, 32);
		write(containers, "objects_sprites.png", 320, 60);
		write(stakes, "trap_atlas.png", 32, 32);
		write(ballista, "cannon_atlas.png", 280, 26);
		write(stone, "ball.png", 15, 15);
		write(Props.bubbles(true), "question_atlas.png", 70, 12);
		write(Props.bubbles(false), "exclamation_atlas.png", 70, 12);
		Preview.grid(wreck, 78, 72, 3, PREVIEW + "wreck.png");
		Preview.grid(tinctures, 12, 16, 6, PREVIEW + "tinctures.png");
		Preview.grid(containers, 40, 30, 4, PREVIEW + "containers.png");
		Preview.grid(stakes, 32, 32, 6, PREVIEW + "stakes.png");
		Preview.grid(ballista, 40, 26, 5, PREVIEW + "ballista.png");
		Preview.grid(stone, 15, 15, 8, PREVIEW + "pitch_stone.png");
		Preview.grid(Props.bubbles(true), 14, 12, 8, PREVIEW + "bubble_question.png");
		Preview.grid(Props.bubbles(false), 14, 12, 8, PREVIEW + "bubble_exclamation.png");
		write(UI.menuBackdrop(), "background_menu.png", 832, 448);
		write(UI.menuPanel(), "menu_background.png", 282, 406);
		write(UI.pausePanel(), "pause_menu.png", 258, 389);
		write(UI.optionsPanel(), "options_background.png", 282, 393);
		write(UI.levelCompletePanel(), "completed_sprite.png", 224, 204);
		write(UI.deathPanel(), "death_screen.png", 235, 225);
		write(UI.gameCompletePanel(), "game_completed.png", 258, 258);
		write(UI.menuButtons(), "button_atlas.png", 420, 224);
		write(UI.urmButtons(), "urm_buttons.png", 168, 168);
		write(UI.soundButtons(), "sound_button.png", 126, 84);
		write(UI.volumeButtons(), "volume_buttons.png", 299, 44);
		write(UI.statusBar(), "health_power_bar.png", 192, 58);
		Preview.grid(rootHorror, 72, 32, 3, PREVIEW + "enemy_root_horror.png");
		Preview.grid(wicker, 34, 30, 4, PREVIEW + "enemy_wicker_wretch.png");
		Preview.grid(lurker, 34, 30, 4, PREVIEW + "enemy_mire_lurker.png");
		Preview.grid(treeOne, 39, 92, 3, PREVIEW + "tree_hollow.png");
		Preview.grid(treeTwo, 62, 54, 3, PREVIEW + "tree_gallows.png");
		Preview.World.sky = sky;
		Preview.World.fog = fog;
		Preview.World.wisp = wisp;
		Preview.World.trees = new BufferedImage[] { treeOne, treeTwo };
		Preview.World.enemies = new BufferedImage[] { rootHorror, wicker, lurker };
		for (int lv = 1; lv <= 2; lv++)
			Preview.levelMock(tiles, waterTop, waterBottom, grass, player, ImageIO.read(new File(RES + "lvls/" + lv + ".png")), PREVIEW + "level" + lv + "_mock.png");

		Preview.grid(tiles, 32, 32, 4, PREVIEW + "tiles.png");
		Preview.grid(player, 64, 40, 3, PREVIEW + "player.png");
		System.out.println("Previews written to " + PREVIEW);
	}

	/**
	 * Grimdark folk horror: desaturated and cold. Deep moss greens, charcoal blacks,
	 * dried blood reds, sickly fog greys, and pale glowing fungal rot.
	 */
	static void forestTheme() {
		Terrain.FOREST = true;
		Terrain.FILL_BASE = rgb(17, 18, 18);
		Terrain.FILL_LIGHT = rgb(24, 25, 24);
		Terrain.FILL_DARK = rgb(11, 12, 12);
		Terrain.STONE_OUTLINE = rgb(13, 14, 14);
		Terrain.BRICKS = new int[] { rgb(60, 64, 60), rgb(52, 56, 53), rgb(70, 73, 68), rgb(45, 49, 47) };
		Terrain.MOSS_SHADES = new int[] { rgb(18, 28, 22), rgb(28, 42, 30), rgb(42, 58, 40), rgb(62, 78, 54) };
		Terrain.GLOW = rgb(150, 196, 120); // glowing fungal rot in the moss
		Terrain.ROOT = rgb(24, 22, 20);
		Terrain.ROOT_LIGHT = rgb(28, 26, 23);
		Terrain.BONE = rgb(44, 46, 44);
		Terrain.SWAMP = argb(228, 12, 14, 13);
		Terrain.SWAMP_SPECK = argb(228, 30, 34, 30);
		Terrain.SURFACE_1 = argb(235, 118, 126, 110);
		Terrain.SURFACE_2 = argb(228, 62, 68, 58);
		Terrain.SURFACE_3 = argb(228, 32, 36, 32);
		Terrain.MOTE = argb(228, 66, 72, 62);
		Terrain.GRASS_BASE = rgb(24, 28, 24);
		Terrain.GRASS_TIP = rgb(52, 56, 48);
		Terrain.GRASS_ACCENT = rgb(96, 26, 24); // dried-blood berries on the thorns

		Preview.SKY_TOP = rgb(6, 7, 8);
		Preview.SKY_BOTTOM = rgb(52, 56, 56); // fog
	}

	static void write(BufferedImage img, String name, int w, int h) throws IOException {
		if (img.getWidth() != w || img.getHeight() != h)
			throw new IllegalStateException(name + " is " + img.getWidth() + "x" + img.getHeight() + ", game expects " + w + "x" + h);
		if (Terrain.FOREST)
			Pixel.apply(img, name.equals("background_menu.png") ? 2 : 1);
		ImageIO.write(img, "png", new File(RES + name));
		System.out.println("wrote " + RES + name + " (" + w + "x" + h + ")");
	}


	// ================================================================ pixelize: one palette, ordered dither, hard alpha

	/**
	 * Final pass over every image: snaps colours to a fixed hand-picked palette with 4x4 Bayer
	 * dithering (so gradients and glows turn into dither patterns like hand-pixelled art), and
	 * makes alpha binary (soft edges become dithered pixels). chunk=2 renders on a 2x2 pixel grid.
	 */
	static class Pixel {
		static final int[][] RAMPS = {
				{ 5, 5, 6 }, { 11, 12, 12 }, { 18, 19, 19 }, { 27, 29, 29 }, { 39, 42, 41 }, { 54, 58, 56 }, { 74, 78, 74 }, { 98, 102, 96 }, { 128, 132, 122 }, { 166, 168, 156 }, { 210, 212, 198 },
				{ 15, 24, 19 }, { 25, 38, 27 }, { 38, 55, 36 }, { 58, 76, 50 }, { 86, 106, 68 },
				{ 118, 158, 94 }, { 152, 198, 122 }, { 204, 238, 172 },
				{ 23, 18, 15 }, { 35, 28, 23 }, { 50, 39, 31 }, { 70, 54, 41 }, { 96, 74, 54 }, { 126, 98, 66 },
				{ 70, 52, 32 }, { 116, 90, 54 }, { 162, 130, 82 }, { 212, 178, 116 },
				{ 94, 86, 72 }, { 140, 130, 106 }, { 176, 164, 134 }, { 228, 218, 190 },
				{ 38, 9, 9 }, { 70, 14, 12 }, { 104, 18, 16 }, { 140, 26, 22 }, { 184, 40, 32 }, { 222, 72, 52 }, { 246, 130, 96 },
				{ 176, 88, 40 }, { 230, 150, 70 }, { 255, 206, 128 },
				{ 18, 26, 33 }, { 36, 54, 66 }, { 64, 96, 116 }, { 104, 146, 166 }, { 172, 212, 224 },
				{ 34, 34, 38 }, { 50, 50, 55 }, { 72, 71, 75 }, { 112, 111, 108 }, { 150, 150, 146 },
				{ 32, 26, 40 }, { 56, 40, 52 } };
		static final int[] BAYER = { 0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5 };

		static int nearest(int r, int g, int b) {
			int best = 0;
			long bd = Long.MAX_VALUE;
			for (int i = 0; i < RAMPS.length; i++) {
				int dr = r - RAMPS[i][0], dg = g - RAMPS[i][1], db = b - RAMPS[i][2];
				int rm = (r + RAMPS[i][0]) / 2;
				long d = (long) ((512 + rm) * dr * dr >> 8) + 4L * dg * dg + (long) ((767 - rm) * db * db >> 8);
				if (d < bd) {
					bd = d;
					best = i;
				}
			}
			return rgb(RAMPS[best][0], RAMPS[best][1], RAMPS[best][2]);
		}

		static void apply(BufferedImage img, int chunk) {
			int w = img.getWidth(), h = img.getHeight();
			java.util.Map<Integer, Integer> cache = new java.util.HashMap<>();
			for (int by = 0; by < h; by += chunk)
				for (int bx = 0; bx < w; bx += chunk) {
					double a = 0, r = 0, g = 0, b = 0;
					int n = 0;
					for (int y = by; y < Math.min(h, by + chunk); y++)
						for (int x = bx; x < Math.min(w, bx + chunk); x++) {
							int p = img.getRGB(x, y), pa = p >>> 24;
							a += pa;
							r += ((p >> 16) & 255) * pa;
							g += ((p >> 8) & 255) * pa;
							b += (p & 255) * pa;
							n++;
						}
					int out = 0;
					if (a > 0) {
						double t = (BAYER[((by / chunk) & 3) * 4 + ((bx / chunk) & 3)] + 0.5) / 16.0;
						double alpha = a / n / 255.0;
						boolean solid = alpha >= 0.8 || (alpha > 0.06 && alpha >= t * 0.8);
						if (solid) {
							double off = (t - 0.5) * 8;
							int cr = clamp((int) Math.round(r / a + off)), cg = clamp((int) Math.round(g / a + off)), cb = clamp((int) Math.round(b / a + off));
							int key = (cr << 16) | (cg << 8) | cb;
							out = cache.computeIfAbsent(key, k -> nearest(cr, cg, cb));
						}
					}
					for (int y = by; y < Math.min(h, by + chunk); y++)
						for (int x = bx; x < Math.min(w, bx + chunk); x++)
							img.setRGB(x, y, out);
				}
		}
	}

	// ---------------------------------------------------------------- helpers

	static int argb(int a, int r, int g, int b) {
		return (clamp(a) << 24) | (clamp(r) << 16) | (clamp(g) << 8) | clamp(b);
	}

	static int rgb(int r, int g, int b) {
		return argb(255, r, g, b);
	}

	static int clamp(int v) {
		return Math.max(0, Math.min(255, v));
	}

	static int shade(int c, int d) {
		return argb(c >>> 24, ((c >> 16) & 255) + d, ((c >> 8) & 255) + d, (c & 255) + d);
	}

	/** Deterministic pseudo-random value in [0,1) for integer coordinates. */
	static double hash(int x, int y, int seed) {
		long h = x * 374761393L + y * 668265263L + seed * 2147483647L;
		h = (h ^ (h >>> 13)) * 1274126177L;
		h ^= h >>> 16;
		return (h & 0xFFFFFF) / (double) 0x1000000;
	}

	/** Small ARGB canvas with pixel-art drawing primitives. */
	static class Canvas {
		final int w, h;
		final int[] p;

		Canvas(int w, int h) {
			this.w = w;
			this.h = h;
			p = new int[w * h];
		}

		void set(int x, int y, int c) {
			if (x >= 0 && y >= 0 && x < w && y < h)
				p[y * w + x] = c;
		}

		int get(int x, int y) {
			return (x >= 0 && y >= 0 && x < w && y < h) ? p[y * w + x] : 0;
		}

		void rect(int x, int y, int rw, int rh, int c) {
			for (int j = 0; j < rh; j++)
				for (int i = 0; i < rw; i++)
					set(x + i, y + j, c);
		}

		/** Alpha-blend c over the existing pixel. */
		void blend(int x, int y, int c) {
			if (x < 0 || y < 0 || x >= w || y >= h)
				return;
			int dst = p[y * w + x];
			float sa = (c >>> 24) / 255f, da = (dst >>> 24) / 255f;
			float oa = sa + da * (1 - sa);
			if (oa <= 0)
				return;
			int r = (int) ((((c >> 16) & 255) * sa + ((dst >> 16) & 255) * da * (1 - sa)) / oa);
			int g = (int) ((((c >> 8) & 255) * sa + ((dst >> 8) & 255) * da * (1 - sa)) / oa);
			int b = (int) (((c & 255) * sa + (dst & 255) * da * (1 - sa)) / oa);
			p[y * w + x] = argb(Math.round(oa * 255), r, g, b);
		}

		/** 1px dark outline around fully opaque pixels. */
		void outline(int c) {
			int[] copy = p.clone();
			for (int y = 0; y < h; y++)
				for (int x = 0; x < w; x++) {
					if ((copy[y * w + x] >>> 24) != 0)
						continue;
					for (int[] d : new int[][] { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } }) {
						int nx = x + d[0], ny = y + d[1];
						if (nx >= 0 && ny >= 0 && nx < w && ny < h && (copy[ny * w + nx] >>> 24) == 255) {
							p[y * w + x] = c;
							break;
						}
					}
				}
		}

		void drawInto(BufferedImage img, int ox, int oy) {
			for (int y = 0; y < h; y++)
				for (int x = 0; x < w; x++)
					img.setRGB(ox + x, oy + y, p[y * w + x]);
		}
	}

	// ================================================================ terrain

	static class Terrain {
		// Original tileset classes
		static final int EMPTY = 0, FILL = 1, STONE = 2, STONE_EDGE = 3, MOSS = 4;

		// Spooky palette
		static int FILL_BASE = rgb(24, 22, 36);
		static int FILL_LIGHT = rgb(31, 28, 46);
		static int FILL_DARK = rgb(18, 16, 28);
		static int MORTAR = rgb(33, 30, 47);
		static int STONE_OUTLINE = rgb(30, 24, 44);
		static int[] BRICKS = { rgb(74, 78, 104), rgb(66, 70, 96), rgb(84, 88, 116), rgb(59, 62, 88) };
		static int[] MOSS_SHADES = { rgb(44, 26, 58), rgb(72, 38, 90), rgb(106, 56, 126), rgb(148, 94, 172) };
		static int GLOW = rgb(130, 255, 205);

		static int SWAMP = argb(205, 30, 22, 48);
		static int SWAMP_SPECK = argb(205, 52, 74, 76);
		static int SURFACE_1 = argb(235, 140, 255, 195), SURFACE_2 = argb(215, 70, 150, 120), SURFACE_3 = argb(210, 45, 70, 72);
		static int MOTE = argb(220, 110, 220, 170);
		static int GRASS_BASE = rgb(48, 30, 62), GRASS_TIP = rgb(118, 76, 140), GRASS_ACCENT = rgb(130, 255, 205);

		// forest-only extras
		static boolean FOREST = false;
		static int ROOT = rgb(34, 26, 19), ROOT_LIGHT = rgb(44, 33, 23), BONE = rgb(112, 104, 86);

		static BufferedImage tiles(BufferedImage original) {
			int w = original.getWidth(), h = original.getHeight();
			int[][] cls = new int[h][w];
			for (int y = 0; y < h; y++)
				for (int x = 0; x < w; x++)
					cls[y][x] = classify(original.getRGB(x, y));
			int[][] stoneId = stoneComponents(cls, w, h);

			BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
			for (int y = 0; y < h; y++)
				for (int x = 0; x < w; x++) {
					int src = original.getRGB(x, y);
					int lx = x & 31, ly = y & 31; // tile-local: keeps neighbouring tiles seamless
					int c = switch (cls[y][x]) {
					case FILL -> fill(lx, ly);
					case STONE -> stone(stoneId, x, y, w, h);
					case STONE_EDGE -> STONE_OUTLINE;
					case MOSS -> moss(src, lx, ly);
					default -> 0;
					};
					out.setRGB(x, y, c);
				}
			return out;
		}

		/** Label each separate stone (4-connected STONE pixels, kept within its own tile). */
		static int[][] stoneComponents(int[][] cls, int w, int h) {
			int[][] id = new int[h][w];
			int next = 1;
			java.util.ArrayDeque<int[]> q = new java.util.ArrayDeque<>();
			for (int y = 0; y < h; y++)
				for (int x = 0; x < w; x++) {
					if (cls[y][x] != STONE || id[y][x] != 0)
						continue;
					id[y][x] = next;
					q.add(new int[] { x, y });
					while (!q.isEmpty()) {
						int[] p = q.poll();
						for (int[] d : new int[][] { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } }) {
							int nx = p[0] + d[0], ny = p[1] + d[1];
							if (nx < 0 || ny < 0 || nx >= w || ny >= h || (nx >> 5) != (p[0] >> 5) || (ny >> 5) != (p[1] >> 5))
								continue;
							if (cls[ny][nx] == STONE && id[ny][nx] == 0) {
								id[ny][nx] = next;
								q.add(new int[] { nx, ny });
							}
						}
					}
					next++;
				}
			return id;
		}

		/** One weathered block per stone: base tone per stone, lit top, shadowed bottom, pits. */
		static int stone(int[][] id, int x, int y, int w, int h) {
			int me = id[y][x];
			int c = BRICKS[(int) (hash(me, 0, 3) * BRICKS.length)];
			boolean topEdge = y == 0 || id[y - 1][x] != me;
			boolean bottomEdge = y == h - 1 || id[y + 1][x] != me;
			boolean leftEdge = x == 0 || id[y][x - 1] != me;
			if (topEdge)
				c = shade(c, 20);
			else if (leftEdge)
				c = shade(c, 8);
			else if (bottomEdge)
				c = shade(c, -18);
			if (!topEdge && hash(x & 31, y & 31, 11) < 0.06)
				c = shade(c, -14);
			return c;
		}

		static int classify(int c) {
			if ((c >>> 24) == 0)
				return EMPTY;
			int r = (c >> 16) & 255, g = (c >> 8) & 255, b = c & 255;
			if (r == 51 && g == 50 && b == 61)
				return FILL;
			if (r == 90 && g == 78 && b == 115)
				return STONE_EDGE;
			if (g > r + 20)
				return MOSS;
			return STONE;
		}

		static int fill(int x, int y) {
			if (FOREST) {
				// two broken, wavy roots per tile; sin periods divide 32 so tiles join seamlessly
				int wig = (int) Math.round(1.6 * Math.sin(2 * Math.PI * y * 2 / 32.0));
				int rx = (x + wig) & 31;
				boolean rootA = (rx == 9 || rx == 10) && y % 32 < 22;
				boolean rootB = (((x - wig + 14) & 31) == 0) && y % 32 > 12;
				if (rootA)
					return rx == 9 ? ROOT_LIGHT : ROOT;
				if (rootB)
					return ROOT;
				if ((y % 16 == 5) && rx > 10 && rx < 13 + (int) (hash(y, 0, 67) * 3) && y % 32 < 22)
					return ROOT; // rootlet
				if (hash(x, y, 71) < 0.0025)
					return BONE;
			}
			double n = hash(x, y, 7);
			if (n < 0.05)
				return FILL_LIGHT;
			if (n > 0.95)
				return FILL_DARK;
			return FILL_BASE;
		}

		/** Gravestone bricks, 8x4 with running bond; periods divide 32 so tiles join seamlessly. */
		static int brick(int x, int y) {
			int row = y / 4;
			int bx = (x + (row % 2) * 4);
			int col = (bx / 8) & 3;
			int inY = y % 4, inX = bx % 8;
			if (inY == 3 || inX == 7)
				return MORTAR;
			int c = BRICKS[(int) (hash(col, row, 3) * BRICKS.length)];
			if (inY == 0)
				c = shade(c, 14); // lit top edge
			else if (inX == 0)
				c = shade(c, 6);
			if (hash(x, y, 11) < 0.07)
				c = shade(c, -16); // pits / cracks
			return c;
		}

		static int moss(int src, int x, int y) {
			int lum = ((src >> 16) & 255) + ((src >> 8) & 255) + (src & 255);
			int shadeIdx = lum < 260 ? 0 : lum < 300 ? 1 : lum < 400 ? 2 : 3;
			if (shadeIdx >= 1 && hash(x, y, 19) < 0.03)
				return GLOW;
			return MOSS_SHADES[shadeIdx];
		}

		static int surfaceY(int x, int frame) {
			return 6 + (int) Math.round(1.3 * Math.sin(2 * Math.PI * (x / 32.0 + frame / 4.0)));
		}

		static int swamp(int x, int y) {
			return hash(x, y, 29) < 0.04 ? SWAMP_SPECK : SWAMP;
		}

		static BufferedImage waterTop() {
			BufferedImage img = new BufferedImage(128, 32, BufferedImage.TYPE_INT_ARGB);
			for (int f = 0; f < 4; f++)
				for (int x = 0; x < 32; x++) {
					int s = surfaceY(x, f);
					for (int y = 0; y < 32; y++) {
						int c;
						if (y < s)
							c = 0;
						else if (y == s)
							c = SURFACE_1;
						else if (y == s + 1)
							c = SURFACE_2;
						else if (y == s + 2)
							c = SURFACE_3;
						else
							c = swamp(x, y);
						// drifting glow motes just under the surface
						if (y > s + 3 && y < s + 9 && hash((x + f * 3) & 31, y, 41) < 0.025)
							c = MOTE;
						img.setRGB(f * 32 + x, y, c);
					}
				}
			return img;
		}

		static BufferedImage waterBottom() {
			BufferedImage img = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
			for (int y = 0; y < 32; y++)
				for (int x = 0; x < 32; x++)
					img.setRGB(x, y, swamp(x, y));
			return img;
		}

		static BufferedImage grass() {
			BufferedImage img = new BufferedImage(64, 32, BufferedImage.TYPE_INT_ARGB);
			int[][] blades = { { 2, 5, 8, 13, 17, 21, 26, 29 }, { 4, 7, 11, 15, 20, 24, 27, 30 } };
			int base = GRASS_BASE, tip = GRASS_TIP;
			if (FOREST)
				return brambles();
			for (int f = 0; f < 2; f++) {
				Canvas c = new Canvas(32, 32);
				for (int i = 0; i < blades[f].length; i++) {
					int bx = blades[f][i];
					int bh = 3 + (int) (hash(bx, f, 53) * 6);
					int lean = hash(bx, f, 59) < 0.5 ? -1 : 1;
					for (int k = 0; k < bh; k++) {
						int x = bx + (k > bh / 2 ? lean : 0);
						int col = k >= bh - 2 ? tip : base;
						c.set(x, 31 - k, col);
					}
					// one dead wisp-flower per frame
					if (i == 3 + f)
						c.set(bx + lean, 31 - bh, GRASS_ACCENT);
				}
				c.drawInto(img, f * 32, 0);
			}
			return img;
		}

		/** Thorny bramble stems with the odd blood-red berry. */
		static BufferedImage brambles() {
			BufferedImage img = new BufferedImage(64, 32, BufferedImage.TYPE_INT_ARGB);
			int[][] stems = { { 3, 9, 15, 22, 28 }, { 1, 7, 12, 19, 25, 30 } };
			for (int f = 0; f < 2; f++) {
				Canvas c = new Canvas(32, 32);
				for (int i = 0; i < stems[f].length; i++) {
					int x = stems[f][i];
					int h = 4 + (int) (hash(x, f, 53) * 7);
					int dir = hash(x, f, 59) < 0.5 ? -1 : 1;
					for (int k = 0; k < h; k++) {
						if (k > 0 && k % 3 == 0)
							x += dir; // crooked stem
						c.set(x, 31 - k, k >= h - 2 ? GRASS_TIP : GRASS_BASE);
						if (k % 3 == 1 && k < h - 1)
							c.set(x + ((k / 3) % 2 == 0 ? 1 : -1), 31 - k, GRASS_TIP); // thorn
					}
					if (hash(i, f, 97) < 0.35)
						c.set(x + dir, 31 - h + 1, GRASS_ACCENT); // berry
				}
				c.drawInto(img, f * 32, 0);
			}
			return img;
		}
	}

	// ================================================================ player

	/**
	 * The Deserter / Oathbreaker knight: battered rusted helm with a dark visor slit,
	 * mail under a torn blood-red tabard whose heraldry is slashed through, a ragged
	 * charcoal cloak, plate legs, a lantern hanging from the belt and a notched
	 * bastard sword held two-handed. Frame 64x40, faces right, feet on row 31, body
	 * inside x 21..41 to match Player.initHitbox(20,27) and its draw offsets.
	 */
	static class PlayerArt {
		static final int FW = 64, FH = 40;

		static final int OUTLINE = rgb(10, 10, 10);
		static final int IRON = rgb(92, 94, 96), IRON_DARK = rgb(58, 60, 63), IRON_LIGHT = rgb(136, 138, 136);
		static final int RUST = rgb(104, 60, 40), RUST_DARK = rgb(72, 42, 30);
		static final int VISOR = rgb(8, 8, 9), GLINT = rgb(196, 200, 186);
		static final int MAIL = rgb(74, 76, 78), MAIL_DARK = rgb(50, 52, 55);
		static final int TABARD = rgb(90, 28, 26), TABARD_DARK = rgb(62, 19, 18), TABARD_SCAR = rgb(128, 108, 86);
		static final int CLOAK = rgb(36, 36, 38), CLOAK_DARK = rgb(24, 24, 26);
		static final int LEATHER = rgb(56, 40, 30), BELT = rgb(44, 32, 24);
		static final int BLADE = rgb(128, 131, 130), BLADE_EDGE = rgb(184, 186, 180), BLADE_DARK = rgb(88, 90, 90);
		static final int GRIP = rgb(54, 36, 28);
		static final int LAMP_METAL = rgb(60, 54, 46), LAMP = rgb(255, 168, 78), LAMP_CORE = rgb(255, 230, 168);
		static final int HALO = rgb(255, 156, 76);
		static final int TRAIL = rgb(210, 212, 204);

		/** Everything that changes between frames. */
		static class Pose {
			int dx, dy; // whole-body shift
			int frontFootX = 3, backFootX = -2; // relative to body centre
			int frontFootLift, backFootLift;
			int handX = 36, handY = 20; // lead hand on the grip (absolute); handX < 0 = sword dropped
			double swordAngle = 120; // 0 = blade points up, 90 = right, 180 = down
			float glow = 1f; // belt lantern, 0 = out
			boolean eyesLit = true; // faint glint inside the visor
			int swingTrail; // 0 none, 1 short, 2 long arc behind the blade
			int flash; // 0 none, 1 white, 2 red
			int capeFlutter; // 0..2, cloak hem trailing back
		}

		static BufferedImage sheet() {
			BufferedImage img = new BufferedImage(512, 280, BufferedImage.TYPE_INT_ARGB);
			Canvas[][] rows = { idle(), run(), jump(), fall(), attack(), hit(), dead() };
			for (int r = 0; r < rows.length; r++)
				for (int c = 0; c < rows[r].length; c++)
					rows[r][c].drawInto(img, c * FW, r * FH);
			return img;
		}

		// ------------------------------------------------------------ rows

		static Canvas[] idle() {
			int[] bob = { 0, 0, 1, 1, 0 }; // slow, heavy breathing
			float[] flicker = { 1f, 0.75f, 0.95f, 0.85f, 0.7f };
			Canvas[] out = new Canvas[5];
			for (int i = 0; i < 5; i++) {
				Pose p = new Pose();
				p.dy = bob[i];
				p.handY = 20 + bob[i];
				p.glow = flicker[i];
				p.capeFlutter = i % 2;
				p.eyesLit = i != 3; // a slow blink of the visor glint
				out[i] = draw(p);
			}
			return out;
		}

		static Canvas[] run() {
			// heavy armoured trudge: short stride, big bob
			int[] front = { 4, 3, 1, -2, -1, 2 };
			int[] back = { -3, -2, 0, 3, 2, -1 };
			int[] fLift = { 0, 1, 2, 0, 0, 0 };
			int[] bLift = { 0, 0, 0, 1, 2, 1 };
			int[] bob = { 1, 0, -1, 1, 0, -1 };
			Canvas[] out = new Canvas[6];
			for (int i = 0; i < 6; i++) {
				Pose p = new Pose();
				p.dx = 1;
				p.dy = bob[i];
				p.frontFootX = front[i];
				p.backFootX = back[i];
				p.frontFootLift = fLift[i];
				p.backFootLift = bLift[i];
				p.handX = 36;
				p.handY = 19 + bob[i];
				p.swordAngle = 115 + (i % 3) * 4;
				p.capeFlutter = 1 + (i % 2);
				p.glow = 0.85f + 0.15f * (i % 2);
				out[i] = draw(p);
			}
			return out;
		}

		static Canvas[] jump() {
			Canvas[] out = new Canvas[3];
			for (int i = 0; i < 3; i++) {
				Pose p = new Pose();
				p.dy = -1 - i;
				p.frontFootX = 4;
				p.backFootX = -3;
				p.frontFootLift = 2 + i;
				p.backFootLift = 1 + i;
				p.handX = 37;
				p.handY = 15 - i;
				p.swordAngle = 70;
				p.capeFlutter = 2;
				out[i] = draw(p);
			}
			return out;
		}

		static Canvas[] fall() {
			Pose p = new Pose();
			p.dy = -1;
			p.frontFootX = 2;
			p.backFootX = -3;
			p.backFootLift = 2;
			p.handX = 36;
			p.handY = 12;
			p.swordAngle = 35;
			p.capeFlutter = 2;
			return new Canvas[] { draw(p) };
		}

		static Canvas[] attack() {
			Pose windUp = new Pose(); // sword hauled up over the shoulder
			windUp.dx = -1;
			windUp.handX = 31;
			windUp.handY = 9;
			windUp.swordAngle = -70;
			windUp.backFootX = -4;
			windUp.frontFootX = 4;

			Pose swing = new Pose(); // brutal horizontal cleave
			swing.dx = 1;
			swing.frontFootX = 6;
			swing.backFootX = -3;
			swing.handX = 40;
			swing.handY = 16;
			swing.swordAngle = 88;
			swing.swingTrail = 1;
			swing.capeFlutter = 2;

			Pose follow = new Pose(); // follow-through, blade dragged low
			follow.dx = 1;
			follow.dy = 1;
			follow.frontFootX = 6;
			follow.backFootX = -3;
			follow.handX = 39;
			follow.handY = 21;
			follow.swordAngle = 124;
			follow.swingTrail = 2;
			follow.capeFlutter = 1;

			return new Canvas[] { draw(windUp), draw(swing), draw(follow) };
		}

		static Canvas[] hit() {
			Pose a = new Pose();
			a.dx = -2;
			a.flash = 1;
			a.handY = 18;
			a.swordAngle = 140;
			Pose b = new Pose();
			b.dx = -2;
			b.flash = 2;
			b.eyesLit = false;
			b.handY = 18;
			b.swordAngle = 140;
			Pose c = new Pose();
			c.dx = -1;
			c.flash = 2;
			Pose d = new Pose();
			d.dx = -1;
			return new Canvas[] { draw(a), draw(b), draw(c), draw(d) };
		}

		static Canvas[] dead() {
			// Topples backwards in a clatter of plate; sword falls in front; lantern gutters out.
			double[] angle = { 0, 18, 45, 75, 90, 90, 90, 90 };
			float[] glow = { 1f, 0.9f, 0.8f, 0.65f, 0.5f, 0.3f, 0.12f, 0f };
			Canvas[] out = new Canvas[8];
			for (int i = 0; i < 8; i++) {
				Pose p = new Pose();
				p.handX = -1;
				p.eyesLit = i < 4;
				p.glow = glow[i];
				Canvas c = rotateAboutFeet(drawFigure(p), angle[i]);
				drawSword(c, 41 + Math.min(i, 3), 30, 90, false); // lying on the ground
				c.outline(OUTLINE);
				out[i] = c;
			}
			return out;
		}

		// ------------------------------------------------------------ drawing

		static Canvas draw(Pose p) {
			Canvas c = drawFigure(p);
			c.outline(OUTLINE);
			int cx = 31 + p.dx;
			if (p.swingTrail > 0)
				drawTrail(c, cx + 1, 14 + p.dy, p);
			drawLampGlow(c, cx - 4, 25 + p.dy, p.glow);
			if (p.flash == 1)
				tint(c, rgb(255, 255, 255), 0.85f);
			else if (p.flash == 2)
				tint(c, rgb(255, 50, 50), 0.45f);
			return c;
		}

		/** The knight without outline or light effects. */
		static Canvas drawFigure(Pose p) {
			Canvas c = new Canvas(FW, FH);
			int cx = 31 + p.dx;
			int y0 = p.dy;

			drawCloak(c, cx, y0, p.capeFlutter);
			drawLeg(c, cx - 1, 23 + y0, cx + p.backFootX, 31 - p.backFootLift, true);
			drawTorso(c, cx, y0);
			drawLeg(c, cx + 1, 23 + y0, cx + p.frontFootX, 31 - p.frontFootLift, false);
			drawLantern(c, cx - 4, 23 + y0, p.glow);
			drawHelm(c, cx, y0, p);

			int shX = cx + 2, shY = 14 + y0;
			if (p.handX >= 0) {
				drawSword(c, p.handX, p.handY, p.swordAngle, true);
				thickLine(c, shX, shY, p.handX, p.handY, MAIL, MAIL_DARK); // arm in mail
				c.rect(p.handX, p.handY, 2, 2, IRON); // gauntlet
				c.set(p.handX, p.handY, IRON_LIGHT);
			} else {
				thickLine(c, shX, shY, cx + 3, 22 + y0, MAIL, MAIL_DARK);
				c.rect(cx + 3, 22 + y0, 2, 2, IRON);
			}
			drawPauldron(c, cx, y0);
			return c;
		}

		static void drawCloak(Canvas c, int cx, int y0, int flutter) {
			// ragged cloak hanging behind the shoulders, hem torn and trailing back
			for (int y = 12 + y0; y <= 27 + y0; y++) {
				float t = (y - 12 - y0) / 15f;
				int left = cx - 4 - Math.round(t * (2 + flutter));
				for (int x = left; x <= cx - 1; x++)
					c.set(x, y, x <= left + 1 ? CLOAK_DARK : CLOAK);
			}
			for (int x = cx - 7 - flutter; x <= cx - 1; x++) {
				int jag = (x & 3) == 1 ? 2 : (x & 1) == 0 ? 1 : 0;
				for (int k = 1; k <= jag; k++)
					if ((c.get(x, 27 + y0) >>> 24) != 0)
						c.set(x, 27 + y0 + k, CLOAK_DARK);
			}
		}

		static void drawTorso(Canvas c, int cx, int y0) {
			// mail shirt
			for (int y = 13 + y0; y <= 23 + y0; y++)
				for (int x = cx - 3; x <= cx + 3; x++)
					c.set(x, y, ((x + y) & 1) == 0 ? MAIL : MAIL_DARK);
			// tabard over it, hem torn
			for (int y = 13 + y0; y <= 25 + y0; y++)
				for (int x = cx - 2; x <= cx + 3; x++) {
					if (y > 23 + y0 && ((x + y) % 3 == 0))
						continue; // frayed hem
					c.set(x, y, x == cx - 2 ? TABARD_DARK : TABARD);
				}
			// heraldry slashed through: a pale ragged cut across the chest
			for (int i = 0; i < 5; i++)
				c.set(cx - 1 + i, 15 + y0 + (i % 2 == 0 ? i / 2 : i / 2 + 1), TABARD_SCAR);
			c.set(cx + 1, 18 + y0, TABARD_DARK);
			c.set(cx + 2, 20 + y0, RUST_DARK); // old blood stain
			c.set(cx + 1, 21 + y0, RUST_DARK);
			// sword belt
			c.rect(cx - 3, 22 + y0, 7, 1, BELT);
			c.set(cx + 1, 22 + y0, IRON_LIGHT);
		}

		static void drawPauldron(Canvas c, int cx, int y0) {
			c.rect(cx, 12 + y0, 5, 3, IRON);
			c.rect(cx, 12 + y0, 5, 1, IRON_LIGHT);
			c.rect(cx, 14 + y0, 5, 1, IRON_DARK);
			c.set(cx + 3, 13 + y0, RUST);
			c.set(cx + 1, 14 + y0, RUST_DARK);
		}

		static void drawLeg(Canvas c, int hipX, int hipY, int footX, int footY, boolean back) {
			int plate = back ? IRON_DARK : IRON;
			int kneeX = (hipX + footX) / 2 + (back ? 0 : 1), kneeY = (hipY + footY - 2) / 2;
			thickLine(c, hipX, hipY, kneeX, kneeY, plate, back ? MAIL_DARK : IRON_DARK);
			thickLine(c, kneeX, kneeY, footX, footY - 2, plate, back ? MAIL_DARK : IRON_DARK);
			if (!back) {
				c.set(kneeX + 1, kneeY, IRON_LIGHT); // knee cop
				c.set(kneeX + 1, kneeY + 2, RUST);
			}
			int sab = back ? shade(IRON_DARK, -10) : IRON_DARK;
			c.rect(footX - 1, footY - 1, 4, 1, sab); // sabaton
			c.rect(footX - 1, footY, 4, 1, shade(sab, -16));
		}

		static void drawHelm(Canvas c, int cx, int y0, Pose p) {
			int t = 3 + y0;
			// rounded great-helm
			int[][] rows = { { -1, 2 }, { -2, 3 }, { -3, 4 }, { -3, 4 }, { -3, 4 }, { -3, 4 }, { -3, 4 }, { -2, 4 }, { -2, 3 } };
			for (int r = 0; r < rows.length; r++)
				for (int x = cx + rows[r][0]; x <= cx + rows[r][1]; x++) {
					int col = x <= cx + rows[r][0] ? IRON_DARK : r <= 1 ? IRON_LIGHT : IRON;
					c.set(x, t + r, col);
				}
			c.rect(cx, t + 1, 1, 7, IRON_LIGHT); // central ridge catching the light
			c.set(cx + 2, t + 1, IRON_DARK); // dent
			// visor slit and breaths
			c.rect(cx + 1, t + 4, 4, 1, VISOR);
			c.set(cx + 3, t + 6, VISOR);
			c.set(cx + 3, t + 7, VISOR);
			if (p.eyesLit)
				c.set(cx + 3, t + 4, GLINT);
			// rust bloom
			c.set(cx - 2, t + 5, RUST);
			c.set(cx - 1, t + 7, RUST_DARK);
			c.set(cx + 1, t + 2, RUST);
			// mail coif at the neck
			c.rect(cx - 2, t + 9, 5, 1, MAIL_DARK);
		}

		/** Small iron lantern swinging from the belt at the hip. */
		static void drawLantern(Canvas c, int x, int y, float glow) {
			c.set(x + 1, y - 1, LAMP_METAL);
			c.rect(x, y, 3, 1, LAMP_METAL);
			int glass = glow > 0.05f ? lerp(rgb(70, 50, 40), LAMP, Math.min(glow, 1f)) : rgb(50, 44, 42);
			c.rect(x, y + 1, 3, 2, glass);
			if (glow > 0.05f)
				c.set(x + 1, y + 1, lerp(glass, LAMP_CORE, Math.min(glow, 1f)));
			c.rect(x, y + 3, 3, 1, LAMP_METAL);
		}

		/**
		 * Notched bastard sword. (hx,hy) is the lead hand on the grip; the blade runs
		 * along the angle, the edge faces forward, two notches are chipped out of it.
		 */
		static void drawSword(Canvas c, int hx, int hy, double angleDeg, boolean held) {
			double a = Math.toRadians(angleDeg);
			double dx = Math.sin(a), dy = -Math.cos(a);
			double nx = Math.cos(a), ny = Math.sin(a);
			if (nx < 0 || (Math.abs(nx) < 0.01 && ny > 0)) {
				nx = -nx;
				ny = -ny;
			}
			double ox = hx + (held ? 0.5 : 0), oy = hy + (held ? 0.5 : 0);
			java.util.function.BiConsumer<double[], Integer> put = (pt, col) -> c.set((int) Math.round(pt[0]), (int) Math.round(pt[1]), col);
			// pommel and hand-and-a-half grip
			put.accept(new double[] { ox - dx * 4, oy - dy * 4 }, IRON_LIGHT);
			for (double k = -3.5; k <= 1; k += 0.5)
				put.accept(new double[] { ox + dx * k, oy + dy * k }, GRIP);
			// crossguard
			for (int w = -3; w <= 3; w++)
				put.accept(new double[] { ox + dx * 2 + nx * w, oy + dy * 2 + ny * w }, w == 3 || w == -3 ? IRON_DARK : IRON);
			// blade
			for (double k = 3; k <= 16; k += 0.5) {
				put.accept(new double[] { ox + dx * k, oy + dy * k }, (k == 5 || k == 12.5) ? RUST : BLADE);
				boolean notch = (k >= 7 && k <= 7.5) || (k >= 11 && k <= 11.5);
				if (k <= 15 && !notch)
					put.accept(new double[] { ox + dx * k + nx, oy + dy * k + ny }, BLADE_EDGE);
				if (k <= 15)
					put.accept(new double[] { ox + dx * k - nx * 0.6, oy + dy * k - ny * 0.6 }, BLADE_DARK);
			}
		}

		static void drawLampGlow(Canvas c, int x, int y, float glow) {
			if (glow <= 0.05f)
				return;
			int radius = 2 + Math.round(4 * glow);
			for (int j = -radius; j <= radius; j++)
				for (int i = -radius; i <= radius; i++) {
					double d = Math.sqrt(i * i + j * j);
					if (d > radius || d < 1.5)
						continue;
					int a = (int) (55 * glow * (1 - d / (radius + 0.5)));
					if (a > 4)
						c.blend(x + i, y + j, (a << 24) | (HALO & 0xFFFFFF));
				}
		}

		/** Pale arc swept by the sword tip. */
		static void drawTrail(Canvas c, int cx, int cy, Pose p) {
			double a = Math.toRadians(p.swordAngle);
			double tipX = p.handX + Math.sin(a) * 15, tipY = p.handY - Math.cos(a) * 15;
			double r = Math.hypot(tipX - cx, tipY - cy);
			double end = Math.atan2(tipY - cy, tipX - cx);
			double span = p.swingTrail == 1 ? 1.4 : 2.0;
			for (double t = end - span; t < end - 0.15; t += 0.02) {
				double f = (t - (end - span)) / span;
				int alpha = (int) (25 + 140 * f);
				for (int d = 0; d < 3; d++)
					c.blend((int) Math.round(cx + Math.cos(t) * (r - d)), (int) Math.round(cy + Math.sin(t) * (r - d)),
							((alpha / (d + 1)) << 24) | (TRAIL & 0xFFFFFF));
			}
		}

		static void thickLine(Canvas c, int x0, int y0, int x1, int y1, int top, int under) {
			int n = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
			for (int i = 0; i <= n; i++) {
				int x = x0 + Math.round((x1 - x0) * i / (float) Math.max(1, n));
				int y = y0 + Math.round((y1 - y0) * i / (float) Math.max(1, n));
				c.set(x, y, top);
				c.set(x + 1, y, under);
			}
		}

		/** Rotate (falling backwards) about the feet, nearest neighbour. */
		static Canvas rotateAboutFeet(Canvas src, double degrees) {
			if (degrees == 0)
				return src;
			Canvas out = new Canvas(FW, FH);
			double a = Math.toRadians(degrees);
			double px = 28, py = 31;
			double cos = Math.cos(a), sin = Math.sin(a);
			for (int y = 0; y < FH; y++)
				for (int x = 0; x < FW; x++) {
					double dx = x - px, dy = y - py;
					int sx = (int) Math.round(px + dx * cos + dy * sin);
					int sy = (int) Math.round(py - dx * sin + dy * cos);
					int col = src.get(sx, sy);
					if ((col >>> 24) != 0)
						out.set(x, y, col);
				}
			return dropToGround(out);
		}

		static Canvas dropToGround(Canvas c) {
			int bottom = -1, left = FW;
			for (int y = 0; y < FH; y++)
				for (int x = 0; x < FW; x++)
					if ((c.get(x, y) >>> 24) != 0) {
						bottom = Math.max(bottom, y);
						left = Math.min(left, x);
					}
			int shiftY = 31 - bottom, shiftX = Math.max(0, 14 - left);
			Canvas out = new Canvas(FW, FH);
			for (int y = 0; y < FH; y++)
				for (int x = 0; x < FW; x++)
					if ((c.get(x, y) >>> 24) != 0)
						out.set(x + shiftX, y + shiftY, c.get(x, y));
			return out;
		}

		static void tint(Canvas c, int col, float amount) {
			for (int i = 0; i < c.p.length; i++)
				if ((c.p[i] >>> 24) == 255)
					c.p[i] = lerp(c.p[i], col, amount);
		}

		static int lerp(int a, int b, float t) {
			int r = (int) (((a >> 16) & 255) + (((b >> 16) & 255) - ((a >> 16) & 255)) * t);
			int g = (int) (((a >> 8) & 255) + (((b >> 8) & 255) - ((a >> 8) & 255)) * t);
			int bl = (int) ((a & 255) + ((b & 255) - (a & 255)) * t);
			return argb(a >>> 24, r, g, bl);
		}
	}

	// ================================================================ generic helpers for creatures and props

	static void thick(Canvas c, double x0, double y0, double x1, double y1, double r0, double r1, int col) {
		int n = (int) Math.ceil(Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0)) * 2) + 1;
		for (int i = 0; i <= n; i++) {
			double t = i / (double) n;
			double x = x0 + (x1 - x0) * t, y = y0 + (y1 - y0) * t, r = r0 + (r1 - r0) * t;
			disc(c, x, y, r, col);
		}
	}

	static void disc(Canvas c, double cx, double cy, double r, int col) {
		int ir = (int) Math.ceil(r);
		for (int j = -ir; j <= ir; j++)
			for (int i = -ir; i <= ir; i++)
				if ((i + 0.0) * i + (j + 0.0) * j <= r * r + 0.25)
					c.set((int) Math.round(cx) + i, (int) Math.round(cy) + j, col);
	}

	static void line(Canvas c, double x0, double y0, double x1, double y1, int col) {
		int n = (int) Math.ceil(Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0)));
		for (int i = 0; i <= n; i++) {
			double t = n == 0 ? 0 : i / (double) n;
			c.set((int) Math.round(x0 + (x1 - x0) * t), (int) Math.round(y0 + (y1 - y0) * t), col);
		}
	}

	static void tintAll(Canvas c, int col, float amount) {
		for (int i = 0; i < c.p.length; i++)
			if ((c.p[i] >>> 24) == 255)
				c.p[i] = PlayerArt.lerp(c.p[i], col, amount);
	}

	static void flash(Canvas c, int f) {
		if (f == 1)
			tintAll(c, rgb(255, 255, 255), 0.85f);
		else if (f == 2)
			tintAll(c, rgb(255, 50, 50), 0.45f);
	}

	/**
	 * Rotate about (px,py) by degrees (positive = counter-clockwise on screen), then
	 * rest the result on groundY and centre it horizontally so nothing is cut off.
	 */
	static Canvas rotate(Canvas src, double degrees, double px, double py, int groundY) {
		int W = src.w * 3, H = src.h * 3;
		Canvas big = new Canvas(W, H);
		double a = Math.toRadians(-degrees);
		double cos = Math.cos(a), sin = Math.sin(a);
		double bpx = px + src.w, bpy = py + src.h;
		int minX = W, maxX = -1, maxY = -1;
		for (int y = 0; y < H; y++)
			for (int x = 0; x < W; x++) {
				double dx = x - bpx, dy = y - bpy;
				int sx = (int) Math.round(px + dx * cos + dy * sin);
				int sy = (int) Math.round(py - dx * sin + dy * cos);
				int col = src.get(sx, sy);
				if ((col >>> 24) != 0) {
					big.set(x, y, col);
					minX = Math.min(minX, x);
					maxX = Math.max(maxX, x);
					maxY = Math.max(maxY, y);
				}
			}
		Canvas out = new Canvas(src.w, src.h);
		if (maxX < 0)
			return out;
		int shiftX = src.w / 2 - (minX + maxX) / 2, shiftY = groundY - maxY;
		for (int y = 0; y < H; y++)
			for (int x = 0; x < W; x++)
				if ((big.get(x, y) >>> 24) != 0)
					out.set(x + shiftX, y + shiftY, big.get(x, y));
		return out;
	}

	/** Squash vertically towards groundY (sinking / collapsing). */
	static Canvas squash(Canvas src, double factor, int groundY) {
		Canvas out = new Canvas(src.w, src.h);
		for (int y = 0; y < src.h; y++)
			for (int x = 0; x < src.w; x++) {
				int sy = (int) Math.round(groundY - (groundY - y) / factor);
				if (sy >= 0 && sy < src.h && y <= groundY)
					out.set(x, y, src.get(x, sy));
			}
		return out;
	}

	static BufferedImage sheet(Canvas[][] rows, int fw, int fh, int cols) {
		BufferedImage img = new BufferedImage(fw * cols, fh * rows.length, BufferedImage.TYPE_INT_ARGB);
		for (int r = 0; r < rows.length; r++)
			for (int i = 0; i < rows[r].length; i++)
				rows[r][i].drawInto(img, i * fw, r * fh);
		return img;
	}

	// ================================================================ backdrop: sky, fog, trees

	static class Backdrop {
		static final int BARK = rgb(44, 40, 36), BARK_DARK = rgb(28, 26, 24), BARK_LIGHT = rgb(66, 62, 56);
		static final int HOLLOW = rgb(7, 7, 7);
		static final int HANG_MOSS = rgb(52, 62, 46), HANG_MOSS_DARK = rgb(36, 44, 32);
		static final int FUNGUS = rgb(150, 196, 120);
		static final int ROPE = rgb(118, 100, 70), ROPE_DARK = rgb(84, 70, 48);

		/** Full-screen backdrop (stretched by the game): black canopy, moon shafts, trunks in fog. */
		static BufferedImage sky() {
			int w = 384, h = 128;
			Canvas c = new Canvas(w, h);
			for (int y = 0; y < h; y++) {
				float t = y / (float) (h - 1);
				int col = t < 0.6f ? PlayerArt.lerp(rgb(6, 7, 8), rgb(26, 30, 30), t / 0.6f) : PlayerArt.lerp(rgb(26, 30, 30), rgb(58, 62, 62), (t - 0.6f) / 0.4f);
				for (int x = 0; x < w; x++)
					c.set(x, y, col);
			}
			// far trunks, pale in the fog
			java.util.Random r = new java.util.Random(11);
			for (int i = 0; i < 26; i++) {
				int x = r.nextInt(w), tw = 1 + r.nextInt(2);
				for (int y = 8; y < h; y++) {
					float t = y / (float) h;
					int col = PlayerArt.lerp(rgb(20, 23, 23), rgb(48, 52, 52), t);
					for (int k = 0; k < tw; k++)
						c.set(x + k + (int) Math.round(Math.sin(y * 0.05 + i) * 0.8), y, col);
				}
			}
			// moonlight shafts falling through gaps in the canopy
			int[] shaftX = { 70, 188, 300 };
			int[] shaftW = { 12, 18, 9 };
			for (int s = 0; s < shaftX.length; s++)
				for (int y = 0; y < h; y++) {
					int cx = shaftX[s] - (int) (y * 0.35);
					int half = shaftW[s] / 2 + y / 24;
					for (int x = cx - half; x <= cx + half; x++) {
						float edge = 1 - Math.abs(x - cx) / (float) (half + 1);
						int a = (int) (38 * edge * (1 - y / (float) h * 0.6f));
						if (a > 2)
							c.blend(x, y, argb(a, 170, 182, 182));
					}
				}
			// near trunks, dark, gnarled
			for (int i = 0; i < 9; i++) {
				int x = 10 + i * 42 + r.nextInt(20), tw = 2 + r.nextInt(3);
				for (int y = 4; y < h; y++) {
					int wob = (int) Math.round(Math.sin(y * 0.09 + i * 1.7) * 1.2);
					int col = PlayerArt.lerp(rgb(9, 10, 10), rgb(30, 33, 33), y / (float) h);
					for (int k = 0; k < tw; k++)
						c.set(x + wob + k, y, col);
					if (y % 17 == i % 17 && y < 60) // bare branch stubs
						line(c, x + wob + tw, y, x + wob + tw + 5 + r.nextInt(6), y - 4 - r.nextInt(4), col);
				}
			}
			// canopy: black leaf mass with ragged edge and hanging vines
			for (int x = 0; x < w; x++) {
				int edge = 14 + (int) Math.round(5 * Math.sin(x * 0.07) + 3 * Math.sin(x * 0.23 + 1) + 2 * hash(x, 0, 5));
				for (int y = 0; y < edge; y++)
					c.set(x, y, hash(x, y, 9) < 0.08 ? rgb(16, 19, 17) : rgb(6, 8, 7));
				if (hash(x, 1, 13) < 0.06) {
					int len = 4 + (int) (hash(x, 2, 17) * 16);
					for (int y = edge; y < edge + len; y++)
						c.set(x, y, rgb(10, 13, 11));
				}
			}
			return toImage(c);
		}

		/** Low fog bank, seamless horizontally (the game tiles it), fading at the bottom. */
		static BufferedImage fogBank() {
			int w = 448, h = 101;
			Canvas c = new Canvas(w, h);
			for (int x = 0; x < w; x++) {
				double u = 2 * Math.PI * x / w;
				double top = 34 + 9 * Math.sin(u * 2) + 5 * Math.sin(u * 5 + 1) + 2.5 * Math.sin(u * 11 + 2);
				for (int y = 0; y < h; y++) {
					if (y < top)
						continue;
					double a = Math.min(120, (y - top) * 5);
					if (y > h - 30)
						a *= (h - y) / 30.0;
					a *= 0.85 + 0.15 * hash(x / 3, y / 2, 23);
					if (a > 2)
						c.set(x, y, argb((int) a, 98, 104, 102));
				}
			}
			return toImage(c);
		}

		/** Small drifting fog wisp. */
		static BufferedImage wisp() {
			int w = 74, h = 24;
			Canvas c = new Canvas(w, h);
			for (int y = 0; y < h; y++)
				for (int x = 0; x < w; x++) {
					double dx = (x - w / 2.0) / (w / 2.0), dy = (y - h / 2.0) / (h / 2.0);
					double d = dx * dx + dy * dy * 1.4 + 0.25 * Math.sin(x * 0.3);
					if (d < 1) {
						int a = (int) (55 * (1 - d) * (0.8 + 0.2 * hash(x / 2, y, 31)));
						if (a > 2)
							c.set(x, y, argb(a, 120, 126, 124));
					}
				}
			return toImage(c);
		}

		/** Hollow Woods: dead ancient tree with a face twisted into the bark. 4 sway frames of 39x92. */
		static BufferedImage hollowTree() {
			BufferedImage img = new BufferedImage(156, 92, BufferedImage.TYPE_INT_ARGB);
			for (int f = 0; f < 4; f++) {
				Canvas c = new Canvas(39, 92);
				double sway = Math.sin(f * Math.PI / 2) * 1.5;
				int cx = 19;
				// trunk
				for (int y = 26; y < 92; y++) {
					double t = (y - 26) / 66.0;
					double half = 3.5 + t * 3.5 + (y > 84 ? (y - 84) * 1.2 : 0);
					int wob = (int) Math.round(Math.sin(y * 0.13) * 1.0);
					for (int x = (int) Math.round(cx - half) + wob; x <= (int) Math.round(cx + half) + wob; x++) {
						int col = BARK;
						if (x <= cx - half + wob + 1)
							col = BARK_LIGHT; // moonlight from the left
						else if (x >= cx + half + wob - 1)
							col = BARK_DARK;
						else if (((x + (int) Math.round(Math.sin(y * 0.3) * 1.2)) % 3) == 0)
							col = BARK_DARK; // grooves
						c.set(x, y, col);
					}
				}
				// roots
				line(c, cx - 7, 88, cx - 16, 91, BARK);
				line(c, cx + 7, 88, cx + 17, 91, BARK_DARK);
				line(c, cx - 4, 90, cx - 10, 91, BARK_DARK);
				// face: hollow eyes, brow folds, a gaping mouth (kept high: the bottom ~32px sits below ground)
				int fy = -18;
				c.rect(cx - 5, 52 + fy, 3, 4, HOLLOW);
				c.rect(cx + 1, 53 + fy, 3, 4, HOLLOW);
				c.rect(cx - 6, 51 + fy, 5, 1, BARK_LIGHT);
				c.rect(cx + 1, 52 + fy, 4, 1, BARK_LIGHT);
				c.set(cx - 4, 53 + fy, FUNGUS); // something glints in the left socket
				for (int y = 60 + fy; y < 69 + fy; y++) {
					int half = y < 62 + fy || y > 66 + fy ? 1 : 2;
					for (int x = cx - 1 - half; x <= cx - 1 + half; x++)
						c.set(x, y, HOLLOW);
				}
				c.rect(cx - 4, 59 + fy, 1, 10, BARK_DARK);
				c.rect(cx + 2, 59 + fy, 1, 10, BARK_DARK);
				// bare branches (sway grows with height)
				int[][] br = { { 19, 30, 6, 6 }, { 19, 30, 33, 3 }, { 18, 38, 2, 22 }, { 20, 36, 37, 18 }, { 16, 30, 12, 0 }, { 22, 30, 26, 0 }, { 11, 12, 3, 4 }, { 28, 13, 36, 8 } };
				for (int[] b : br) {
					double ox0 = sway * (1 - b[1] / 40.0), ox1 = sway * (1 - b[3] / 40.0);
					thick(c, b[0] + ox0, b[1], b[2] + ox1, b[3], 1.2, 0.4, BARK_DARK);
				}
				// hanging moss strands
				int[][] moss = { { 8, 7, 9 }, { 30, 6, 7 }, { 4, 21, 6 }, { 34, 19, 8 }, { 24, 3, 5 } };
				for (int[] m : moss) {
					double ox = sway * (1 - m[1] / 40.0) * 1.5;
					for (int k = 0; k < m[2]; k++)
						c.set((int) Math.round(m[0] + ox + Math.sin(k * 0.8 + f) * 0.6), m[1] + k, k % 3 == 2 ? HANG_MOSS_DARK : HANG_MOSS);
				}
				c.outline(rgb(6, 6, 6));
				c.drawInto(img, f * 39, 0);
			}
			return img;
		}

		/** Hanging Gallows: crooked leaning tree with a frayed noose. 4 sway frames of 62x54. */
		static BufferedImage gallowsTree() {
			BufferedImage img = new BufferedImage(248, 54, BufferedImage.TYPE_INT_ARGB);
			double[][] path = { { 8, 54 }, { 11, 44 }, { 17, 34 }, { 26, 25 }, { 37, 18 }, { 49, 14 }, { 60, 13 } };
			for (int f = 0; f < 4; f++) {
				Canvas c = new Canvas(62, 54);
				double sway = Math.sin(f * Math.PI / 2);
				for (int i = 0; i < path.length - 1; i++) {
					double r0 = 4 - i * 0.55, r1 = 4 - (i + 1) * 0.55;
					thick(c, path[i][0], path[i][1], path[i + 1][0], path[i + 1][1], Math.max(r0, 0.6), Math.max(r1, 0.5), BARK);
				}
				// light the upper side of the trunk
				for (int y = 1; y < 54; y++)
					for (int x = 0; x < 62; x++)
						if (c.get(x, y) == BARK && c.get(x, y - 1) == 0)
							c.set(x, y, BARK_LIGHT);
				for (int y = 0; y < 53; y++)
					for (int x = 0; x < 62; x++)
						if (c.get(x, y) == BARK && c.get(x, y + 1) == 0)
							c.set(x, y, BARK_DARK);
				// twigs
				thick(c, 27, 24, 30, 9, 1, 0.4, BARK_DARK);
				thick(c, 38, 18, 43, 7, 0.9, 0.4, BARK_DARK);
				thick(c, 18, 33, 12, 22, 0.9, 0.4, BARK_DARK);
				thick(c, 55, 13, 60, 6, 0.6, 0.3, BARK_DARK);
				// noose swinging from the long branch
				double bx = 48, by = 15, ex = 48 + sway * 2, ey = 31;
				line(c, bx, by, ex, ey, ROPE);
				line(c, bx + 1, by, ex + 1, ey, ROPE_DARK);
				for (double a = 0; a < 2 * Math.PI; a += 0.15)
					c.set((int) Math.round(ex + 0.5 + Math.cos(a) * 3), (int) Math.round(ey + 4 + Math.sin(a) * 3.5), a > Math.PI ? ROPE : ROPE_DARK);
				c.set((int) Math.round(ex), (int) Math.round(ey + 1), ROPE_DARK); // knot
				c.set((int) Math.round(ex + 1), (int) Math.round(ey + 1), ROPE_DARK);
				// hanging moss
				int[][] moss = { { 22, 30, 6 }, { 34, 21, 5 }, { 56, 15, 6 } };
				for (int[] m : moss)
					for (int k = 0; k < m[2]; k++)
						c.set((int) Math.round(m[0] + sway * 0.6 * k / m[2]), m[1] + k, k % 3 == 2 ? HANG_MOSS_DARK : HANG_MOSS);
				c.outline(rgb(6, 6, 6));
				c.drawInto(img, f * 62, 0);
			}
			return img;
		}

		static BufferedImage toImage(Canvas c) {
			BufferedImage img = new BufferedImage(c.w, c.h, BufferedImage.TYPE_INT_ARGB);
			c.drawInto(img, 0, 0);
			return img;
		}
	}

	// ================================================================ enemies (all face LEFT; the game flips them)

	static class Enemies {
		static final int OUT = rgb(8, 8, 8);
		static final int EYE_GLOW = rgb(196, 214, 140);
		static final int EMBER = rgb(200, 70, 36);

		// ------------------------------------------------ Root Horror (replaces crabby: 72x32, 9x5)

		static final int RH_BARK = rgb(58, 50, 40), RH_DARK = rgb(38, 33, 27), RH_LIGHT = rgb(80, 70, 56);
		static final int RH_MOSS = rgb(36, 52, 32), RH_SPLINTER = rgb(150, 128, 92);

		static Canvas rootHorror(int dy, double lx, double ly, double rx, double ry, int legPhase, boolean eyes, int dx) {
			Canvas c = new Canvas(72, 32);
			int cx = 37 + dx;
			// root legs
			int[] lxs = { -5, -2, 2, 5 };
			for (int i = 0; i < 4; i++) {
				int off = (i % 2 == 0 ? legPhase : -legPhase);
				line(c, cx + lxs[i], 24 + dy, cx + lxs[i] + off + (i < 2 ? -1 : 1), 28, RH_DARK);
				c.set(cx + lxs[i] + off + (i < 2 ? -2 : 2), 28, RH_DARK);
			}
			// stump body
			for (int y = 10 + dy; y <= 25 + dy; y++) {
				int yy = y - 10 - dy;
				int half = yy == 0 ? 3 : yy == 1 ? 5 : 6 + (yy > 12 ? 1 : 0);
				for (int x = cx - half; x <= cx + half; x++) {
					int col = (x + (yy / 3)) % 3 == 0 ? RH_DARK : RH_BARK;
					if (x == cx - half)
						col = RH_LIGHT;
					else if (x >= cx + half - 1)
						col = RH_DARK;
					c.set(x, y, col);
				}
			}
			// moss cap
			c.rect(cx - 3, 9 + dy, 7, 2, RH_MOSS);
			c.set(cx - 5, 11 + dy, RH_MOSS);
			c.set(cx + 4, 11 + dy, RH_MOSS);
			c.set(cx + 2, 9 + dy, FUNGUS_SPECK);
			// face on the left (front)
			c.rect(cx - 5, 14 + dy, 2, 2, OUT);
			c.rect(cx - 1, 14 + dy, 2, 2, OUT);
			if (eyes) {
				c.set(cx - 5, 14 + dy, EYE_GLOW);
				c.set(cx - 1, 14 + dy, EYE_GLOW);
			}
			c.rect(cx - 6, 19 + dy, 6, 3, OUT); // gash of a mouth
			for (int x = cx - 6; x < cx; x += 2) {
				c.set(x, 19 + dy, RH_SPLINTER);
				c.set(x + 1, 21 + dy, RH_SPLINTER);
			}
			// root arms with thorned claws
			arm(c, cx - 6, 15 + dy, lx, ly, -1);
			arm(c, cx + 6, 15 + dy, rx, ry, 1);
			return c;
		}

		static final int FUNGUS_SPECK = rgb(150, 196, 120);

		static void arm(Canvas c, double sx, double sy, double hx, double hy, int side) {
			thick(c, sx, sy, (sx + hx) / 2 + side, (sy + hy) / 2 - 1, 1.2, 0.9, RH_BARK);
			thick(c, (sx + hx) / 2 + side, (sy + hy) / 2 - 1, hx, hy, 0.9, 0.5, RH_DARK);
			double ang = Math.atan2(hy - sy, hx - sx);
			for (int k = -1; k <= 1; k++) {
				double a = ang + k * 0.6;
				line(c, hx, hy, hx + Math.cos(a) * 3, hy + Math.sin(a) * 3, RH_LIGHT);
			}
			// thorns along the forearm
			for (double t = 0.55; t < 0.95; t += 0.2) {
				double x = sx + (hx - sx) * t, y = sy + (hy - sy) * t;
				c.set((int) Math.round(x), (int) Math.round(y) - 1, RH_SPLINTER);
			}
		}

		static BufferedImage rootHorrorSheet() {
			Canvas[] idle = new Canvas[9], run = new Canvas[6], atk = new Canvas[7], hit = new Canvas[4], dead = new Canvas[5];
			for (int i = 0; i < 9; i++) {
				double s = Math.sin(i * 2 * Math.PI / 9);
				int dy = s > 0.5 ? 1 : 0;
				idle[i] = finish(rootHorror(dy, 27 - s, 24 + s, 47 + s, 24 - s, 0, i != 6, 0), 0);
			}
			for (int i = 0; i < 6; i++) {
				double s = Math.sin(i * 2 * Math.PI / 6);
				run[i] = finish(rootHorror(i % 3 == 1 ? -1 : 0, 27 + s * 2, 23, 47 + s * 2, 23, (int) Math.round(s * 1.5), true, -1), 0);
			}
			double[][] a = { { 28, 8, 46, 8 }, { 27, 5, 47, 5 }, { 19, 13, 55, 13 }, { 5, 18, 69, 18 }, { 8, 21, 66, 21 }, { 20, 21, 54, 21 }, { 27, 23, 47, 23 } };
			for (int i = 0; i < 7; i++)
				atk[i] = finish(rootHorror(i < 2 ? -1 : 0, a[i][0], a[i][1], a[i][2], a[i][3], 0, true, 0), 0);
			for (int i = 0; i < 4; i++)
				hit[i] = finish(rootHorror(0, 29, 20, 49, 20, 0, i > 1, i < 2 ? 2 : 1), i == 0 ? 1 : i < 3 ? 2 : 0);
			double[] sq = { 0.85, 0.65, 0.5, 0.38, 0.3 };
			for (int i = 0; i < 5; i++) {
				Canvas body = rootHorror(0, 26, 26, 48, 26, 0, false, 0);
				Canvas s = squash(body, sq[i], 28);
				s.outline(OUT);
				dead[i] = s;
			}
			return sheet(new Canvas[][] { idle, run, atk, hit, dead }, 72, 32, 9);
		}

		static Canvas finish(Canvas c, int flash) {
			c.outline(OUT);
			flash(c, flash);
			return c;
		}

		// ------------------------------------------------ Wicker Wretch (replaces pinkstar: 34x30, 8x5)

		static final int STRAW = rgb(118, 98, 62), STRAW_DARK = rgb(84, 68, 42), STRAW_LIGHT = rgb(150, 128, 84);
		static final int TWINE = rgb(98, 26, 24);

		static int weave(int x, int y) {
			if (((x + y) & 3) == 0)
				return STRAW_DARK;
			if (((x - y) & 3) == 0)
				return STRAW_LIGHT;
			return STRAW;
		}

		static Canvas wicker(int dx, int dy, int stride, int armRaise, boolean eyes) {
			Canvas c = new Canvas(34, 30);
			int cx = 18 + dx;
			// stick legs
			line(c, cx - 2, 21 + dy, cx - 2 - stride, 28, STRAW_DARK);
			line(c, cx + 2, 21 + dy, cx + 2 + stride, 28, STRAW_DARK);
			c.set(cx - 3 - stride, 28, STRAW_DARK);
			c.set(cx + 1 + stride, 28, STRAW_DARK);
			// woven body
			for (int y = 12 + dy; y <= 22 + dy; y++) {
				int yy = y - 12 - dy;
				int half = yy < 2 ? 3 : yy > 8 ? 3 : 4;
				for (int x = cx - half; x <= cx + half; x++)
					c.set(x, y, weave(x, y));
			}
			c.rect(cx - 4, 19 + dy, 9, 1, TWINE); // binding
			// stick arms with twig fingers
			int ay = 20 + dy - armRaise;
			line(c, cx - 4, 13 + dy, cx - 8, ay, STRAW_DARK);
			line(c, cx + 4, 13 + dy, cx + 7, ay, STRAW_DARK);
			line(c, cx - 8, ay, cx - 10, ay + 1, STRAW_LIGHT);
			line(c, cx - 8, ay, cx - 9, ay + 2, STRAW_LIGHT);
			// woven head with ember eyes
			disc(c, cx - 1, 8 + dy, 4.2, STRAW);
			for (int y = 4 + dy; y <= 12 + dy; y++)
				for (int x = cx - 5; x <= cx + 3; x++)
					if (c.get(x, y) == STRAW)
						c.set(x, y, weave(x, y));
			c.rect(cx - 4, 7 + dy, 1, 2, OUT);
			c.rect(cx - 2, 7 + dy, 1, 2, OUT);
			if (eyes) {
				c.set(cx - 4, 7 + dy, EMBER);
				c.set(cx - 2, 7 + dy, EMBER);
			}
			c.set(cx - 3, 10 + dy, OUT);
			c.rect(cx - 3, 12 + dy, 5, 1, TWINE); // neck binding
			// twig antlers
			line(c, cx - 3, 4 + dy, cx - 6, dy, STRAW_DARK);
			line(c, cx - 5, 1 + dy, cx - 7, 2 + dy, STRAW_DARK);
			line(c, cx + 1, 4 + dy, cx + 4, dy, STRAW_DARK);
			line(c, cx + 3, 1 + dy, cx + 5, 2 + dy, STRAW_DARK);
			return c;
		}

		/** Curled into a rolling wicker ball; the weave and antlers rotate with angle. */
		static Canvas wickerBall(double angleDeg, int dx) {
			Canvas c = new Canvas(34, 30);
			double cx = 17 + dx, cy = 19, r = 9;
			double a = Math.toRadians(angleDeg), cos = Math.cos(a), sin = Math.sin(a);
			for (int y = 0; y < 30; y++)
				for (int x = 0; x < 34; x++) {
					double dxp = x - cx, dyp = y - cy;
					if (dxp * dxp + dyp * dyp > r * r)
						continue;
					int u = (int) Math.floor(dxp * cos + dyp * sin + 20), v = (int) Math.floor(-dxp * sin + dyp * cos + 20);
					int col = weave(u, v);
					if (Math.abs(v - 20) < 1)
						col = TWINE;
					c.set(x, y, col);
				}
			for (int k = 0; k < 2; k++) { // antlers sticking out, spinning round
				double t = a + k * Math.PI;
				line(c, cx + Math.cos(t) * r, cy + Math.sin(t) * r, cx + Math.cos(t + 0.3) * (r + 4), cy + Math.sin(t + 0.3) * (r + 4), STRAW_DARK);
			}
			c.set((int) Math.round(cx - Math.cos(a) * 3), (int) Math.round(cy - Math.sin(a) * 3), EMBER);
			return c;
		}

		static BufferedImage wickerSheet() {
			Canvas[] idle = new Canvas[8], run = new Canvas[6], atk = new Canvas[7], hit = new Canvas[4], dead = new Canvas[5];
			for (int i = 0; i < 8; i++)
				idle[i] = finish(wicker(i % 4 < 2 ? 0 : 1, i % 4 == 1 ? 1 : 0, 1, i % 2, i != 5), 0);
			int[] st = { 3, 1, -1, -3, -1, 1 };
			for (int i = 0; i < 6; i++)
				run[i] = finish(wicker(-1, i % 3 == 0 ? 0 : -1, st[i], 2, true), 0);
			atk[0] = finish(wicker(0, 3, 2, 4, true), 0);
			for (int i = 1; i < 7; i++)
				atk[i] = finish(wickerBall(-i * 50, 0), 0); // rolls towards the left
			for (int i = 0; i < 4; i++)
				hit[i] = finish(wicker(i < 2 ? 2 : 1, 0, 1, 0, i > 1), i == 0 ? 1 : i < 3 ? 2 : 0);
			double[] ang = { 20, 50, 80 };
			for (int i = 0; i < 3; i++) {
				Canvas f = rotate(wicker(0, 0, 1, 0, false), ang[i], 18, 28, 28);
				f.outline(OUT);
				dead[i] = f;
			}
			for (int i = 3; i < 5; i++) { // collapsed into a heap of sticks
				Canvas c = new Canvas(34, 30);
				for (int k = 0; k < 9; k++) {
					double x = 6 + k * 2.6, y = 27 - (k % 3) - (i == 3 ? 1 : 0);
					line(c, x, y, x + 5 - (k % 2) * 3, y - 2 + (k % 2) * 3, k % 3 == 0 ? STRAW_LIGHT : STRAW_DARK);
				}
				disc(c, 26, 25, 3.2, STRAW);
				c.set(25, 25, OUT);
				c.rect(9, 26, 7, 1, TWINE);
				c.outline(OUT);
				dead[i] = c;
			}
			return sheet(new Canvas[][] { idle, run, atk, hit, dead }, 34, 30, 8);
		}

		// ------------------------------------------------ Mire Lurker (replaces shark: 34x30, 8x5)

		static final int SKIN = rgb(104, 112, 96), SKIN_DARK = rgb(76, 84, 70), SKIN_LIGHT = rgb(132, 140, 122);
		static final int WET_HAIR = rgb(20, 24, 20), RAGS = rgb(44, 46, 34);
		static final int MAW = rgb(70, 12, 14), TEETH = rgb(206, 200, 178), DRIP = rgb(58, 70, 64);

		static Canvas lurker(int dx, int dy, int stride, int jaw, double armX, double armY, int hairSway, boolean eye) {
			Canvas c = new Canvas(34, 30);
			int cx = 17 + dx;
			// crooked legs
			thick(c, cx + 3, 21 + dy, cx + 1 - stride, 25, 1.1, 0.9, SKIN_DARK);
			thick(c, cx + 1 - stride, 25, cx + 2 - stride, 28, 0.9, 0.8, SKIN_DARK);
			thick(c, cx + 5, 21 + dy, cx + 7 + stride, 25, 1.1, 0.9, SKIN);
			thick(c, cx + 7 + stride, 25, cx + 6 + stride, 28, 0.9, 0.8, SKIN);
			// hunched torso, hips to shoulders, leaning forward (left)
			thick(c, cx + 5, 20 + dy, cx, 12 + dy, 3.6, 3.2, SKIN);
			for (int i = 0; i < 3; i++) // ribs
				line(c, cx + 1 + i * 1.4, 13 + dy + i * 2, cx + 4 + i * 1.4, 14 + dy + i * 2, SKIN_DARK);
			c.rect(cx + 1, 19 + dy, 8, 3, RAGS); // rotten rags
			for (int x = cx + 1; x < cx + 9; x += 2)
				c.set(x, 22 + dy + (x % 4 == 0 ? 1 : 0), RAGS);
			// long arm reaching forward
			thick(c, cx - 1, 13 + dy, (cx - 1 + armX) / 2, (13 + dy + armY) / 2 + 2, 1.0, 0.9, SKIN_LIGHT);
			thick(c, (cx - 1 + armX) / 2, (13 + dy + armY) / 2 + 2, armX, armY, 0.9, 0.7, SKIN_LIGHT);
			line(c, armX, armY, armX - 2, armY + 1, SKIN_DARK);
			line(c, armX, armY, armX - 1, armY + 2, SKIN_DARK);
			// head thrust forward
			int hx = cx - 5, hy = 9 + dy;
			disc(c, hx, hy, 3.6, SKIN);
			c.set(hx - 4, hy + 1, SKIN); // nose ridge
			// jaw: closed slit or gaping maw with teeth
			if (jaw == 0) {
				line(c, hx - 3, hy + 3, hx + 1, hy + 3, MAW);
			} else {
				c.rect(hx - 4, hy + 2, 5, 1 + jaw, MAW);
				for (int x = hx - 4; x <= hx; x += 2) {
					c.set(x, hy + 2, TEETH);
					c.set(x + 1, hy + 2 + jaw, TEETH);
				}
				c.rect(hx - 4, hy + 3 + jaw, 5, 1, SKIN_DARK); // lower jaw
			}
			// one pale eye through the hair
			if (eye)
				c.set(hx - 2, hy - 1, rgb(224, 228, 212));
			// lank wet hair hanging over the face
			for (int x = hx - 3; x <= hx + 4; x++) {
				if ((x & 1) == 0 && x != hx - 2) {
					int len = 4 + ((x * 7) & 3);
					line(c, x, hy - 3, x + (hairSway > 0 ? -1 : 0), hy - 3 + len, WET_HAIR);
				}
				c.set(x, hy - 3, WET_HAIR);
				c.set(x, hy - 4, x > hx - 2 ? WET_HAIR : 0);
			}
			c.set(hx - 3, hy + 5 + (jaw > 0 ? jaw : 0), DRIP); // dripping
			return c;
		}

		static BufferedImage lurkerSheet() {
			Canvas[] idle = new Canvas[8], run = new Canvas[6], atk = new Canvas[8], hit = new Canvas[4], dead = new Canvas[5];
			for (int i = 0; i < 8; i++) {
				int b = (i % 4 == 1 || i % 4 == 2) ? 1 : 0;
				idle[i] = finish(lurker(0, b, 0, 0, 7 - (i % 2), 22 + b, i % 2, i != 4), 0);
			}
			int[] st = { 2, 1, -1, -2, -1, 1 };
			for (int i = 0; i < 6; i++)
				run[i] = finish(lurker(-1, i % 3 == 0 ? 0 : -1, st[i], 0, 6 + st[i], 20, 1, true), 0);
			int[][] a = { // dx, dy, jaw, armX (absolute), armY: rear back, gape, lunge and bite, recover
					{ 2, -1, 0, 12, 16 }, { 2, -2, 1, 11, 14 }, { 0, -1, 2, 7, 13 }, { -5, 0, 4, 2, 12 },
					{ -6, 0, 4, 1, 14 }, { -4, 0, 1, 5, 18 }, { -1, 0, 0, 9, 21 }, { 0, 0, 0, 10, 22 } };
			for (int i = 0; i < 8; i++)
				atk[i] = finish(lurker(a[i][0], a[i][1], 0, a[i][2], a[i][3], a[i][4], 1, true), 0);
			for (int i = 0; i < 4; i++)
				hit[i] = finish(lurker(i < 2 ? 2 : 1, 0, 0, 1, 9, 22, 0, i > 1), i == 0 ? 1 : i < 3 ? 2 : 0);
			double[] ang = { 15, 45, 75, 90, 90 };
			for (int i = 0; i < 5; i++) {
				Canvas f = rotate(lurker(0, 0, 0, i < 2 ? 2 : 0, 6, 24, 0, false), ang[i], 20, 28, 28);
				if (i >= 3) // a black puddle spreading under the body
					for (int x = 4; x < 30; x++)
						if ((f.get(x, 28) >>> 24) == 0)
							f.set(x, 28, rgb(14, 16, 14));
				f.outline(OUT);
				dead[i] = f;
			}
			return sheet(new Canvas[][] { idle, run, atk, hit, dead }, 34, 30, 8);
		}
	}

	// ================================================================ props: wreck, tinctures, containers, traps, siege, bubbles

	static class Props {
		static final int OUT = rgb(8, 8, 8);
		static final int WOOD = rgb(66, 50, 36), WOOD_DARK = rgb(46, 35, 26), WOOD_LIGHT = rgb(88, 68, 48), WOOD_ROT = rgb(52, 50, 36);
		static final int IRON = rgb(74, 74, 76), IRON_LIGHT = rgb(110, 110, 108), RUST = rgb(104, 60, 40);
		static final int IVY = rgb(40, 62, 36), IVY_LIGHT = rgb(62, 88, 50);
		static final int BLOOD = rgb(96, 26, 24), BONE = rgb(184, 176, 150), BONE_DARK = rgb(130, 122, 102);
		static final int CLOTH = rgb(88, 84, 72), CLOTH_DARK = rgb(62, 58, 50);
		static final int EMBER = rgb(255, 150, 60), EMBER_CORE = rgb(255, 226, 150);

		// ------------------------------------------------ half-sunken wreck (replaces the pirate ship, 4 x 78x72)

		static BufferedImage wreck() {
			BufferedImage img = new BufferedImage(312, 72, BufferedImage.TYPE_INT_ARGB);
			for (int f = 0; f < 4; f++) {
				Canvas c = new Canvas(78, 72);
				// hull: stern raised on the left, bow sinking into the mire on the right
				for (int x = 4; x < 76; x++) {
					double deck = 50 + (x - 4) * 0.14;
					for (int y = (int) Math.round(deck); y < 72; y++) {
						int col = ((y - (int) deck) % 4 == 3) ? WOOD_DARK : WOOD;
						if (y == (int) Math.round(deck))
							col = WOOD_LIGHT;
						if (hash(x / 3, y / 4, 101) < 0.07)
							col = OUT; // holes in the rotten planks
						c.set(x, y, col);
					}
				}
				line(c, 4, 46, 4, 72, WOOD_DARK); // stern post
				line(c, 5, 44, 5, 50, WOOD_DARK);
				for (int x = 8; x < 74; x += 9) // weed hanging off the gunwale
					for (int k = 0; k < 3 + (x % 4); k++)
						c.set(x, (int) (52 + (x - 4) * 0.14) + k, k % 2 == 0 ? IVY : IVY_LIGHT);
				// snapped mast and crooked yard
				thick(c, 38, 56, 36, 15, 1.4, 1.1, WOOD_DARK);
				c.set(35, 14, WOOD_DARK);
				c.set(37, 13, WOOD_DARK);
				c.set(36, 12, WOOD_DARK);
				thick(c, 22, 22, 52, 26, 0.8, 0.8, WOOD_DARK);
				// torn sail hanging from the yard, flapping
				double flap = Math.sin(f * Math.PI / 2);
				for (int x = 24; x <= 50; x++) {
					double top = 23 + (x - 22) * 4 / 30.0;
					double bottom = top + 14 + 3 * Math.sin(x * 0.7 + f) + (x > 40 ? -6 : 0);
					for (int y = (int) top + 1; y < bottom; y++) {
						if (hash(x / 2, y / 2, 103) < 0.12)
							continue; // holes
						int sx = x + (int) Math.round(flap * (y - top) / 14.0);
						c.set(sx, y, (x + y) % 5 == 0 ? CLOTH_DARK : CLOTH);
					}
				}
				// rigging
				line(c, 36, 15, 8, 46, rgb(70, 60, 44));
				line(c, 37, 16, 70, 56, rgb(70, 60, 44));
				// carrion crow on the broken mast top
				c.rect(34, 9, 4, 3, rgb(14, 14, 16));
				c.set(33, 9, rgb(14, 14, 16));
				c.set(32, 10, rgb(60, 56, 40)); // beak
				c.set(38, 10 + (f % 2), rgb(14, 14, 16)); // tail twitch
				c.set(34, 9, rgb(170, 160, 120)); // eye
				// dim lantern hung on the stern
				c.rect(6, 42, 3, 1, IRON);
				c.rect(6, 43, 3, 2, f % 2 == 0 ? EMBER : rgb(200, 110, 50));
				c.set(7, 43, EMBER_CORE);
				c.outline(OUT);
				glow(c, 7, 44, 4, 0.7f + 0.3f * (f % 2));
				c.drawInto(img, f * 78, 0);
			}
			return img;
		}

		static void glow(Canvas c, int x, int y, int radius, float strength) {
			for (int j = -radius; j <= radius; j++)
				for (int i = -radius; i <= radius; i++) {
					double d = Math.sqrt(i * i + j * j);
					if (d > radius || d < 1.2)
						continue;
					int a = (int) (60 * strength * (1 - d / (radius + 0.5)));
					if (a > 3)
						c.blend(x + i, y + j, argb(a, 255, 160, 80));
				}
		}

		// ------------------------------------------------ tinctures (replace potions: row 0 power, row 1 health; 7 x 12x16)

		static BufferedImage tinctures() {
			BufferedImage img = new BufferedImage(84, 32, BufferedImage.TYPE_INT_ARGB);
			int glass = rgb(150, 160, 156);
			for (int f = 0; f < 7; f++) {
				// row 0: moonwater vial (power), tall and narrow, faintly glowing
				Canvas a = new Canvas(12, 16);
				a.rect(5, 2, 2, 1, rgb(92, 70, 48)); // cork
				a.rect(5, 3, 2, 2, glass);
				a.rect(4, 5, 4, 10, glass);
				a.rect(5, 6, 2, 8, rgb(130, 186, 198));
				a.rect(5, 10, 2, 4, rgb(90, 140, 160));
				a.set(5, 4, BLOOD); // twine at the neck
				a.set(6, 4, BLOOD);
				int gy = 6 + (f % 7);
				if (gy < 14)
					a.set(6, gy, rgb(220, 246, 246)); // glint drifting down
				a.outline(OUT);
				for (int j = -4; j <= 4; j++)
					for (int i = -3; i <= 3; i++)
						if (i * i + j * j > 4 && (a.get(5 + i, 10 + j) >>> 24) == 0)
							a.blend(5 + i, 10 + j, argb((int) (26 * (0.6 + 0.4 * Math.sin(f)) * (1 - (i * i + j * j) / 25.0)), 150, 220, 230));
				a.drawInto(img, f * 12, 0);
				// row 1: blood tincture (health), round flask
				Canvas b = new Canvas(12, 16);
				b.rect(5, 2, 2, 1, rgb(92, 70, 48));
				b.rect(5, 3, 2, 3, glass);
				disc(b, 5.5, 10.5, 4.3, glass);
				disc(b, 5.5, 10.5, 3.3, rgb(128, 20, 24));
				b.rect(3, 8, 6, 1, glass); // fill line
				b.set(4, 9, rgb(170, 40, 40));
				b.set(5, 4, rgb(70, 60, 44));
				b.set(6, 4, rgb(70, 60, 44));
				int gx = 3 + (f % 4);
				b.set(gx, 11 + (f % 2), rgb(220, 120, 110)); // glint
				b.outline(OUT);
				b.drawInto(img, f * 12, 16);
			}
			return img;
		}

		// ------------------------------------------------ containers (row 0 box -> rotting chest, row 1 barrel -> effigy cage; 8 x 40x30)

		static Canvas chest() {
			Canvas c = new Canvas(40, 30);
			for (int y = 12; y <= 29; y++)
				for (int x = 7; x <= 31; x++) {
					int col = (y - 12) % 4 == 3 ? WOOD_DARK : WOOD;
					if (y <= 13)
						col = WOOD_LIGHT; // lid top
					if (hash(x, y, 107) < 0.05)
						col = WOOD_ROT;
					c.set(x, y, col);
				}
			c.set(7, 12, 0);
			c.set(31, 12, 0); // rounded lid corners
			c.rect(7, 17, 25, 1, IRON); // lid seam band
			for (int y = 12; y <= 29; y++) { // iron straps
				c.set(10, y, y % 5 == 0 ? RUST : IRON);
				c.set(28, y, y % 6 == 0 ? RUST : IRON);
			}
			c.rect(18, 17, 3, 4, IRON_LIGHT); // lock plate
			c.set(19, 19, OUT);
			c.rect(12, 21, 4, 1, BLOOD); // old smear
			c.set(14, 22, BLOOD);
			c.rect(20, 11, 6, 2, IVY); // moss creeping on the lid
			c.set(22, 10, IVY_LIGHT);
			return c;
		}

		static Canvas effigyCage() {
			Canvas c = new Canvas(40, 30);
			int cx = 19;
			for (int y = 5; y <= 29; y++) {
				double t = (y - 17) / 12.5;
				int half = (int) Math.round(11 * Math.sqrt(Math.max(0, 1 - t * t * 0.7)));
				for (int x = cx - half; x <= cx + half; x++) {
					boolean gap = ((x + y) % 4 == 0) && ((x - y) % 3 == 0);
					c.set(x, y, gap ? OUT : Enemies.weave(x, y));
				}
			}
			// skull seen through the weave
			disc(c, cx, 15, 3.4, BONE);
			c.rect(cx - 2, 18, 5, 2, BONE); // jaw
			c.rect(cx - 2, 14, 2, 2, OUT); // sockets
			c.rect(cx + 1, 14, 2, 2, OUT);
			c.set(cx, 17, OUT); // nose
			c.set(cx - 1, 19, OUT); // gaps between the teeth
			c.set(cx + 1, 19, OUT);
			c.set(cx - 3, 13, BONE_DARK);
			c.rect(cx - 8, 10, 17, 1, Enemies.TWINE);
			c.rect(cx - 9, 24, 19, 1, Enemies.TWINE);
			// antler twigs on top
			line(c, cx - 3, 5, cx - 6, 1, Enemies.STRAW_DARK);
			line(c, cx + 3, 5, cx + 6, 1, Enemies.STRAW_DARK);
			return c;
		}

		/** 8 frames: rest, rest, shudder, then splinters burst outwards and fall to the ground. */
		static Canvas[] shatterFrames(Canvas intact) {
			Canvas[] out = new Canvas[8];
			out[0] = finish(intact, 0);
			out[1] = finish(intact, 0);
			out[2] = finish(intact, 1);
			double[] t = { 0.25, 0.5, 0.75, 0.95, 1.1 };
			for (int k = 0; k < 5; k++) {
				Canvas c = new Canvas(40, 30);
				for (int by = 0; by < 30; by += 4)
					for (int bx = 0; bx < 40; bx += 4) {
						double vx = (bx - 19) * 0.55 + (hash(bx, by, 109) - 0.5) * 6;
						double vy = -8 - hash(bx, by, 113) * 6;
						int ox = (int) Math.round(vx * t[k]), oy = (int) Math.round(vy * t[k] + 22 * t[k] * t[k]);
						boolean keep = hash(bx, by, 127) > 0.25 + k * 0.1; // fewer pieces as they scatter
						for (int y = by; y < by + 4; y++)
							for (int x = bx; x < bx + 4; x++) {
								int col = intact.get(x, y);
								if ((col >>> 24) == 0 || !keep)
									continue;
								int ny = Math.min(y + oy, 29 - (3 - (y - by))); // pieces settle on the ground
								c.set(x + ox, ny, col);
							}
					}
				c.outline(OUT);
				out[3 + k] = c;
			}
			return out;
		}

		static Canvas finish(Canvas src, int nudge) {
			Canvas c = new Canvas(src.w, src.h);
			for (int y = 0; y < src.h; y++)
				for (int x = 0; x < src.w; x++)
					c.set(x + nudge, y, src.get(x, y));
			c.outline(OUT);
			return c;
		}

		static BufferedImage containers() {
			return sheet(new Canvas[][] { shatterFrames(chest()), shatterFrames(effigyCage()) }, 40, 30, 8);
		}

		// ------------------------------------------------ sharpened stakes (replaces spike trap, 32x32, art in the lower half)

		static BufferedImage stakes() {
			Canvas c = new Canvas(32, 32);
			int[][] s = { { 3, 21, -1 }, { 9, 17, 0 }, { 15, 19, 1 }, { 21, 16, 0 }, { 27, 20, 1 } }; // x, tip y, lean
			for (int x = 0; x < 32; x++) // packed earth at the base
				for (int y = 29; y < 32; y++)
					c.set(x, y, hash(x, y, 131) < 0.3 ? rgb(34, 28, 22) : rgb(24, 20, 16));
			for (int i = 0; i < s.length; i++) {
				int x = s[i][0], tip = s[i][1], lean = s[i][2];
				for (int y = tip; y < 30; y++) {
					int ox = (int) Math.round(lean * (30 - y) / 10.0);
					int w = y < tip + 2 ? 0 : 1;
					for (int k = -w; k <= w; k++)
						c.set(x + ox + k, y, k < 0 ? WOOD_LIGHT : k > 0 ? WOOD_DARK : WOOD);
				}
				int ox = (int) Math.round(lean * (30 - tip) / 10.0);
				c.set(x + ox, tip, BONE_DARK); // pale whittled point
				if (i == 1 || i == 3) { // dried blood running down
					c.set(x + ox, tip + 1, BLOOD);
					c.set(x + ox, tip + 2, BLOOD);
					c.set(x + ox - 1, tip + 3, BLOOD);
				}
			}
			c.outline(OUT);
			BufferedImage img = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
			c.drawInto(img, 0, 0);
			return img;
		}

		// ------------------------------------------------ broken ballista (replaces cannon, faces left; 7 x 40x26, fires on frame 4)

		static Canvas ballista(int stringX, boolean loaded, double armFlex, boolean puff) {
			Canvas c = new Canvas(40, 26);
			// sled base and a cracked wheel
			thick(c, 8, 22, 34, 22, 1.4, 1.4, WOOD_DARK);
			for (double a = 0; a < 2 * Math.PI; a += 0.12)
				c.set((int) Math.round(30 + Math.cos(a) * 3.5), (int) Math.round(22 + Math.sin(a) * 3.5), WOOD);
			line(c, 30, 19, 30, 25, WOOD_DARK);
			line(c, 27, 22, 33, 22, WOOD_DARK);
			c.set(32, 20, OUT); // crack
			// trestle legs and stock
			line(c, 14, 21, 18, 14, WOOD);
			line(c, 26, 21, 22, 14, WOOD);
			thick(c, 8, 13, 35, 14, 1.2, 1.4, WOOD);
			line(c, 8, 12, 35, 13, WOOD_LIGHT);
			// bow arms at the front (left), flexing back as it winds
			double tipBack = armFlex * 3;
			thick(c, 11, 13, 13 + tipBack, 3, 1.1, 0.6, WOOD_DARK);
			thick(c, 11, 14, 13 + tipBack, 24, 1.1, 0.6, WOOD_DARK);
			c.rect(10, 12, 3, 4, IRON);
			// bowstring to the nut
			line(c, 13 + tipBack, 3, stringX, 13, rgb(150, 140, 118));
			line(c, 13 + tipBack, 24, stringX, 14, rgb(150, 140, 118));
			if (loaded) { // pitch-stone sitting in the trough
				disc(c, stringX - 3, 11, 2.2, rgb(40, 38, 36));
				c.set(stringX - 3, 9, EMBER);
			}
			// winch at the back
			disc(c, 34, 13, 2, IRON);
			c.set(34, 13, IRON_LIGHT);
			// ivy choking it
			for (int x = 9; x < 34; x += 3)
				c.set(x, 21 + (x % 2), (x % 6 == 0) ? IVY_LIGHT : IVY);
			c.set(16, 15, IVY);
			c.set(22, 16, IVY_LIGHT);
			c.set(25, 15, IVY);
			if (puff) { // splinters and dust as it looses
				for (int i = 0; i < 9; i++)
					c.set(2 + (int) (hash(i, 0, 137) * 8), 6 + (int) (hash(i, 1, 139) * 14), i % 3 == 0 ? EMBER : rgb(120, 114, 100));
			}
			c.outline(OUT);
			return c;
		}

		static BufferedImage ballistaSheet() {
			Canvas[] f = { ballista(24, true, 0, false), ballista(26, true, 0.3, false), ballista(28, true, 0.6, false), ballista(30, true, 1.0, false),
					ballista(13, false, -0.3, true), ballista(16, false, 0, false), ballista(21, true, 0, false) };
			return sheet(new Canvas[][] { f }, 40, 26, 7);
		}

		/** Burning pitch-stone (the projectile is never flipped, so it reads both ways). */
		static BufferedImage pitchStone() {
			Canvas c = new Canvas(15, 15);
			disc(c, 7, 8, 5.2, rgb(42, 40, 38));
			disc(c, 6, 7, 3, rgb(60, 58, 54));
			c.set(5, 6, rgb(84, 80, 74));
			for (int i = 0; i < 6; i++)
				c.set(4 + i * 2 % 8, 3 + (i % 3), i % 2 == 0 ? EMBER : rgb(220, 90, 40));
			c.set(7, 2, EMBER_CORE);
			c.set(8, 3, EMBER_CORE);
			c.outline(OUT);
			BufferedImage img = new BufferedImage(15, 15, BufferedImage.TYPE_INT_ARGB);
			c.drawInto(img, 0, 0);
			return img;
		}

		// ------------------------------------------------ alert bubbles (? and !), 5 x 14x12, pop in and out

		static BufferedImage bubbles(boolean question) {
			Canvas full = new Canvas(14, 12);
			int parch = rgb(182, 172, 144), ink = rgb(118, 22, 20);
			for (int y = 1; y <= 8; y++)
				for (int x = 2; x <= 11; x++)
					if (!((x == 2 || x == 11) && (y == 1 || y == 8)))
						full.set(x, y, parch);
			full.set(3, 9, parch);
			full.set(2, 10, parch); // tail
			if (question) {
				full.rect(5, 2, 4, 1, ink);
				full.set(8, 3, ink);
				full.set(7, 4, ink);
				full.set(6, 5, ink);
				full.set(6, 7, ink);
			} else {
				full.rect(6, 2, 2, 4, ink);
				full.rect(6, 7, 2, 1, ink);
			}
			full.outline(rgb(30, 20, 16));
			double[] scale = { 0.5, 1.0, 0.85, 1.0, 0.5 };
			BufferedImage img = new BufferedImage(70, 12, BufferedImage.TYPE_INT_ARGB);
			for (int f = 0; f < 5; f++) {
				Canvas c = new Canvas(14, 12);
				for (int y = 0; y < 12; y++)
					for (int x = 0; x < 14; x++) {
						int sx = (int) Math.round(6.5 + (x - 6.5) / scale[f]), sy = (int) Math.round(10 + (y - 10) / scale[f]);
						c.set(x, y, full.get(sx, sy));
					}
				c.drawInto(img, f * 14, 0);
			}
			return img;
		}
	}

	// ================================================================ UI: font, panels, buttons, HUD, menu backdrop

	static class UI {
		// gothic reliquary palette: blackened iron, tarnished bronze, bone, old blood
		static final int OUT = rgb(7, 6, 6);
		static final int IRON_D = rgb(24, 24, 27), IRON = rgb(46, 46, 50), IRON_L = rgb(72, 71, 74);
		static final int BRONZE_D = rgb(70, 52, 32), BRONZE = rgb(118, 92, 56), BRONZE_L = rgb(164, 132, 84), BRONZE_H = rgb(214, 180, 118);
		static final int BONE = rgb(228, 218, 190), BONE_M = rgb(176, 164, 134), BONE_D = rgb(140, 130, 106), BONE_DD = rgb(94, 86, 72);
		static final int BLOOD = rgb(150, 26, 22), BLOOD_L = rgb(206, 54, 42), BLOOD_D = rgb(84, 14, 12);
		static final int PANEL = rgb(22, 19, 18);

		interface Shape2 { boolean in(double x, double y); }
		interface Px { int at(int x, int y, int d); }

		static int withA(int col, int a) { return (clamp(a) << 24) | (col & 0xFFFFFF); }

		static int lerp(int a, int b, double t) { return PlayerArt.lerp(a, b, (float) Math.max(0, Math.min(1, t))); }

		static double vnoise(double x, double y, int seed) {
			int xi = (int) Math.floor(x), yi = (int) Math.floor(y);
			double fx = x - xi, fy = y - yi;
			fx = fx * fx * (3 - 2 * fx);
			fy = fy * fy * (3 - 2 * fy);
			double a = hash(xi, yi, seed), b = hash(xi + 1, yi, seed), c = hash(xi, yi + 1, seed), d = hash(xi + 1, yi + 1, seed);
			return a + (b - a) * fx + (c - a) * fy + (a - b - c + d) * fx * fy;
		}

		static double fbm(double x, double y, int seed) {
			return 0.6 * vnoise(x, y, seed) + 0.3 * vnoise(x * 2.1, y * 2.1, seed + 7) + 0.1 * vnoise(x * 4.3, y * 4.3, seed + 13);
		}

		static BufferedImage img(Canvas c) {
			BufferedImage i = new BufferedImage(c.w, c.h, BufferedImage.TYPE_INT_ARGB);
			c.drawInto(i, 0, 0);
			return i;
		}

		static void put(Canvas dst, Canvas src, int ox, int oy) {
			for (int y = 0; y < src.h; y++)
				for (int x = 0; x < src.w; x++) {
					int p = src.p[y * src.w + x];
					if ((p >>> 24) != 0)
						dst.blend(ox + x, oy + y, p);
				}
		}

		// ------------------------------------------------ lettering

		static final java.util.Map<Character, String[]> FONT = new java.util.HashMap<>();
		static {
			String[][] g = {
					{ "A", " ### ", "#   #", "#   #", "#####", "#   #", "#   #", "#   #" },
					{ "B", "#### ", "#   #", "#   #", "#### ", "#   #", "#   #", "#### " },
					{ "C", " ####", "#    ", "#    ", "#    ", "#    ", "#    ", " ####" },
					{ "D", "###  ", "#  # ", "#   #", "#   #", "#   #", "#  # ", "###  " },
					{ "E", "#####", "#    ", "#    ", "#### ", "#    ", "#    ", "#####" },
					{ "F", "#####", "#    ", "#    ", "#### ", "#    ", "#    ", "#    " },
					{ "G", " ####", "#    ", "#    ", "#  ##", "#   #", "#   #", " ####" },
					{ "H", "#   #", "#   #", "#   #", "#####", "#   #", "#   #", "#   #" },
					{ "I", "#####", "  #  ", "  #  ", "  #  ", "  #  ", "  #  ", "#####" },
					{ "J", "  ###", "   # ", "   # ", "   # ", "   # ", "#  # ", " ##  " },
					{ "K", "#   #", "#  # ", "# #  ", "##   ", "# #  ", "#  # ", "#   #" },
					{ "L", "#    ", "#    ", "#    ", "#    ", "#    ", "#    ", "#####" },
					{ "M", "#   #", "## ##", "# # #", "# # #", "#   #", "#   #", "#   #" },
					{ "N", "#   #", "##  #", "# # #", "#  ##", "#   #", "#   #", "#   #" },
					{ "O", " ### ", "#   #", "#   #", "#   #", "#   #", "#   #", " ### " },
					{ "P", "#### ", "#   #", "#   #", "#### ", "#    ", "#    ", "#    " },
					{ "Q", " ### ", "#   #", "#   #", "#   #", "# # #", "#  # ", " ## #" },
					{ "R", "#### ", "#   #", "#   #", "#### ", "# #  ", "#  # ", "#   #" },
					{ "S", " ####", "#    ", "#    ", " ### ", "    #", "    #", "#### " },
					{ "T", "#####", "  #  ", "  #  ", "  #  ", "  #  ", "  #  ", "  #  " },
					{ "U", "#   #", "#   #", "#   #", "#   #", "#   #", "#   #", " ### " },
					{ "V", "#   #", "#   #", "#   #", "#   #", "#   #", " # # ", "  #  " },
					{ "W", "#   #", "#   #", "#   #", "# # #", "# # #", "## ##", "#   #" },
					{ "X", "#   #", "#   #", " # # ", "  #  ", " # # ", "#   #", "#   #" },
					{ "Y", "#   #", "#   #", " # # ", "  #  ", "  #  ", "  #  ", "  #  " },
					{ "Z", "#####", "    #", "   # ", "  #  ", " #   ", "#    ", "#####" },
					{ " ", "     ", "     ", "     ", "     ", "     ", "     ", "     " } };
			for (String[] e : g)
				FONT.put(e[0].charAt(0), java.util.Arrays.copyOfRange(e, 1, 8));
		}

		static boolean on(char ch, int gx, int gy) {
			String[] g = FONT.get(ch);
			return g != null && gx >= 0 && gy >= 0 && gx < 5 && gy < 7 && g[gy].charAt(gx) == '#';
		}

		/**
		 * Engraved-capital text mask: every glyph column is colW wide, horizontal strokes are drawn
		 * thin (thick/thin contrast), the first letter of each word is capH tall, the rest h tall.
		 */
		static boolean[][] textMask(String s, int colW, int capH, int h, int track) {
			int w = 0;
			for (int i = 0; i < s.length(); i++)
				w += (s.charAt(i) == ' ' ? 3 * colW : 5 * colW) + (i < s.length() - 1 ? track : 0);
			boolean[][] m = new boolean[w][capH];
			int x = 0;
			boolean wordStart = true;
			for (int i = 0; i < s.length(); i++) {
				char ch = s.charAt(i);
				if (ch == ' ') {
					x += 3 * colW + track;
					wordStart = true;
					continue;
				}
				int gh = wordStart ? capH : h, oy = capH - gh;
				wordStart = false;
				for (int gy = 0; gy < 7; gy++) {
					int r0 = (int) Math.round(gy * gh / 7.0), r1 = (int) Math.round((gy + 1) * gh / 7.0);
					for (int gx = 0; gx < 5; gx++) {
						if (!on(ch, gx, gy))
							continue;
						int y0 = r0, y1 = r1;
						boolean vert = on(ch, gx, gy - 1) || on(ch, gx, gy + 1);
						boolean horiz = on(ch, gx - 1, gy) || on(ch, gx + 1, gy);
						if (!vert && horiz && colW >= 2 && r1 - r0 >= 2) {
							int t = Math.max(1, (int) Math.round((r1 - r0) * 0.55));
							if (gy < 3)
								y1 = r0 + t;
							else if (gy > 3)
								y0 = r1 - t;
							else {
								y0 = (r0 + r1 - t) / 2;
								y1 = y0 + t;
							}
						}
						if (vert || !horiz) { // reach diagonal neighbours so rounded corners stay joined
							if (!on(ch, gx, gy - 1) && (vert ? on(ch, gx - 1, gy - 1) || on(ch, gx + 1, gy - 1) : isBar(ch, gx - 1, gy - 1) || isBar(ch, gx + 1, gy - 1)))
								y0 = barTop(gy - 1, gh, colW);
							if (!on(ch, gx, gy + 1) && (vert ? on(ch, gx - 1, gy + 1) || on(ch, gx + 1, gy + 1) : isBar(ch, gx - 1, gy + 1) || isBar(ch, gx + 1, gy + 1)))
								y1 = barBottom(gy + 1, gh, colW);
						}
						for (int yy = y0; yy < y1; yy++)
							for (int xx = 0; xx < colW; xx++)
								m[x + gx * colW + xx][oy + yy] = true;
					}
				}
				x += 5 * colW + track;
			}
			return m;
		}

		static boolean isBar(char ch, int gx, int gy) {
			return on(ch, gx, gy) && !on(ch, gx, gy - 1) && !on(ch, gx, gy + 1) && (on(ch, gx - 1, gy) || on(ch, gx + 1, gy));
		}

		static int barT(int r0, int r1) {
			return Math.max(1, (int) Math.round((r1 - r0) * 0.55));
		}

		static int barTop(int gy, int gh, int colW) {
			int r0 = (int) Math.round(gy * gh / 7.0), r1 = (int) Math.round((gy + 1) * gh / 7.0), t = barT(r0, r1);
			if (colW < 2 || r1 - r0 < 2 || gy < 3)
				return r0;
			return gy > 3 ? r1 - t : (r0 + r1 - t) / 2;
		}

		static int barBottom(int gy, int gh, int colW) {
			int r0 = (int) Math.round(gy * gh / 7.0), r1 = (int) Math.round((gy + 1) * gh / 7.0), t = barT(r0, r1);
			if (colW < 2 || r1 - r0 < 2 || gy > 3)
				return r1;
			return gy < 3 ? r0 + t : (r0 + r1 - t) / 2 + t;
		}

		// ------------------------------------------------ title lettering: hand-cut serif capitals, EPX-smoothed

		static final java.util.Map<Character, String[]> TITLE = new java.util.HashMap<>();
		static {
			TITLE.put('S', new String[] { "  ###### ", " ##    ##", "##      #", "##       ", " ####    ", "  ###### ", "     ####", "       ##", "#      ##", "##    ## ", " ######  " });
			TITLE.put('K', new String[] { "####  ###", " ##   ## ", " ##  ##  ", " ## ##   ", " ####    ", " #####   ", " ## ###  ", " ##  ### ", " ##   ###", " ##    ##", "####  ###" });
			TITLE.put('E', new String[] { "#########", " ##     #", " ##      ", " ##   #  ", " ######  ", " ##   #  ", " ##      ", " ##      ", " ##     #", " ##    ##", "#########" });
			TITLE.put('R', new String[] { "#######  ", " ##   ## ", " ##    ##", " ##    ##", " ##   ## ", " ######  ", " ## ##   ", " ##  ##  ", " ##   ## ", " ##    ##", "####  ###" });
			TITLE.put('Y', new String[] { "###   ###", " ##    # ", "  ##  #  ", "   ## #  ", "    ##   ", "    ##   ", "    ##   ", "    ##   ", "    ##   ", "    ##   ", "  ###### " });
		}

		static boolean[][] epx(boolean[][] m) {
			int w = m.length, h = m[0].length;
			boolean[][] o = new boolean[w * 2][h * 2];
			for (int x = 0; x < w; x++)
				for (int y = 0; y < h; y++) {
					boolean p = m[x][y], a = get(m, x, y - 1), b = get(m, x + 1, y), c = get(m, x - 1, y), d = get(m, x, y + 1);
					o[2 * x][2 * y] = (c == a && c != d && a != b) ? a : p;
					o[2 * x + 1][2 * y] = (a == b && a != c && b != d) ? b : p;
					o[2 * x][2 * y + 1] = (d == c && d != b && c != a) ? c : p;
					o[2 * x + 1][2 * y + 1] = (b == d && b != a && d != c) ? d : p;
				}
			return o;
		}

		static boolean[][] titleMask(String s, int gap, boolean twice) {
			int w = s.length() * 9 + (s.length() - 1) * gap;
			boolean[][] m = new boolean[w + 2][13];
			for (int i = 0; i < s.length(); i++) {
				String[] g = TITLE.get(s.charAt(i));
				for (int y = 0; y < 11; y++)
					for (int x = 0; x < 9; x++)
						if (g[y].charAt(x) == '#')
							m[1 + i * (9 + gap) + x][1 + y] = true;
			}
			return twice ? epx(epx(m)) : epx(m);
		}

		static boolean get(boolean[][] m, int x, int y) {
			return x >= 0 && y >= 0 && x < m.length && y < m[0].length && m[x][y];
		}

		/** Paint a mask with soft glow, drop shadow, dark outline and a bevelled vertical gradient. */
		static void paintMask(Canvas c, boolean[][] mk, int ox, int oy, int top, int bot, int outline, int glow, int glowR, int shadow) {
			int mw = mk.length, mh = mk[0].length;
			if (glowR > 0 && (glow >>> 24) > 0) {
				int off = glowR * 2 + 1, pw = mw + off * 2, ph = mh + off * 2;
				float[][] a = new float[pw][ph], b = new float[pw][ph];
				for (int x = 0; x < mw; x++)
					for (int y = 0; y < mh; y++)
						if (mk[x][y])
							a[x + off][y + off] = 1;
				for (int pass = 0; pass < 2; pass++) {
					for (int y = 0; y < ph; y++)
						for (int x = 0; x < pw; x++) {
							float s = 0;
							for (int k = -glowR; k <= glowR; k++)
								if (x + k >= 0 && x + k < pw)
									s += a[x + k][y];
							b[x][y] = s / (2 * glowR + 1);
						}
					for (int y = 0; y < ph; y++)
						for (int x = 0; x < pw; x++) {
							float s = 0;
							for (int k = -glowR; k <= glowR; k++)
								if (y + k >= 0 && y + k < ph)
									s += b[x][y + k];
							a[x][y] = s / (2 * glowR + 1);
						}
				}
				int ga = glow >>> 24;
				for (int x = 0; x < pw; x++)
					for (int y = 0; y < ph; y++)
						if (a[x][y] > 0.002f)
							c.blend(ox + x - off, oy + y - off, withA(glow, (int) (ga * Math.min(1, a[x][y] * 2.4))));
			}
			if (shadow > 0)
				for (int x = 0; x < mw; x++)
					for (int y = 0; y < mh; y++)
						if (mk[x][y])
							c.blend(ox + x + (shadow > 1 ? 1 : 0), oy + y + shadow, withA(OUT, 200));
			if (outline != 0)
				for (int x = -1; x <= mw; x++)
					for (int y = -1; y <= mh; y++) {
						if (get(mk, x, y))
							continue;
						boolean near = false;
						for (int j = -1; j <= 1 && !near; j++)
							for (int i = -1; i <= 1; i++)
								if (get(mk, x + i, y + j)) {
									near = true;
									break;
								}
						if (near)
							c.set(ox + x, oy + y, outline);
					}
			for (int x = 0; x < mw; x++)
				for (int y = 0; y < mh; y++) {
					if (!mk[x][y])
						continue;
					int col = lerp(top, bot, y / (double) Math.max(1, mh - 1));
					if (!get(mk, x, y - 1))
						col = shade(col, 20);
					boolean l = !get(mk, x - 1, y), r = !get(mk, x + 1, y);
					if (l && !r)
						col = shade(col, 10);
					else if (r && !l)
						col = shade(col, -12);
					c.set(ox + x, oy + y, col);
				}
		}

		static int text(Canvas c, String s, int cx, int y, int colW, int capH, int h, int track, int top, int bot, int glow, int glowR) {
			boolean[][] m = textMask(s, colW, capH, h, track);
			int x0 = cx - m.length / 2;
			paintMask(c, m, x0, y, top, bot, OUT, glow, glowR, colW >= 2 ? 2 : 1);
			return x0;
		}

		static void title(Canvas c, String s, int cx, int y, int colW, int capH, int h) {
			text(c, s, cx, y, colW, capH, h, colW + 1, BONE, rgb(150, 136, 108), argb(60, 214, 150, 84), 5);
		}

		static void label(Canvas c, String s, int cx, int y) {
			text(c, s, cx, y, 2, 11, 9, 2, BONE_M, BONE_DD, 0, 0);
		}

		static void small(Canvas c, String s, int cx, int y, int col) {
			text(c, s, cx, y, 1, 7, 7, 2, col, shade(col, -34), 0, 0);
		}

		// ------------------------------------------------ shapes and forged frames

		static boolean[][] mask(int w, int h, Shape2 s) {
			boolean[][] m = new boolean[w][h];
			for (int x = 0; x < w; x++)
				for (int y = 0; y < h; y++)
					m[x][y] = s.in(x + 0.5, y + 0.5);
			return m;
		}

		/** Chebyshev distance of every inside pixel to the outside (1 = edge pixel). */
		static int[][] depth(boolean[][] m) {
			int w = m.length, h = m[0].length;
			int[][] d = new int[w][h];
			for (int x = 0; x < w; x++)
				for (int y = 0; y < h; y++)
					d[x][y] = m[x][y] ? 99999 : 0;
			int[][] fwd = { { -1, -1 }, { 0, -1 }, { 1, -1 }, { -1, 0 } }, bwd = { { 1, 1 }, { 0, 1 }, { -1, 1 }, { 1, 0 } };
			for (int y = 0; y < h; y++)
				for (int x = 0; x < w; x++)
					if (d[x][y] > 0)
						for (int[] n : fwd)
							d[x][y] = Math.min(d[x][y], dget(d, x + n[0], y + n[1]) + 1);
			for (int y = h - 1; y >= 0; y--)
				for (int x = w - 1; x >= 0; x--)
					if (d[x][y] > 0)
						for (int[] n : bwd)
							d[x][y] = Math.min(d[x][y], dget(d, x + n[0], y + n[1]) + 1);
			return d;
		}

		static int dget(int[][] d, int x, int y) {
			return (x < 0 || y < 0 || x >= d.length || y >= d[0].length) ? 0 : d[x][y];
		}

		/** Colour a shape as concentric forged bands (rings[k-1] at depth k, 0 = interior) lit from the top-left. */
		static void paintFrame(Canvas c, boolean[][] m, int[] rings, Px interior) {
			int w = m.length, h = m[0].length;
			int[][] d = depth(m);
			for (int y = 0; y < h; y++)
				for (int x = 0; x < w; x++) {
					if (!m[x][y])
						continue;
					int k = d[x][y];
					if (k <= rings.length && rings[k - 1] != 0) {
						int col = rings[k - 1];
						boolean lit = dget(d, x - 1, y - 1) < k || dget(d, x, y - 1) < k;
						boolean dark = dget(d, x + 1, y + 1) < k || dget(d, x, y + 1) < k;
						if (lit && !dark)
							col = shade(col, 26);
						else if (dark && !lit)
							col = shade(col, -14);
						c.set(x, y, col);
					} else
						c.set(x, y, interior.at(x, y, k));
				}
		}

		static void diamond(Canvas c, int x, int y, int r, int col, int hi) {
			for (int j = -r - 1; j <= r + 1; j++)
				for (int i = -r - 1; i <= r + 1; i++) {
					int d = Math.abs(i) + Math.abs(j);
					if (d == r + 1)
						c.set(x + i, y + j, OUT);
					else if (d <= r)
						c.set(x + i, y + j, i + j < 0 ? hi : i + j > 0 ? shade(col, -26) : col);
				}
		}

		static void stud(Canvas c, int x, int y) {
			c.set(x, y, BRONZE_L);
			c.set(x + 1, y, BRONZE);
			c.set(x, y + 1, BRONZE);
			c.set(x + 1, y + 1, BRONZE_D);
			c.set(x, y - 1, BRONZE_H);
			c.set(x + 2, y + 1, OUT);
			c.set(x + 1, y + 2, OUT);
		}

		/** Bronze line that fades out at both ends, with a gem in the middle. */
		static void divider(Canvas c, int cx, int y, int half) {
			for (int i = -half; i <= half; i++) {
				if (Math.abs(i) < 6)
					continue;
				double t = Math.abs(i) / (double) half;
				int a = (int) (255 * (1 - t * t));
				c.blend(cx + i, y + 1, withA(OUT, a));
				c.blend(cx + i, y, withA(BRONZE, a));
			}
			diamond(c, cx - 9, y, 1, BRONZE, BRONZE_H);
			diamond(c, cx + 9, y, 1, BRONZE, BRONZE_H);
			diamond(c, cx, y, 3, BLOOD, BLOOD_L);
		}

		/** Bronze corner filigree; (dx,dy) point into the panel. */
		static void flourish(Canvas c, int x, int y, int dx, int dy) {
			for (int pass = 0; pass < 2; pass++) {
				int col = pass == 0 ? OUT : BRONZE;
				int o = pass == 0 ? 1 : 0;
				for (int k = 3; k <= 22; k++) {
					c.set(x + dx * k + o, y + o, col);
					c.set(x + o, y + dy * k + o, col);
				}
				for (double a = 0; a < Math.PI * 1.6; a += 0.05) { // curls at the arm ends
					double r = 3.4 * (1 - a / (Math.PI * 2.1));
					c.set((int) Math.round(x + dx * 22 + dx * r * Math.sin(a)) + o, (int) Math.round(y + dy * 3.4 - dy * r * Math.cos(a)) + o, col);
					c.set((int) Math.round(x + dx * 3.4 - dx * r * Math.cos(a)) + o, (int) Math.round(y + dy * 22 + dy * r * Math.sin(a)) + o, col);
				}
			}
			for (int k = 8; k <= 16; k += 8) { // thorns
				c.set(x + dx * k, y - dy, BRONZE_D);
				c.set(x - dx, y + dy * k, BRONZE_D);
			}
			diamond(c, x, y, 2, BRONZE_L, BRONZE_H);
		}

		/** Thorned vine creeping over a frame, with a few blood-red berries. */
		static void vine(Canvas c, double x0, double y0, double x1, double y1, int seed, int berries) {
			double len = Math.hypot(x1 - x0, y1 - y0), ux = (x1 - x0) / len, uy = (y1 - y0) / len, nx = -uy, ny = ux;
			int n = (int) len;
			double px = x0, py = y0;
			java.util.List<double[]> pts = new java.util.ArrayList<>();
			for (int i = 1; i <= n; i++) {
				double t = i / (double) n;
				double wob = Math.sin(t * Math.PI * 3.2 + seed) * 4 + Math.sin(t * Math.PI * 9 + seed * 2) * 1.2;
				double x = x0 + (x1 - x0) * t + nx * wob, y = y0 + (y1 - y0) * t + ny * wob;
				thick(c, px + 1, py + 1, x + 1, y + 1, 1.0, 1.0, OUT);
				thick(c, px, py, x, y, 1.0, 1.0, rgb(46, 40, 30));
				c.set((int) Math.round(x), (int) Math.round(y) - 1, rgb(70, 62, 46));
				if (i % 6 == 0) {
					int side = (i / 6) % 2 == 0 ? 1 : -1;
					line(c, x, y, x + nx * side * 3.5 + ux * 1.5, y + ny * side * 3.5 + uy * 1.5, rgb(92, 80, 60));
				}
				pts.add(new double[] { x, y });
				px = x;
				py = y;
			}
			java.util.Random r = new java.util.Random(seed);
			for (int b = 0; b < berries; b++) {
				double[] p = pts.get((int) ((0.15 + r.nextDouble() * 0.75) * (pts.size() - 1)));
				double bx = p[0] + nx * (r.nextBoolean() ? 2 : -2), by = p[1] + ny * 2;
				disc(c, bx, by, 1.6, OUT);
				disc(c, bx, by, 1.0, BLOOD);
				c.set((int) Math.round(bx), (int) Math.round(by) - 1, BLOOD_L);
			}
		}

		/** Broken sword sigil set in a bronze-rimmed roundel. */
		static void emblem(Canvas c, int cx, int cy) {
			int r = 12, s = 2 * r + 3;
			Canvas e = new Canvas(s, s);
			double o = s / 2.0;
			boolean[][] mk = mask(s, s, (x, y) -> Math.hypot(x - o, y - o) <= r + 0.4);
			paintFrame(e, mk, new int[] { OUT, IRON_L, BRONZE, BRONZE_D, OUT }, (x, y, d) -> lerp(rgb(44, 34, 28), rgb(14, 12, 11), Math.hypot(x + 0.5 - o, y + 0.5 - o) / 8));
			int sx = s / 2 - 1, sy = s / 2;
			e.rect(sx, sy - 5, 3, 6, BONE_D); // upper blade
			e.rect(sx, sy - 5, 1, 6, BONE);
			e.rect(sx + 1, sy + 3, 3, 4, BONE_D); // lower shard, knocked askew
			e.rect(sx + 1, sy + 3, 1, 4, BONE);
			e.set(sx + 2, sy + 7, BONE_D);
			e.rect(sx - 4, sy - 7, 11, 2, BRONZE_L); // crossguard
			e.rect(sx - 4, sy - 7, 11, 1, BRONZE_H);
			e.rect(sx + 1, sy - 9, 1, 2, rgb(60, 42, 30)); // grip
			disc(e, sx + 1, sy - 10, 1.2, BRONZE_L); // pommel
			put(c, e, cx - s / 2, cy - s / 2);
		}

		// ------------------------------------------------ panels

		static int shoulderOf(int arch) {
			return 1 + arch;
		}

		/** Pointed-arch reliquary panel with a forged iron frame, inner bronze line and a pennant point below. */
		static Canvas panel(int w, int h, int arch, int tab, int tint, int seed) {
			int m = 1, shoulder = shoulderOf(arch), bottom = h - 1 - m - tab;
			double half = (w - 2 * m) / 2.0;
			boolean[][] mk = new boolean[w][h];
			for (int x = m; x < w - m; x++) {
				double t = Math.min(1, Math.abs(x + 0.5 - w / 2.0) / half), u = (1 + t) / 2;
				int top = (int) Math.round(shoulder - arch * Math.sqrt(Math.max(0, 1 - u * u)) / Math.sqrt(0.75));
				int edge = Math.min(x - m, w - 1 - m - x);
				if (edge < 6)
					top = Math.max(top, shoulder + (6 - edge));
				double dx = Math.abs(x + 0.5 - w / 2.0);
				int bot = bottom;
				if (dx < 28)
					bot = bottom + (int) Math.round(tab * (1 - dx / 28));
				if (edge < 6)
					bot = Math.min(bot, bottom - (6 - edge));
				for (int y = top; y <= bot; y++)
					mk[x][y] = true;
			}
			Canvas c = new Canvas(w, h);
			double lx = w / 2.0, ly = shoulder + 30;
			paintFrame(c, mk, new int[] { OUT, IRON, IRON_L, IRON, IRON_D, OUT, 0, 0, BRONZE_D, 0 }, (x, y, d) -> {
				double g = fbm(x / 9.0, y / 4.0, seed) - 0.5;
				double dist = Math.hypot((x - lx) / (w * 0.7), (y - ly) / (h * 0.6));
				double light = Math.max(0, 1 - dist);
				int col = shade(tint, (int) Math.round(g * 9 + light * light * 18 - Math.max(0, 26 - d) * 0.45));
				if (hash(x, y, seed) < 0.012)
					col = shade(col, -8); // pitting
				return withA(col, 244);
			});
			// rivets along the frame
			for (int y = shoulder + 28; y < bottom - 20; y += 44) {
				stud(c, m + 2, y);
				stud(c, w - 1 - m - 3, y);
			}
			for (int x = m + 24; x < w / 2 - 34; x += 40) {
				stud(c, x, bottom - 3);
				stud(c, w - 1 - x - 1, bottom - 3);
			}
			int in = 11;
			flourish(c, m + in, shoulder + in, 1, 1);
			flourish(c, w - 1 - m - in, shoulder + in, -1, 1);
			flourish(c, m + in, bottom - in, 1, -1);
			flourish(c, w - 1 - m - in, bottom - in, -1, -1);
			diamond(c, w / 2, h - 1 - m - 5, 2, BRONZE_L, BRONZE_H); // pennant point gem
			return c;
		}

		static BufferedImage menuPanel() { // 282x406, buttons centred at x141, y 105/175/245/315 (+56)
			Canvas c = panel(282, 406, 34, 10, PANEL, 11);
			emblem(c, 141, 18);
			title(c, "MENU", 141, 42, 3, 22, 18);
			divider(c, 141, 78, 96);
			vine(c, 3, 236, 64, 402, 3, 3);
			return img(c);
		}

		static BufferedImage pausePanel() { // 258x389: sound buttons x163 y115/161, slider x22..237 y253, urm x26/100/175 y300
			Canvas c = panel(258, 389, 34, 10, PANEL, 12);
			emblem(c, 129, 18);
			title(c, "PAUSED", 129, 40, 3, 22, 18);
			divider(c, 129, 76, 88);
			label(c, "MUSIC", 100, 131);
			label(c, "SFX", 100, 177);
			divider(c, 129, 220, 70);
			label(c, "VOLUME", 129, 232);
			vine(c, 254, 58, 196, 6, 7, 2);
			return img(c);
		}

		static BufferedImage optionsPanel() { // 282x393: sound x175 y107/153, slider x34..249 y245, urm x112 y292
			Canvas c = panel(282, 393, 34, 10, PANEL, 13);
			emblem(c, 141, 18);
			title(c, "OPTIONS", 141, 40, 3, 22, 18);
			divider(c, 141, 76, 96);
			label(c, "MUSIC", 112, 123);
			label(c, "SFX", 112, 169);
			divider(c, 141, 212, 76);
			label(c, "VOLUME", 141, 224);
			vine(c, 3, 220, 70, 389, 5, 3);
			return img(c);
		}

		static BufferedImage levelCompletePanel() { // 224x204: urm x26 / x141, y120
			Canvas c = panel(224, 204, 14, 8, PANEL, 14);
			text(c, "LEVEL COMPLETE", 112, 26, 2, 15, 12, 2, BONE, rgb(150, 136, 108), argb(60, 214, 150, 84), 5);
			divider(c, 112, 50, 72);
			small(c, "THE PATH GOES DEEPER", 112, 60, BONE_D);
			emblem(c, 112, 96);
			return img(c);
		}

		static BufferedImage deathPanel() { // 235x225: urm x36 / x141, y95
			Canvas c = panel(235, 225, 14, 8, rgb(30, 15, 14), 15);
			int[][] drips = { { 18, 12 }, { 23, 20 }, { 28, 8 }, { 206, 16 }, { 212, 9 }, { 216, 22 } };
			for (int[] d : drips) {
				int y0 = shoulderOf(14) + 6;
				c.rect(d[0], y0, 2, d[1], BLOOD_D);
				c.set(d[0], y0, BLOOD);
				disc(c, d[0] + 0.5, y0 + d[1], 1.5, BLOOD_D);
				c.set(d[0], y0 + d[1] - 1, BLOOD);
			}
			text(c, "YOU DIED", 117, 22, 3, 24, 20, 4, BLOOD_L, BLOOD_D, argb(120, 170, 24, 18), 7);
			small(c, "THE FOREST KEEPS YOU", 117, 58, BONE_D);
			divider(c, 117, 74, 76);
			label(c, "REST", 64, 158);
			label(c, "RISE", 169, 158);
			skull(c, 117, 190);
			return img(c);
		}

		static BufferedImage gameCompletePanel() { // 258x258: menu buttons x59..199, y100 and y170
			Canvas c = panel(258, 258, 20, 10, PANEL, 16);
			text(c, "REDEEMED", 129, 28, 3, 22, 18, 4, BRONZE_H, BRONZE, argb(90, 230, 170, 80), 7);
			divider(c, 129, 60, 90);
			small(c, "YOUR OATH IS PAID", 129, 70, BONE_D);
			return img(c);
		}

		static void skull(Canvas c, int cx, int cy) {
			iconMask(c, cx, cy, 10, (x, y) -> {
				boolean head = Math.hypot(x, (y + 2) * 1.05) <= 7.2 || (Math.abs(x) <= 4.2 && y >= 2 && y <= 7.5);
				boolean eye = Math.hypot(Math.abs(x) - 3, y + 1) <= 1.9;
				boolean nose = y >= 2 && y <= 3.8 && Math.abs(x) <= (3.8 - y) * 0.7;
				boolean teeth = y >= 5.5 && y <= 7.5 && (Math.abs(x - 1) < 0.5 || Math.abs(x + 1) < 0.5 || Math.abs(x - 3) < 0.5 || Math.abs(x + 3) < 0.5);
				return head && !eye && !nose && !teeth;
			}, BONE_M, BONE_DD, 0);
		}

		// ------------------------------------------------ buttons

		static void fleuron(Canvas c, int x, int y, int dir, int state) {
			int col = state == 2 ? BLOOD_L : BRONZE_L, hi = state == 2 ? rgb(240, 120, 90) : BRONZE_H;
			for (int k = 5; k <= 21; k++) {
				int a = (int) (255 * (1 - (k - 5) / 18.0));
				c.blend(x + dir * k, y + 1, withA(OUT, a));
				c.blend(x + dir * k, y, withA(col, a));
			}
			c.blend(x + dir * 24, y, withA(col, 150));
			diamond(c, x, y, 3, col, hi);
		}

		static BufferedImage menuButtons() { // 420x224: rows PLAY, OPTIONS, QUIT, CREDITS; cols normal/hover/pressed
			String[] names = { "PLAY", "OPTIONS", "QUIT", "CREDITS" };
			BufferedImage img = new BufferedImage(420, 224, BufferedImage.TYPE_INT_ARGB);
			for (int r = 0; r < 4; r++)
				for (int s = 0; s < 3; s++) {
					Canvas c = new Canvas(140, 56);
					if (s == 1) // a warm smoky band behind the hovered entry
						for (int y = 0; y < 56; y++)
							for (int x = 0; x < 140; x++) {
								double dx = (x - 69.5) / 69.0, dy = (y - 27.5) / 17.0, d = dx * dx + dy * dy;
								if (d < 1)
									c.blend(x, y, argb((int) (120 * (1 - d) * (1 - d)), 46, 24, 12));
							}
					boolean[][] m = textMask(names[r], 2, 15, 12, 2);
					int x0 = 70 - m.length / 2, y0 = 20 + (s == 2 ? 1 : 0);
					int top = s == 0 ? BONE_M : s == 1 ? BONE : BLOOD_L, bot = s == 0 ? BONE_DD : s == 1 ? rgb(186, 166, 122) : BLOOD_D;
					int glow = s == 1 ? argb(120, 220, 140, 60) : s == 2 ? argb(90, 170, 30, 20) : 0;
					paintMask(c, m, x0, y0, top, bot, OUT, glow, 6, 2);
					if (s > 0) {
						int gap = s == 1 ? 9 : 6;
						fleuron(c, x0 - gap, y0 + 9, -1, s);
						fleuron(c, x0 + m.length - 1 + gap, y0 + 9, 1, s);
					}
					c.drawInto(img, s * 140, r * 56);
				}
			return img;
		}

		/** Round bronze-rimmed medallion with four compass points. */
		static Canvas medallion(int size, double r, double spike, int s) {
			double ctr = size / 2.0;
			boolean[][] mk = mask(size, size, (x, y) -> {
				double dx = Math.abs(x - ctr), dy = Math.abs(y - ctr);
				return Math.hypot(dx, dy) <= r || dx / spike + dy / (spike * 0.42) <= 1 || dy / spike + dx / (spike * 0.42) <= 1;
			});
			int bronze = s == 1 ? BRONZE_H : s == 2 ? BRONZE_D : BRONZE;
			int iron = s == 1 ? IRON_L : s == 2 ? IRON_D : IRON;
			Canvas c = new Canvas(size, size);
			paintFrame(c, mk, new int[] { OUT, iron, bronze, shade(bronze, -34), OUT }, (x, y, d) -> {
				double t = Math.hypot(x + 0.5 - ctr, y + 0.5 - ctr) / (r - 4);
				int base = lerp(s == 2 ? rgb(24, 20, 18) : rgb(42, 35, 30), rgb(12, 11, 10), t);
				if (s == 1)
					base = lerp(base, rgb(126, 72, 34), Math.max(0, 0.6 - t) * 0.9);
				return base;
			});
			return c;
		}

		static int[] iconCols(int s, boolean dim) {
			if (s == 2)
				return new int[] { BLOOD_L, BLOOD_D, 0 };
			if (dim)
				return new int[] { BONE_DD, shade(BONE_DD, -30), 0 };
			if (s == 1)
				return new int[] { BONE, rgb(190, 170, 126), argb(110, 230, 150, 70) };
			return new int[] { BONE_M, BONE_DD, 0 };
		}

		static void iconMask(Canvas c, int cx, int cy, int ext, Shape2 s, int top, int bot, int glow) {
			boolean[][] m = mask(2 * ext + 1, 2 * ext + 1, (x, y) -> s.in(x - ext - 0.5, y - ext - 0.5));
			paintMask(c, m, cx - ext, cy - ext, top, bot, OUT, glow, 4, 1);
		}

		static Shape2 icon(int kind) {
			if (kind == 0) { // play / continue: a blade-like arrowhead
				java.awt.geom.Path2D tri = new java.awt.geom.Path2D.Double();
				tri.moveTo(-5, -9);
				tri.lineTo(9, 0);
				tri.lineTo(-5, 9);
				tri.lineTo(-2, 0);
				tri.closePath();
				return tri::contains;
			}
			if (kind == 1) { // replay: ring with an arrowhead
				double a = Math.toRadians(-70), ca = Math.cos(a), sa = Math.sin(a), tx = -sa, ty = ca;
				java.awt.geom.Path2D head = new java.awt.geom.Path2D.Double();
				head.moveTo(ca * 3.5, sa * 3.5);
				head.lineTo(ca * 13, sa * 13);
				head.lineTo(ca * 8.2 + tx * 7, sa * 8.2 + ty * 7);
				head.closePath();
				return (x, y) -> {
					double d = Math.hypot(x, y), ang = Math.toDegrees(Math.atan2(y, x));
					boolean ring = d >= 6.2 && d <= 10 && !(ang > -70 && ang < -12);
					return ring || head.contains(x, y);
				};
			}
			return (x, y) -> { // home: a small keep with battlements and a door
				boolean body = Math.abs(x) <= 7.5 && y >= -4 && y <= 9;
				boolean merlons = y >= -9 && y < -4 && (Math.abs(x) <= 1.6 || (Math.abs(x) >= 4.6 && Math.abs(x) <= 7.5));
				boolean door = Math.abs(x) <= 2.4 && y >= 3 && (y >= 4.5 || Math.hypot(x, y - 4.5) <= 2.4);
				boolean slit = Math.abs(x) <= 0.6 && y >= -2 && y <= 0.5;
				return (body || merlons) && !door && !slit;
			};
		}

		static BufferedImage urmButtons() { // 168x168: rows play/next/unpause, replay, home
			BufferedImage img = new BufferedImage(168, 168, BufferedImage.TYPE_INT_ARGB);
			for (int r = 0; r < 3; r++)
				for (int s = 0; s < 3; s++) {
					Canvas c = medallion(56, 20, 27, s);
					int off = s == 2 ? 1 : 0;
					int[] col = iconCols(s, false);
					iconMask(c, 28 + off, 28 + off, 13, icon(r), col[0], col[1], col[2]);
					c.drawInto(img, s * 56, r * 56);
				}
			return img;
		}

		static boolean bell(double x, double y) {
			if (Math.hypot(x, y - 8) <= 1.9 || Math.hypot(x, y + 8.2) <= 1.5)
				return true; // clapper and crown
			if (y < -7 || y > 6)
				return false;
			double hw = y < -3 ? Math.sqrt(Math.max(0, 16 - (y + 3) * (y + 3))) : y < 4 ? 4 + (y + 3) * 0.33 : 7.2;
			return Math.abs(x) <= hw;
		}

		static BufferedImage soundButtons() { // 126x84: rows on, muted; a bell instead of a speaker
			BufferedImage img = new BufferedImage(126, 84, BufferedImage.TYPE_INT_ARGB);
			for (int r = 0; r < 2; r++)
				for (int s = 0; s < 3; s++) {
					Canvas c = medallion(42, 15.5, 20.5, s);
					int off = s == 2 ? 1 : 0, cx = 21 + off, cy = 21 + off;
					boolean muted = r == 1;
					int[] col = iconCols(s, muted && s != 2);
					iconMask(c, cx, cy, 10, (x, y) -> bell(x / 0.78, y / 0.78), col[0], col[1], col[2]);
					if (!muted)
						for (int side = -1; side <= 1; side += 2) {
							int[][] arc = { { 9, -4 }, { 10, -3 }, { 10, -2 }, { 10, -1 }, { 9, 0 } };
							for (int[] p : arc) {
								c.set(cx + side * p[0] + 1, cy + p[1] + 1, OUT);
								c.set(cx + side * p[0], cy + p[1], col[0]);
							}
						}
					else {
						thick(c, cx - 7, cy - 7, cx + 7, cy + 7, 1.8, 1.8, OUT);
						thick(c, cx - 7, cy - 7, cx + 7, cy + 7, 0.8, 0.8, s == 1 ? rgb(236, 70, 52) : BLOOD_L);
					}
					c.drawInto(img, s * 42, r * 42);
				}
			return img;
		}

		static BufferedImage volumeButtons() { // 299x44: 3 knob states (28x44), then the 215x44 track at x=84
			BufferedImage img = new BufferedImage(299, 44, BufferedImage.TYPE_INT_ARGB);
			for (int s = 0; s < 3; s++) {
				Canvas c = new Canvas(28, 44);
				boolean[][] mk = mask(28, 44, (x, y) -> Math.abs(x - 14) / 11.5 + Math.abs(y - 22) / 20.5 <= 1);
				int bronze = s == 1 ? BRONZE_H : s == 2 ? BRONZE_D : BRONZE, iron = s == 1 ? IRON_L : s == 2 ? IRON_D : IRON;
				paintFrame(c, mk, new int[] { OUT, iron, bronze, OUT }, (x, y, d) -> lerp(rgb(40, 33, 28), rgb(12, 11, 10), Math.hypot(x + 0.5 - 14, (y + 0.5 - 22) * 0.6) / 8));
				if (s == 1)
					for (int j = -7; j <= 7; j++)
						for (int i = -7; i <= 7; i++) {
							double d = Math.hypot(i, j) / 7;
							if (d < 1)
								c.blend(14 + i, 22 + j, argb((int) (110 * (1 - d) * (1 - d)), 236, 90, 50));
						}
				int gem = s == 1 ? rgb(232, 72, 50) : s == 2 ? BLOOD_D : BLOOD;
				disc(c, 14, 22, 3.2, OUT);
				disc(c, 14, 22, 2.3, gem);
				c.set(13, 21, s == 2 ? BLOOD : rgb(255, 176, 146));
				c.drawInto(img, s * 28, 0);
			}
			Canvas t = new Canvas(215, 44);
			boolean[][] tm = mask(215, 44, (x, y) -> (x >= 6 && x <= 209 && y >= 19 && y <= 25)
					|| Math.abs(x - 5.5) / 5.5 + Math.abs(y - 22) / 5.5 <= 1 || Math.abs(x - 209.5) / 5.5 + Math.abs(y - 22) / 5.5 <= 1);
			paintFrame(t, tm, new int[] { OUT, IRON, BRONZE_D }, (x, y, d) -> rgb(10, 9, 9));
			for (int x = 17; x < 205; x += 20) {
				t.set(x, 15, BRONZE);
				t.set(x, 16, BRONZE_D);
				t.set(x, 28, BRONZE);
				t.set(x, 29, BRONZE_D);
			}
			t.drawInto(img, 84, 0);
			return img;
		}

		// ------------------------------------------------ HUD: health (34,14 150x4) and power (44,34 104x2) are painted by the game

		static BufferedImage statusBar() {
			Canvas c = new Canvas(192, 58);
			double mx = 18, my = 25;
			boolean[][] mk = mask(192, 58, (x, y) -> Math.hypot(x - mx, y - my) <= 16.6
					|| (x >= 29 && x < 187 && y >= 9 && y < 23) || (x >= 187 && x < 192 && Math.abs(y - 16) <= (192 - x) * 1.2)
					|| (x >= 28 && x < 151 && y >= 29 && y < 41) || (x >= 151 && x < 157 && Math.abs(y - 35) <= (157 - x) * 1.0));
			paintFrame(c, mk, new int[] { OUT, IRON, BRONZE, IRON_D }, (x, y, d) -> rgb(18, 16, 15));
			for (int x = 60; x < 180; x += 30)
				stud(c, x, 10);
			// bar slots
			c.rect(33, 13, 152, 6, OUT);
			c.rect(34, 14, 150, 4, rgb(30, 9, 9));
			c.rect(34, 17, 150, 1, rgb(18, 5, 5));
			c.rect(43, 33, 106, 4, OUT);
			c.rect(44, 34, 104, 2, rgb(9, 13, 18));
			// medallion with the oathbreaker's helm
			Canvas m = new Canvas(36, 36);
			boolean[][] mm = mask(36, 36, (x, y) -> Math.hypot(x - 18, y - 18) <= 16.6);
			paintFrame(m, mm, new int[] { OUT, IRON_L, BRONZE_L, BRONZE_D, OUT }, (x, y, d) -> lerp(rgb(46, 36, 30), rgb(12, 11, 10), Math.hypot(x + 0.5 - 18, y + 0.5 - 15) / 13));
			put(c, m, 0, 7);
			iconMask(c, 18, 25, 11, (x, y) -> {
				boolean dome = Math.hypot(x, y + 1) <= 7.2 && y < -1;
				boolean body = Math.abs(x) <= 7.2 && y >= -1.5 && y <= 6;
				boolean chin = y > 6 && y <= 9 && Math.abs(x) <= 7.2 - (y - 6) * 1.4;
				boolean slit = y >= -0.5 && y <= 1.3 && Math.abs(x) <= 5.6;
				boolean breath = Math.abs(x) <= 0.6 && y >= 3 && y <= 7;
				return (dome || body || chin) && !slit && !breath;
			}, rgb(170, 170, 164), rgb(62, 62, 64), 0);
			for (int side = -1; side <= 1; side += 2) { // red eyes in the visor slit
				for (int j = -2; j <= 2; j++)
					for (int i = -2; i <= 2; i++)
						c.blend(18 + side * 3 + i, 25 + j, argb(Math.max(0, 70 - 25 * (Math.abs(i) + Math.abs(j))), 230, 50, 30));
				c.set(18 + side * 3, 25, rgb(255, 90, 60));
			}
			c.rect(18, 9, 1, 3, rgb(120, 30, 26)); // plume stub
			return img(c);
		}

		// ------------------------------------------------ title backdrop (832x448, also behind options and credits)

		static void fog(Canvas c, int y0, int y1, int col, int maxA, int seed) {
			for (int y = Math.max(0, y0); y < Math.min(c.h, y1); y++)
				for (int x = 0; x < c.w; x++) {
					double t = (y - y0) / (double) (y1 - y0);
					double a = Math.sin(t * Math.PI) * (0.35 + 0.8 * fbm(x / 70.0, y / 13.0, seed)) * maxA;
					c.blend(x, y, withA(col, (int) Math.min(255, a)));
				}
		}

		static void branch(Canvas c, double x, double y, double ang, double len, double w, int depth, int col, java.util.Random r) {
			double ex = x + Math.sin(ang) * len, ey = y - Math.cos(ang) * len;
			if (depth == 0 || w < 0.6) {
				line(c, x, y, ex, ey, col);
				return;
			}
			double mx = (x + ex) / 2 + (r.nextDouble() - 0.5) * len * 0.25, my = (y + ey) / 2 + (r.nextDouble() - 0.5) * len * 0.15;
			thick(c, x, y, mx, my, w / 2, w * 0.42, col);
			thick(c, mx, my, ex, ey, w * 0.42, w * 0.34, col);
			int kids = r.nextDouble() < 0.3 ? 3 : 2;
			for (int k = 0; k < kids; k++) {
				double spread = (k == 0 ? -1 : k == 1 ? 1 : 0) * (0.3 + r.nextDouble() * 0.45);
				branch(c, ex, ey, ang + spread + (r.nextDouble() - 0.5) * 0.2, len * (0.58 + r.nextDouble() * 0.22), w * 0.62, depth - 1, col, r);
			}
		}

		/** Dead tree: tapering, swaying trunk, flared roots and forked bare branches. */
		static void deadTree(Canvas c, double x, int ground, double height, double width, int col, long seed) {
			java.util.Random r = new java.util.Random(seed);
			double lean = (r.nextDouble() - 0.5) * 0.22, phase = r.nextDouble() * 6;
			double topX = x;
			for (int i = 0; i < height; i++) {
				double t = i / height, cx = x + lean * i + Math.sin(i * 0.045 + phase) * 2.5, hw = width * (1 - 0.72 * t) / 2;
				for (int k = (int) Math.floor(cx - hw); k <= (int) Math.ceil(cx + hw); k++)
					c.set(k, ground - i, col);
				topX = cx;
			}
			for (int k = 0; k < 4; k++) { // roots
				int dir = k % 2 == 0 ? -1 : 1;
				thick(c, x, ground - width * 0.6, x + dir * (width * 0.7 + r.nextDouble() * width), ground + 3, width * 0.22, 0.6, col);
			}
			int nb = 3 + r.nextInt(3);
			for (int b = 0; b < nb; b++) {
				double t = 0.35 + r.nextDouble() * 0.55;
				double bx = x + lean * height * t + Math.sin(height * t * 0.045 + phase) * 2.5, by = ground - t * height;
				double ang = (b % 2 == 0 ? -1 : 1) * (0.55 + r.nextDouble() * 0.7);
				branch(c, bx, by, ang, height * (0.22 + r.nextDouble() * 0.14) * (1.1 - t * 0.5), width * (1 - 0.72 * t) * 0.6, 4, col, r);
			}
			branch(c, topX, ground - height, lean, height * 0.18, width * 0.28, 3, col, r);
		}

		static BufferedImage menuBackdrop() {
			int w = 832, h = 448;
			Canvas c = new Canvas(w, h);
			int mx = 706, my = 92;
			for (int y = 0; y < h; y++)
				for (int x = 0; x < w; x++) {
					int base = lerp(rgb(4, 5, 7), rgb(46, 52, 52), Math.pow(y / (double) h, 1.15));
					base = lerp(base, rgb(150, 160, 152), 0.42 * Math.exp(-Math.hypot(x - mx, y - my) / 72.0));
					base = shade(base, (int) Math.round((fbm(x / 60.0, y / 22.0, 3) - 0.5) * 8));
					c.set(x, y, base);
				}
			for (int j = -30; j <= 30; j++) // the moon
				for (int i = -30; i <= 30; i++) {
					double d = Math.hypot(i, j);
					if (d > 28.5)
						continue;
					double n = fbm((i + 40) / 9.0, (j + 40) / 9.0, 41);
					double rim = Math.max(0, (-i + j) / 28.0) * 0.35;
					int col = lerp(rgb(216, 218, 202), rgb(146, 148, 136), n * 0.9 + rim);
					if (d > 27.5)
						col = lerp(col, c.get(mx + i, my + j), 0.5);
					c.set(mx + i, my + j, col);
				}
			for (int y = my - 40; y < my + 40; y++) // cloud wisps across the moon
				for (int x = mx - 140; x < mx + 140; x++) {
					double n = fbm(x / 40.0, y / 5.0, 77);
					double band = Math.exp(-Math.pow((y - (my + 8 + (x - mx) * 0.08)) / 7.0, 2)) + 0.7 * Math.exp(-Math.pow((y - (my - 16 - (x - mx) * 0.05)) / 4.0, 2));
					double a = Math.max(0, n - 0.42) * 2.4 * band;
					if (a > 0)
						c.blend(x, y, argb((int) (230 * Math.min(1, a)), 16, 18, 20));
				}
			java.util.Random r = new java.util.Random(9);
			for (int i = 0; i < 34; i++) // far trees
				deadTree(c, r.nextInt(w + 40) - 20, 356 + r.nextInt(14), 140 + r.nextInt(110), 4 + r.nextInt(4), rgb(31, 36, 36), r.nextLong());
			fog(c, 240, 390, rgb(74, 82, 80), 100, 5);
			for (int i = 0; i < 4; i++) { // standing stones
				int sx = 588 + i * 22 + (i == 2 ? 6 : 0), sw = 9 + (i * 5) % 7, sh = 26 + (i * 13) % 22, g = 384;
				for (int y = g - sh; y <= g; y++) {
					int hw = sw / 2 - (y < g - sh + 4 ? (g - sh + 4 - y) : 0);
					for (int x = sx - hw; x <= sx + hw; x++)
						c.set(x + (i == 3 ? (g - y) / 8 : 0), y, rgb(19, 21, 21));
				}
			}
			for (int i = 0; i < 16; i++) { // middle trees, keeping the moon clear
				int x = r.nextInt(w);
				if (x > 640 && x < 800)
					x -= 180;
				deadTree(c, x, 384 + r.nextInt(10), 230 + r.nextInt(150), 8 + r.nextInt(8), rgb(17, 19, 19), r.nextLong());
			}
			for (int y = my + 20; y < h; y++) // moonlight shafts
				for (int x = 0; x < w; x++) {
					double dx = x - mx, dy = y - my, d = Math.hypot(dx, dy);
					double beam = Math.pow(Math.max(0, vnoise(Math.atan2(dy, dx) * 26, 0.5, 91) - 0.45) / 0.55, 1.5);
					double a = beam * 38 * Math.exp(-d / 330.0) * Math.min(1, (d - 30) / 60.0);
					if (a > 0.5)
						c.blend(x, y, argb((int) a, 172, 184, 172));
				}
			fog(c, 320, 560, rgb(64, 72, 70), 120, 8);
			int gc = rgb(6, 7, 7);
			// near trunks framing the scene, their limbs forming a canopy
			deadTree(c, 6, 470, 520, 44, gc, 101);
			deadTree(c, 828, 470, 500, 36, gc, 202);
			java.util.Random br = new java.util.Random(4);
			branch(c, 18, 70, 1.25, 150, 9, 5, gc, br);
			branch(c, 820, 50, -1.3, 120, 8, 5, gc, br);
			// ground
			for (int x = 0; x < w; x++) {
				int g = 402 + (int) Math.round(9 * Math.sin(x * 0.009 + 1) + 4 * Math.sin(x * 0.041));
				for (int y = g; y < h; y++)
					c.set(x, y, gc);
				if (hash(x, 0, 179) < 0.45)
					line(c, x, g, x + (hash(x, 1, 181) < 0.5 ? -1 : 1), g - 2 - (int) (hash(x, 2, 191) * 7), gc);
			}
			// graves
			c.rect(598, 368, 4, 40, gc);
			c.rect(590, 376, 20, 4, gc);
			thick(c, 628, 410, 640, 372, 2, 2, gc);
			thick(c, 626, 386, 648, 392, 1.6, 1.6, gc);
			for (int y = 380; y < 410; y++)
				for (int x = 652; x < 668; x++)
					if (y > 386 || Math.hypot(x - 659.5, y - 387) <= 8)
						c.set(x, y, gc);
			// the deserter's sword, planted, with a torn banner
			int sx = 700, sg = 404;
			c.rect(sx - 1, sg - 60, 3, 62, gc);
			c.rect(sx - 9, sg - 62, 19, 3, gc);
			c.rect(sx, sg - 72, 1, 10, gc);
			disc(c, sx, sg - 74, 2.5, gc);
			for (int x = sx + 3; x < sx + 30; x++) {
				int len = 30 + (int) (8 * Math.sin(x * 0.5)) + (int) (hash(x, 4, 33) * 10) - (x - sx) / 3;
				for (int y = sg - 60; y < sg - 60 + len; y++) {
					int col = lerp(rgb(92, 22, 18), rgb(38, 10, 9), (y - (sg - 60)) / 40.0 + (x - sx) / 60.0);
					if (hash(x, y, 34) < 0.04)
						continue;
					c.set(x, y + (int) Math.round(Math.sin(y * 0.2 + x * 0.15) * 1.2), col);
				}
			}
			c.rect(sx + 3, sg - 61, 27, 1, gc);
			// gallows and gibbet cage against the moonlight
			c.rect(786, 214, 6, 196, gc);
			c.rect(690, 210, 106, 6, gc);
			thick(c, 788, 258, 748, 214, 2, 2, gc);
			line(c, 708, 216, 708, 236, gc);
			for (int y = 236; y <= 284; y++) {
				double t = (y - 236) / 48.0, hw = 9 + 4 * Math.sin(t * Math.PI);
				for (int k = -2; k <= 2; k++)
					c.set((int) Math.round(708 + k * hw / 2.2), y, gc);
			}
			for (int yy : new int[] { 236, 237, 258, 283, 284 })
				for (int x = 696; x <= 720; x++)
					if (Math.abs(x - 708) <= 9 + 4 * Math.sin((yy - 236) / 48.0 * Math.PI))
						c.set(x, yy, gc);
			for (int i = 0; i < 2; i++) { // crows on the beam
				int bx = 740 + i * 24;
				disc(c, bx, 205, 2.6, gc);
				disc(c, bx + 3, 202, 1.6, gc);
				c.set(bx + 5, 202, gc);
				line(c, bx - 2, 206, bx - 6, 208, gc);
			}
			for (int i = 0; i < 5; i++) {
				int bx = 600 + i * 33, by = 40 + (i * 23) % 50;
				line(c, bx - 5, by - 3, bx, by, rgb(10, 11, 12));
				line(c, bx, by, bx + 5, by - 3, rgb(10, 11, 12));
			}
			// fungal motes
			java.util.Random mr = new java.util.Random(31);
			for (int i = 0; i < 46; i++) {
				int x = mr.nextInt(w), y = 300 + mr.nextInt(140);
				double s = 0.6 + mr.nextDouble();
				for (int j = -4; j <= 4; j++)
					for (int k = -4; k <= 4; k++) {
						double d = Math.hypot(j, k) / (3 * s);
						if (d < 1)
							c.blend(x + k, y + j, argb((int) (70 * (1 - d) * (1 - d)), 150, 196, 120));
					}
				c.set(x, y, rgb(200, 236, 170));
			}
			// vignette
			for (int y = 0; y < h; y++)
				for (int x = 0; x < w; x++) {
					double dx = (x - w / 2.0) / (w / 2.0), dy = (y - h / 2.0) / (h / 2.0);
					double v = Math.max(0, Math.hypot(dx * 0.9, dy) - 0.6);
					if (v > 0)
						c.set(x, y, lerp(c.get(x, y), rgb(0, 0, 0), Math.min(0.75, v * 0.9)));
				}
			// the title is drawn on the same 2x2 pixel grid: built at half size, then doubled
			BufferedImage bg = img(c);
			Pixel.apply(bg, 2);
			Canvas t = new Canvas(w / 2, h / 2);
			titleBlockHalf(t, 70, 50);
			BufferedImage ti = img(t);
			Pixel.apply(ti, 1);
			for (int y = 0; y < h / 2; y++)
				for (int x = 0; x < w / 2; x++) {
					int p = ti.getRGB(x, y);
					if ((p >>> 24) != 0)
						for (int k = 0; k < 4; k++)
							bg.setRGB(2 * x + (k & 1), 2 * y + (k >> 1), p);
				}
			return bg;
		}

		static void titleBlockHalf(Canvas c, int cx, int y) {
			boolean[][] tm = titleMask("SKERRY", 1, false);
			for (int x = 0; x < tm.length; x++) { // the crack: the oath, broken
				double cy = 11 + (vnoise(x / 7.0, 0, 15) - 0.5) * 8;
				int yy = (int) Math.round(cy);
				if (yy >= 0 && yy < tm[0].length)
					tm[x][yy] = false;
			}
			int x0 = cx - tm.length / 2;
			paintMask(c, tm, x0, y, BONE, rgb(124, 114, 94), OUT, 0, 0, 1);
			int by = y + 31, bx0 = x0 + 15, bx1 = x0 + tm.length;
			boolean[][] blade = new boolean[bx1 - bx0][4];
			for (int x = 0; x < blade.length; x++) {
				int left = blade.length - 1 - x;
				blade[x][1] = true;
				blade[x][2] = left > 1;
				if (left > 6) {
					blade[x][0] = true;
					blade[x][3] = true;
				}
			}
			for (int n : new int[] { 34, 35, 74 })
				blade[n][0] = false; // notches
			paintMask(c, blade, bx0, by - 2, rgb(200, 202, 196), rgb(96, 98, 100), OUT, 0, 0, 1);
			for (int x = bx0 + 2; x < bx1 - 8; x++)
				if (hash(x, by, 61) < 0.1)
					c.set(x, by + 1, rgb(104, 58, 34)); // rust
			boolean[][] guard = mask(5, 12, (x, yy) -> Math.abs(x - 2.5) <= 1.1 || (Math.abs(yy - 6) <= 1.1 && Math.abs(x - 2.5) <= 2.5));
			paintMask(c, guard, bx0 - 5, by - 6, BRONZE_H, BRONZE_D, OUT, 0, 0, 1);
			c.rect(bx0 - 13, by - 1, 8, 2, rgb(52, 36, 28)); // grip
			c.rect(bx0 - 13, by - 2, 8, 1, OUT);
			c.rect(bx0 - 13, by + 1, 8, 1, OUT);
			disc(c, bx0 - 15, by, 2.2, OUT);
			disc(c, bx0 - 15, by, 1.4, BRONZE);
			int sx0 = text(c, "AN OATH BROKEN", cx, by + 9, 1, 7, 7, 2, BONE_D, BONE_DD, 0, 0);
			diamond(c, sx0 - 6, by + 12, 1, BLOOD, BLOOD_L);
			diamond(c, 2 * cx - sx0 + 5, by + 12, 1, BLOOD, BLOOD_L);
		}

		/** "SKERRY" split by a crack, a notched sword beneath it, then the subtitle. */
		static void titleBlock(Canvas c, int cx, int y) {
			boolean[][] tm = titleMask("SKERRY", 1, true);
			for (int x = 0; x < tm.length; x++) {
				double cy = 22 + (vnoise(x / 14.0, 0, 15) - 0.5) * 16 + (hash(x / 3, 1, 16) - 0.5) * 3;
				for (int yy = 0; yy < tm[0].length; yy++)
					if (Math.abs(yy - cy) < 1.0)
						tm[x][yy] = false;
			}
			int x0 = cx - tm.length / 2;
			paintMask(c, tm, x0, y, BONE, rgb(124, 114, 94), OUT, argb(70, 150, 166, 160), 8, 3);
			// the notched bastard sword
			int by = y + 62, bx0 = x0 + 30, bx1 = x0 + tm.length;
			boolean[][] blade = new boolean[bx1 - bx0 + 1][8];
			for (int x = 0; x < blade.length; x++) {
				int left = bx1 - bx0 - x, hw = left < 16 ? Math.max(0, left / 4) : 3;
				for (int j = 4 - hw; j <= 3 + hw && hw > 0; j++)
					blade[x][j] = true;
				if (left < 2)
					blade[x][3] = true;
			}
			for (int n : new int[] { 70, 71, 72, 150, 151 }) { // notches bitten out of the edge
				blade[n][1] = false;
				blade[n][2] = n % 2 == 0 ? false : blade[n][2];
			}
			paintMask(c, blade, bx0, by - 4, rgb(196, 198, 192), rgb(86, 88, 90), OUT, argb(50, 170, 186, 180), 4, 2);
			for (int x = bx0 + 4; x < bx1 - 20; x++) {
				c.set(x, by, shade(c.get(x, by), -26)); // fuller
				if (hash(x, by, 61) < 0.08)
					c.set(x, by + 2, rgb(104, 58, 34)); // rust
			}
			boolean[][] guard = mask(9, 24, (x, yy) -> Math.abs(x - 4.5) <= 2.2 || (Math.abs(yy - 12) <= 2.5 && Math.abs(x - 4.5) <= 4.5));
			paintMask(c, guard, bx0 - 9, by - 12, BRONZE_H, BRONZE_D, OUT, 0, 0, 1);
			c.rect(bx0 - 26, by - 2, 17, 4, rgb(52, 36, 28)); // grip
			for (int x = bx0 - 26; x < bx0 - 9; x += 3)
				c.set(x, by - 2, rgb(82, 58, 42));
			c.rect(bx0 - 26, by - 3, 17, 1, OUT);
			c.rect(bx0 - 26, by + 2, 17, 1, OUT);
			disc(c, bx0 - 30, by, 4.4, OUT);
			disc(c, bx0 - 30, by, 3.4, BRONZE);
			c.set(bx0 - 31, by - 2, BRONZE_H);
			// subtitle with flanking gems
			int sx0 = text(c, "AN OATH BROKEN", cx, by + 18, 2, 11, 9, 3, BONE_D, BONE_DD, 0, 0);
			diamond(c, sx0 - 12, by + 24, 2, BLOOD, BLOOD_L);
			diamond(c, 2 * cx - sx0 + 10, by + 24, 2, BLOOD, BLOOD_L);
		}
	}

	// ================================================================ previews

	static class Preview {
		static int SKY_TOP = rgb(24, 16, 44), SKY_BOTTOM = rgb(58, 36, 78);
		static final int BG = rgb(14, 12, 22);
		static final int GRID = rgb(60, 50, 80);

		/** Scaled-up sheet on a dark background with frame grid lines. */
		static void grid(BufferedImage sheet, int fw, int fh, int scale, String path) throws IOException {
			int w = sheet.getWidth() * scale, h = sheet.getHeight() * scale;
			BufferedImage out = new BufferedImage(w + 1, h + 1, BufferedImage.TYPE_INT_RGB);
			for (int y = 0; y <= h; y++)
				for (int x = 0; x <= w; x++) {
					int c = BG;
					if (x % (fw * scale) == 0 || y % (fh * scale) == 0)
						c = GRID;
					else if (x < w && y < h)
						c = over(sheet.getRGB(x / scale, y / scale), BG);
					out.setRGB(x, y, c);
				}
			ImageIO.write(out, "png", new File(path));
		}

		/** First screen of level 1 built from the new art, with the player standing at the spawn. */
		static void levelMock(BufferedImage tiles, BufferedImage waterTop, BufferedImage waterBottom, BufferedImage grass, BufferedImage player, BufferedImage lvl, String path) throws IOException {
			int tw = 26, th = 14, scale = 2;
			BufferedImage scene = new BufferedImage(tw * 32, th * 32, BufferedImage.TYPE_INT_ARGB);
			Canvas bg = new Canvas(tw * 32, th * 32);
			for (int y = 0; y < bg.h; y++)
				for (int x = 0; x < bg.w; x++)
					bg.set(x, y, World.sky != null ? World.sky.getRGB(x * 384 / bg.w, y * 128 / bg.h) : lerpRgb(SKY_TOP, SKY_BOTTOM, y / (float) bg.h));
			bg.drawInto(scene, 0, 0);
			if (World.fog != null) {
				for (int i = 0; i < 2; i++)
					stamp(scene, World.fog, i * 448, 204);
				for (int i = 0; i < 3; i++)
					stamp(scene, World.wisp, 40 + i * 296, 100 + i * 30);
			}
			// background trees and enemies from the level's blue / green channels
			for (int ty = 0; ty < th && World.trees != null; ty++)
				for (int tx = 0; tx < Math.min(tw, lvl.getWidth()); tx++) {
					int blue = lvl.getRGB(tx, ty) & 255;
					if (blue == 7)
						stamp(scene, World.trees[0].getSubimage(0, 0, 39, 92), tx * 32 - 3, ty * 32 - 28);
					else if (blue == 8)
						stamp(scene, World.trees[1].getSubimage(0, 0, 62, 54), tx * 32 + 12, ty * 32 - 29);
					else if (blue == 9)
						stamp(scene, flipH(World.trees[1].getSubimage(0, 0, 62, 54)), tx * 32 + 19 - 62, ty * 32 - 29);
				}
			int spawnX = -1, spawnY = -1;
			for (int ty = 0; ty < th; ty++)
				for (int tx = 0; tx < Math.min(tw, lvl.getWidth()); tx++) {
					int px = lvl.getRGB(tx, ty);
					int red = (px >> 16) & 255, green = (px >> 8) & 255;
					int idx = red >= 50 ? 0 : red;
					if (green == 100) {
						spawnX = tx;
						spawnY = ty;
					}
					BufferedImage t = idx == 48 ? waterTop.getSubimage(0, 0, 32, 32) : idx == 49 ? waterBottom : tiles.getSubimage((idx % 12) * 32, (idx / 12) * 32, 32, 32);
					stamp(scene, t, tx * 32, ty * 32);
					if (red < 50 && java.util.Set.of(0, 1, 2, 3, 30, 31, 33, 34, 35, 36, 37, 38, 39).contains(red) && ty > 0)
						stamp(scene, grass.getSubimage((tx % 2) * 32, 0, 32, 32), tx * 32, (ty - 1) * 32);
				}
			for (int ty = 0; ty < th && World.enemies != null; ty++)
				for (int tx = 0; tx < Math.min(tw, lvl.getWidth()); tx++) {
					int green = (lvl.getRGB(tx, ty) >> 8) & 255;
					int ground = (ty + 1) * 32 - 1; // feet on the tile row the enemy stands in
					if (green == 0)
						stamp(scene, World.enemies[0].getSubimage(0, 0, 72, 32), tx * 32 - 26, ground - 28);
					else if (green == 1)
						stamp(scene, World.enemies[1].getSubimage(0, 0, 34, 30), tx * 32 - 9, ground - 28);
					else if (green == 2)
						stamp(scene, World.enemies[2].getSubimage(0, 0, 34, 30), tx * 32 - 8, ground - 28);
				}
			if (spawnX >= 0)
				stamp(scene, player.getSubimage(0, 0, 64, 40), spawnX * 32 - 21, spawnY * 32 - 4 + 27 - 27);
			BufferedImage out = new BufferedImage(scene.getWidth() * scale, scene.getHeight() * scale, BufferedImage.TYPE_INT_RGB);
			for (int y = 0; y < out.getHeight(); y++)
				for (int x = 0; x < out.getWidth(); x++)
					out.setRGB(x, y, scene.getRGB(x / scale, y / scale));
			ImageIO.write(out, "png", new File(path));
		}

		static class World {
			static BufferedImage sky, fog, wisp;
			static BufferedImage[] trees, enemies;
		}

		static BufferedImage flipH(BufferedImage src) {
			BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
			for (int y = 0; y < src.getHeight(); y++)
				for (int x = 0; x < src.getWidth(); x++)
					out.setRGB(src.getWidth() - 1 - x, y, src.getRGB(x, y));
			return out;
		}

		static void stamp(BufferedImage dst, BufferedImage src, int ox, int oy) {
			for (int y = 0; y < src.getHeight(); y++)
				for (int x = 0; x < src.getWidth(); x++) {
					int dx = ox + x, dy = oy + y;
					if (dx < 0 || dy < 0 || dx >= dst.getWidth() || dy >= dst.getHeight())
						continue;
					int s = src.getRGB(x, y);
					if ((s >>> 24) != 0)
						dst.setRGB(dx, dy, over(s, dst.getRGB(dx, dy)));
				}
		}

		static int over(int src, int dst) {
			float a = (src >>> 24) / 255f;
			int r = (int) (((src >> 16) & 255) * a + ((dst >> 16) & 255) * (1 - a));
			int g = (int) (((src >> 8) & 255) * a + ((dst >> 8) & 255) * (1 - a));
			int b = (int) ((src & 255) * a + (dst & 255) * (1 - a));
			return rgb(r, g, b);
		}

		static int lerpRgb(int a, int b, float t) {
			return PlayerArt.lerp(a, b, t);
		}
	}
}
