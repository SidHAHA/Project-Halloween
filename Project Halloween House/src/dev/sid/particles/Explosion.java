package dev.sid.particles;

import java.awt.Graphics;

import dev.sid.gfx.Animation;
import dev.sid.gfx.SpriteSheet;

public class Explosion extends Particle
{
	private SpriteSheet ss;
	private Animation anim;
	
	public Explosion(int x, int y)
	{
		super(x, y);
		
		ss = new SpriteSheet("res/Images/Sprites/Particles/ExplosionMemeSS.png");
		
		anim = new Animation(4, false);
		
		for(int i = 0; i < 16; i++)
			anim.addFrame(ss.get(1 + i*2, 1, 2, 3));
	}

	@Override
	public void tick()
	{
		anim.tick();
		
		if(anim.ended)
			ended = true;
	}

	@Override
	public void render(Graphics g)
	{
		anim.getFrame().draw(g, x, y);
	}
}