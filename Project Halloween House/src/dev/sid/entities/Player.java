package dev.sid.entities;

import java.awt.Color;
import java.awt.Graphics;

import dev.sid.camera.CameraBound;
import dev.sid.gfx.Animation;
import dev.sid.gfx.Rect;
import dev.sid.gfx.Sprite;
import dev.sid.gfx.SpriteSheet;
import dev.sid.launcher.Game;
import dev.sid.level.Room;
import dev.sid.states.GameState;

public class Player extends Entity
{
	private SpriteSheet ss;
	private Sprite sprite;
	
	private Sprite spIdle, spJump, spFall;
	private Animation anWalk, anAtkWalk; // TODO fps shud changes with speed
	
	public int dir;
	
	private float xvel, xAcc, sprintVel, xDeacc;
	private int walkingDir; // rest = 0, left = -1, right = 1
	
	private float jumpVel;
	private boolean isJumping;
	
	private Rect swingHurtBox;
	private boolean canAttack;
	private int atkCoolDownTime, atkCoolDownTimer;
	
	private static enum PlayerState
	{
		IDLE, 
		ACCELERATING, SPRINTING, DEACCELERATING, TURNING,
		ATTACKING
	}
	
	private PlayerState walkState, atkState;
	
	public Player()
	{
		super();
		
		health = 5;
		hitbox = new Rect(20, 23, 23, 41);
		invinceTime = 60;
		
		dir = -1; // leftside by default as drawn in the assets
		
		// sprite work
		ss = new SpriteSheet("res/Images/Sprites/Player/PlayerSS.png");
		
		spIdle = ss.get(1, 1, 2, 2);
		
		anWalk = new Animation(10, true);
		anWalk.addFrame(ss.get(1, 3, 2, 2));
		anWalk.addFrame(ss.get(3, 3, 2, 2));
		anWalk.addFrame(ss.get(5, 3, 2, 2));
		anWalk.addFrame(ss.get(3, 3, 2, 2));
		
		anAtkWalk = new Animation(5, false);
		anAtkWalk.addFrame(ss.get(1, 7, 2, 2));
		anAtkWalk.addFrame(ss.get(3, 7, 2, 2));
		anAtkWalk.addFrame(ss.get(5, 7, 2, 2));
		anAtkWalk.addFrame(ss.get(7, 7, 2, 2));
		
		spJump = ss.get(1, 5, 2, 2);
		spFall = ss.get(3, 5, 2, 2);
		//
		
		walkState = atkState = PlayerState.IDLE;
		
		sprintVel = 2.5f;
		xAcc = sprintVel/10; xDeacc = sprintVel/4;
		walkingDir = 0;
		
		gravity = 0.3f;
		jumpVel = 9f;
		
		atkCoolDownTimer = 0; atkCoolDownTime = 10;
	}
	
	public void tick()
	{
		walk();
		attack();
		
		fall();
		jump();
		yMove = yvel;
		
		tickStandardTimers();
		
		animate();
		sprite.updateXDir(dir);
		
		move();
	}
	
	
	/*  PSEUDOCODE IDEA FOR NEW WAY OF HANDLING TICK()
	 *  INPUT()
	 *	STATE LOGIC (like state combos and overriding)
	 *  PHYSICS (move(), fall() for gravity, etc)
	 *  TIMERS (iframes or state timers)
	 *  ANIMATE()
	 */ 
	
