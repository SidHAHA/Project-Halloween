package dev.sid.entities.projectiles;

import java.awt.Graphics;

import dev.sid.entities.Entity;
import dev.sid.entities.KettleBlobShooter;
import dev.sid.entities.Player;
import dev.sid.gfx.Sprite;
import dev.sid.gfx.SpriteSheet;
import dev.sid.states.GameState;

public class CoffeeBlob extends Entity
{
	private SpriteSheet ss;
	private Sprite rise, fall;
	private Sprite sprite;
	
	private KettleBlobShooter source;
	private Player target;
	
	private int xdir;
	private float xU, yU; // initial x & y speeds (gravity is fixed)
	
	public CoffeeBlob(KettleBlobShooter source, Player target)
	{
		ss = new SpriteSheet("res/Images/Sprites/Enemies/KettleBlobShooterSS.png");
		rise = ss.get(1, 5);
		fall = ss.get(2, 5);
		sprite = ss.get(3, 5); // dk what this sprite is for but it looks nice so imma use it for now
	
		this.source = source;
		this.target = target;
		
		calculateInitialSpeeds();
	}
	
	@Override
	public void tick()
	{
		if(!bumpDown)
			yU += gravity;
		
		if(bumpDown)
		{
			xU /= 1.5f;
			yU /= 1.5f;
			yU *= -1;
			if(Math.abs(yU) <= 0.5f) yU = 0;
		}
		if(bumpLeft || bumpRight) xU *= -1;
		
		xMove = xU;
		yMove = yU;
		
		move();
		
		GameState.getPlayer().hurtContactDamage(this, hitbox, 1);
	}
	
	@Override
	public void render(Graphics g)
	{
		sprite.draw(g, x, y);
	}
	
	private void calculateInitialSpeeds()
	{
		float range = target.getX() - source.getX();
		float height = target.getY() - source.getY();
		
		yU = -8f + (float) (Math.random() * 0.5f - 0.25f);
		
		xU = 4 * Math.signum(range); // calculate to exactly fall on player
	}
}
