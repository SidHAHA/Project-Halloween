package dev.sid.states;

import java.awt.Color;
import java.awt.Graphics;

import dev.sid.camera.Camera;
import dev.sid.entities.Player;
import dev.sid.entities.Shoe;
import dev.sid.entities.VaseEnemy;
import dev.sid.gfx.Sprite;
import dev.sid.gfx.SpriteSheet;
import dev.sid.launcher.Game;
import dev.sid.level.Room;
import dev.sid.objects.NPC;

public class GameState extends State
{
	// debug options
	public static boolean gridEnabled, showHitbox;
	
	private Room temp, tstest;
	
	// temporary
	private static Player player;
	
	private static Camera camera;
	
	// HUD Asset
	private SpriteSheet hudSS;
	private Sprite emptyHealth, healthIcon;
	
	public GameState()
	{
		hudSS = new SpriteSheet("res/Images/Sprites/UI/HUD.png");
		emptyHealth = hudSS.get(1, 1);
		healthIcon = hudSS.get(2, 1);
		
		gridEnabled = showHitbox= false;
		
		player = new Player();
		
//		temp = new Room("camTest");
//		temp.addEntity(GameState.getPlayer(), 12, 24);
//		temp.addEntity(new Shoe(0), 5, 28);
//		temp.addEntity(new Shoe(0), 19, 19);
//		temp.addEntity(new Shoe(1), 21, 19);
//		temp.addEntity(new Shoe(1), 17, 26);
//		temp.addEntity(new VaseEnemy(), 27, 25);
		
//		temp = new Room("test2");
//		temp.addEntity(GameState.getPlayer(), 4, 7);
//		temp.addEntity(new Shoe(0), 23, 10);
//		temp.addEntity(new Shoe(1), 41, 7);
//		temp.addEntity(new VaseEnemy(), 35, 3);
		
		tstest = new Room("tstest");
		tstest.objects.add(new NPC());
		tstest.addEntity(GameState.getPlayer(), 2, 5);
		
		Room.setRoom(tstest);
		
		camera = new Camera();
		camera.focusOn(player);
	}
	
	public void tick()
	{
		Room.currentRoom.tick();
		
		camera.move();
		
		if(Game.keyInput.grid.clicked) gridEnabled = !gridEnabled;
		if(Game.keyInput.hitbox.clicked) showHitbox = !showHitbox;
	}
	
	public void render(Graphics g)
	{
		g.setColor(new Color(89, 86, 82));
		g.fillRect(0, 0, Game.WIDTH*Game.UNIT*Game.SCALE, Game.HEIGHT*Game.UNIT*Game.SCALE);

		Room.currentRoom.render(g);
		
		// debug stuff
		if(gridEnabled) showGrid(g);
		
		// HUD stuff
		for(int i = 0; i < 5; i++)
			emptyHealth.drawOnScreen(g, (i+1) * Game.UNIT / 2, Game.UNIT / 2);
		for(int i = 0; i < player.health; i++)
			healthIcon.drawOnScreen(g, (i+1) * Game.UNIT / 2, Game.UNIT / 2);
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