package dev.sid.entities;

import java.awt.Graphics;

public class SpillingCup extends Entity
{
	public SpillingCup()
	{
		super();
	}
	
	@Override
	public void tick()
	{
		fall();
		yMove = yvel;
		
		move();
		tickStandardTimers();
	}
	
	@Override
	public void render(Graphics g)
	{
		
	}
}