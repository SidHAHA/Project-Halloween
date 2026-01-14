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
	
	// temporary
	private static Player player;
	
	private static Camera camera;
	
	public GameState()
	{
		gridEnabled = showHitbox= false;
		
		player = new Player();
		camera = new Camera();
		camera.focusOn(player);
		
//		// ENTRANCE HALLWAYS AREA
//		// entrance 01
//		entr01 = new Room("entrance01");
//		r12 = new RoomLink(entr01, RoomLink.R, 3, 3);
//		entr01.addEntityAtUnit(new WhippingVase(), 100, 4);
//		entr01.addEntityAtUnit(new WhippingVase(), 10, 4);
//		for(int i = 0; i < 3; i++)
//			entr01.addEntityAtUnit(new FallingPlate(), i*2+28, 2);
//		
//		for(int i = 0; i < 4; i++)
//			entr01.addObject(new EntranceWallTorch(), i*8+14, 5);
//		for(int i = 0; i < 8; i++)
//			entr01.addObject(new EntranceWallTorch(), i*8+74, 5);
//		entr01.addObject(new PeepingPainting(0), 38, 5);
//		entr01.addObject(new PeepingPainting(1), 54, 5);
//		entr01.addObject(new PeepingPainting(2), 68, 4);
//		
//		// entrance 02
//		entr02 = new Room("entrance02");
//		
//		entr02.addEntityAtUnit(new Shoe(0), 16, 8);
//		entr02.addEntityAtUnit(new Shoe(1), 20, 8);
//		for(int i = 0; i < 13; i++)
//			entr02.addEntityAtUnit(new FallingPlate(), 2+i, 4);
//		r21 = new RoomLink(entr02, RoomLink.L, 13, 3);
//		ek1 = new RoomLink(entr02, RoomLink.R, 1, 8);
//		
//		r12.linkWith(r21);
//		
//		
//		// KITCHEN AREA
//		kitchenTest = new Room("kitchen test 01");
//		ke1 = new RoomLink(kitchenTest, RoomLink.L, 5, 3);
//		b12 = new RoomLink(kitchenTest, RoomLink.U, 16, 3);
//		b23 = new RoomLink(kitchenTest, RoomLink.R, 5, 3);
//		b15 = new RoomLink(kitchenTest, RoomLink.D, 16, 3);
//
//		kitchenTestUp = new Room("kitchen test 02");
//		b21 = new RoomLink(kitchenTestUp, RoomLink.D, 4, 3);
//		kitchenTest.addEntityAtUnit(new KettleBlobShooter(), 10, 4);
//		
//		kitchenTestBottom = new Room("kitchen test 05");
//		b51 = new RoomLink(kitchenTestBottom, RoomLink.U, 9, 3);
//		
//		kitchenTest2 = new Room("kitchen test 03");
//		b32 = new RoomLink(kitchenTest2, RoomLink.L, 5, 4);
//		b34 = new RoomLink(kitchenTest2, RoomLink.R, 6, 3);
//		kitchenTest2.addObject(new SteamGeyser(119), 4, 9); // their wait time is 120 ticks
//		kitchenTest2.addObject(new SteamGeyser(00), 8, 9);
//		kitchenTest2.addObject(new SteamGeyser(119), 12, 9);
//		
//		kitchenTest3 = new Room("kitchen test 04");
//		b43 = new RoomLink(kitchenTest3, RoomLink.L, 4, 4);
//		
//		ek1.linkWith(ke1);
//		b12.linkWith(b21);
//		b15.linkWith(b51);
//		b23.linkWith(b32);
//		b34.linkWith(b43);
//		
////		entr01.addEntityAtUnit(player, 4, 4);
////		Room.setRoom(entr01);
//		kitchenTest2.addEntityAtUnit(player, 6, 6);
//		Room.setRoom(kitchenTest2);
		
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
		
		highliteCursorUnit(g);
	}
	
	private void displayCursorBlockLocation()
	{
		if(gridEnabled)
		{
			int mx = GameState.getCamera().camX + Game.mouseInput.getXPixel();
			int my = GameState.getCamera().camY + Game.mouseInput.getYPixel();
			
			Game.setWindowTitle(Game.title + " " + mx/Game.UNIT + "," + my/Game.UNIT);
		}
		else Game.setWindowTitle(Game.title);
	}
	private void highliteCursorUnit(Graphics g)
	{
		if(gridEnabled)
		{
			g.setColor(Color.YELLOW);
			g.drawRect((int) (Game.mouseInput.getXPixel() / Game.UNIT) * Game.UNIT * Game.SCALE,
					(int) (Game.mouseInput.getYPixel() / Game.UNIT) * Game.UNIT * Game.SCALE,
					Game.UNIT * Game.SCALE, Game.UNIT * Game.SCALE);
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