package dev.sid.gfx;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

import dev.sid.states.GameState;

public class Sprite
{
	private BufferedImage ogImage;
	private BufferedImage fcImage; // flip corrected image
	private BufferedImage image;
	
	private int width, height;
	private int newWidth, newHeight; // different for rotated images
	
	// TODO flipping modes
	private int defaultXDir = -1, xdir; // -1 for left, +1 for right
	private int xflip; // +1 or -1 factor to multiply w width
	// *didnt make yflip for now cuz didnt need it
	
	// rotation
	private float angle;
	private int cx, cy;
	
	
	public Sprite(BufferedImage img)
	{
		ogImage = img;
		image = img;
		fcImage = img;
		
		width = image.getWidth();
		height = image.getHeight();
		newWidth = width; newHeight = height;
		
		xdir = defaultXDir;
		xflip = 1; // -1 implies flipped wrt default direction
	}
	
	public void draw(Graphics g, float x, float y)
	{
//		g.drawImage(image, ( (int) x + xFlipOffset() - GameState.getCamera().camX ) * Game.SCALE,
//						   ( (int) y - GameState.getCamera().camY ) * Game.SCALE,
//						   ( width * xflip ) * Game.SCALE,
//						   ( height ) * Game.SCALE, null);
		
		
//		g.drawImage(image, ( (int) x - GameState.getCamera().camX ) * Game.SCALE,
//				( (int) y - GameState.getCamera().camY ) * Game.SCALE,
//				( newWidth ) * Game.SCALE,
//				( newWidth ) * Game.SCALE, null);
		
		float sin = (float) (Math.abs(Math.sin(angle)));
		float cos = (float) (Math.abs(Math.cos(angle)));
		newWidth = (int) (width * cos + height * sin);
		newHeight = (int) (height * sin + width * cos);
		
		Graphics2D g2 = (Graphics2D) g.create();
		AffineTransform at = new AffineTransform();
		at.translate(0, 0);
		at.rotate(angle, x+cx-GameState.getCamera().camX, y+cy-GameState.getCamera().camY);
//		at.scale(Game.SCALE, Game.SCALE); // TODO: scale in the final canvas instead of each sprite
		g2.setTransform(at);
		g2.setColor(Color.RED);
		g2.drawImage(fcImage, ( (int) x - GameState.getCamera().camX ),
				( (int) y - GameState.getCamera().camY ),
				( fcImage.getWidth() ),
				( fcImage.getHeight() ), null); // drew on rot buffered image
		
		g2.dispose();
	}
	public void drawOnScreen(Graphics g, float x, float y)
	{
		Graphics2D g2 = (Graphics2D) g.create();
		AffineTransform at = new AffineTransform();
		at.translate(0, 0);
		at.rotate(angle, cx, cy);
		g2.setTransform(at);
		
		g2.drawImage(image, ( (int) x + xFlipOffset() ),
						   ( (int) y ),
						   ( width * xflip ),
						   ( height ), null);
		
		g2.dispose();
	}
	
	public void rotateTo(float newAngle, int cx, int cy)
	{
		this.angle = newAngle;
		this.cx = cx; this.cy = cy;
		
//		float sin = (float) (Math.abs(Math.sin(angle)));
//		float cos = (float) (Math.abs(Math.cos(angle)));
//		newWidth = (int) (width * cos + height * sin);
//		newHeight =(int) (height * sin + width * cos);
//		
//		BufferedImage rot = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_ARGB);
//		Graphics2D g2 = rot.createGraphics();
//		AffineTransform at = new AffineTransform();
		
		// rotate to this angle
//		at.translate(0, 0);
//		at.rotate(newAngle, cx, cy);
//		
//		g2.setTransform(at);
//		g2.fillRect(0, 0, newWidth, newHeight);
//		g2.drawImage(fcImage, 0, 0, null); // drew on rot buffered image
//		image = rot;
//		
//		g2.dispose();
	}
	
	public void updateXDir(int dir)
	{
		if(xdir != dir)
			xflip *= -1; // flip if the given dir is not the current dir
		xdir = dir;
		
		fcImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2 = fcImage.createGraphics();
		AffineTransform at = new AffineTransform();
		
		at.translate(0, 0);
		
		g2.setTransform(at);
		
		if(dir != defaultXDir) // should flip
		{
			g2.drawImage(ogImage, width, 0, -width, height, null); // drew on flipped buffer image
		}
		else
			g2.drawImage(ogImage, 0, 0, width, height, null); // drew on flipped buffer image
		image = fcImage;
		
		g2.dispose();
		
		rotateTo(angle, cx, cy);
		
//		rotateTo(angle);
		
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