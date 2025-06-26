package dev.sid.camera;

import java.awt.Color;
import java.awt.Graphics;

import dev.sid.gfx.Rect;
import dev.sid.launcher.Game;

public class CameraBound
{
	public static final int FREE = 0, FIXED = 1, HORIZONTAL = 2, VERTICAL = 3;
	public static final Color[] debugBoundColorCode =
	{
		new Color(0, 0, 255), // blue FREE
		new Color(255, 0, 0), // red FIXED
		new Color(0, 255, 0), //green HORIZONTAL
		new Color(255, 255, 0) // yellow VERTICAL
	};
	
	public int type;
	public int xUnit, yUnit, widthUnit, heightUnit;
	
	public CameraBound(int type, int x, int y, int width, int height)
	{
		this.type = type;
		this.xUnit = x;
		this.yUnit = y;
		this.widthUnit = width;
		this.heightUnit = height;
	}
	
	public void show(Graphics g)
	{
		g.setColor( debugBoundColorCode[type] );
		Rect.drawFilledRectangle(g, xUnit * Game.UNIT, yUnit * Game.UNIT, widthUnit * Game.UNIT, heightUnit * Game.UNIT);
	}
}