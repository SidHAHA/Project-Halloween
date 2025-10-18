package dev.sid.states;

import java.awt.Color;
import java.awt.Graphics;

import dev.sid.camera.Camera;
import dev.sid.entities.*;
import dev.sid.gfx.Sprite;
import dev.sid.gfx.SpriteSheet;
import dev.sid.launcher.Game;
import dev.sid.level.Room;
import dev.sid.level.RoomLink;
import dev.sid.objects.NPC;
import dev.sid.objects.PeepingPainting;

public class GameState extends State
{
	// debug options
	public static boolean gridEnabled, showHitbox;
	
	// ROOMS
	private Room tstest; // debug rooms
	private Room lab01;
	
	private Room entr01, entr02;// entrance zone
	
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
		camera = new Camera();
		camera.focusOn(player);
		
		tstest = new Room("tstest");
		tstest.objects.add(new NPC());
		
		lab01 = new Room("lab01");
		lab01.addEntity(GameState.getPlayer(), 5, 13);
		lab01.addEntity(new WhippingVase(), 17, 4);
		
		entr01 = new Room("entrance01");
		r1 = new RoomLink(entr01, RoomLink.R, 3, 3);
		entr01.addEntity(GameState.getPlayer(), 4, 4);
		entr01.addEntity(new WhippingVase(), 100, 4);
		entr01.addEntity(new WhippingVase(), 10, 4);
		entr01.addEntity(new FallingPlate(), 20, 2);
		entr01.addEntity(new FallingPlate(), 22, 2);
		entr01.addEntity(new FallingPlate(), 24, 2);
		for(int i = 0; i < 25; i++)
			entr01.addEntity(new FallingPlate(), 26+i, 2);
		entr01.addObject(new PeepingPainting(0), 38, 5);
		entr01.addObject(new PeepingPainting(1), 54, 5);
		entr01.addObject(new PeepingPainting(2), 68, 4);
		
		
		entr02 = new Room("entrance02");
		r2 = new RoomLink(entr02, RoomLink.L, 13, 3);
		entr02.addEntity(new Shoe(0), 16, 8);
		entr02.addEntity(new Shoe(1), 20, 8);
		for(int i = 0; i < 13; i++)
			entr02.addEntity(new FallingPlate(), 2+i, 4);
		
		r1.linkWith(r2);
		
		Room.setRoom(entr01);
	}
	
	RoomLink r1, r2;
	
	public void tick()
	{
		Room.currentRoom.tick();
		
		camera.move();
		
		if(Game.keyInput.grid.clicked) gridEnabled = !gridEnabled;
		if(Game.keyInput.hitbox.clicked) showHitbox = !showHitbox;
		
		if(Game.keyInput.tempQ.clicked) { // summon random enemy
			int i = (int) (Math.random() * 3);
			
			Entity e = null;
			if(i == 0) e = new Shoe(0);
			if(i == 1) e = new Shoe(1);
			if(i == 2) e = new WhippingVase();
			Room.currentRoom.addEntity(e, (int) (player.getX()/Game.UNIT) + 3,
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