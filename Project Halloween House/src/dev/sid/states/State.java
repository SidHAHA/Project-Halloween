package dev.sid.states;

import java.awt.Graphics;

public abstract class State
{
	public static State currentState = null;
	
	public static void setState(State newState)
	{
		currentState = newState;
	}
	
	public abstract void tick();
	public abstract void render(Graphics g);
}