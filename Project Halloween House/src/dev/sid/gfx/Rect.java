package dev.sid.gfx;

import java.awt.Color;
import java.awt.Graphics;

import dev.sid.launcher.Game;
import dev.sid.states.GameState;

public class Rect
{
	public int xOffset, yOffset, width, height;
	
	public Rect(int xO, int yO, int w, int h)
	{
		xOffset = xO;
		yOffset = yO;
		width = w;
		height = h;
	}
	
	public void show(Graphics g, float x, float y)
	{
		g.setColor(Color.BLUE);
		g.drawRect( (int) (x + xOffset - GameState.getCamera().camX) * Game.SCALE,
					(int) (y + yOffset - GameState.getCamera().camY) * Game.SCALE,
					(width) * Game.SCALE, (height) * Game.SCALE);
	}
}