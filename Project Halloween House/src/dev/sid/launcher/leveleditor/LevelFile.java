package dev.sid.launcher.leveleditor;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;

import javax.swing.JOptionPane;

import dev.sid.entities.Entity;
import dev.sid.objects.Object;

public class LevelFile
{
	public int width, height; // get upon new file or loading file
	
	public int[][] blockMap;
	
	private ArrayList<Entity> entities;
	private ArrayList<Object> objects;
	
	public LevelFile(int w, int h)
	{
		width = w; height = h;
		
		blockMap = new int[height][width];
	}
	
	public static void loadFile(String path)
	{
		String content = readFile(path);
		String lines[] = content.split("\n");
		
		int w = Integer.parseInt(lines[0].split(",")[0]);
		int h = Integer.parseInt(lines[0].split(",")[1]);

		LevelFile lvl = new LevelFile(w, h);
		
		for(int j = 0; j < h; j++) {
			for(int i = 0; i < w; i++) {
				lvl.blockMap[j][i] = Integer.parseInt(lines[j+1].split("")[i]);
			}
		}
		
		LevelEditor.currentLevel = lvl;
	}
	
	public void saveFile()
	{
		String fileName = JOptionPane.showInputDialog(LevelEditor.frame, "File Name", "Unnamed");
		String filePath = "res/LevelData/" + fileName + ".txt";
		
		// make level data
		String blockMapString = "";
		
		blockMapString += width + "," + height + "\n";
		
		for(int j = 0; j < height; j++) {
			for(int i = 0; i < width; i++) {
				blockMapString += blockMap[j][i];
			}
			blockMapString += "\n";
		}
		
		createFile(filePath);
		writeFile(filePath, blockMapString);
	}
	
	private static void writeFile(String path, String fileContent)
	{
		try {
			FileWriter writer = new FileWriter(path);
			writer.write(fileContent);
			writer.close();
		} catch(Exception e)
		{
			e.printStackTrace();
			System.out.println("error writing...........");
		}
	}
	
	private static String readFile(String path)
	{
		String content = "";
		
		try {
			BufferedReader br = new BufferedReader(new FileReader(path));
			String line;
			while((line = br.readLine()) != null)
				content += line + "\n";
			br.close();
		} catch(Exception e)
		{
			e.printStackTrace();
			System.out.println("Error reading........");
			return "";
		}
		return content;
	}
	
	private void createFile(String path)
	{
		try {
			new File(path);
		} catch(Exception e)
		{
			System.out.println("error in making da file????");
			e.printStackTrace();
		}
	}
}