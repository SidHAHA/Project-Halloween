package dev.sid.level;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

import dev.sid.launcher.Game;
import dev.sid.states.GameState;
import dev.sid.utils.ImageLoader;

public class BlockMap // temporary, but will do sm like this
{ // gotta make ur own level editor
	
	private BufferedImage mapData;
	private int[][] map;
	
	private int w, h;
	
	public void loadMap(String path)
	{
		mapData = ImageLoader.loadImage(path);
		w = mapData.getWidth(); h = mapData.getHeight();
		map = new int[h][w];
		
		for(int j = 0; j < h; j++) {
			for(int i = 0; i < w; i++) {
				int col = mapData.getRGB(i, j);
				if(col != 0) // col = 0 for transparent
					map[j][i] = 1;
				else map[j][i] = 0;
			}
		}
	}
	
	public void renderMap(Graphics g) // temp
	{
		int h = map.length;
		for(int j = 0; j < h; j++) {
			int w = map[j].length;
			for(int i = 0; i < w; i++) {
				if(map[j][i] == 1) // 1 => solid block
				{
					g.setColor(new Color(91, 59, 255));
//					g.setColor(new Color(255, 46, 53));
					g.fillRect( (i * Game.UNIT - GameState.getCamera().camX) * Game.SCALE,
								(j * Game.UNIT - GameState.getCamera().camY) * Game.SCALE,
							Game.UNIT * Game.SCALE, Game.UNIT * Game.SCALE);
				}
				
			}
		}
	}
	
	public boolean blockAt(int x, int y)
	{
		int i = (int) (x / Game.UNIT);
		int j = (int) (y / Game.UNIT);
		
		if(i >= w || j >= h || i < 0 || j < 0) return false;
		
		return (map[j][i] == 1); // 1 => solid block
	}
	
	public int getWidth()
	{
		return w;
	}
	public int getHeight()
	{
		return h;
	}
	
}