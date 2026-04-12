package dev.sid.launcher.leveleditor;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

import javax.swing.JOptionPane;

import dev.sid.utils.ImageLoader;

public class TileSelector
{
	public static final int UNIT = 32;
	public static final int tsWidth = 4*UNIT, tsHeight = CanvasArea.canvHeight;
	
	public static BufferedImage currentTileSet;
	public static BufferedImage currentTile;
	
	public static int tileXUOnTS, tileYUOnTS;
	public static String currentTSName;
	
	public static int viewX = 0, viewY = 0;
	
	public static void drawTS(Graphics g)
	{
		int xu0 = CanvasArea.canvWidth;
		
//		int tsWidth
		
		g.setColor(Color.WHITE);
		g.fillRect(xu0 * UNIT, 0, tsWidth, tsHeight * UNIT); // white bg
		
		if(currentTileSet != null) {
			g.drawImage(currentTileSet, xu0*UNIT - viewX, -viewY, null);
			
			// grid
			g.setColor(new Color(0, 0, 0, 50));
			for(int i = 0; i < (int) (tsWidth / UNIT); i++) // vertical lines
				g.drawLine((xu0+i)*UNIT, 0, (xu0+i)*UNIT, tsHeight*UNIT);
			for(int j = 0; j < tsHeight; j++) // horizontal lines
				g.drawLine(xu0*UNIT, j*UNIT, (xu0)*UNIT+tsWidth, j*UNIT);
		}
		
		if(cursorOnTS()) { // cursor highlite
			g.setColor(Color.RED);
			g.drawRect(CanvasArea.mouseXUnit*UNIT, CanvasArea.mouseYUnit*UNIT,UNIT,UNIT);
		}
	}
	
	public static void selectTile(int mouseX, int mouseY)
	{
		if(!cursorOnTS()) return;
		
		if(CanvasArea.mouseButton == MouseEvent.BUTTON1) {
			int clickXU = (int) (mouseX - CanvasArea.canvWidth*UNIT) / UNIT;
			int clickYU = (int) (mouseY) / UNIT;
			
			tileXUOnTS = (viewX + clickXU*UNIT) / UNIT;
			tileYUOnTS = (viewY + clickYU*UNIT) / UNIT;
			
			currentTile = currentTileSet.getSubimage(tileXUOnTS*UNIT, tileYUOnTS*UNIT, UNIT, UNIT);
		}
	}
	
	public static void loadTS()
	{
		String tsName = JOptionPane.showInputDialog(LevelEditor.frame, "tile set name", "TestingTileSet");
		String path = "res/TileSets/" + tsName + ".png";
		
		currentTileSet = ImageLoader.loadImage(path);
		currentTSName = tsName;
	}
	
	public static boolean cursorOnTS()
	{
		return CanvasArea.mouseXUnit > CanvasArea.canvWidth-1;

	}
}