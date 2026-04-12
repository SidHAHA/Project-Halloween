package dev.sid.launcher;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferStrategy;
import java.awt.image.BufferedImage;

import dev.sid.inputs.KeyInput;
import dev.sid.inputs.MouseInput;
import dev.sid.states.GameState;
import dev.sid.states.State;

public class Game implements Runnable
{
	public static final int UNIT = 32;
	public static int SCALE = 2;
//	public static int WIDTH = 18, HEIGHT = 10;
	public static int WIDTH = 22, HEIGHT = 14;
	
	private boolean running = false;
	private Thread thread;
	
	public static String title;
	private static Window window;
	
	private BufferStrategy bs;
	private static Graphics g;
	
	public static KeyInput keyInput;
	public static MouseInput mouseInput;
	
	private State gameState;
	
	// initializing game
	public void init()
	{
		title = "Playing With Camera";
		
		float windowScaleErrorFactor = 1.5f; // affine transform is perfect pixel, java awt is bigger fsr
		window = new Window(title, (int) (WIDTH * UNIT * SCALE / windowScaleErrorFactor),
				(int) (HEIGHT * UNIT * SCALE / windowScaleErrorFactor));
		window.create();
		
		keyInput = new KeyInput();
		window.getFrame().addKeyListener(keyInput);
		window.getCanvas().addKeyListener(keyInput);
		
		mouseInput = new MouseInput();
		window.getFrame().addMouseMotionListener(mouseInput);
		window.getCanvas().addMouseMotionListener(mouseInput);
		
		gameState = new GameState();
	}
	
	////////////////////////////// main loop ////////////////////////////
	public void tick()
	{
		if(State.currentState == null)
			State.setState(gameState);
		
		keyInput.tick();
		
		State.currentState.tick();
	}
	
	public void render()
	{
		bs = window.getCanvas().getBufferStrategy();
		if(bs == null) // it will indeed be null on the first call duh
		{
			window.getCanvas().createBufferStrategy(2);
			return;
		}
		
		g = bs.getDrawGraphics();
		
		BufferedImage screen = new BufferedImage(WIDTH*UNIT, HEIGHT*UNIT, BufferedImage.TYPE_INT_ARGB);
							// final image to be displayed, containing all screen content
		Graphics g0 = screen.getGraphics();
		
		g0.clearRect(0, 0, WIDTH * UNIT, HEIGHT * UNIT);
		
		State.currentState.render(g0); // game drawings
		
		
		Graphics2D g2 = (Graphics2D) g.create();
		AffineTransform at = new AffineTransform();
		at.translate(0, 0);
		at.scale(SCALE, SCALE);
		g2.setTransform(at);
		g2.clearRect(0, 0, WIDTH*UNIT, HEIGHT*UNIT);
		g2.drawImage(screen, 0, 0, null);
		g2.dispose();
		
		g.dispose();
		bs.show();
	}
	
	public void run()
	{
		init();
		
		int fps = 60; // number of frames per second
		double timesPerTick = Math.pow(10, 9) / fps; // avrg number of seconds per frame 10^9/fps
		double delta = 0;
		long now, lastTime = System.nanoTime(); // time rn accurate to nanosecs
		
		
		while(running)
		{
			now = System.nanoTime();
			delta += (now - lastTime) / timesPerTick; // number of frames left to tick
			lastTime = now;
			
			if(delta >= 1) // if theres frames left to tick, then tick
			{ // well theres no way this would ever be >1 but im a pussy so just do your thang algorithm
				tick();
				render();
				
				delta--; // since ticked, number of frames left to tick decreases
			}
		}
		
		stop();
	}
	
	////////////////// starting & stopping //////////////////////////
	public synchronized void start()
	{
		if(running) return;
		
		running = true;
		thread = new Thread(this);
		thread.start();
	}
	public synchronized void stop()
	{
		if(!running) return;
		
		running = false;
		try {
			thread.join();
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}
	
	//////////////////////// Utils ///////////////////////////////////
	public static void setWindowTitle(String title)
	{
		window.getFrame().setTitle(title);
	}
	
	///////////// game main call /////////////////////
	public static void main(String arg[])
	{
		Game game = new Game();
		game.start();
	}
}