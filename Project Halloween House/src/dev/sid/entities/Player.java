package dev.sid.entities;

import java.awt.Color;
import java.awt.Graphics;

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
	
	private Sprite idletemp;
	private Animation walktemp; // temp
	
	private int dir;
	
	private float xvel, xAcc, sprintVel, xDeacc;
	private int walkingDir; // rest = 0, left = -1, right = 1
	
	private float gravity, yvel;
	private float jumpVel;
	private boolean isJumping, canReleaseJump;
	
	private static enum PlayerState
	{
		IDLE, 
		ACCELERATING, SPRINTING, DEACCELERATING, TURNING
	}
	
	private PlayerState walkState;
	
	// debug
	private boolean showhitbox; // move to gamestate to show for every object & entity
	
	public Player()
	{
		x = 6 * Game.UNIT;
		y = (Game.HEIGHT - 6) * Game.UNIT;
		
		hitbox = new Rect(23, 38, 19, 26);
		
		dir = -1; // leftside by default as drawn in the assets
		ss = new SpriteSheet("res/Images/Sprites/Player/PlayerSS.png");
		
		idletemp = ss.get(1, 1, 2, 2);
		
		walktemp = new Animation(10);
		walktemp.addFrame(ss.get(1, 1, 2, 2));
		walktemp.addFrame(ss.get(3, 1, 2, 2));
		
		walkState = PlayerState.IDLE;
		
		sprintVel = 2.5f;
//		xAcc = 0.05f; xDeacc = 0.05f;
		xAcc = sprintVel/10; xDeacc = sprintVel/4;
		walkingDir = 0;
		
		gravity = 0.3f;
		jumpVel = 9f;
	}
	
	public void tick()
	{
		walk();
		
		fall();
		jump();
		yMove = yvel;
		
		animate();
		
		move();
		
		sprite.updateXDir(dir);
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
		if(xMove == 0)
			sprite = idletemp;
		else
		{
			walktemp.tick();
			sprite = walktemp.getFrame();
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
	
	public void render(Graphics g) {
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
}