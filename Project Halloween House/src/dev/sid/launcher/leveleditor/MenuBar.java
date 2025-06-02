package dev.sid.launcher.leveleditor;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;

public class MenuBar
{
	// tuto - menubar contains menus which contain menuitems
	
	private static JMenuBar menuBar;
	
	private static JMenu file, edit, sets, mode;
	
	private static JMenuItem openLevel, newLevel, saveLevel;
	private static JMenuItem resize;
	private static JMenuItem tilesets;
	private static JMenuItem blockMap, blocks, cameraMap, entities, objects, bgfg;
	
	public void initMenuBar(JFrame frame)
	{
		menuBar = new JMenuBar();
		frame.setJMenuBar(menuBar);
		
		file = new JMenu("File");
		openLevel = new JMenuItem("Open Level");
		newLevel = new JMenuItem("New Level");
		saveLevel = new JMenuItem("Save Level");
		file.add(openLevel);
		file.add(newLevel);
		file.add(saveLevel);
		
		edit = new JMenu("Edit");
		resize = new JMenuItem("Resize Level");
		edit.add(resize);
		
		sets = new JMenu("Sets");
		tilesets = new JMenuItem("Tile Sets");
		sets.add(tilesets);
		// also add for objects and entities, they will open a menu list containing the objects and entities categorized
		// which will open up the list in the assets based on the category (categorized in game code via tags enum)
		
		mode = new JMenu("Mode");
		blockMap = new JMenuItem("Block Map");
		blocks = new JMenuItem("Blocks");
		cameraMap = new JMenuItem("Camera Bounds Map");
		entities = new JMenuItem("Entities");
		objects = new JMenuItem("Objects");
		bgfg = new JMenuItem("Backgrounds & Foregrounds");
		mode.add(blockMap);
		mode.add(blocks);
		mode.add(cameraMap);
		mode.add(entities);
		mode.add(objects);
		mode.add(bgfg);
		
		menuBar.add(file);
		menuBar.add(edit);
		menuBar.add(mode);
		menuBar.add(sets);
	}
}