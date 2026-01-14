package dev.sid.objects;

import java.awt.Graphics;

import dev.sid.gfx.Animation;
import dev.sid.gfx.SpriteSheet;

public class EntranceWallTorch extends Object
{
	private SpriteSheet ss;
	private Animation anim;
	
	public EntranceWallTorch()
	{
		ss = new SpriteSheet("res/Images/Sprites/Objects/EntranceItems.png");
		
		anim = new Animation(10, true);
		anim.addFrame(ss.get(1, 1));
		anim.addFrame(ss.get(2, 1));
		anim.addFrame(ss.get(3, 1));
	}
	
	@Override
	public void tick()
	{
		anim.tick();
	}

	@Override
	public void render(Graphics g) {
		anim.getFrame().draw(g, x, y);
	}
}