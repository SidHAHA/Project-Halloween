package dev.sid.objects;

import java.awt.Graphics;

import dev.sid.entities.Player;
import dev.sid.gfx.Rect;
import dev.sid.states.GameState;

public abstract class Object
{
	public float x, y;
	
	private Rect triggerBox;
	public void onTrigger() {} // occurs when triggerbox is hit by player
	
	private Rect optionBox; // area in which if player is, options pop up on top of object
	
	protected boolean canOption()
	{
		Player p = GameState.getPlayer();
		return optionBox.intersectsWith(p.hitbox, getX(), getY(), p.getX(), p.getY());
	}
	
	public abstract void tick();
	public abstract void render(Graphics g);
	
	public int getX()
	{
		return (int) x;
	}
	public int getY()
	{
		return (int) y;
	}
}