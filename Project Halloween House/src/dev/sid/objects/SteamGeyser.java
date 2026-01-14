package dev.sid.objects;

import java.awt.Color;
import java.awt.Graphics;

import dev.sid.entities.Player;
import dev.sid.gfx.Animation;
import dev.sid.gfx.Rect;
import dev.sid.gfx.Sprite;
import dev.sid.gfx.SpriteSheet;
import dev.sid.launcher.Game;
import dev.sid.particles.SteamParticle;
import dev.sid.states.GameState;

public class SteamGeyser extends Object
{
	private Sprite sprite;
	private SpriteSheet ss;
	private Sprite spStill, spStretch;
	private Animation anShootingSteam;
	
	private int cooldownTimer, cooldownTime;
	private int chargeTimer, chargeTime;
	private int shootTimer, shootTime;
	
	private boolean charging, shooting;
	
	private int tickPerCloud, ticks;
	
	private Rect hurtbox;
	
	public SteamGeyser(int shootTimeOffset)
	{
		ss = new SpriteSheet("res/Images/Sprites/Obstacles/KitchenTraps.png");
		spStill = ss.get(1, 1, 2, 1);
		spStretch = ss.get(3, 1, 2, 1);
		anShootingSteam = new Animation(5, true);
		anShootingSteam.addFrame(spStill);
		anShootingSteam.addFrame(spStretch);
		sprite = spStill;
		
		cooldownTime = 120;
		cooldownTimer = 0 + shootTimeOffset % cooldownTime; 
		chargeTimer = 0; chargeTime = 60;
		shootTimer = 0; shootTime = 120;
		
		charging = false;
		shooting = false;
		
		ticks = 0; tickPerCloud = 4;
		
		hurtbox = new Rect(9, -Game.UNIT * 6, 45, Game.UNIT * 6);
	}
	
	@Override
	public void tick()
	{
		manageState();
		
		if(shooting)
			shootSteam();
		
		animate();
	}

	@Override
	public void render(Graphics g)
	{
		sprite.draw(g, x, y);
		
		if(GameState.showHitbox)
		{
			if(shooting) g.setColor(Color.RED);
			else g.setColor(Color.BLUE);
			hurtbox.show(g, getX(), getY());
		}
	}
	
	private void manageState()
	{
		if(!shooting && !charging)
		{
			cooldownTimer++;
			if(cooldownTimer >= cooldownTime)
			{
				charging = true;
				cooldownTimer = 0;
			}
		}
		else if(charging)
		{
			chargeTimer++;
			if(chargeTimer >= chargeTime)
			{
				charging = false;
				shooting = true;
				chargeTimer = 0;
			}
		}
		else if(shooting)
		{
			shootTimer++;
			if(shootTimer >= shootTime)
			{
				shooting = false;
				shootTimer = 0;
			}
		}
	}
	private void shootSteam()
	{
		if(ticks % tickPerCloud == 0) {
			new SteamParticle(getX() + 16 + (int) (Math.random() * 8), getY() - 16, 1);
			ticks = 0;
		}
		ticks++;
		
		if(shooting)
		{
			Player p = GameState.getPlayer();
			int knockXdir = 0;
			
			if(hurtbox.intersectsWith(p.hitbox, getX(), getY(), p.getX(), p.getY()))
			{
				if(p.getX() >= getX() + 22) knockXdir = 1;
				if(p.getX() < getX() + 22) knockXdir = -1;
				
				p.knock(1 * knockXdir, 0);
				p.hurt(1);
			}
		}
	}
	
	private void animate()
	{
		if(!shooting && !charging)
		{
			sprite = spStill;
			anShootingSteam.reset();
		}
		else if(charging)
		{
			sprite = spStretch;
		}
		else if(shooting)
		{
			sprite = anShootingSteam.getFrame();
			anShootingSteam.tick();
		}
	}
}