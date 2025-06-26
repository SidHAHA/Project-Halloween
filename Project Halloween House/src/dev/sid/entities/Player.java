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

public class Player extends Entity
{
	private SpriteSheet ss;
	private Sprite sprite;
	
	private Sprite spIdle, spJump, spFall;
	private Animation anWalk, anAtkWalk; // TODO fps shud changes with speed
	
	private int dir;
	
	private float xvel, xAcc, sprintVel, xDeacc;
	private int walkingDir; // rest = 0, left = -1, right = 1
	
	private float gravity, yvel;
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
	
	// debug
	private boolean showhitbox; // move to gamestate to show for every object & entity
	
	public Player()
	{
		x = 6 * Game.UNIT;
		y = (Game.HEIGHT - 6) * Game.UNIT;
		
//		hitbox = new Rect(23, 38, 19, 26);
		hitbox = new Rect(20, 23, 23, 41);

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
		
		animate();
		
		move();
		
		sprite.updateXDir(dir);
	}
	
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
		System.out.println(walkState + ";" + xvel);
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
			sprite = anAtkWalk.getFrame();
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
	private void fall()
	{
		if(bumpUp) yvel = 0;
		
		if(isGrounded())
		{
			yvel = 0;
			return;
		}
		
		yvel += gravity;
		if(yvel > 8) yvel = 5; // capping max vel
	}
	
	private boolean isGrounded()
	{
		// if theres a block 1 pixel below, then its grounded
		return ( Room.currentRoom.getBlockMap().blockAt(getLeftX(), getBottomY() + 1)
				|| Room.currentRoom.getBlockMap().blockAt(getRightX(), getBottomY() + 1) );
	}
	
	public void render(Graphics g)
	{
		sprite.draw(g, x, y);
		
		if(Game.keyInput.hitbox.clicked) showhitbox = !showhitbox;
		if(showhitbox)
			hitbox.show(g, x, y);
		
		
		// temp
		if(isGrounded()) {
			g.setColor(Color.BLACK);
			g.fillRect(0, 0, Game.SCALE * 4, Game.SCALE * 4);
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