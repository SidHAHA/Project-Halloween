package dev.sid.level;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

import dev.sid.launcher.Game;
import dev.sid.launcher.leveleditor.LevelEditor;
import dev.sid.launcher.leveleditor.LevelFile;
import dev.sid.states.GameState;
import dev.sid.utils.ImageLoader;
import dev.sid.utils.TextFile;

public class BlockMap // temporary, but will do sm like this
{ // gotta make ur own level editor
	
//	private BufferedImage mapData;
	private int[][] map;
	
	private int w, h;
	
	public void loadMap(String path)
	{
		String content = TextFile.readFile(path);
		String lines[] = content.split("\n");
		
		w = Integer.parseInt(lines[0].split(",")[0]);
		h = Integer.parseInt(lines[0].split(",")[1]);
		
		map = new int[h][w];
		for(int j = 0; j < h; j++) {
			for(int i = 0; i < w; i++) {
				map[j][i] = Integer.parseInt(lines[j+1].split("")[i]);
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