package dev.sid.launcher;

import java.awt.Canvas;
import java.awt.Dimension;

import javax.swing.JFrame;

public class Window
{
	private int width, height;
	private String title;
	
	private JFrame frame;
	private Canvas canvas;
	
	public Window(String title, int w, int h)
	{
		frame = new JFrame();
		canvas = new Canvas();
		
		this.title = title;
		this.width = w; this.height = h;
	}
	
	public void create()
	{
		frame.setSize(width, height);
		frame.setTitle(title);
		frame.setResizable(false);
		frame.setLocationRelativeTo(null);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		
		canvas.setPreferredSize(new Dimension(width, height));
		canvas.setMaximumSize(new Dimension(width, height));
		canvas.setMinimumSize(new Dimension(width, height));
		canvas.setFocusable(false);
		frame.add(canvas);
		
		frame.pack();
		frame.setVisible(true);
	}
	
	public JFrame getFrame() {
		return frame;
	}
	public Canvas getCanvas() {
		return canvas;
	}
}