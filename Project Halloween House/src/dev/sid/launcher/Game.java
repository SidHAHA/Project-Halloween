package dev.sid.launcher;

import java.awt.Graphics;
import java.awt.image.BufferStrategy;

import dev.sid.inputs.KeyInput;
import dev.sid.states.GameState;
import dev.sid.states.State;

public class Game implements Runnable
{
	public static final int UNIT = 32;
	public static int SCALE = 2;
	public static int WIDTH = 15, HEIGHT = 9;
	
	private boolean running = false;
	private Thread thread;
	
	private Window window;
	private BufferStrategy bs;
	private static Graphics g;
	
	public static KeyInput keyInput;
	
	private State gameState;
	
	// initializing game
	public void init()
	{
		window = new Window("///", WIDTH * UNIT * SCALE, HEIGHT * UNIT * SCALE);
		window.create();
		
		keyInput = new KeyInput();
		window.getFrame().addKeyListener(keyInput);
		window.getCanvas().addKeyListener(keyInput);
		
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
		g.clearRect(0, 0, WIDTH * UNIT * SCALE, HEIGHT * UNIT * SCALE);
		
		
		State.currentState.render(g); // game drawings
		
		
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
	
	
	
	///////////// game main call /////////////////////
	public static void main(String arg[])
	{
		Game game = new Game();
		game.start();
	}
}