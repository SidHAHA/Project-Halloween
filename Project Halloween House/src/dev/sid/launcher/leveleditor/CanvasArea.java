package dev.sid.launcher.leveleditor;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.image.BufferStrategy;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

import dev.sid.camera.CameraBound;

public class CanvasArea implements MouseListener, MouseMotionListener, KeyListener
{
	public static final int UNIT = 32;
	
	public Canvas canvas;
	private BufferStrategy bs;
	private Graphics g;
	
	// mouse
	private static int mouseButton;
	public static int mouseX, mouseY;
	private static int mouseClickX, mouseClickY; // position where mouse was (right) clicked
	private static int mouseXUnit, mouseYUnit;
	
	public static enum Mode {BLOCK, TILE, CAMERA, ENTITY, OBJECT}
	public static Mode canvasMode;
	
	// canvas view
	public static final int canvWidth = 15, canvHeight = 9;
	private static int viewX, viewY;
	
	// Block Mode
	public static int[][] blocks;
	public static boolean showBlocks;
	
	// Camera Mode
	// ..
	
	public void initCanvas(JFrame frame)
	{
		// UI
		canvas = new Canvas();
		canvas.setSize(new Dimension(canvWidth * UNIT, canvHeight * UNIT));
		
		canvas.addMouseListener(this);
		canvas.addMouseMotionListener(this);
		canvas.addKeyListener(this);
		
		frame.add(canvas);
		frame.addKeyListener(this);
		
		canvasMode = Mode.BLOCK; // by default on block mode on start up
		
		// Blocks
		showBlocks = true;
		
		blocks = new int[canvHeight][canvWidth];
		for(int j = 0; j < canvHeight; j++) {
			for(int i = 0; i < canvWidth; i++) {
				blocks[j][i] = 0;
			}
		} // empty map
	}
	
	public void display()
	{
		if(LevelEditor.currentLevel == null) {
			g.drawString("no level currently selected!", UNIT, UNIT);
			return;
		}
		
		drawBG(g); // checker bg
		
		drawCamBounds(g);
		if(showBlocks) drawBlockMap(g);
		
		// cursor block selector
		g.setColor(new Color(20, 20, 20, 50));
		g.fillRect(mouseXUnit * UNIT, mouseYUnit * UNIT, UNIT, UNIT);
	}
	
	private void drawBlockMap(Graphics g)
	{
		for(int j = 0; j < LevelEditor.currentLevel.height; j++) {
			for(int i = 0; i < LevelEditor.currentLevel.width; i++) {
				if( LevelEditor.currentLevel.blockMap[j][i] == 1 )
				{
					g.setColor(Color.PINK);
					g.fillRect(i * UNIT - viewX, j * UNIT - viewY, UNIT, UNIT);
				}
			}
		}
	}
	private void drawCamBounds(Graphics g)
	{
		for(CameraBound cb : LevelEditor.currentLevel.camBounds)
		{
			g.setColor(CameraBound.debugBoundColorCode[cb.type]);
			g.fillRect(cb.xUnit * UNIT - viewX, cb.yUnit * UNIT - viewY, cb.widthUnit * UNIT, cb.heightUnit * UNIT);
		}
	}
	
