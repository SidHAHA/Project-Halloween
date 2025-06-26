package dev.sid.objects;

import java.awt.Graphics;

import dev.sid.gfx.Rect;

public abstract class Object
{
	public float x, y;
	
	private Rect TriggerBox;
	
	public void onTrigger() {} // occurs when triggerbox is hit by player
	
	public abstract void tick();
	public abstract void render(Graphics g);
}