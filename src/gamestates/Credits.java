package gamestates;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

import main.Game;
import utils.LoadSave;

public class Credits extends State implements Statemethods {
	private BufferedImage backgroundImg, creditsImg;
	private int bgX, bgY, bgW, bgH;
	private float bgYFloat;

	private ArrayList<ShowEntity> entitiesList;

	public Credits(Game game) {
		super(game);
		backgroundImg = LoadSave.GetSpriteAtlas(LoadSave.MENU_BACKGROUND_IMG);
		creditsImg = createCreditsImg();
		bgW = (int) (creditsImg.getWidth() * Game.SCALE); // drawn 1x, scaled up with hard pixels
		bgH = (int) (creditsImg.getHeight() * Game.SCALE);
		bgX = Game.GAME_WIDTH / 2 - bgW / 2;
		bgY = Game.GAME_HEIGHT;
		loadEntities();
	}

	// Each entry: "#" prefix = section header, "" = blank space, anything else = normal line
	private static final String[] CREDIT_LINES = {
			"#CREDITS", "",
			"#MADE BY",
			"Abid Hasan Utsha",
			"Fahad Mahbub", "",
			"#TUTORIAL",
			"Based on the platformer",
			"tutorial by",
			"KaarinGaming", "",
			"#ART",
			"Pixel Frog", "",
			"#SOUND",
			"Songs by SVL",
			"svl.itch.io",
			"Effects: public domain",
			"freesound.org", "",
			"#THANKS FOR PLAYING!"
	};

	private BufferedImage createCreditsImg() {
		int w = 233;
		int pad = 12;
		Font headerFont = new Font(Font.MONOSPACED, Font.BOLD, 14);
		Font bodyFont = new Font(Font.MONOSPACED, Font.BOLD, 9);
		int headerH = 20;
		int bodyH = 11;

		int h = pad * 2;
		for (String line : CREDIT_LINES)
			h += line.startsWith("#") ? headerH : bodyH;

		BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = img.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);

		int border = 2;
		g.setColor(new Color(12, 10, 9));
		g.fillRect(0, 0, w, h);
		g.setColor(new Color(36, 29, 24));
		g.fillRect(border, border, w - border * 2, h - border * 2);
		g.setColor(new Color(116, 90, 54)); // thin bronze inner line
		g.drawRect(border + 3, border + 3, w - border * 2 - 7, h - border * 2 - 7);

		int y = pad;
		for (String line : CREDIT_LINES) {
			boolean header = line.startsWith("#");
			String text = header ? line.substring(1) : line;
			int lineH = header ? headerH : bodyH;
			if (!text.isEmpty()) {
				g.setFont(header ? headerFont : bodyFont);
				FontMetrics fm = g.getFontMetrics();
				int x = (w - fm.stringWidth(text)) / 2;
				int baseline = y + (lineH + fm.getAscent() - fm.getDescent()) / 2;
				g.setColor(header ? new Color(160, 40, 36) : new Color(198, 190, 162));
				g.drawString(text, x, baseline);
			}
			y += lineH;
		}
		g.dispose();
		return img;
	}

	private void loadEntities() {
		entitiesList = new ArrayList<>();
		entitiesList.add(new ShowEntity(getIdleAni(LoadSave.GetSpriteAtlas(LoadSave.PLAYER_ATLAS), 5, 64, 40), (int) (Game.GAME_WIDTH * 0.05), (int) (Game.GAME_HEIGHT * 0.8)));
		entitiesList.add(new ShowEntity(getIdleAni(LoadSave.GetSpriteAtlas(LoadSave.CRABBY_SPRITE), 9, 72, 32), (int) (Game.GAME_WIDTH * 0.15), (int) (Game.GAME_HEIGHT * 0.75)));
		entitiesList.add(new ShowEntity(getIdleAni(LoadSave.GetSpriteAtlas(LoadSave.PINKSTAR_ATLAS), 8, 34, 30), (int) (Game.GAME_WIDTH * 0.7), (int) (Game.GAME_HEIGHT * 0.75)));
		entitiesList.add(new ShowEntity(getIdleAni(LoadSave.GetSpriteAtlas(LoadSave.SHARK_ATLAS), 8, 34, 30), (int) (Game.GAME_WIDTH * 0.8), (int) (Game.GAME_HEIGHT * 0.8)));
	}

	private BufferedImage[] getIdleAni(BufferedImage atlas, int spritesAmount, int width, int height) {
		BufferedImage[] arr = new BufferedImage[spritesAmount];
		for (int i = 0; i < spritesAmount; i++)
			arr[i] = atlas.getSubimage(width * i, 0, width, height);
		return arr;
	}

	@Override
	public void update() {
		bgYFloat -= 0.2f;
		for (ShowEntity se : entitiesList)
			se.update();
	}

	@Override
	public void draw(Graphics g) {
		g.drawImage(backgroundImg, 0, 0, Game.GAME_WIDTH, Game.GAME_HEIGHT, null);
		g.drawImage(creditsImg, bgX, (int) (bgY + bgYFloat), bgW, bgH, null);

		for (ShowEntity se : entitiesList)
			se.draw(g);
	}

	@Override
	public void keyReleased(KeyEvent e) {
		if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
			bgYFloat = 0;
			setGamestate(Gamestate.MENU);
		}
	}

	@Override
	public void mouseMoved(MouseEvent e) {
		// TODO Auto-generated method stub

	}

	@Override
	public void mousePressed(MouseEvent e) {
		// TODO Auto-generated method stub

	}

	@Override
	public void mouseReleased(MouseEvent e) {
		// TODO Auto-generated method stub

	}

	@Override
	public void mouseClicked(MouseEvent e) {
	}

	@Override
	public void keyPressed(KeyEvent e) {
	}

	private class ShowEntity {
		private BufferedImage[] idleAnimation;
		private int x, y, aniIndex, aniTick;

		public ShowEntity(BufferedImage[] idleAnimation, int x, int y) {
			this.idleAnimation = idleAnimation;
			this.x = x;
			this.y = y;
		}

		public void draw(Graphics g) {
			g.drawImage(idleAnimation[aniIndex], x, y, (int) (idleAnimation[aniIndex].getWidth() * 4), (int) (idleAnimation[aniIndex].getHeight() * 4), null);
		}

		public void update() {
			aniTick++;
			if (aniTick >= 25) {
				aniTick = 0;
				aniIndex++;
				if (aniIndex >= idleAnimation.length)
					aniIndex = 0;
			}

		}
	}

}