	private void drawBG(Graphics g)
	{
		for(int j = 0; j < canvHeight; j++) {
			for(int i = 0; i < canvWidth; i++)
			{
				if(viewX / UNIT + i >= LevelEditor.currentLevel.width
						|| viewY / UNIT + j >= LevelEditor.currentLevel.height
						|| viewX / UNIT + i < 0
						|| viewY / UNIT + j < 0)
					continue; // continue is basically return but without exitting the forloops (i get confused :c)
				
				// drawing bg only inside the lengths of the map
				if((i+j + ((viewX + viewY) / UNIT) ) % 2 == 0) g.setColor(Color.LIGHT_GRAY);
				else g.setColor(Color.WHITE); // checkers pattern bg
				g.fillRect(i * UNIT, j * UNIT, UNIT, UNIT);
			}
		}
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
	
	private static void editBlock(int mouseX, int mouseY)
	{
		if(canvasMode != Mode.BLOCK) return;
		
		int mouseXUnit = (viewX + mouseX) / UNIT;
		int mouseYUnit = (viewY + mouseY) / UNIT;
		
		if(mouseButton == MouseEvent.BUTTON1) LevelEditor.currentLevel.blockMap[mouseYUnit][mouseXUnit] = 1;
		if(mouseButton == MouseEvent.BUTTON3) LevelEditor.currentLevel.blockMap[mouseYUnit][mouseXUnit] = 0;
	}
	
	public static void addCamBounds()
	{
		int x0 = (viewX + mouseClickX) / UNIT;
		int y0 = (viewY + mouseClickY) / UNIT;
		
		// TODO open an option list containing options like add, edit, remove, etc for a cambound at that point
		
		int type = Integer.parseInt(JOptionPane.showInputDialog(LevelEditor.frame, "camMode", 0));
		int w = Integer.parseInt(JOptionPane.showInputDialog(LevelEditor.frame, "width units", 1));
		int h = Integer.parseInt(JOptionPane.showInputDialog(LevelEditor.frame, "height units", 1));
		
		LevelEditor.currentLevel.camBounds.add(new CameraBound(type, x0, y0, w, h));
	}
	public static void editCamBounds()
	{
		for(CameraBound cb : LevelEditor.currentLevel.camBounds)
		{
			Rectangle rect = new Rectangle(cb.xUnit * UNIT - viewX, cb.yUnit * UNIT - viewY,
					cb.widthUnit * UNIT, cb.heightUnit * UNIT);
			Rectangle pointer = new Rectangle(mouseClickX, mouseClickY, 1, 1);
			
			if(rect.intersects(pointer)) {
				// change size, location, type, etc
			}
		}
	}
	public static void removeCamBounds()
	{
		for(CameraBound cb : LevelEditor.currentLevel.camBounds)
		{
			Rectangle rect = new Rectangle(cb.xUnit * UNIT - viewX, cb.yUnit * UNIT - viewY,
					cb.widthUnit * UNIT, cb.heightUnit * UNIT);
			Rectangle pointer = new Rectangle(mouseClickX, mouseClickY, 1, 1);
			
			if(rect.intersects(pointer)) {
				LevelEditor.currentLevel.camBounds.remove(cb);
				return;
			}
		}
	}
	
	////////////// MOUSE ///////////////
	@Override
	public void mouseMoved(MouseEvent e)
	{
		mouseX = e.getX(); mouseY = e.getY();
		
		// updating here so block selector highliter can update
		mouseXUnit = e.getX() / UNIT;
		mouseYUnit = e.getY() / UNIT;
	}
	@Override
	public void mouseDragged(MouseEvent e)
	{
		editBlock(e.getX(), e.getY());
	}
	@Override
	public void mousePressed(MouseEvent e)
	{
		// update mouse button (MOUSE DRAGGED JUST DOESNT RETURN THE RIGHT BUTTON 2edwdsuiYWDSAKHJ but fair enuf cuz the docs did say "BUTTON CHANGES ITS STATE")
		mouseButton =  e.getButton();
		
		editBlock(e.getX(), e.getY());
	}
	@Override
	public void mouseClicked(MouseEvent e)
	{
		if(e.getButton() == MouseEvent.BUTTON3)
		{
			mouseClickX = e.getX();
			mouseClickY = e.getY();
			
			if(canvasMode == Mode.CAMERA)
				CanvasPopupMenus.getMenu().show(canvas, e.getX(), e.getY());
		}
	}
	
	
	/////// KEYBOARD ////////////
	@Override
	public void keyPressed(KeyEvent e)
	{
		if(e.getKeyCode() == KeyEvent.VK_W)
			viewY -= UNIT;
		if(e.getKeyCode() == KeyEvent.VK_S)
			viewY += UNIT;
		if(e.getKeyCode() == KeyEvent.VK_A)
			viewX -= UNIT;
		if(e.getKeyCode() == KeyEvent.VK_D)
			viewX += UNIT;
		
		if(e.getKeyCode() == KeyEvent.VK_B)
			showBlocks = !showBlocks;
	}
	@Override
	public void keyReleased(KeyEvent e) {}
	
	////////// EXTRA WASTELAND //////////
	@Override
	public void mouseReleased(MouseEvent e) {
	}
	@Override
	public void mouseEntered(MouseEvent e) {
	}
	@Override
	public void mouseExited(MouseEvent e) {
	}
	
	@Override
	public void keyTyped(KeyEvent e) {
	}
}