package dev.sid.particles;

import java.awt.Graphics;
import java.util.ArrayList;

import dev.sid.entities.Player;
import dev.sid.gfx.Sprite;
import dev.sid.gfx.SpriteSheet;

public class StarSliceLineTrailParticle extends Particle
{
	// TODO: maybe move this effect from a particle to effect inside StarSlice class
	private class Circle
	{
		float x, y;
		int stage;
		int t0;
		
		Circle()
		{
			stage = 0;
			t0 = 0;
		}
		
		int getStageTime()
		{
			if(stage == 0) return 15;
			else if(stage == 1) return 10;
			else return 5;
		}
	}
	
	private ArrayList<Circle> circles;
	
	private SpriteSheet ss;
	private Sprite[] sprites;
	
	private Player player;
	private int ticks, frequency;
	
	public StarSliceLineTrailParticle(Player player)
	{
		super(0, 0);
		
		this.player = player;
		
		ss = new SpriteSheet("res/Images/Sprites/Player/PlayerSS.png");
		ss.setUnit(16);
		sprites = new Sprite[3];
		sprites[2] = ss.get(10, 3);
		sprites[1] = ss.get(9, 4);
		sprites[0] = ss.get(10, 4);
		
		ticks = 0; frequency = 1;
		circles = new ArrayList<Circle>();
	}

	@Override
	public void tick()
	{
		if(player.activeStarSlice != null)
		{
			x = (int) player.activeStarSlice.x;
			y = (int) player.activeStarSlice.y;
			
			if(ticks % frequency == 0)
			{
				Circle c = new Circle();
				c.x = x; c.y = y;
				c.t0 = ticks;
				circles.add(c);
			}
		}
		
		for(Circle c : circles)
		{
			if(ticks - c.t0 > c.getStageTime())
			{
				c.stage++;
				c.t0 = ticks;
			}
		}
		
		
		ticks++;
		
		for(int i = circles.size()-1; i >= 0; i--)
		{
			if(circles.get(i).stage > 2)
				circles.remove(i);
		}
		
		if(circles.size() == 0) ended = true;
	}

	@Override
	public void render(Graphics g) {
		for(Circle c : circles)
		{
			sprites[c.stage].draw(g, c.x, c.y);
		}
	}
}
