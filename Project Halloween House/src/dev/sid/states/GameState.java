package dev.sid.states;

import java.awt.Color;
import java.awt.Graphics;

import dev.sid.camera.Camera;
import dev.sid.entities.Entity;
import dev.sid.entities.Player;
import dev.sid.entities.Shoe;
import dev.sid.entities.WhippingVase;
import dev.sid.launcher.Game;
import dev.sid.level.LevelManager;
import dev.sid.level.Room;

public class GameState extends State
{
	// debug options
	public static boolean gridEnabled, showHitbox;
	public static boolean debugGhost;
	public static int debugSpeedCount;
	
	// temporary
	private static Player player;
	
	private static Camera camera;
	
	public GameState()
	{
		gridEnabled = showHitbox = debugGhost = false;
		debugSpeedCount = 0;
		
		player = new Player();
		camera = new Camera();
		camera.focusOn(player);
		
		LevelManager levelManager = new LevelManager();
		levelManager.initLevels();
	}
	
	public void tick()
	{
		Room.currentRoom.tick();
		
		camera.move();
		
		// debug tools
		
		if(Game.keyInput.grid.clicked) gridEnabled = !gridEnabled;
		if(Game.keyInput.hitbox.clicked) showHitbox = !showHitbox;
		if(Game.keyInput.ghost.clicked) debugGhost = !debugGhost;
		if(Game.keyInput.speed.clicked)
		{
			debugSpeedCount++;
			debugSpeedCount %= 3;
			if(debugSpeedCount == 0)
				player.ghostSpeed = 4;
			else if(debugSpeedCount == 1)
				player.ghostSpeed = 8;
			else if(debugSpeedCount == 2)
				player.ghostSpeed = 16;
			
		}
		
		displayCursorBlockLocation();
		
		if(Game.keyInput.tempDebug.clicked) { // summon random enemy
			int i = (int) (Math.random() * 3);
			
			Entity e = null;
			if(i == 0) e = new Shoe(0);
			if(i == 1) e = new Shoe(1);
			if(i == 2) e = new WhippingVase();
			Room.currentRoom.addEntityAtUnit(e, (int) (player.getX()/Game.UNIT) + 3,
					(int) (player.getY()/Game.UNIT) - 2);
		}
	}
	
	public void render(Graphics g)
	{
		g.setColor(new Color(89, 86, 82));
		g.fillRect(0, 0, Game.WIDTH*Game.UNIT*Game.SCALE, Game.HEIGHT*Game.UNIT*Game.SCALE);

		Room.currentRoom.render(g);
		
		// debug stuff
		if(gridEnabled) showGrid(g);
		
		// HUD stuff
		GameState.getPlayer().drawInterface(g);
	}
	
	private void showGrid(Graphics g) // debug option
	{
		g.setColor(Color.red);
		for(int i = 0; i < Game.WIDTH; i++) { // vertical
			g.drawLine((i * Game.UNIT - (camera.camX % Game.UNIT)), 0,
					(i * Game.UNIT - (camera.camX % Game.UNIT)), Game.HEIGHT * Game.UNIT);
		}
		for(int j = 0; j < Game.HEIGHT; j++) { // horizontal
			g.drawLine(0, (j * Game.UNIT - (camera.camY % Game.UNIT)),
					Game.WIDTH*Game.UNIT, (j * Game.UNIT - (camera.camY % Game.UNIT)));
		}
		
		highliteCursorUnit(g);
	}
	
	private void displayCursorBlockLocation() // debug option
	{
		if(gridEnabled)
		{
			int mx = GameState.getCamera().camX + Game.mouseInput.getXPixel();
			int my = GameState.getCamera().camY + Game.mouseInput.getYPixel();
			
			Game.setWindowTitle(Game.title + " " + mx/Game.UNIT + "," + my/Game.UNIT);
		}
		else Game.setWindowTitle(Game.title);
	}
	private void highliteCursorUnit(Graphics g) // debug option
	{
		if(gridEnabled)
		{
			g.setColor(Color.YELLOW);
			g.drawRect((int) (Game.mouseInput.getXPixel() / Game.UNIT) * Game.UNIT,
					(int) (Game.mouseInput.getYPixel() / Game.UNIT) * Game.UNIT,
					Game.UNIT, Game.UNIT);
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