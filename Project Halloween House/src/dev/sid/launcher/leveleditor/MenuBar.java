package dev.sid.launcher.leveleditor;

import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JRadioButton;
import javax.swing.JTextField;

public class MenuBar implements ActionListener
{
	// tuto - menubar contains menus which contain menuitems
	
	private static JMenuBar menuBar;
	
	private static JMenu file, edit, sets, mode, view;
	
	private static JMenuItem openLevel, newLevel, saveLevel;
	private static JMenuItem resize;
	private static JMenuItem tilesets;
	private static JMenuItem blockMap, textureMap, cameraMap, entities, objects, bgfg;
	private static JMenuItem showBlocks, showCamBounds; // and stuff like showcambounds, etc
	
	// POPUP WINDOWS
	// TODO: resize level popup
	private JDialog resizePopup;
	private JTextField resizeWidth, resizeHeight;
	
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
		openLevel.addActionListener(this);
		newLevel.addActionListener(this);
		saveLevel.addActionListener(this);
		
		edit = new JMenu("Edit");
		resize = new JMenuItem("Resize Level");
		edit.add(resize);
		resize.addActionListener(this);
		
		sets = new JMenu("Sets");
		tilesets = new JMenuItem("Tile Sets");
		sets.add(tilesets);
		tilesets.addActionListener(this);
		// also add for objects and entities, they will open a menu list containing the objects and entities categorized
		// which will open up the list in the assets based on the category (categorized in game code via tags enum)
		
		mode = new JMenu("Mode");
		blockMap = new JMenuItem("Block Map");
		textureMap = new JMenuItem("Tile Texture Map");
		cameraMap = new JMenuItem("Camera Bounds Map");
		entities = new JMenuItem("Entities");
		objects = new JMenuItem("Objects");
		bgfg = new JMenuItem("Backgrounds & Foregrounds");
		mode.add(blockMap);
		mode.add(textureMap);
		mode.add(cameraMap);
		mode.add(entities);
		mode.add(objects);
		mode.add(bgfg);
		blockMap.addActionListener(this);
		textureMap.addActionListener(this);
		cameraMap.addActionListener(this);
		entities.addActionListener(this);
		objects.addActionListener(this);
		bgfg.addActionListener(this);
		
		view = new JMenu("View");
		showBlocks = new JMenuItem("Show Blocks - B");
		showCamBounds = new JMenuItem("Show CamBounds - C");
		showBlocks.setMnemonic(KeyEvent.VK_B);
		showCamBounds.setMnemonic(KeyEvent.VK_C);
		view.add(showBlocks);
		view.add(showCamBounds);
		showBlocks.addActionListener(this);
		showCamBounds.addActionListener(this);
		
		menuBar.add(file);
		menuBar.add(edit);
		menuBar.add(mode);
		menuBar.add(sets);
		menuBar.add(view);
	}
	
	public void actionPerformed(ActionEvent e)
	{
		// file
		if(e.getSource() == openLevel)
		{
			String fileName = JOptionPane.showInputDialog(LevelEditor.frame, "Level File Name", "Unnamed");
			String path = "res/LevelData/" + fileName + ".txt";
			
			LevelFile.loadFile(path);
			System.out.println("Loaded");
		}
		if(e.getSource() == newLevel)
		{
			// TODO: temporary (make a better singular pop up window)
			int width = Integer.parseInt(JOptionPane.showInputDialog(LevelEditor.frame, "Width", 0));
			int height = Integer.parseInt(JOptionPane.showInputDialog(LevelEditor.frame, "Height", 0));
			
			LevelEditor.currentLevel = new LevelFile(width, height);
		}
		if(e.getSource() == saveLevel)
		{
			if(LevelEditor.currentLevel == null) {
				System.out.println("No level available dumbass!!");
				return;
			}
			LevelEditor.currentLevel.saveFile();
			System.out.println("saved :3");
		}
		
		// edit
		if(e.getSource() == resize)
		{
			JDialog resizePopup = new JDialog(LevelEditor.frame, "Resize Level");
			resizePopup.add(new JLabel("CHANGE THIS ASAP"));
			resizePopup.setLayout(new GridLayout(3, 3));
			resizePopup.add(new JRadioButton());
			resizePopup.add(new JRadioButton());
			resizePopup.add(new JRadioButton());
			
			resizePopup.setSize(200, 200);
			resizePopup.setLocationRelativeTo(LevelEditor.frame);
			resizePopup.setVisible(true);
		}
		
		// modes
		if(e.getSource() == blockMap)
			CanvasArea.canvasMode = CanvasArea.Mode.BLOCK;
		if(e.getSource() == cameraMap)
			CanvasArea.canvasMode = CanvasArea.Mode.CAMERA;
		if(e.getSource() == textureMap)
			CanvasArea.canvasMode = CanvasArea.Mode.TILE;
		
		// sets
		if(e.getSource() == tilesets)
			TileSelector.loadTS();
		
		// view
		if(e.getSource() == showBlocks && LevelEditor.currentLevel != null)
			CanvasArea.showBlocks = !CanvasArea.showBlocks;
		if(e.getSource() == showCamBounds && LevelEditor.currentLevel != null)
			CanvasArea.showCamBounds = !CanvasArea.showCamBounds;
	}
}