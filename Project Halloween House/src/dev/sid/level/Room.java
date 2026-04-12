package dev.sid.level;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.awt.image.RasterFormatException;
import java.util.ArrayList;

import dev.sid.bgfg.ScrollingBackground;
import dev.sid.camera.CameraBound;
import dev.sid.entities.Entity;
import dev.sid.launcher.Game;
import dev.sid.objects.Object;
import dev.sid.particles.Particle;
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
	
	public String lvlName;
	
	private BlockMap blockmap;
	private BufferedImage textureMap;
	public ScrollingBackground backdrop; // TODO: make this ANY type of background, not just scrolling
	
	public ArrayList<Entity> entities, entityAddQueue, entityRemoveQueue;
	public ArrayList<Object> objects;
	
	private ArrayList<CameraBound> camBounds;
	public ArrayList<RoomLink> roomLinks;
	
	public Room(String lvlName)
	{
		this.lvlName = lvlName;
		
		entities = new ArrayList<Entity>();
		entityAddQueue = new ArrayList<Entity>();
		entityRemoveQueue = new ArrayList<Entity>();
		
		objects = new ArrayList<Object>();
		camBounds = new ArrayList<CameraBound>();
		roomLinks = new ArrayList<RoomLink>();
		
		// temp
		blockmap = new BlockMap();
		blockmap.loadMap("res/LevelData/" + lvlName + ".txt");
		textureMap = ImageLoader.loadImage("res/LevelData/" + lvlName + ".png");
		loadCamBounds("res/LevelData/" + lvlName + ".txt");
		
		backdrop = LevelManager.holdingBG;
	}
	
	private void loadCamBounds(String path)
	{
		String content = TextFile.readFile(path);
		String lines[] = content.split("\n");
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
		
		// 
		for(Entity e : entities)
			e.tick();
		
		for(Object o : objects)
			o.tick();
		
		Particle.tickParticles();
		
		//
		for(RoomLink rl : roomLinks)
			if(rl.playerCanWarp()) rl.warpPlayerToLink();
		
		for(int i = entities.size() - 1; i >= 0; i--)
			if( entities.get(i).dead || entityRemoveQueue.contains(entities.get(i)) ) {
				entities.remove(i);
			}
		entityRemoveQueue.clear();
		// removing entities in reverse order to avoid null error
		
		
		if(backdrop != null)
		{
			backdrop.tick();
		}
	}
	
	public void render(Graphics g)
	{
//		for(CameraBound cb : camBounds)
//			cb.show(g);
		
		if(backdrop != null)
		{
			backdrop.render(g);
		}
		
		if(GameState.gridEnabled)
			blockmap.renderMap(g);
		
		BufferedImage screenTexture;
		try {
			screenTexture = textureMap.getSubimage(GameState.getCamera().camX, GameState.getCamera().camY,
					Game.WIDTH * Game.UNIT, Game.HEIGHT * Game.UNIT);
			
			g.drawImage(screenTexture, 0, 0,
					Game.WIDTH * Game.UNIT,
					Game.HEIGHT * Game.UNIT, null);
		} catch(RasterFormatException e)
		{
			screenTexture = textureMap;
			g.drawImage(screenTexture, -GameState.getCamera().camX, -GameState.getCamera().camY, null);
//			e.printStackTrace();
		}
		
		
		Particle.renderParticlesUnder(g); // particles behind entities and objects
		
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
		
		Particle.renderParticlesOver(g); // particle over entities and objects
	}
	
	public static void setRoom(Room newRoom) // for when warping
	{
		currentRoom = newRoom;
		
		Particle.particles.clear();
		// TODO: reset all onEnter room entity datas
	}
	
	public void addEntity(Entity e)
	{
		entityAddQueue.add(e);
	}
	public void addEntityAt(Entity e, int x, int y) // for exact x y coord instead of units
	{
		entityAddQueue.add(e);
		e.setX(x);
		e.setY(y);
		e.spawnX = e.getX();
		e.spawnY = e.getY();
	}
	public void addEntityAtUnit(Entity e, int xu, int yu)
	{
		entityAddQueue.add(e);
		e.setX(xu * Game.UNIT);
		e.setY(yu * Game.UNIT);
		e.spawnX = e.getX();
		e.spawnY = e.getY();
	}
	public void removeEntity(Entity e)
	{
		entityRemoveQueue.add(e);
	}

	public void addObject(Object o)
	{
		objects.add(o);
	}
	public void addObjectAtUnit(Object o, int xu, int yu)
	{
		objects.add(o);
		o.x = xu * Game.UNIT;
		o.y = yu * Game.UNIT;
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