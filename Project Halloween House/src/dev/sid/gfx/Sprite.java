package dev.sid.gfx;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

import dev.sid.launcher.Game;
import dev.sid.states.GameState;

public class Sprite
{
	private BufferedImage image;
	
	private int width, height;
	
	// TODO flipping modes
	private int defaultXDir = -1, xdir; // -1 for left, +1 for right
	private int xflip; // +1 or -1 factor to multiply w width
	
	// *didnt make yflip for now cuz didnt need it
	
	public Sprite(BufferedImage img)
	{
		image = img;
		
		width = image.getWidth();
		height = image.getHeight();
		
		xdir = defaultXDir;
		xflip = 1; // -1 implies flipped wrt default direction
	}
	
	public void draw(Graphics g, float x, float y)
	{
		g.drawImage(image, ( (int) x + xFlipOffset() - GameState.getCamera().camX ) * Game.SCALE,
						   ( (int) y - GameState.getCamera().camY ) * Game.SCALE,
						   ( width * xflip ) * Game.SCALE,
						   ( height ) * Game.SCALE, null);
	}
	public void drawOnScreen(Graphics g, float x, float y)
	{
		g.drawImage(image, ( (int) x + xFlipOffset() ) * Game.SCALE,
						   ( (int) y ) * Game.SCALE,
						   ( width * xflip ) * Game.SCALE,
						   ( height ) * Game.SCALE, null);
	}
	
	public void updateXDir(int dir)
	{
		if(xdir != dir)
			xflip *= -1; // flip if the given dir is not the current dir
		xdir = dir;
		
		// NOTE
		// for animations in entities, just make a sprite var that is being drawn
		// at any instance, just update the dir of THAT var.
		// the var holds the current frame of the animation, hence every sprite is
		// rightfully flipped!
	}
	
	// offsets for flipping to fix the shifting due to negative widths
	private int xFlipOffset()
	{
		if(xflip == -1)
			return width;
		else return 0;
	}
	
	public void setDefaultXDir(int dir)
	{
		defaultXDir = dir;
		xdir = dir;
	}
	public BufferedImage getBufferedImage()
	{
		return image;
	}
}