package dev.sid.entities;

import java.awt.Color;
import java.awt.Graphics;

import dev.sid.gfx.Rect;
import dev.sid.launcher.Game;
import dev.sid.particles.Particle;

public class StarSliceChargingParticle extends Particle
{
	// plan:
	// lines rise slow to fast
	// and small light fires up
	private class Line
	{
		float x, y;
		static float vy;
		
		Line()
		{
			x = Game.UNIT / 4 + (int) (Math.random() * 3/2 * Game.UNIT);
			y = (int) (Math.random() * Game.UNIT * 2);
			vy = -1;
		}
	}
	
	
	private Player player;
	
	private Line[] lines;
	private int intensity;
	
	public StarSliceChargingParticle(Player player)
	{
		super(0, 0); // doesnt matter
		this.player = player;
		
		intensity = 12;
		lines = new Line[intensity];
		for(int i = 0; i < intensity; i++)
			lines[i] = new Line();
	}

	@Override
	public void tick()
	{
		x = (int) player.x;
		y = (int) player.y;
		
		if(player.chargingStarSlice) // when charging
		{
			Line.vy = -(float) Math.min(player.starSliceChargeTimer, player.starSliceChargeTime)
					/ (float) player.starSliceChargeTime * 4;
			for(Line l : lines)
			{
				l.y += Line.vy;
				if(l.y < 0)
				{
					l.x = Game.UNIT / 4 + (int) (Math.random() * 3/2 * Game.UNIT);
					l.y = Game.UNIT * 2;
				}
			}
		}
		
		// for when charging leads to releasing star slice
		else if(!player.chargingStarSlice && player.isStarSlicing())
		{
			// TODO: do smth cool
			ended = true;
		}
		// for when charging leads to cancelled star slice
		else if(!player.chargingStarSlice && !player.isStarSlicing())
		{
			// TODO: do smth cool
			ended = true;
		}
	}

	@Override
	public void render(Graphics g)
	{
		if(player.chargingStarSlice) // when charging
		{
			for(Line l : lines)
			{
				if(player.starSliceChargeTimer < player.starSliceChargeTime)
					g.setColor(new Color(250, 200, 200));
				else
					g.setColor(new Color(255, 163, 0));
				Rect.drawFilledRectangle(g, (int) (x + l.x),
						(int) (y + l.y), 2, 16);
			}
		}
		else if(!player.chargingStarSlice && player.isStarSlicing())
		{
			for(Line l : lines)
			{
				g.setColor(new Color(255, 163, 0));
				Rect.drawFilledRectangle(g, (int) (x + l.x),
						(int) (y + l.y), 4, 4);
			}
		}
	}
}
