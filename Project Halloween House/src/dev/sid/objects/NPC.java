package dev.sid.objects;

import java.awt.Graphics;

import dev.sid.gfx.Animation;
import dev.sid.gfx.SpriteSheet;
import dev.sid.launcher.Game;

public class NPC extends Object
{
	private SpriteSheet ss;
	private Animation anim;
	
	public NPC()
	{
		ss = new SpriteSheet("res/Images/Sprites/LizardNPC.png");
		ss.setUnit(16);
		
		anim = new Animation(60, true);
		anim.addFrame(ss.get(1, 1, 4, 3));
		anim.addFrame(ss.get(1, 4, 4, 3));
		
		x = 11 * Game.UNIT; y = 9.5f * Game.UNIT;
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