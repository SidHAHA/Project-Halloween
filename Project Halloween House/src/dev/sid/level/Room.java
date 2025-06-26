package dev.sid.level;

import java.awt.Graphics;
import java.util.ArrayList;

import dev.sid.camera.CameraBound;
import dev.sid.entities.Entity;
import dev.sid.states.GameState;
import dev.sid.utils.TextFile;

//the room objects shud be created automatically thru binary files data

	// EVery room has:
	// - Blockmap (text array)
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
	private ArrayList<CameraBound> camBounds;
	
	public Room()
	{
		entities = new ArrayList<Entity>();
		camBounds = new ArrayList<CameraBound>();
		
		// temporary
		
		entities.add(GameState.getPlayer());
		
		blockmap = new BlockMap();
		blockmap.loadMap("res/LevelData/camTest.txt");
		loadCamBounds("res/LevelData/camTest.txt");
	}
	
	private void loadCamBounds(String path)
	{
		String content = TextFile.readFile(path);
		String lines[] = content.split("\n");
		for(int i = 2 + blockmap.getHeight(); i < lines.length; i++) {
			String[] camBoundData = lines[i].split(",");
			int ty = Integer.parseInt(camBoundData[0]);
			int xu = Integer.parseInt(camBoundData[1]);
			int yu = Integer.parseInt(camBoundData[2]);
			int wu = Integer.parseInt(camBoundData[3]);
			int hu = Integer.parseInt(camBoundData[4]);
			CameraBound cb = new CameraBound(ty, xu, yu, wu, hu);
			camBounds.add(cb);
		}
	}
	
	public void tick()
	{
		for(Entity e : entities)
			e.tick();
	}
	
	public void render(Graphics g)
	{
		for(CameraBound cb : camBounds)
			cb.show(g);
		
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
	public ArrayList<CameraBound> getCamBoundsList()
	{
		return camBounds;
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