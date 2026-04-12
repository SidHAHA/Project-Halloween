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
	private int preCamX, preCamY;
	private int targetX, targetY;
	private int speedX = 1, speedY = 1;
	
	public int camX, camY;				// FINAL CAM OUTPUT
	
	// screenshake
	private int shakeTime, shakeTimer;
	private boolean shaking;
	private int xShakeStrength, yShakeStrength; // 0 -> no shake, 1 -> subtle, 2 -> mid, 3 -> strong
	private int shakeOffsetX, shakeOffsetY;
	
	
	// debug
	private boolean frozen = false; // press O to freeze cam at a spot
	
	
	public void initiateScreenShake(int shakeTime, int xStrength, int yStrength)
	{
		this.shakeTime = shakeTime;
		xShakeStrength = xStrength;
		yShakeStrength = yStrength;
		
		shaking = true;
	}
	private void updateScreenShake()
	{
		if(!shaking) return;
		
		shakeOffsetX = (((shakeTimer/2) % 2)*2 -1) * xShakeStrength; // makes it either -1 or 1 times shakestrength
		shakeOffsetY = (((shakeTimer/2) % 2)*2 -1) * yShakeStrength;
		
		shakeTimer++;
		if(shakeTimer > shakeTime)
		{
			shakeTimer = 0;
			shakeTime = 0;
			
			shakeOffsetX = shakeOffsetY = 0;
			shaking = false;
		}
	}
	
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
		
		
//		faceCamToPlayerDir(); // TODO: this works but need smooth transition (for everything tbh)
		
		moveToTarget();
		
		clamp();
		
		updateScreenShake(); // screenshake can override clamp
		
		camX = preCamX + shakeOffsetX;
		camY = preCamY + shakeOffsetY;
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
			preCamX = targetX;
			preCamY = targetY;
			return;
		}
		
		if(Math.abs(preCamX - targetX) > Game.UNIT * Game.WIDTH)
			preCamX = targetX;
		else {
			if(preCamX > targetX) preCamX -= speedX;
			if(preCamX < targetX) preCamX += speedX;
		}
		
		if(Math.abs(preCamY - targetY) > Game.UNIT * Game.HEIGHT * 5/3)
			preCamY = targetY;
		else {
			if(preCamY > targetY) preCamY -= speedY;
			if(preCamY < targetY) preCamY += speedX;
		}
		
		if(preCamX == targetX && preCamY == targetY)
			changingMode = false;
		
		
		// TEMPORARY (TODO: remove and then fix the smooth camera flow towards )
		preCamX = targetX;
		preCamY = targetY;
	}
	
	private void faceCamToPlayerDir() // TODO: shifts based on player face
	{
		if(focus instanceof Player == false)
			return;
		
		Player focusP = (Player) focus;
		
		targetX = focusX - (Game.UNIT * 8) + focusP.dir * Game.UNIT * 2;
	}
	
	private void clamp()
	{
		if(preCamX < 0) preCamX = 0;
		if(preCamY < 0) preCamY = 0;
		if(preCamX + (Game.WIDTH * Game.UNIT) > Room.currentRoom.getWidth() * Game.UNIT)
			preCamX = (Room.currentRoom.getWidth() - Game.WIDTH) * Game.UNIT;
		if(preCamY + (Game.HEIGHT * Game.UNIT) > Room.currentRoom.getHeight() * Game.UNIT)
			preCamY = (Room.currentRoom.getHeight() - Game.HEIGHT) * Game.UNIT;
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