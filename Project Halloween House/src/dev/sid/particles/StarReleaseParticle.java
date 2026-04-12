package dev.sid.particles;

import java.awt.Graphics;

import dev.sid.entities.Player;
import dev.sid.gfx.Sprite;
import dev.sid.gfx.SpriteSheet;
import dev.sid.launcher.Game;

public class StarReleaseParticle extends Particle
{
	// TODO: use this for some sort of power up gain effect, instead of for star slice attack
	private class Star
	{
		float x, y;
		float theta;
		float r;
		
		Star(float theta)
		{
			this.theta = theta;
			x = y = r = 0;
		}
	}
	
	private Player player;
	
	private Star stars[];
	private SpriteSheet ss;
	private Sprite miniStar;
	private int ticks;
	
	public StarReleaseParticle(Player player)
	{
		super(0, 0);
		
		this.player = player;
		
		ss = new SpriteSheet("res/Images/Sprites/Player/PlayerSS.png");
		ss.setUnit(16);
		miniStar = ss.get(9, 3, 1, 1);
		
		stars = new Star[8];
		for(int i = 0; i < 8; i++)
			stars[i] = new Star((float) i * 2 * (float) Math.PI / 8);
		ticks = 0;
	}

	@Override
	public void tick()
	{
		for(Star s : stars)
		{
			// motion equation
			s.r = 1 - (float) Math.pow(1 - ticks, 3);
			s.r /= 512; // to slow it down
			
			s.x = s.r * (float) Math.cos(s.theta);
			s.y = s.r * (float) Math.sin(s.theta);
		}
		ticks++;
		
		if(stars[0].r > Game.UNIT * 4)
			ended = true;
	}

	@Override
	public void render(Graphics g)
	{
		for(Star s : stars)
		{
			miniStar.draw(g, player.getX() + player.cx + s.x,
					player.getY() + player.cy + s.y);
		}
	}
}
