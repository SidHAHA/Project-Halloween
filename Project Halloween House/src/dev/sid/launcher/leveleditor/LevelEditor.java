package dev.sid.launcher.leveleditor;

import javax.swing.JFrame;

public class LevelEditor
{
	private JFrame frame;
	
	private MenuBar menuBar;
	private CanvasArea canvas;
	// objects and entities and tiles selector
	
	private void initWindow()
	{
		frame = new JFrame("Level Editor");
		
//		frame.setMinimumSize(new Dimension(canvWidth * UNIT, canvHeight * UNIT));
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setResizable(true);
		
		menuBar = new MenuBar();
		menuBar.initMenuBar(frame);
		
		canvas = new CanvasArea();
		canvas.initCanvas(frame);
		
		frame.pack();
		frame.setVisible(true);
		
	}
	
	public static void main(String arg[])
	{
		LevelEditor le = new LevelEditor();
		le.initWindow();
		
		while(true) // program loop
		{
			le.canvas.render();
		}
	}
}