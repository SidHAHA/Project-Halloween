package dev.sid.particles;

import java.awt.Graphics;

import dev.sid.gfx.Sprite;
import dev.sid.gfx.SpriteSheet;

public class SteamParticle extends Particle
{
	float x, y;
	float vx, vy;
	
	private SpriteSheet ss;
	private Sprite[] cloudSprites;
	Sprite sprite;
	
	int timer, time;
	
	public SteamParticle(int x, int y, int density)
	{
		super(x, y);
		
		ss = new SpriteSheet("res/Images/Sprites/Particles/SteamParticles.png");
		ss.setUnit(16);
		cloudSprites = new Sprite[5];
		cloudSprites[0] = ss.get(1, 1, 2, 2);
		cloudSprites[1] = ss.get(3, 1, 3, 2);
		cloudSprites[2] = ss.get(6, 1, 2, 2);
		cloudSprites[3] = ss.get(8, 1, 1, 1);
		cloudSprites[4] = ss.get(8, 2, 1, 1);
		
		this.x = x;
		this.y = y;
		vx = (float) (Math.random() * 1 - 0.5f) / 4;
		vy = -2 + (float) -Math.random() * 2;
		
		timer = 0; time = (int) (180 * -vy/2);
		
		sprite = cloudSprites[(int) (Math.random() * 5)];
		if(sprite.equals(cloudSprites[3]) || sprite.equals(cloudSprites[4]))
			this.x += 8; // last 2 sprites are drawn to too much left
	}

	@Override
	public void tick()
	{
		x += vx;
		y += vy;
		
		timer++;
		if(timer > time) ended = true;
	}

	@Override
	public void render(Graphics g)
	{
		sprite.draw(g, x, y);
	}
}