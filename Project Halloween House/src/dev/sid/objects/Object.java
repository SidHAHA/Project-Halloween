package dev.sid.objects;

import java.awt.Graphics;

public abstract class Object
{
	public float x, y;
	
	public abstract void tick();
	public abstract void render(Graphics g);
}