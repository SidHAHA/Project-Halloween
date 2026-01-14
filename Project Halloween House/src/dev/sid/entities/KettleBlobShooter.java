package dev.sid.entities;

import java.awt.Graphics;

import dev.sid.entities.projectiles.CoffeeBlob;
import dev.sid.gfx.Animation;
import dev.sid.gfx.Rect;
import dev.sid.gfx.Sprite;
import dev.sid.gfx.SpriteSheet;
import dev.sid.launcher.Game;
import dev.sid.level.Room;
import dev.sid.states.GameState;

public class KettleBlobShooter extends Entity
{
	private SpriteSheet ss;
	private Sprite sprite;
	
	private Sprite idle, charge, shoot;
	private Animation walk, running;
	
	private enum State {IDLE, WALKING, CHASING, CHARGING, SHOOTING};
	private State state;
	private int dir;
	
	private int walkRadius; // to not go too far from spawn point
	
	private float walkSpeed, chaseSpeed;
	
	private int chargeTimer, chargeTime;
	
	private int shootFreezeTimer, shootFreezeTime;
	private int shootCoolDownTimer, shootCoolDownTime;
	private boolean shootCooledDown;
	
	
	public KettleBlobShooter()
	{
		super();
		
		ss = new SpriteSheet("res/Images/Sprites/Enemies/KettleBlobShooterSS.png");
		
		idle = ss.get(4, 1, 3, 2);
		charge = ss.get(1, 3, 3, 2);
		shoot = ss.get(4, 3, 3, 2);
		
		walk = new Animation(30, true);
		walk.addFrame(ss.get(1, 1, 3, 2));
		walk.addFrame(ss.get(4, 1, 3, 2));
		walk.addFrame(ss.get(7, 1, 3, 2));
		walk.addFrame(ss.get(4, 1, 3, 2));
		
		running = new Animation(15, true);
		running.addFrame(ss.get(1, 1, 3, 2));
		running.addFrame(ss.get(4, 1, 3, 2));
		running.addFrame(ss.get(7, 1, 3, 2));
		running.addFrame(ss.get(4, 1, 3, 2));
		
		sprite = idle;
		state = State.WALKING;
		dir = -1;
		
		health = 5;
		hitbox = new Rect(19, 25, 58, 39);
		
		walkRadius = 4;
		walkSpeed = 0.5f;
		chaseSpeed = 1.2f;
		
		chargeTimer = 0; chargeTime = 45;
		
		shootFreezeTimer = 0; shootFreezeTime = (int) (3/2 * 60);
		shootCooledDown = true;
		shootCoolDownTimer = 0; shootCoolDownTime = 2 * 60; // 2 secs
	}

	@Override
	public void tick()
	{
		manageState();
		
		managePhysics();
		
		tickTimers();
		
		animate();
	}

	private void manageState()
	{
		if(state == State.IDLE || state == State.WALKING || state == State.CHASING)
		{
			if(shootCooledDown && playerInRange(4, 3))
			{
				state = State.CHARGING;
			}
		}
		else if(state == State.CHARGING)
		{
			if(chargeTimer > chargeTime)
			{
				state = State.SHOOTING;
				
				Player pTarget = GameState.getPlayer();
				Room.currentRoom.addEntityAt(new CoffeeBlob(this, pTarget),
						getX(), getY());
			}
		}
		else if(state == State.SHOOTING)
		{
			if(shootFreezeTimer > shootFreezeTime) 
			{
				state = State.CHASING;
				
				shootCooledDown = false;
			}
		}
		else if(state == State.CHASING)
		{
			if(!playerInRange(6, 5))
				state = State.IDLE;
		}
	}
	
	private void managePhysics()
	{
		if(state == State.IDLE)
		{
//			state = State.WALKING;
		}
		
		if(state == State.WALKING)
		{
			xMove = dir * walkSpeed;
		}
		
		if(state == State.CHASING)
		{
			Player p = GameState.getPlayer();

			if(p.getX() < getX()) dir = -1;
			else dir = 1;
			
			xMove = dir * chaseSpeed;
		}
		
		fall();
		yMove = yvel;
		
		move();
	}
	
	private void tickTimers()
	{
		tickInvinceTimer();
		
		if(!shootCooledDown)
		{
			if(shootCoolDownTimer > shootCoolDownTime)
			{
				shootCoolDownTimer = 0;
				shootCooledDown = true;
			}
			shootCoolDownTimer++;
		}
		if(state == State.CHARGING)
		{
			if(chargeTimer > chargeTime) 
				chargeTimer = 0;
			chargeTimer++;
		}
		if(state == State.SHOOTING)
		{
			if(shootFreezeTimer > shootFreezeTime) 
				shootFreezeTimer = 0;
			shootFreezeTimer++;
		}
	}
	
	private void animate()
	{
		if(state == State.IDLE)
			sprite = idle;
		if(state == State.WALKING)
		{
			walk.tick();
			sprite = walk.getFrame();
		}
		if(state == State.CHARGING)
			sprite = charge;
		if(state == State.SHOOTING)
		{
			sprite = shoot;
			if(shootFreezeTimer > shootFreezeTime / 2)
				sprite = idle;
		}
		if(state == State.CHASING)
		{
			running.tick();
			sprite = running.getFrame();
		}
		
		sprite.updateXDir(dir);
	}
	
	@Override
	public void render(Graphics g)
	{
		sprite.draw(g, x, y);
	}
	
	private boolean playerInRange(float xRangeUnit, float yRangeUnit)
	{
		Player p = GameState.getPlayer();
		
		if(Math.abs(p.getX() - getX()) < Game.UNIT * xRangeUnit
				&& Math.abs(p.getY() - getY()) < Game.UNIT * yRangeUnit) return true;
		else return false;
	}
}