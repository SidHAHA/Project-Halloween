package dev.sid.states;

import java.awt.Color;
import java.awt.Graphics;

import dev.sid.camera.Camera;
import dev.sid.entities.Player;
import dev.sid.launcher.Game;
import dev.sid.level.Room;

public class GameState extends State
{
	// debug options
	private boolean gridEnabled; // also add hitbox show later
	
	private Room temp;
	
	// temporary
	private static Player player;
	
	private static Camera camera;
	
	public GameState()
	{
		gridEnabled = false;
		
		player = new Player();
		
		temp = new Room();
		Room.setRoom(temp);
		
		camera = new Camera();
		camera.focusOn(player);
	}
	
	public void tick()
	{
		// player.tick();
		Room.currentRoom.tick();
		
		camera.move();
		
		if(Game.keyInput.grid.clicked) gridEnabled = !gridEnabled;
	}
	
	public void render(Graphics g)
	{
		g.setColor(new Color(10, 10, 10));
		g.fillRect(0, 0, Game.WIDTH*Game.UNIT*Game.SCALE, Game.HEIGHT*Game.UNIT*Game.SCALE);

		Room.currentRoom.render(g);
		
		// debug stuff
		if(gridEnabled) showGrid(g);
	}
	
	private void showGrid(Graphics g)
	{
		g.setColor(Color.red);
		for(int i = 0; i < Game.WIDTH; i++) { // vertical
			g.drawLine((i * Game.UNIT - (camera.camX % Game.UNIT)) * Game.SCALE, 0,
					(i * Game.UNIT - (camera.camX % Game.UNIT)) * Game.SCALE, Game.HEIGHT * Game.UNIT * Game.SCALE);
		}
		for(int j = 0; j < Game.HEIGHT; j++) { // horizontal
			g.drawLine(0, (j * Game.UNIT - (camera.camY % Game.UNIT)) * Game.SCALE,
					Game.WIDTH*Game.UNIT*Game.SCALE, (j * Game.UNIT - (camera.camY % Game.UNIT)) * Game.SCALE);
		}
	}
	
	public static Player getPlayer()
	{
		return player;
	}
	
	public static Camera getCamera()
	{
		return camera;
	}
}