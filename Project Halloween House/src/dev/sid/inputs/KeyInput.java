package dev.sid.inputs;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;

public class KeyInput implements KeyListener
{
	public class Key
	{
		public int keycode;
		
		// TODO: held, combined
		public boolean pressing;
		
		public boolean clicked;
		private boolean clickDone;
		
		public Key(int keycode)
		{
			this.keycode = keycode;
			keys.add(this);
		}
	}
	
	private ArrayList<Key> keys;
	
	public Key left, right, up, down;
	public Key jump, attack;
	
	public Key grid, hitbox;
	
	public KeyInput()
	{
		keys = new ArrayList<Key>();
		
		left = new Key(KeyEvent.VK_LEFT);
		right = new Key(KeyEvent.VK_RIGHT);
		up = new Key(KeyEvent.VK_UP);
		down = new Key(KeyEvent.VK_DOWN);
		
		jump = new Key(KeyEvent.VK_Z);
		attack = new Key(KeyEvent.VK_X);
		
		grid = new Key(KeyEvent.VK_G); // make this a combo of alt+G later
		hitbox = new Key(KeyEvent.VK_H);
	}
	
	public void tick()
	{
		for(Key k : keys)
		{
			k.clicked = false; // stays true for only the first tick when pressed
			
			if(k.pressing && !k.clickDone)
			{
				k.clicked = true;
				k.clickDone = true;
			}
		}
	}
	
	public void keyPressed(KeyEvent e)
	{
		for(Key k : keys)
		{
			if(e.getKeyCode() == k.keycode)
				k.pressing = true;
		}
	}
	
	public void keyReleased(KeyEvent e)
	{
		for(Key k : keys)
		{
			if(e.getKeyCode() == k.keycode)
			{
				k.pressing = false;
				k.clickDone = false;
			}
		}
	}
	
	public void keyTyped(KeyEvent e) {}
}