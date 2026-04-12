package dev.sid.gfx;

import java.awt.Graphics;

import dev.sid.states.GameState;

public class Text
{
	public static void drawText(Graphics g, String txt, int x, int y)
	{
		g.drawString(txt,
				(x - GameState.getCamera().camX),
				(y - GameState.getCamera().camY));
	}
	public static void drawTextOnScreen(Graphics g, String txt, int x, int y)
	{
		g.drawString(txt, x, y);
	}
}