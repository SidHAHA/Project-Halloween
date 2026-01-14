package dev.sid.inputs;

import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionListener;

import dev.sid.launcher.Game;

public class MouseInput implements MouseMotionListener
{
	private int mouseX, mouseY;
	
	@Override
	public void mouseMoved(MouseEvent e)
	{
		mouseX = e.getX();
		mouseY = e.getY();
	}
	
	public int getXPixel()
	{
		return (int) (mouseX / Game.SCALE);
	}
	public int getYPixel()
	{
		return (int) (mouseY / Game.SCALE);
	}
	
	
	@Override
	public void mouseDragged(MouseEvent e) {}
}