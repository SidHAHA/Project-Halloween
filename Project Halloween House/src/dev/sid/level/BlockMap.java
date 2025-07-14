package dev.sid.level;

import java.awt.Color;
import java.awt.Graphics;

import dev.sid.launcher.Game;
import dev.sid.states.GameState;
import dev.sid.utils.TextFile;

public class BlockMap // PART OF A LEVEL CLASS
{
	private int[][] map;
	
	private int w, h;
	
	public void loadMap(String path)
	{
		String content = TextFile.readFile(path);
		String lines[] = content.split("\n");
		
		w = Integer.parseInt(lines[1].split(",")[0]);
		h = Integer.parseInt(lines[1].split(",")[1]);
		
		map = new int[h][w];
		for(int j = 0; j < h; j++) {
			for(int i = 0; i < w; i++) {
				map[j][i] = Integer.parseInt(lines[j+2].split("")[i]);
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
//					g.setColor(new Color(50, 50, 200));
					g.setColor(new Color(27, 60, 133));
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