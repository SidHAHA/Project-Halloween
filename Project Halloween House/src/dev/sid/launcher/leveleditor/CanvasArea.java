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
import java.awt.image.BufferedImage;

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
	public static int mouseButton;
	public static int mouseX, mouseY;
	public static int mouseClickX, mouseClickY; // position where mouse was (right) clicked
	public static int mouseXUnit, mouseYUnit;
	
	public static enum Mode {BLOCK, TILE, CAMERA, ENTITY, OBJECT}
	public static Mode canvasMode;
	
	// canvas view
//	public static final int canvWidth = 15, canvHeight = 9;
	public static final int canvWidth = 18, canvHeight = 10;
	private static int viewX, viewY;
	
	// Block Mode
	public static boolean showBlocks;
	
	// Camera Mode
	public static boolean showCamBounds;
	
	public void initCanvas(JFrame frame)
	{
		// UI
		canvas = new Canvas();
		canvas.setSize(new Dimension(canvWidth*UNIT + TileSelector.tsWidth, canvHeight * UNIT));
		
		canvas.addMouseListener(this);
		canvas.addMouseMotionListener(this);
		canvas.addKeyListener(this);
		
		frame.add(canvas);
		frame.addKeyListener(this);
		
		canvasMode = Mode.BLOCK; // by default on block mode on start up
		
		// Blocks
		showBlocks = true;
		showCamBounds = true;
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
		
		TileSelector.drawTS(g);
		drawCanvas();
		
		g.dispose();
		bs.show();
	}
	
	public void drawCanvas()
	{
		if(LevelEditor.currentLevel == null) {
			g.drawString("no level currently selected!", UNIT, UNIT);
			return;
		}
		
		drawBG(g); // checker bg
		
		drawTextureMap(g);
		if(showBlocks) drawBlockMap(g);
		if(showCamBounds) drawCamBounds(g);
		
		// cursor block selector
		if(cursorInCanvas()) {
			g.setColor(new Color(20, 20, 20, 50));
			g.fillRect(mouseXUnit * UNIT, mouseYUnit * UNIT, UNIT, UNIT);
		}
	}
	private void drawBlockMap(Graphics g)
	{
		for(int j = 0; j < LevelEditor.currentLevel.height; j++) {
			for(int i = 0; i < LevelEditor.currentLevel.width; i++) {
				if( LevelEditor.currentLevel.blockMap[j][i] == 1 )
				{
					g.setColor(new Color(255, 100, 255, 90));
					g.fillRect(i * UNIT - viewX, j * UNIT - viewY, UNIT, UNIT);
				}
			}
		}
	}
	private void drawTextureMap(Graphics g)
	{
		BufferedImage texture = LevelEditor.currentLevel.tileTexture;
		if(viewX < 0) viewX = 0;
		if(viewX > texture.getWidth()-canvWidth*UNIT) viewX = texture.getWidth()-canvWidth*UNIT;
		if(viewY < 0) viewY = 0;
		if(viewY > texture.getHeight()-canvHeight*UNIT) viewY = texture.getHeight()-canvHeight*UNIT;
			
		BufferedImage subTexture = LevelEditor.currentLevel.tileTexture.getSubimage
				(viewX, viewY, canvWidth*UNIT, canvHeight*UNIT);
		g.drawImage(subTexture, 0, 0, null);

//		g.drawImage(LevelEditor.currentLevel.tileTexture, -viewX, -viewY, null);
	}
	private void drawCamBounds(Graphics g)
	{
		for(CameraBound cb : LevelEditor.currentLevel.camBounds)
		{
			Color col = new Color(CameraBound.debugBoundColorCode[cb.type].getRed(),
								CameraBound.debugBoundColorCode[cb.type].getGreen(),
								CameraBound.debugBoundColorCode[cb.type].getBlue(),
								60); // translusent
			g.setColor(col);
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
	
	private static void editBlock(int mouseX, int mouseY)
	{
		if(canvasMode != Mode.BLOCK || !cursorInCanvas()) return;
		
		int mouseXUnit = (viewX + mouseX) / UNIT;
		int mouseYUnit = (viewY + mouseY) / UNIT;
		
		if(mouseButton == MouseEvent.BUTTON1) LevelEditor.currentLevel.blockMap[mouseYUnit][mouseXUnit] = 1;
		if(mouseButton == MouseEvent.BUTTON3) LevelEditor.currentLevel.blockMap[mouseYUnit][mouseXUnit] = 0;
	}
	
	private static void editTextureMap(int mouseX, int mouseY)
	{
		if(canvasMode != Mode.TILE || !cursorInCanvas()) return;
		
		int xUnit = (viewX + mouseX) / UNIT;
		int yUnit = (viewY + mouseY) / UNIT;
		
		if(mouseButton == MouseEvent.BUTTON1) { 
			BufferedImage tile = TileSelector.currentTile;
			for(int j = 0; j < tile.getHeight(); j++)
				for(int i = 0; i < tile.getWidth(); i++)
					LevelEditor.currentLevel.tileTexture.setRGB(xUnit*UNIT+i, yUnit*UNIT+j, tile.getRGB(i, j));
			LevelEditor.currentLevel.tileMap[yUnit][xUnit][0] = TileSelector.tileXUOnTS; // int
			LevelEditor.currentLevel.tileMap[yUnit][xUnit][1] = TileSelector.tileYUOnTS; // int
			LevelEditor.currentLevel.tileMap[yUnit][xUnit][2] = TileSelector.currentTSName; // string
		}
		if(mouseButton == MouseEvent.BUTTON3) {
			for(int j = 0; j < UNIT; j++)
				for(int i =0; i < UNIT; i++)
					LevelEditor.currentLevel.tileTexture.setRGB(xUnit*UNIT+i, yUnit*UNIT+j, new Color(0, 0, 0, 0).getRGB());
			LevelEditor.currentLevel.tileMap[yUnit][xUnit][0] =
					LevelEditor.currentLevel.tileMap[yUnit][xUnit][1] = 
					LevelEditor.currentLevel.tileMap[yUnit][xUnit][2] = null;
		}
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
				// TODO: change size, location, type, etc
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
	
	public static boolean cursorInCanvas()
	{
		return mouseXUnit < canvWidth;
	}
	
	////////////// MOUSE ///////////////
	@Override
	public void mouseMoved(MouseEvent e)
	{
		mouseX = e.getX(); mouseY = e.getY();
		
		// updating here so block selector highliter can update
		mouseXUnit = e.getX() / UNIT;
		mouseYUnit = e.getY() / UNIT;
		
		if(LevelEditor.currentLevel != null) {
			String cursorCoord = LevelEditor.currentLevel.fileName + " " + (int) (viewX+mouseX)/UNIT + "," + (int) (viewY+mouseY)/UNIT + " MODE: " + canvasMode;
			LevelEditor.frame.setTitle(cursorCoord);
		}
	}
	@Override
	public void mouseDragged(MouseEvent e)
	{
		editBlock(e.getX(), e.getY());
		editTextureMap(e.getX(), e.getY());
		
		TileSelector.selectTile(e.getX(), e.getY());
	}
	@Override
	public void mousePressed(MouseEvent e)
	{
		// update mouse button (MOUSE DRAGGED JUST DOESNT RETURN THE RIGHT BUTTON 2edwdsuiYWDSAKHJ but fair enuf cuz the docs did say "BUTTON CHANGES ITS STATE")
		mouseButton =  e.getButton();
		
		editBlock(e.getX(), e.getY());
		editTextureMap(e.getX(), e.getY());

		TileSelector.selectTile(e.getX(), e.getY());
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
		if(cursorInCanvas())
		{
			if(e.getKeyCode() == KeyEvent.VK_W)
				viewY -= UNIT;
			if(e.getKeyCode() == KeyEvent.VK_S)
				viewY += UNIT;
			if(e.getKeyCode() == KeyEvent.VK_A)
				viewX -= UNIT;
			if(e.getKeyCode() == KeyEvent.VK_D)
				viewX += UNIT;
			
			if(e.getKeyCode() == KeyEvent.VK_0) // for when view is lost somewhere, reset view to origin
				viewX = viewY = 0;
		}
		
		if(TileSelector.cursorOnTS())
		{
			if(e.getKeyCode() == KeyEvent.VK_W)
				TileSelector.viewY -= UNIT;
			if(e.getKeyCode() == KeyEvent.VK_S)
				TileSelector.viewY += UNIT;
			if(e.getKeyCode() == KeyEvent.VK_A)
				TileSelector.viewX -= UNIT;
			if(e.getKeyCode() == KeyEvent.VK_D)
				TileSelector.viewX += UNIT;
			
			if(e.getKeyCode() == KeyEvent.VK_0) // for when view is lost somewhere, reset view to origin
				TileSelector.viewX = TileSelector.viewY = 0;
		}
		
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