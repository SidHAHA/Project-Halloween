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
	private Sprite sprHid, sprCharge;
	private Animation anWalk, anChase;
	private Animation anAtk;
	
	private Sprite sprite;
	private int dir;
	
	private int idleTimer, idleTime;
	
	private int strollDir;
	private float strollSpeed;
	public int strollFarness;
	private int strollTimer, strollTime;
	
	private int chargeTimer, chargeTime;
	private boolean coolingDown;
	private int atkCoolDownTimer, atkCoolDownTime;
	private Rect hurtbox;
	
	private enum State { STROLLING, IDLE, CHASING, CHARGING, WHIPPING }
	private State state;
	
	public WhippingVase()
	{
		super();
		
		ss = new SpriteSheet("res/Images/Sprites/Enemies/WhippingVaseSS.png");
		ss.setUnit(16);
		
		sprHid = ss.get(1, 1, 4, 3); // sprite for when not seen waking up
		sprCharge = ss.get(13, 1, 4, 3); // sprite for charging a whip
		
		anWalk = new Animation(60, true); // moving animation
		anWalk.addFrame(ss.get(5, 1, 4, 3));
		anWalk.addFrame(ss.get(9, 1, 4, 3));
		
		anChase = new Animation(15, true); // moving animation
		anChase.addFrame(ss.get(5, 1, 4, 3));
		anChase.addFrame(ss.get(9, 1, 4, 3));
		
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
		
		state = State.IDLE;
		
		idleTimer = 0;
		idleTime = (int) (Math.random() * 3) * 30 + 30; // 1, 1.5 or 2 secs of idle time
		
		strollTimer = strollTime = 0;
		strollFarness = 8;
		strollSpeed = 1f;
		strollDir = -1;
		
		chargeTimer = 0; chargeTime = 45;
		atkCoolDownTimer = 0; atkCoolDownTime = 30;
	}

	@Override
	public void tick()
	{
		manageBehaviour();
		
		managePhysics();
		
		manageTimers();
		
		animate();
	}

	private void manageBehaviour()
	{
		hurtPlayerOnTouch();
		
		if(state == State.IDLE) {}
		
		else if(state == State.STROLLING)
		{
			xMove = strollDir * strollSpeed;
			
			if(bumpLeft || getX() < spawnX - strollFarness * Game.UNIT)
			{
				strollDir = 1;
			}
			
			else if(bumpRight || getX() > spawnX + strollFarness * Game.UNIT)
			{
				strollDir = -1;
			}
			
			dir = strollDir;
		}
		
		// chasing
		int playerDetectFarness = 4;
		
		if((state == State.STROLLING || state == State.IDLE)
				&& playerInRange(playerDetectFarness))
		{
			idleTimer = strollTimer = 0;
			
			state = State.CHASING;
		}
		
		if(state == State.CHASING)
		{
			Player p = GameState.getPlayer();
			
			if(p.getX() < getX()) dir = -1;
			else dir = 1;
			
			xMove = dir * strollSpeed;
			
			// forgetting player
			int playerForgetFarness = 8;
			
			if(!playerInRange(playerForgetFarness))
			{
				state = State.IDLE;
				idleTime = 60 + (int) (Math.random() * 4) * 60; // 4 to 8 secs
			}
		}
		
		
		// whipping attack
		if(playerInRange(2) && !coolingDown
				&& state != State.WHIPPING && state != State.CHARGING)
		{
			state = State.CHARGING;
			
			if(dir == -1) hurtbox = new Rect(2, 14, 50, 21);
			else if(dir == 1) hurtbox = new Rect(12, 14, 50, 21);
		}
		
		if(state == State.WHIPPING)
		{
			xMove = 0;
			
			whipPlayer();
			
			if(anAtk.ended)
			{
				state = State.IDLE;
				coolingDown = true;
				anAtk.reset();
			}
		}
	}
	
	private void whipPlayer()
	{
		int knockXdir = 0;
		
		Player p = GameState.getPlayer();
		
		if(hurtbox.intersectsWith(p.hitbox, getX(), getY(), p.getX(), p.getY()))
		{
			if(p.getX() > getX()) knockXdir = 1;
			if(p.getX() < getX()) knockXdir = -1;
			
			p.knock(4 * knockXdir, 0);
			p.hurt(1);
		}
	}
	private void hurtPlayerOnTouch()
	{
		Player p = GameState.getPlayer();
		
		if(hitbox.intersectsWith(p.hitbox, getX(), getY(), p.getX(), p.getY()))
		{
			p.knock(-p.dir * 4, -0.4f);
			p.hurt(1);
		}
	}
	
	private void managePhysics()
	{
		yMove = yvel;
		fall();
		
		move();
	}
	
	private void manageTimers()
	{
		tickInvinceTimer();
		
		if(state == State.IDLE)
		{
			idleTimer++;
			if(idleTimer > idleTime)
			{
				idleTimer = 0;
				
				state = State.STROLLING;
				strollDir = Math.random() > 0.5f ? -1 : 1; // 50/50 chance of -1 or +1
				strollTime = 4 * 60 + (int) (Math.random() * 4) * 60; // 2 secs
			}
		}
		
		else if(state == State.STROLLING)
		{
			strollTimer++;
			if(strollTimer > strollTime)
			{
				strollTimer = 0;
				
				state = State.IDLE;
				idleTime = 60 + (int) (Math.random() * 4) * 60; // 4 to 8 secs
			}
		}
		
		else if(state == State.CHARGING)
		{
			chargeTimer++;
			
			if(chargeTimer > chargeTime)
			{
				chargeTimer = 0;
				
				state = State.WHIPPING;
			}
		}
		
		if(coolingDown)
		{
			atkCoolDownTimer++;
			if(atkCoolDownTimer > atkCoolDownTime)
			{
				atkCoolDownTimer = 0;
				coolingDown = false;
			}
		}
	}
	
	private void animate()
	{
		if(state == State.IDLE || state == State.STROLLING)
		{
			sprite = anWalk.getFrame();
			anWalk.tick();
		}
		if(state == State.CHASING)
		{
			sprite = anChase.getFrame();
			anChase.tick();
		}
		if(state == State.CHARGING)
		{
			sprite = sprCharge;
		}
		if(state == State.WHIPPING)
		{
			sprite = anAtk.getFrame();
			anAtk.tick();
		}
		
		sprite.updateXDir(dir);
	}
	
	
	@Override
	public void render(Graphics g)
	{
		sprite.draw(g, x, y);
		
		if(GameState.showHitbox) {
			hitbox.show(g, x, y);
			if(state == State.WHIPPING) hurtbox.show(g, x, y);
		}
	}
	
	private boolean playerInRange(float rangeUnit)
	{
		Player p = GameState.getPlayer();
		
		if(Math.abs(p.getX() - getX()) < Game.UNIT * rangeUnit
				&& Math.abs(p.getY() - getY()) < Game.UNIT * 3) return true;
		else return false;
	}
}