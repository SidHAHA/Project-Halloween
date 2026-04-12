package dev.sid.level;

import dev.sid.entities.Player;
import dev.sid.launcher.Game;
import dev.sid.states.GameState;

public class RoomLink
{
	public static final int L = 0, R = 1, U = 2, D = 3;
	
	public int side;
	public int x0, length;
	public Room room;
	
	public RoomLink linkedRoom;
	
	public RoomLink(Room room, int side, int x0, int len)
	{
		this.room = room;
		this.side = side;
		this.x0 = x0;
		length = len;
		
		room.roomLinks.add(this);
	}
	
	public static void linkRooms(Room room1, int s1, int x01, int l1, 
						Room room2, int s2, int x02, int l2)
	{
		RoomLink rl1 = new RoomLink(room1, s1, x01, l1);
		RoomLink rl2 = new RoomLink(room2, s2, x02, l2);
		
		rl1.linkWith(rl2);
	}
	
	public boolean playerCanWarp()
	{
		if(Room.currentRoom != this.room) return false;
		
		Player p = GameState.getPlayer();
		
		if(side == L)
			return p.getLeftX() < 0 && p.getTopY() > x0*Game.UNIT && p.getBottomY() < (x0+length)*Game.UNIT;
		else if(side == R)
			return p.getRightX() > room.getWidth()*Game.UNIT && p.getTopY() > x0*Game.UNIT && p.getBottomY() < (x0+length)*Game.UNIT;
		else if(side == U)
			return p.getBottomY() < 0 && p.getLeftX() >= x0*Game.UNIT && p.getRightX() <= (x0+length)*Game.UNIT;
		else if(side == D)
			return p.getTopY() > room.getHeight()*Game.UNIT && p.getLeftX() > x0*Game.UNIT && p.getRightX() < (x0+length)*Game.UNIT;
		
		else return false;
	}
	
	public void warpPlayerToLink()
	{
		if(linkedRoom == null) {
			System.out.println(this.room.lvlName + ":" + this.side + " linked room missing");
			return;
		}
		
		Player p = GameState.getPlayer();
		
		room.removeEntity(p);
		
		int wx = 0, wy = 0;
		
		if(linkedRoom.side == L)
		{
			p.dir = +1; // face right
			wy = linkedRoom.x0 * Game.UNIT;
		}
		if(linkedRoom.side == R)
		{
			p.dir = -1; // face left
			wx = (linkedRoom.room.getWidth() - 2) * Game.UNIT;
			wy = linkedRoom.x0 * Game.UNIT;
		}
		if(linkedRoom.side == U)
		{
			wx = linkedRoom.x0 * Game.UNIT + (p.getX() - x0 * Game.UNIT);
		}
		if(linkedRoom.side == D)
		{
			wx = linkedRoom.x0 * Game.UNIT + (p.getX() - x0 * Game.UNIT);
			wy = (linkedRoom.room.getHeight() - 1 - 2) * Game.UNIT;
		}
		
		Room.setRoom(linkedRoom.room);
		linkedRoom.room.addEntityAt(p, wx, wy);
	}
	
	public void linkWith(RoomLink rl)
	{
		this.linkedRoom = rl;
		rl.linkedRoom = this;
	}
}