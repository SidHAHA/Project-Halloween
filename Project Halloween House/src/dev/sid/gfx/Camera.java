package dev.sid.gfx;

import dev.sid.entities.Entity;
import dev.sid.launcher.Game;
import dev.sid.level.Room;

public class Camera
{
	private Entity focus;
	
	private int focusX, focusY;
	public int camX, camY;
	
	private void getFocus()
	{
		focusX = (int) focus.x;
		focusY = (int) focus.y;
	}
	
	public void move()
	{
		getFocus();
		
		camX = focusX - (Game.UNIT * 6);
		camY = focusY - (Game.UNIT * 4);
		
		clamp();
	}
	
	private void clamp()
	{
		if(camX < 0) camX = 0;
		if(camY < 0) camY = 0;
		if(camX + (Game.WIDTH * Game.UNIT) > Room.currentRoom.getWidth() * Game.UNIT)
			camX = (Room.currentRoom.getWidth() - Game.WIDTH) * Game.UNIT;
		if(camY + (Game.HEIGHT * Game.UNIT) > Room.currentRoom.getHeight() * Game.UNIT)
			camY = (Room.currentRoom.getHeight() - Game.HEIGHT) * Game.UNIT;
	}
	
	public void focusOn(Entity e)
	{
		focus = e;
	}
}