package dev.sid.objects;

import java.awt.Color;
import java.awt.Graphics;

import dev.sid.gfx.Rect;
import dev.sid.launcher.Game;

public class BrickBlock extends Object
{
	private class Brick
	{
		float xb, yb, vx, vy, gravity;
		
		Brick(int xU, int yU)
		{
			this.xb = x + xU * Game.UNIT;
			this.yb = y + yU * Game.UNIT;
			
			vx = 0.5f + (float) (Math.random() - 0.5f) * 2;
			vy = -4 - (float) (Math.random() * 4);
			gravity = 0.4f;
		}
	}
	
	public Rect box;
	private int w, h;
	
	public boolean broken;
	private Brick[] bricks;
//	private float gravity, vy, vx;
	
	public BrickBlock(int xU, int yU, int wU, int hU)
	{
		isSolid = true;
		
		x = xU * Game.UNIT; y = yU * Game.UNIT;
		w = wU * Game.UNIT; h = hU * Game.UNIT;
		box = new Rect((int) 0, (int) 0, w, h);
		
		broken = false;
//		vx = 0.5f + (float) (Math.random() - 0.5f) * 2;
//		vy = -4 - (float) (Math.random() * 4);
//		gravity = 0.4f;
		
		
		// breaking animation setup
		int n = (w/Game.UNIT)*(h/Game.UNIT);
		bricks = new Brick[n];
		for(int i = 0; i < n; i++)
		{
			bricks[i] = new Brick(i % wU, (int) (i / wU) * hU);
		}
	}
	
	@Override
	public void tick()
	{
		if(broken) // temp break animation
		{
			for(Brick b : bricks)
			{
				b.xb += b.vx;
				b.yb += b.vy;
				b.vy += b.gravity;
				
				if(b.vy > 8f) b.vy = 8f;
			}
		}
	}

	@Override
	public void render(Graphics g)
	{
		g.setColor(new Color(200, 0, 150));
		if(!broken)
			Rect.drawFilledRectangle(g, (int) x, (int) y, w, h);
		
		if(broken)
		{
			for(Brick b : bricks)
				Rect.drawFilledRectangle(g, (int) b.xb, (int) b.yb, Game.UNIT, Game.UNIT);
		}
	}
	
}