package dev.sid.level;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

import dev.sid.camera.CameraBound;
import dev.sid.entities.Entity;
import dev.sid.launcher.Game;
import dev.sid.objects.Object;
import dev.sid.states.GameState;
import dev.sid.utils.ImageLoader;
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
	private BufferedImage textureMap;
	
	public ArrayList<Entity> entities, entityAddQueue;
	public ArrayList<Object> objects;
	
	private ArrayList<CameraBound> camBounds;
	
	public Room(String lvlName)
	{
		entities = new ArrayList<Entity>();
		entityAddQueue = new ArrayList<Entity>();
		
		objects = new ArrayList<Object>();
		camBounds = new ArrayList<CameraBound>();
		
		// temp
		blockmap = new BlockMap();
		blockmap.loadMap("res/LevelData/" + lvlName + ".txt");
		textureMap = ImageLoader.loadImage("res/LevelData/" + lvlName + ".png");
		loadCamBounds("res/LevelData/" + lvlName + ".txt");
	}
	
	private void loadCamBounds(String path)
	{
		String content = TextFile.readFile(path);
		String lines[] = content.split("\n");
		System.out.println(lines[1]);
		int n = Integer.parseInt(lines[1].split(",")[2]);
		for(int i = 0; i < n; i++) {
			String[] camBoundData = lines[2+blockmap.getHeight()+i].split(",");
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
		for(Entity ea : entityAddQueue)
			entities.add(ea);
		entityAddQueue.clear();
		
		for(Entity e : entities)
			e.tick();
		
		for(Object o : objects)
			o.tick();
		
		for(int i = entities.size() - 1; i > 0; i--)
			if(entities.get(i).dead) entities.remove(i);
		// removing dead entities in reverse order to avoid null error
	}
	
	public void render(Graphics g)
	{
//		for(CameraBound cb : camBounds)
//			cb.show(g);
		
		blockmap.renderMap(g);
		BufferedImage screenTexture = textureMap.getSubimage(GameState.getCamera().camX, GameState.getCamera().camY,
				Game.WIDTH * Game.UNIT, Game.HEIGHT * Game.UNIT);
		g.drawImage(screenTexture, 0, 0,
				Game.WIDTH * Game.UNIT * Game.SCALE,
				Game.HEIGHT * Game.UNIT * Game.SCALE, null);
		
		for(Object o : objects)
			o.render(g);
		
		for(Entity e : entities)
		{
			e.render(g);
			
			if(GameState.showHitbox) {
				g.setColor(Color.RED);
				e.hitbox.show(g, e.getX(), e.getY());
			}
		}
	}
	
	public static void setRoom(Room newRoom) // for when warping
	{
		currentRoom = newRoom;
		
		// ..and maybe more
	}
	
	public void addEntity(Entity e, int xu, int yu)
	{
		entityAddQueue.add(e);
		e.setX(xu * Game.UNIT);
		e.setY(yu * Game.UNIT);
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