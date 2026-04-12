package dev.sid.entities;

import java.awt.Graphics;

import dev.sid.gfx.Rect;
import dev.sid.launcher.Game;
import dev.sid.level.Room;
import dev.sid.particles.Explosion;

public abstract class Entity
{
	protected float x, y;
	
	public Rect hitbox;
	public int cx, cy; // centre of entities, for certain behaviors
	public boolean isSolid; // wether can pass thru blocks or not
	
	public int health;
	public boolean isInvincible;
	protected int invinceTimer, invinceTime;
	
	public boolean dead;
	
	protected float xkb, ykb;
	private boolean knockable, underKb;
	private int kbTimer, kbTime;
	
	public float xMove, yMove;
	protected boolean bumpUp, bumpDown, bumpLeft, bumpRight;
	
	protected float gravity, yvel, maxFallSpeed;
	
	
	public int spawnX, spawnY; // for entity data in rooms, and their behviours
	
	
	public abstract void tick();
	public abstract void render(Graphics g);
	
	public Entity()
	{
		hitbox = new Rect(0, 0, Game.UNIT, Game.UNIT);
		isSolid = true;
		
		health = 1;
		invinceTimer = 0; invinceTime = 20;
		dead = false;
		
		knockable = true; underKb = false;
		kbTimer = 0; kbTime = 20;
		
		yvel = 0; gravity = 0.3f; maxFallSpeed = 8f;
	}
	
	public void tickInvinceTimer()
	{
		// invince timer
		if(isInvincible) invinceTimer++;
		if(invinceTimer > invinceTime)
		{
			isInvincible = false;
			invinceTimer = 0;
		}
	}
	public void hurt(int dmg)
	{
		if(isInvincible) return;

		health -= dmg;
		if(health <= 0)
			die();
		
		isInvincible = true;
	}
	
	public void die()
	{
		dead = true;
		new Explosion(getX()+Game.UNIT/2, getY()-Game.UNIT/2);
	}
	
	public void knock(float xkb, float ykb)
	{
		if(underKb || isInvincible) return; // dont listen if already under kb
		
		underKb = true;
		
		this.xkb = xkb;
		this.ykb = ykb;
	}
	
	protected void fall()
	{
		if(bumpUp) yvel = 0;
		
		if(isGrounded())
		{
			yvel = 0;
			return;
		}
		
		yvel += gravity;
		if(yvel > maxFallSpeed)
			yvel = maxFallSpeed; // capping max vel
	}
	
	// motion
	public void move()
	{
		if(knockable && underKb)
		{
			if(xkb != 0) xMove = xkb;
			if(ykb != 0) yMove = ykb;
			
			kbTimer++;
			if(kbTimer > kbTime) {
				kbTimer = 0;
				underKb = false;
				xkb = ykb = 0;
			}
		}
		
		moveX();
		moveY();
	}
	
	public void moveX()
	{
		bumpLeft = false;
		bumpRight = false;
		
		if(xMove < 0 && isSolid) // left
		{
			int tx = (int) (x + hitbox.xOffset + xMove);
			
			if(Room.currentRoom.getBlockMap().blockAt( tx, getTopY() )
					|| Room.currentRoom.getBlockMap().blockAt( tx, getBottomY() )) {
				xMove = ( ((int) (tx / Game.UNIT) + 1) * Game.UNIT ) - getLeftX()  ; 
				bumpLeft = true;
			}
		}
		
		if(xMove > 0 && isSolid) // right
		{
			int tx = (int) (x + hitbox.xOffset + hitbox.width -1 + xMove);
			
			if(Room.currentRoom.getBlockMap().blockAt( tx, getTopY() )
					|| Room.currentRoom.getBlockMap().blockAt( tx, getBottomY() )) {
				xMove = ((int) (tx / Game.UNIT) * Game.UNIT ) - (getRightX() + 1) ;
				bumpRight = true;
			}
		}
		
		x += xMove;
		xMove = 0;
	}
	public void moveY()
	{
		bumpUp = false;
		bumpDown = false;
		
		if(yMove < 0 && isSolid) // up
		{
			int ty = (int) (y + hitbox.yOffset + yMove);
			
			if(Room.currentRoom.getBlockMap().blockAt( getLeftX(), ty )
					|| Room.currentRoom.getBlockMap().blockAt( getRightX(), ty )) {
				yMove = ( ((int) (ty / Game.UNIT) + 1) * Game.UNIT ) - getTopY() ; 
				bumpUp = true;
			}
		}
		
		if(yMove > 0 && isSolid) // down
		{
			int ty = (int) (y + hitbox.yOffset + hitbox.height - 1 + yMove);
			
			if(Room.currentRoom.getBlockMap().blockAt( getLeftX(), ty )
					|| Room.currentRoom.getBlockMap().blockAt( getRightX(), ty )) {
				yMove = ( (int) (ty / Game.UNIT) * Game.UNIT ) - (getBottomY() + 1);
				bumpDown = true;
			}
		}
		
		y += yMove;
		yMove = 0;
	}
	
	protected boolean isGrounded()
	{
		// if theres a block 1 pixel below, then its grounded
		return ( Room.currentRoom.getBlockMap().blockAt(getLeftX(), getBottomY() + 1)
				|| Room.currentRoom.getBlockMap().blockAt(getRightX(), getBottomY() + 1) )
				&& yvel >= 0; // TODO: new && added... beware!@*(!!
	}
	
	public int getX()
	{
		return (int) x;
	}
	public int getY()
	{
		return (int) y;
	}
	public void setX(int x)
	{
		this.x = x;
	}
	public void setY(int y)
	{
		this.y = y;
	}
	
	// corner pixels coordinates
	public int getLeftX()
	{
		return (int) (x + hitbox.xOffset);
	}
	public int getRightX()
	{
		return (int) (x + hitbox.xOffset + hitbox.width - 1);
	}
	public int getTopY()
	{
		return (int) (y + hitbox.yOffset);
	}
	public int getBottomY()
	{
		return (int) (y + hitbox.yOffset + hitbox.height - 1);
	}
}