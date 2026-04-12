package dev.sid.bgfg;

import java.awt.Graphics;

import dev.sid.gfx.Sprite;
import dev.sid.launcher.Game;
import dev.sid.states.GameState;

public class ScrollingBackground // TODO: make it a subclass of a "Background" type class, which would also define stuff like the layer number, parallax factor (factor by how much the background/foreground moves with the camera movements), etc.
{
	private Sprite scrollingImg;
	
	private float sx, sy;
	private float vx, vy;
	
	private int w, h;
	private int xn, yn; // number of copies on x and y
	
	public ScrollingBackground(Sprite scrollingImg, float vx, float vy)
	{
		this.scrollingImg = scrollingImg;
		this.vx = vx;
		this.vy = vy;
		
		w = scrollingImg.getBufferedImage().getWidth();
		h = scrollingImg.getBufferedImage().getHeight();
		xn = (int) ((Game.WIDTH * Game.UNIT + 2*w) / scrollingImg.getBufferedImage().getWidth());
		yn = (int) ((Game.HEIGHT * Game.UNIT + 2*h) / scrollingImg.getBufferedImage().getHeight());
	}
	
	public void tick()
	{
		sx += vx;
		sy += vy;
		
		sx %= w;
		sy %= h;
	}
	
	public void render(Graphics g)
	{
		for(int i = 0; i < xn+1; i++)
		{
			for(int j = 0; j < yn+1; j++)
			{
				scrollingImg.drawOnScreen(g, -w + sx + i*w - GameState.getCamera().camX % w, -h + sy+j*h - GameState.getCamera().camY % h);
			}
		}
	}
}