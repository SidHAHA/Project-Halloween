package dev.sid.launcher.leveleditor;

import java.awt.image.BufferedImage;
import java.util.ArrayList;

import javax.swing.JOptionPane;

import dev.sid.camera.CameraBound;
import dev.sid.utils.ImageLoader;
import dev.sid.utils.TextFile;

public class LevelFile
{
	public int width, height; // get upon new file or loading file
	
	public int[][] blockMap;
	
	public ArrayList<CameraBound> camBounds;
	
	public BufferedImage tileTexture;
	public Object[][][] tileMap; // y, x, {xu, yu, tsImgFilename}
	
	public String fileName; // for default saving with this name after first time of saving
	
	public LevelFile(int w, int h)
	{
		width = w; height = h;
		fileName = "";
		
		blockMap = new int[height][width];
		tileTexture = new BufferedImage(w*CanvasArea.UNIT, h*CanvasArea.UNIT, BufferedImage.TYPE_INT_ARGB); // empty img
		tileMap = new Object[height][width][3];
		camBounds = new ArrayList<CameraBound>();
	}
	
	// Level txt file Structure (so far)
	// line0: filename string (use to find the texturemap png of the same name)
	// line1: width,height, no. of cambounds
	// 2d array text of 0s & 1s for blockmap
	// 2d array of (xu,yu,tsImgFileName) for tiles for when loading in leveleditor
	
	public static void loadFile(String path)
	{
		String content = TextFile.readFile(path);
		String lines[] = content.split("\n");
		
		int w = Integer.parseInt(lines[1].split(",")[0]);
		int h = Integer.parseInt(lines[1].split(",")[1]);
		int cbN = Integer.parseInt(lines[1].split(",")[2]);

		LevelFile lvl = new LevelFile(w, h);
		lvl.fileName = lines[0];
		
//		lvl.tileTexture = ImageLoader.loadImage("res/LevelData/"+lvl.fileName+".png");
//		if(lvl.tileTexture == null)
		lvl.tileTexture = new BufferedImage(w*CanvasArea.UNIT, h*CanvasArea.UNIT, BufferedImage.TYPE_INT_ARGB);
		
		for(int j = 0; j < h; j++)
			for(int i = 0; i < w; i++)
				lvl.blockMap[j][i] = Integer.parseInt(lines[j+2].split("")[i]);
		
		for(int k = 2 + h; k < 2+h + cbN; k++) { // cbN is number of CBs; 2+h is the lines before CB data
			String[] camBoundData = lines[k].split(",");
			int ty = Integer.parseInt(camBoundData[0]);
			int xu = Integer.parseInt(camBoundData[1]);
			int yu = Integer.parseInt(camBoundData[2]);
			int wu = Integer.parseInt(camBoundData[3]);
			int hu = Integer.parseInt(camBoundData[4]);
			CameraBound cb = new CameraBound(ty, xu, yu, wu, hu);
			lvl.camBounds.add(cb);
		}
		
		String[][] tileMapData = new String[h][w];
		for(int j = 0; j < h; j++) {
			tileMapData[j] = lines[2+h+cbN + j].split(",");
			for(int i = 0; i < w; i++) {
				String[] data = tileMapData[j][i].split("/");
				if(data[0].equals("null")) continue; // ASSUMPTION: if data[0] is null, rest must be null too
				
				int tx = Integer.parseInt(data[0]);
				int ty = Integer.parseInt(data[1]);
				String tsName = data[2];
				
				int UNIT = TileSelector.UNIT;
				BufferedImage tileSet = ImageLoader.loadImage( "res/TileSets/" + tsName + ".png");
				BufferedImage tile = tileSet.getSubimage(tx * UNIT, ty * UNIT, UNIT, UNIT);
				
				for(int py = 0; py < tile.getHeight(); py++)
					for(int px = 0; px < tile.getWidth(); px++)
						lvl.tileTexture.setRGB(i*UNIT + px, j*UNIT + py, tile.getRGB(px, py));
				
				lvl.tileMap[j][i][0] = tx; // int
				lvl.tileMap[j][i][1] = ty; // int
				lvl.tileMap[j][i][2] = tsName; // string
			}
		}
		
		LevelEditor.currentLevel = lvl;
		LevelEditor.frame.setTitle(lvl.fileName);
	}
	
	public void saveFile()
	{
		String fileName;
		if(this.fileName.equals("")) {
			fileName = JOptionPane.showInputDialog(LevelEditor.frame, "File Name", this.fileName);
			this.fileName = fileName;
		}
		else fileName = this.fileName;
		
		String filePath = "res/LevelData/" + fileName + ".txt";
		
		// make level data
		String blockMapString = "";
		
		blockMapString += fileName + "\n";
		blockMapString += width + "," + height + "," + camBounds.size() + "\n"; //!!!!!!!!!!!!!!!!!!!!! <<<<<<<
		
		for(int j = 0; j < height; j++) {
			for(int i = 0; i < width; i++) {
				blockMapString += blockMap[j][i];
			}
			blockMapString += "\n";
		}
		
		for(CameraBound cb : camBounds) {
			blockMapString += cb.type + "," + cb.xUnit + "," + cb.yUnit + "," + cb.widthUnit + "," + cb.heightUnit + "\n";
		}
		
		for(int j = 0; j < height; j++) {
			for(int i = 0; i < width; i++) {
				blockMapString += tileMap[j][i][0] + "/" + tileMap[j][i][1] + "/" + tileMap[j][i][2] + ",";
			}
			blockMapString += "\n";
		}
		
		TextFile.createFile(filePath);
		TextFile.writeFile(filePath, blockMapString);
		
		String textureMapPath = "res/LevelData/" + fileName + ".png";
		ImageLoader.saveImage(tileTexture, textureMapPath);
	}
}