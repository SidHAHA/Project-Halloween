package dev.sid.gfx;

import java.awt.image.BufferedImage;

import dev.sid.launcher.Game;
import dev.sid.utils.ImageLoader;

public class SpriteSheet
{
	private BufferedImage ss;
	
	private int a; // size of each sprite on a spritesheet

	public SpriteSheet(String path)
	{
		ss = ImageLoader.loadImage(path);
		a = Game.UNIT;
	}

	public Sprite get(int i, int j) // i = 1, 2, 3,...
	{
		return new Sprite(ss.getSubimage((i-1) * a, (j-1) * a, a, a));
	}

	public Sprite get(int i, int j, int w, int h) // i = 1, 2, 3,...
	{
		return new Sprite(ss.getSubimage((i - 1) * a, (j - 1) * a, w * a, h * a));
	}
	
	public void setUnit(int newUnit)
	{
		a = newUnit;
	}
}