package dev.sid.entities;

import java.awt.Graphics;

import dev.sid.gfx.Rect;
import dev.sid.gfx.Sprite;
import dev.sid.gfx.SpriteSheet;
import dev.sid.launcher.Game;
import dev.sid.states.GameState;

public class FallingPlate extends Entity
{
	private SpriteSheet ss;
	private Sprite sprSleep, sprPeep, sprFall;
	
	private Sprite sprite;
	
	private boolean fell;
	
	public FallingPlate()
	{
		ss = new SpriteSheet("res/Images/Sprites/Enemies/FallingPlateSS.png");
		ss.setUnit(64);
		sprSleep = ss.get(1, 1);
		sprPeep = ss.get(2, 1);
		sprFall = ss.get(3, 1);
		sprite = sprSleep;
		
		fell = false;
		gravity = 0;
		hitbox = new Rect(8, 8, 48, 48);
	}
	
	@Override
	public void tick()
	{
		if(!fell)
		{
			if(playerIsClose(3)) sprite = sprPeep;
			else sprite = sprSleep;
		}
		
		if(playerIsClose(1)) fell = true;
		
		if(fell)
		{
			sprite = sprFall;
			gravity = 0.3f;
			
			if(bumpDown) dead = true;
			// TODO: play crashing particles after death too!!!!!!!
		}
		
		fall();
		yMove = yvel;
		
		tickStandardTimers();
		move();
	}

	@Override
	public void render(Graphics g)
	{
		sprite.draw(g, x, y);
	}
	
	private boolean playerIsClose(float closeness)
	{
		Player p = GameState.getPlayer();
		
		if(Math.abs(p.getX() - getX()) < Game.UNIT * closeness
				&& Math.abs(p.getY() - getY()) < Game.UNIT * 8) return true;
		else return false;
	}
}