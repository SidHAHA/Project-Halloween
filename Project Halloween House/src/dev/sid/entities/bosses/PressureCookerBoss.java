package dev.sid.entities.bosses;

import java.awt.Graphics;

import dev.sid.entities.Entity;
import dev.sid.gfx.Animation;
import dev.sid.gfx.Sprite;
import dev.sid.gfx.SpriteSheet;

public class PressureCookerBoss extends Entity
{
	private enum State
	{
		INTRO_CUTSCENE,
		
		SLASH_CHARGE, SLASH_JUMP,
		BASH_CHARGE, BASH_LAUNCH, BASH_AIRTIME, BASH_FALL, BASH_STUN,
		STEAM_READY, STEAM_SPINNING
	}
	
	 private int phase; // 1 or 2
	 private State state;
	 
	 private Sprite sprite;
	 private SpriteSheet ss;
	 private Sprite spIdle;
	 private Sprite spSneak, spCharge, spJump;
	 private Animation anIdle;
	 private Animation anSpin;
	 
	public PressureCookerBoss()
	{
		phase = 1;
	}
	
	public void tick()
	{
		
	}
	
	public void render(Graphics g)
	{
		
	}
}