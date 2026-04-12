package dev.sid.particles;

import java.awt.Graphics;

import dev.sid.gfx.Animation;
import dev.sid.gfx.SpriteSheet;

public class TeleportParticle extends Particle
{
	private SpriteSheet ss;
	private Animation anim;
	
	public TeleportParticle(int x, int y)
	{
		super(x, y);
		
		ss = new SpriteSheet("res/Images/Sprites/Particles/teleportDash.png");
		
		anim = new Animation(4, false);
		
		for(int i = 3; i < 10; i++)
			anim.addFrame(ss.get(1 + i*4, 1, 4, 4));
		
//		overEntities = false;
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