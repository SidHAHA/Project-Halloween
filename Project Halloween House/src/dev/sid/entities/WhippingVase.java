package dev.sid.entities;

import java.awt.Graphics;

import dev.sid.gfx.Animation;
import dev.sid.gfx.Rect;
import dev.sid.gfx.Sprite;
import dev.sid.gfx.SpriteSheet;
import dev.sid.launcher.Game;
import dev.sid.states.GameState;

public class WhippingVase extends Entity
{
	private SpriteSheet ss;
	private Sprite sprHid;
	private Animation anWalk, anAtk;
	
	private Sprite sprite;
	private int dir;
	
	private boolean awake;
	private Rect hurtbox;
	private boolean canAttack, attacking;
	private int atkCoolDownTimer, atkCoolDownTime;
	
	public WhippingVase()
	{
		super();
		
		ss = new SpriteSheet("res/Images/Sprites/Enemies/WhippingVaseSS.png");
		ss.setUnit(16);
		sprHid = ss.get(1, 1, 4, 3); // hiding sprite
		anWalk = new Animation(15, true); // walking animation
		anWalk.addFrame(ss.get(5, 1, 4, 3));
		anWalk.addFrame(ss.get(9, 1, 4, 3));
		anAtk = new Animation(5, false); // whipping animation
		anAtk.addFrame(ss.get(1, 4, 4, 3));
		anAtk.addFrame(ss.get(5, 4, 4, 3));
		anAtk.addFrame(ss.get(9, 4, 4, 3));
		anAtk.addFrame(ss.get(13, 4, 4, 3));
		
		sprite = sprHid;
		sprite.setDefaultXDir(-1);
		dir = -1;
		
		hitbox = new Rect(20, 8, 23, 40);
		health = 5;
		
		awake = false;
		
		canAttack = true; attacking = false;
		atkCoolDownTimer = 0; atkCoolDownTime = 30;
	}

	@Override
	public void tick()
	{
		if(!awake && playerIsClose(4))
			awake = true;
		
		if(!attacking)
		{
			dir = (int) Math.signum(GameState.getPlayer().getX() - getX());
			if(dir == 0) dir = 1;
		}
		
		fall();
		yMove = yvel;
		
		behave();
		animate();
		
		tickStandardTimers();
		move();
	}

	@Override
	public void render(Graphics g)
	{
		sprite.draw(g, x, y);
		
		if(GameState.showHitbox) {
			hitbox.show(g, x, y);
			if(attacking) hurtbox.show(g, x, y);
		}
	}
	
	private void behave()
	{
		if(!awake) return;
		
		if(playerIsClose(1.5f))
			attack();
		
		tickAttack();
		
		if(playerIsClose(4) && !attacking)
			xMove = 0.5f * dir;
	}
	
	public void attack()
	{
		if(!attacking && canAttack) // initiation
		{
			attacking = true;
			if(dir == -1) hurtbox = new Rect(2, 14, 50, 21);
			if(dir == 1) hurtbox = new Rect(12, 14, 50, 21);
			anAtk.reset();
			canAttack = false;
		}
	}
	private void tickAttack()
	{
		if(attacking) // while attacking
		{
			Player p = GameState.getPlayer();
			
			if(hurtbox.intersectsWith(p.hitbox, getX(), getY(), p.getX(), p.getY()))
			{
				p.knock(3 * dir, -0.1f);
				p.hurt(1);
			}
			
			if(anAtk.ended) attacking = false;
		}
		
		if(!attacking && !canAttack) // after finish attacking
		{
			atkCoolDownTimer++;
			if(atkCoolDownTimer > atkCoolDownTime)
			{
				atkCoolDownTimer = 0;
				canAttack = true;
			}
		}
	}
	
	private boolean playerIsClose(float closeness)
	{
		Player p = GameState.getPlayer();
		
		if(Math.abs(p.getX() - getX()) < Game.UNIT * closeness
				&& Math.abs(p.getY() - getY()) < Game.UNIT * 3) return true;
		else return false;
	}
	
	private void animate()
	{
		if(!awake) return;
		
		if(attacking)
		{
			anAtk.tick();
			if(!anAtk.ended) sprite = anAtk.getFrame();
		}
		else if(playerIsClose(4))
		{
			anWalk.tick();
			sprite = anWalk.getFrame();
		}
		
		sprite.updateXDir(dir);
	}
}