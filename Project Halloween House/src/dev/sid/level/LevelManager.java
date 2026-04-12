package dev.sid.level;

import dev.sid.bgfg.ScrollingBackground;
import dev.sid.entities.SaltShaker;
import dev.sid.gfx.SpriteSheet;
import dev.sid.objects.ClingHook;
import dev.sid.states.GameState;

public class LevelManager
{
	private Room test, test2, test3;
	
	// entrance corridors
	private Room
			entr01, entr02, entr03, entrSave, entr04, entrSecret1,
												entrBoss;
	
	public void initLevels()
	{
		test = new Room("test");
		test2 = new Room("test2");
		RoomLink.linkRooms(test, RoomLink.R, 10, 4,
				test2, RoomLink.L, 4, 4);
		test3 = new Room("test3");
		RoomLink.linkRooms(test2, RoomLink.R, 1, 4,
				test3, RoomLink.L, 13, 4);
//		test3.addEntityAtUnit(new SaltShaker(), 16, 16);
//		test3.addEntityAtUnit(new PepperShaker(), 19, 16);
		
		
		// entrance zone
		
		entr01 = new Room("entrance01");
		
		entrSecret1 = new Room("entranceSlideSecret");
		RoomLink.linkRooms(entr01, RoomLink.R, 16, 3,
				entrSecret1, RoomLink.L, 6, 3);
		
		setBG(new ScrollingBackground(
				new SpriteSheet("res/Images/Backgrounds/scrollingBGSS.png").get(5, 1, 2, 2),
				+0.75f, -1f));
		entr02 = new Room("entrance02");
		RoomLink.linkRooms(entr01, RoomLink.R, 5, 4,
				entr02, RoomLink.L, 5, 4);
		entr02.addObjectAtUnit(new ClingHook(), 14, 4);
		
		setBG(new ScrollingBackground(
				new SpriteSheet("res/Images/Backgrounds/scrollingBGSS.png").get(1, 3, 2, 2),
				-0.25f, -0.4f));
		entr03 = new Room("entrance03");
		RoomLink.linkRooms(entr03, RoomLink.L, 24, 3,
						entr02, RoomLink.R, 5, 4);
		entr03.addEntityAtUnit(new SaltShaker(), 12, 12);
		
		setBG(new ScrollingBackground(
				new SpriteSheet("res/Images/Backgrounds/scrollingBGSS.png").get(5, 3, 2, 2),
				-0.25f, -0.4f));
		entrSave = new Room("entranceSave");
		RoomLink.linkRooms(entr03, RoomLink.R, 13, 4,
				entrSave, RoomLink.L, 5, 4);
		
		setBG(new ScrollingBackground(
				new SpriteSheet("res/Images/Backgrounds/scrollingBGSS.png").get(7, 3, 2, 2),
				-0.25f, -0.4f));
		entr04 = new Room("entrance04");
		RoomLink.linkRooms(entrSave, RoomLink.R, 6, 4,
				entr04, RoomLink.L, 7, 3);
		entr04.addObjectAtUnit(new ClingHook(), 8, 5);
		
		setBG(new ScrollingBackground(
				new SpriteSheet("res/Images/Backgrounds/scrollingBGSS.png").get(3, 1, 2, 2),
				+0.5f, 0.5f));
		entrBoss = new Room("entranceBoss");
		RoomLink.linkRooms(entr04, RoomLink.R, 26, 4,
				entrBoss, RoomLink.L, 13, 4);
		
		// game start room
//		
		Room.setRoom(entr01);
		entr01.addEntityAtUnit(GameState.getPlayer(), 6, 15);

//		Room.setRoom(test);
//		test.addEntityAtUnit(GameState.getPlayer(), 5, 5);
	}
	
	public static ScrollingBackground holdingBG = new ScrollingBackground(
			new SpriteSheet("res/Images/Backgrounds/scrollingBGSS.png").get(3, 3, 2, 2),
			-0.5f, -0.02f); // temp
	private static void setBG(ScrollingBackground bg)
	{
		holdingBG = bg;
	}
}