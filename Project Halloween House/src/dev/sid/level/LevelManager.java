package dev.sid.level;

import dev.sid.entities.FallingPlate;
import dev.sid.entities.KettleBlobShooter;
import dev.sid.entities.PepperShaker;
import dev.sid.entities.SaltShaker;
import dev.sid.entities.Shoe;
import dev.sid.entities.WhippingVase;
import dev.sid.objects.EntranceWallTorch;
import dev.sid.objects.PeepingPainting;
import dev.sid.objects.BrickBlock;
import dev.sid.objects.SteamGeyser;
import dev.sid.states.GameState;

public class LevelManager
{
	private Room entr01, entr02;// entrance zone
	private RoomLink r12, r21;
	
	private RoomLink ek1, ke1; // entrance - kitchen transition
	
	private Room kitchenTest, kitchenTestUp, kitchenTestBottom, kitchenTest2, kitchenTest3; // kitchen
	private RoomLink b12, b21;
	private RoomLink b15, b51;
	private RoomLink b23, b32;
	private RoomLink b34, b43;
	
	public void initLevels()
	{
		// ENTRANCE HALLWAYS AREA
		// entrance 01
		entr01 = new Room("entrance01");
		r12 = new RoomLink(entr01, RoomLink.R, 3, 3);
		entr01.addEntityAtUnit(new WhippingVase(), 100, 4);
		entr01.addEntityAtUnit(new WhippingVase(), 10, 4);
		for(int i = 0; i < 3; i++)
			entr01.addEntityAtUnit(new FallingPlate(), i*2+28, 2);
		
		for(int i = 0; i < 4; i++)
			entr01.addObjectAtUnit(new EntranceWallTorch(), i*8+14, 5);
		for(int i = 0; i < 8; i++)
			entr01.addObjectAtUnit(new EntranceWallTorch(), i*8+74, 5);
		entr01.addObjectAtUnit(new PeepingPainting(0), 38, 5);
		entr01.addObjectAtUnit(new PeepingPainting(1), 54, 5);
		entr01.addObjectAtUnit(new PeepingPainting(2), 68, 4);
		
		// entrance 02
		entr02 = new Room("entrance02");
		
		entr02.addEntityAtUnit(new Shoe(0), 16, 8);
		entr02.addEntityAtUnit(new Shoe(1), 20, 8);
		for(int i = 0; i < 13; i++)
			entr02.addEntityAtUnit(new FallingPlate(), 2+i, 4);
		r21 = new RoomLink(entr02, RoomLink.L, 13, 3);
		ek1 = new RoomLink(entr02, RoomLink.R, 1, 8);
		
		r12.linkWith(r21);
		
		
		// KITCHEN AREA
		kitchenTest = new Room("kitchen test 01");
		ke1 = new RoomLink(kitchenTest, RoomLink.L, 5, 3);
		b12 = new RoomLink(kitchenTest, RoomLink.U, 16, 3);
		b23 = new RoomLink(kitchenTest, RoomLink.R, 5, 3);
		b15 = new RoomLink(kitchenTest, RoomLink.D, 16, 3);

		kitchenTestUp = new Room("kitchen test 02");
		b21 = new RoomLink(kitchenTestUp, RoomLink.D, 4, 3);
		kitchenTest.addEntityAtUnit(new KettleBlobShooter(), 10, 4);
		
		kitchenTestBottom = new Room("kitchen test 05");
		b51 = new RoomLink(kitchenTestBottom, RoomLink.U, 9, 3);
		kitchenTestBottom.addEntityAtUnit(new SaltShaker(), 18, 4);
		kitchenTestBottom.addEntityAtUnit(new PepperShaker(), 15, 4);
		
		kitchenTest2 = new Room("kitchen test 03");
		b32 = new RoomLink(kitchenTest2, RoomLink.L, 5, 4);
		b34 = new RoomLink(kitchenTest2, RoomLink.R, 6, 3);
		kitchenTest2.addObjectAtUnit(new SteamGeyser(119), 4, 9); // their wait time is 120 ticks
		kitchenTest2.addObjectAtUnit(new SteamGeyser(00), 8, 9);
		kitchenTest2.addObjectAtUnit(new SteamGeyser(119), 12, 9);
		
		kitchenTest3 = new Room("kitchen test 04");
		b43 = new RoomLink(kitchenTest3, RoomLink.L, 4, 4);
		kitchenTest3.addObject(new BrickBlock(0, 4, 2, 4));
		kitchenTest3.addObject(new BrickBlock(15, 8, 4, 4));
		kitchenTest3.addObject(new BrickBlock(19, 10, 3, 2));
		
		ek1.linkWith(ke1);
		b12.linkWith(b21);
		b15.linkWith(b51);
		b23.linkWith(b32);
		b34.linkWith(b43);
		
//		entr01.addEntityAtUnit(player, 4, 4);
//		Room.setRoom(entr01);
		kitchenTest3.addEntityAtUnit(GameState.getPlayer(), 6, 6);
		Room.setRoom(kitchenTest3);
	}
}