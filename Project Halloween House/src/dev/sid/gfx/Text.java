package dev.sid.gfx;

import java.awt.Graphics;

import dev.sid.launcher.Game;
import dev.sid.states.GameState;

public class Text
{
	public static void drawText(Graphics g, String txt, int x, int y)
	{
		g.drawString(txt,
				(x - GameState.getCamera().camX) * Game.SCALE,
				(y - GameState.getCamera().camY) * Game.SCALE);
	}
}