package dev.sid.particles;

import java.awt.Color;
import java.awt.Graphics;

import dev.sid.entities.Entity;
import dev.sid.launcher.Game;
import dev.sid.states.GameState;

public class SplashParticle extends Particle
{
	private class Drop
	{
		float x, y;
		float vx, vy;
		
		Drop()
		{
			x = y = 0;
			vx = (float) (Math.random() * 1 - 0.5f);
			vy = (float) (-Math.random() * 4);
		}
	}
	
	private int intensity, dropSize;
	private Drop[] drops;
	private Color col;
	
	public SplashParticle(Entity e, Color col)
	{
		super(e.getX()+Game.UNIT, e.getY()+Game.UNIT*2);
		
		this.col = col;
		intensity = 32;
		dropSize = 4;
		
		drops = new Drop[intensity];
		
		for(int i = 0; i < intensity; i++)
			drops[i] = new Drop();
	}

	@Override
	public void tick()
	{
		float r = 0;
		
		for(Drop t : drops)
		{
			t.x += t.vx;
			t.y += t.vy;
			
			t.vy += 0.1f;
			
			if(r == 0) r = (float) Math.sqrt(t.x*t.x + t.y*t.y);
			else r = Math.min(r, (float) Math.sqrt(t.x*t.x + t.y*t.y));
		}
		
		if(r > Game.UNIT) ended = true;
	}

	@Override
	public void render(Graphics g)
	{
		for(Drop t : drops)
		{
			g.setColor(col);
			g.fillRect((x + (int) t.x * dropSize - GameState.getCamera().camX) * Game.SCALE,
					y + (int) (t.y * dropSize - GameState.getCamera().camY) * Game.SCALE,
					Game.SCALE * dropSize, Game.SCALE * dropSize);
		}
	}
}