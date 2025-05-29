package dev.sid.entities;

import java.awt.Graphics;

import dev.sid.gfx.Rect;
import dev.sid.launcher.Game;
import dev.sid.level.Room;

public abstract class Entity
{
	public float x, y;
	protected Rect hitbox;
	
	public float xMove, yMove;
	protected boolean bumpUp, bumpDown, bumpLeft, bumpRight;
	
	
	public abstract void tick();
	public abstract void render(Graphics g);
	
	// motion
	public void move()
	{
		moveX();
		moveY();
	}
	
	public void moveX()
	{
		bumpLeft = false;
		bumpRight = false;
		
		if(xMove < 0) // left
		{
			int tx = (int) (x + hitbox.xOffset + xMove);
			
			if(Room.currentRoom.getBlockMap().blockAt( tx, getTopY() )
					|| Room.currentRoom.getBlockMap().blockAt( tx, getBottomY() )) {
				xMove = ( ((int) (tx / Game.UNIT) + 1) * Game.UNIT ) - getLeftX()  ; 
				bumpLeft = true;
			}
		}
		
		if(xMove > 0) // right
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
		
		if(yMove < 0) // up
		{
			int ty = (int) (y + hitbox.yOffset + yMove);
			
			if(Room.currentRoom.getBlockMap().blockAt( getLeftX(), ty )
					|| Room.currentRoom.getBlockMap().blockAt( getRightX(), ty )) {
				yMove = ( ((int) (ty / Game.UNIT) + 1) * Game.UNIT ) - getTopY() ; 
				bumpUp = true;
			}
		}
		
		if(yMove > 0) // down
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
	
	// corner pixels coordinates
	protected int getLeftX()
	{
		return (int) (x + hitbox.xOffset);
	}
	protected int getRightX()
	{
		return (int) (x + hitbox.xOffset + hitbox.width - 1);
	}
	protected int getTopY()
	{
		return (int) (y + hitbox.yOffset);
	}
	protected int getBottomY()
	{
		return (int) (y + hitbox.yOffset + hitbox.height - 1);
	}
}