	private void attack()
	{
		if(atkState != PlayerState.ATTACKING && canAttack == false) // when cant attacking
		{
			atkCoolDownTimer++;
			
			if(atkCoolDownTimer >= atkCoolDownTime) {
				canAttack = true;
				atkCoolDownTimer = 0;
			}
		}
		
		if(Game.keyInput.attack.clicked && canAttack) // to attack
		{
			atkState = PlayerState.ATTACKING;
			canAttack = false;
		}
		
		if(atkState == PlayerState.ATTACKING) // while attacking
		{
			int xo, yo;
			xo = 0; yo = 36;
			if(dir == -1) xo = 0;
			else if(dir == 1) xo = 48;
			swingHurtBox = new Rect(xo, yo, 16, 28);
			
			for(Entity e : Room.currentRoom.entities)
			{
				if(e.hitbox.intersectsWith(swingHurtBox, e.getX(), e.getY(), getX(), getY()) && !e.equals(this))
				{
					int dmg = 1;
					float kb = 4 + (float) (Math.random() * 2);
					
					e.knock(kb * dir, 0);
					e.hurt(dmg);
				}
			}
			
			if(anAtkWalk.ended) {
				atkState = PlayerState.IDLE;
				anAtkWalk.reset();
			}
		}
	}
	
	private void walk()
	{
		if(Game.keyInput.right.pressing)
		{
			walkingDir = dir = 1;
			
			if(xvel < sprintVel)
			{
				xvel += xAcc;
				
				walkState = PlayerState.ACCELERATING;
				if(xvel < 0) // velocity to the left
					walkState = PlayerState.TURNING;
			}
			else
			{
				xvel = sprintVel;
				walkState = PlayerState.SPRINTING;
			}
			
		}
		else if(Game.keyInput.left.pressing)
		{
			walkingDir = dir = -1;
			
			if(-xvel < sprintVel)
			{
				xvel -= xAcc;
				
				walkState = PlayerState.ACCELERATING;
				if(-xvel < 0) // velocity to the right
					walkState = PlayerState.TURNING;
			}
			else
			{
				xvel = -sprintVel;
				walkState = PlayerState.SPRINTING;
			}
		}
		else
		{
			if(walkingDir == 1)
			{
				xvel -= xDeacc;
				walkState = PlayerState.DEACCELERATING;
			}
			if(walkingDir == -1)
			{
				xvel += xDeacc;
				walkState = PlayerState.DEACCELERATING;				
			}
			if(walkState == PlayerState.DEACCELERATING && Math.signum(xvel) != walkingDir) // xvel crosses 0
			{
				xvel = 0;
				walkingDir = 0;
				walkState = PlayerState.IDLE;
			}
		}
		
		xMove = xvel;
//		System.out.println(walkState + ";" + xvel);
	}
	
	private void animate()
	{
		if(yMove != 0) // falling or rising
		{
			if(yMove > 0) // falling
				sprite = spFall;
			else if(yMove < 0) // rising
				sprite = spJump;
		}
		else if(xMove == 0) // standing still
		{
			sprite = spIdle;
		}
		else if(xMove != 0) // moving horizontal
		{
			anWalk.tick();
			sprite = anWalk.getFrame();
		}
		
		if(atkState == PlayerState.ATTACKING) // TODO draw animations for different types of movement swing attack
		{
			anAtkWalk.tick();
			if(!anAtkWalk.ended) sprite = anAtkWalk.getFrame();
		}
	}
	
	private void jump() // TODO change completely later
	{
		if(Game.keyInput.jump.clicked && isGrounded())
		{
			yvel = -jumpVel;
			isJumping = true;
		}
		
		if(isJumping && yvel >= 0) isJumping = false;
		
		if(isJumping && !Game.keyInput.jump.pressing)
		{
			yvel = -0.5f;
			isJumping = false;
		}
	}
	
	public void render(Graphics g)
	{
		sprite.draw(g, x, y);
		
		// debug 
		if(GameState.showHitbox)
			if(atkState == PlayerState.ATTACKING) {
				g.setColor(Color.red);
				swingHurtBox.show(g, x, y);
			}
	}
	
	public CameraBound getCurrentBound()
	{
		for(CameraBound cb : Room.currentRoom.getCamBoundsList()) {
			Rect cbRect = new Rect(0, 0, cb.widthUnit * Game.UNIT, cb.heightUnit * Game.UNIT);
			if(hitbox.intersectsWith(cbRect, (int) x, (int) y, cb.xUnit * Game.UNIT, cb.yUnit * Game.UNIT))
				return cb;
		}
		return null;
	}
}