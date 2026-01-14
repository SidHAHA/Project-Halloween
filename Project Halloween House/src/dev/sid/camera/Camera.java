package dev.sid.camera;

import dev.sid.entities.Entity;
import dev.sid.entities.Player;
import dev.sid.launcher.Game;
import dev.sid.level.Room;
import dev.sid.states.GameState;

public class Camera
{
	private int camMode;
	
	private boolean changingMode;
	private CameraBound lastBound;
	
	private Entity focus;
	
	private int focusX, focusY;
	public int camX, camY;
	private int targetX, targetY;
	
	private int speedX = 1, speedY = 1;
	
	// debug
	private boolean frozen = false;
	
	private void getFocus()
	{
		focusX = focus.getX();
		focusY = focus.getY();
	}
	
	public void move()
	{
		if(Game.keyInput.camFreeze.clicked) frozen = !frozen;
		if(frozen) return;
		
		
		camMode = currentBound() != null ? currentBound().type : 0;
		
		getFocus();
		
		// setting target coordinate
		if(camMode == CameraBound.FREE) {
			targetX = focusX - (Game.UNIT * 6);
			targetY = focusY - (Game.UNIT * 4);
		}
		else if(camMode == CameraBound.FIXED) {
			targetX = currentBound().xUnit * Game.UNIT;
			targetY = currentBound().yUnit * Game.UNIT;
		}
		else if(camMode == CameraBound.HORIZONTAL) {
			targetX = focusX - (Game.UNIT * 6);
			targetY = currentBound().yUnit * Game.UNIT;
		}
		else if(camMode == CameraBound.VERTICAL) {
			targetX = currentBound().xUnit * Game.UNIT;
			targetY = focusY - (Game.UNIT * 4);
		}
		
		
//		faceCamToPlayerDir();
		
		moveToTarget();
		
		clamp();
	}
	
	private void moveToTarget()
	{
		if(lastBound == null) {
			lastBound = new CameraBound(CameraBound.FREE, 0, 0, 0, 0);
//			System.out.println("this happened 0.O");
		}
		
		if(!lastBound.equals(currentBound())) {
			changingMode = true;
			lastBound = currentBound();
//			System.out.println("CHANGED BOUND");
		}
		if(!changingMode) {
			camX = targetX;
			camY = targetY;
			return;
		}
		
		if(Math.abs(camX - targetX) > Game.UNIT * Game.WIDTH)
			camX = targetX;
		else {
			if(camX > targetX) camX -= speedX;
			if(camX < targetX) camX += speedX;
		}
		
		if(Math.abs(camY - targetY) > Game.UNIT * Game.HEIGHT * 5/3)
			camY = targetY;
		else {
			if(camY > targetY) camY -= speedY;
			if(camY < targetY) camY += speedX;
		}
		
		if(camX == targetX && camY == targetY)
			changingMode = false;
		
		
		// TEMPORARY (TODO: remove and then fix the smooth camera flow towards )
		camX = targetX;
		camY = targetY;
	}
	
	private void faceCamToPlayerDir()
	{
		if(focus instanceof Player == false)
			return;
		
		Player focusP = (Player) focus;
		
		targetX = focusX - (Game.UNIT * 8) + focusP.dir * Game.UNIT * 2;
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
	
	private CameraBound currentBound()
	{
		if(GameState.getPlayer().getCurrentBound() != null)
			return GameState.getPlayer().getCurrentBound();
		return new CameraBound(0, 0, 0, 0, 0);
	}
}