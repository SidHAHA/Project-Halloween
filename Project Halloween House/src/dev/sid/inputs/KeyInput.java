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
	public Key jump, attack, dash, ground, spell, cling;
	
	public Key grid, hitbox; // showcase
	public Key camFreeze; // view
	public Key ghost, speed; // hacks
	public Key tempDebug;
	
	public KeyInput()
	{
		keys = new ArrayList<Key>();
		
		left = new Key(KeyEvent.VK_A);
		right = new Key(KeyEvent.VK_D);
		up = new Key(KeyEvent.VK_W);
		down = new Key(KeyEvent.VK_S);
		
		jump = new Key(KeyEvent.VK_SPACE);
		attack = new Key(KeyEvent.VK_K);
		dash = new Key(KeyEvent.VK_SHIFT);
		ground = new Key(KeyEvent.VK_CONTROL);
		spell  = new Key(KeyEvent.VK_E);
		cling = new Key(KeyEvent.VK_F);
		
//		left = new Key(KeyEvent.VK_LEFT);
//		right = new Key(KeyEvent.VK_RIGHT);
//		up = new Key(KeyEvent.VK_UP);
//		down = new Key(KeyEvent.VK_DOWN);
//		
//		jump = new Key(KeyEvent.VK_Z);
//		attack = new Key(KeyEvent.VK_X);
//		dash = new Key(KeyEvent.VK_C);
//		spell  = new Key(KeyEvent.VK_E);
		
		// debug keys
		grid = new Key(KeyEvent.VK_G); // make this a combo of alt+G later
		hitbox = new Key(KeyEvent.VK_H);
		ghost = new Key(KeyEvent.VK_J);
		speed = new Key(KeyEvent.VK_L);
		camFreeze = new Key(KeyEvent.VK_O);
		tempDebug = new Key(KeyEvent.VK_V);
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