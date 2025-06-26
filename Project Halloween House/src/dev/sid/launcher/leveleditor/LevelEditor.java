package dev.sid.launcher.leveleditor;

import javax.swing.JFrame;

public class LevelEditor
{
	public static JFrame frame;
	
	public static MenuBar menuBar;
	private static CanvasArea canvas;
	private static CanvasPopupMenus popupMenus;
	// objects and entities and tiles selector
	
	public static LevelFile currentLevel;
	
	private static void initWindow()
	{
		frame = new JFrame("Level Editor");
		
//		frame.setMinimumSize(new Dimension(canvWidth * UNIT, canvHeight * UNIT));
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setResizable(true);
		
		menuBar = new MenuBar();
		menuBar.initMenuBar(frame);
		
		canvas = new CanvasArea();
		canvas.initCanvas(frame);
		
		popupMenus = new CanvasPopupMenus();
		popupMenus.initMenus();
		
		frame.pack();
		frame.setVisible(true);
	}
	
	public static void main(String arg[])
	{
		initWindow();
		
		while(true) // program loop
		{
			canvas.render();
		}
	}
}