package dev.sid.level;

import java.awt.Graphics;
import java.util.ArrayList;

import dev.sid.entities.Entity;
import dev.sid.states.GameState;

//the room objects shud be created automatically thru binary files data

	// EVery room has:
	// - Blockmap (color coded png)
	// - Block Texture (block designs placed thru level editor and stored as a png)
	// - camera bound limits
	// - entities and object locations and details
	// - foreground and backgrounds, with customisable parallax effect?
	
	// all these datas are created per room via level editor
	// and linked together via binary files for each room

public class Room
{
	public static Room currentRoom;
	
	private BlockMap blockmap;
	private ArrayList<Entity> entities;
	
	public Room() 
	{
		entities = new ArrayList<Entity>();
		
		// temporary
		
		entities.add(GameState.getPlayer());
		
		blockmap = new BlockMap();
		blockmap.loadMap("res/LevelData/BMTest.png");
	}
	
	public void tick()
	{
		for(Entity e : entities)
			e.tick();
	}
	
	public void render(Graphics g)
	{
		for(Entity e : entities)
			e.render(g);
		
		blockmap.renderMap(g);
	}
	
	public static void setRoom(Room newRoom) // for when warping
	{
		currentRoom = newRoom;
		
		// ..and maybe more
	}
	
	
	public BlockMap getBlockMap()
	{
		return blockmap;
	}
	
	public int getWidth()
	{
		return blockmap.getWidth();
	}
	public int getHeight()
	{
		return blockmap.getHeight();
	}
}