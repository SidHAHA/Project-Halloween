package dev.sid.gfx;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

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
	
	public static void drawFilledRectangle(Graphics g, int x, int y, int width, int height)
	{
		g.fillRect((x - GameState.getCamera().camX) * Game.SCALE, (y - GameState.getCamera().camY) * Game.SCALE,
				width * Game.SCALE, height * Game.SCALE);
	}
	
	public boolean intersectsWith(Rect rect, int x1, int y1, int x2, int y2)
	{
		Rectangle rect1 = new Rectangle(x1+xOffset, y1+yOffset, width, height);
		Rectangle rect2 = new Rectangle(x2+rect.xOffset, y2+rect.yOffset, rect.width, rect.height);
		
		return rect1.intersects(rect2);
	}
}