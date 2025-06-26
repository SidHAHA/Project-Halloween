package dev.sid.launcher.leveleditor;

import java.util.ArrayList;

import javax.swing.JOptionPane;

import dev.sid.camera.CameraBound;
import dev.sid.entities.Entity;
import dev.sid.objects.Object;
import dev.sid.utils.TextFile;

public class LevelFile
{
	public int width, height; // get upon new file or loading file
	
	public int[][] blockMap;
	
	private ArrayList<Entity> entities;
	private ArrayList<Object> objects;
	public ArrayList<CameraBound> camBounds;
	
	public String fileName; // for default saving with this name after first time of saving
	
	public LevelFile(int w, int h)
	{
		width = w; height = h;
		fileName = "";
		
		blockMap = new int[height][width];
		camBounds = new ArrayList<CameraBound>();
	}
	
	// Level txt file Structure (so far)
	// line0: filename string
	// line1: width,height
	// 2d array text of 0s & 1s for blockmap
	
	public static void loadFile(String path)
	{
		String content = TextFile.readFile(path);
		String lines[] = content.split("\n");
		
		int w = Integer.parseInt(lines[1].split(",")[0]);
		int h = Integer.parseInt(lines[1].split(",")[1]);

		LevelFile lvl = new LevelFile(w, h);
		lvl.fileName = lines[0];
		
		for(int j = 0; j < h; j++) {
			for(int i = 0; i < w; i++) {
				lvl.blockMap[j][i] = Integer.parseInt(lines[j+2].split("")[i]);
			}
		}
		
		for(int k = 2 + h; k < lines.length; k++) { // last line is empty so length - 1
			String[] camBoundData = lines[k].split(",");
			int ty = Integer.parseInt(camBoundData[0]);
			int xu = Integer.parseInt(camBoundData[1]);
			int yu = Integer.parseInt(camBoundData[2]);
			int wu = Integer.parseInt(camBoundData[3]);
			int hu = Integer.parseInt(camBoundData[4]);
			CameraBound cb = new CameraBound(ty, xu, yu, wu, hu);
			lvl.camBounds.add(cb);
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
		blockMapString += width + "," + height + "\n";
		
		for(int j = 0; j < height; j++) {
			for(int i = 0; i < width; i++) {
				blockMapString += blockMap[j][i];
			}
			blockMapString += "\n";
		}
		
		for(CameraBound cb : camBounds) {
			blockMapString += cb.type + "," + cb.xUnit + "," + cb.yUnit + "," + cb.widthUnit + "," + cb.heightUnit + "\n";
		}
		
		TextFile.createFile(filePath);
		TextFile.writeFile(filePath, blockMapString);
	}
}