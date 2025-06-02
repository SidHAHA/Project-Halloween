package dev.sid.launcher.leveleditor;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.image.BufferStrategy;

import javax.swing.JFrame;

public class CanvasArea implements MouseListener, MouseMotionListener
{
	public static final int UNIT = 32;
	public static final int canvWidth = 18, canvHeight = 9;
	
	public Canvas canvas;
	private BufferStrategy bs;
	private Graphics g;
	
	private int[][] blocks;
	
	private int mouseButton;
	private int mouseX, mouseY;
	
	public void initCanvas(JFrame frame)
	{
		canvas = new Canvas();
		canvas.setSize(new Dimension(canvWidth * UNIT, canvHeight * UNIT));
		
		canvas.addMouseListener(this);
		canvas.addMouseMotionListener(this);
		
		frame.add(canvas);
		
		blocks = new int[canvHeight][canvWidth];
		for(int j = 0; j < canvHeight; j++) {
			for(int i = 0; i < canvWidth; i++) {
				blocks[j][i] = 0;
			}
		} // empty map
	}
	
	public void render()
	{
		bs = canvas.getBufferStrategy();
		if(bs == null) // it will indeed be null on the first call duh
		{
			canvas.createBufferStrategy(2);
			return;
		}
		
		g = bs.getDrawGraphics();
		g.clearRect(0, 0, canvWidth * UNIT, canvHeight * UNIT);
		
		display();
		
		g.dispose();
		bs.show();
	}
	
	public void display()
	{
		drawBG(g);
		drawMap(g);
		g.setColor(new Color(20, 20, 20, 50));
		g.fillRect(mouseX * UNIT, mouseY * UNIT, UNIT, UNIT);
	}
	
	private void drawMap(Graphics g)
	{
		for(int j = 0; j < canvHeight; j++) {
			for(int i = 0; i < canvWidth; i++) {
				if(blocks[j][i] == 1)
				{
					g.setColor(Color.PINK);
					g.fillRect(i * UNIT, j * UNIT, UNIT, UNIT);
				}
			}
		}
	}
	
	private void drawBG(Graphics g)
	{
		for(int j = 0; j < canvHeight; j++) {
			for(int i = 0; i < canvWidth; i++) {
				if((i+j) % 2 == 0) g.setColor(Color.LIGHT_GRAY);
				else g.setColor(Color.WHITE); // checkers pattern bg
				g.fillRect(i * UNIT, j * UNIT, UNIT, UNIT);
			}
		}
	}
	
	@Override
	public void mouseDragged(MouseEvent e)
	{
		int x = e.getX() / UNIT;
		int y = e.getY() / UNIT;
		
		if(mouseButton == MouseEvent.BUTTON1) blocks[y][x] = 1;
		if(mouseButton == MouseEvent.BUTTON3) blocks[y][x] = 0;
	}
	
	@Override
	public void mouseMoved(MouseEvent e) {
		mouseX = e.getX() / UNIT;
		mouseY = e.getY() / UNIT;
	}

	@Override
	public void mouseClicked(MouseEvent e) {
	}

	@Override
	public void mousePressed(MouseEvent e)
	{
		// update mouse button (MOUSE DRAGGED JUST DOESNT RETURN THE RIGHT BUTTON 2edwdsuiYWDSAKHJ but fair enuf cuz the docs did say "BUTTON CHANGES ITS STATE"
		mouseButton =  e.getButton();
		
		int x = e.getX() / UNIT;
		int y = e.getY() / UNIT;
		
		if(mouseButton == MouseEvent.BUTTON1) blocks[y][x] = 1;
		if(mouseButton == MouseEvent.BUTTON3) blocks[y][x] = 0;
	}

	@Override
	public void mouseReleased(MouseEvent e) {
	}

	@Override
	public void mouseEntered(MouseEvent e) {
	}

	@Override
	public void mouseExited(MouseEvent e) {
	}
}