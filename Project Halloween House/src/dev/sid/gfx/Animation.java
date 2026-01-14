package dev.sid.gfx;

import java.util.ArrayList;

public class Animation
{
	private ArrayList<Sprite> frames;
	
	private int tpf; // ticks per frame
	private int ticks, index;
	
	private boolean loopable;
	public boolean ended;
	
	public Animation(int tpf, boolean loopable)
	{
		frames = new ArrayList<Sprite>();
		
		this.loopable = loopable;
		ended = false;
		
		this.tpf = tpf;
		ticks = 0;
		index = 0;
	}
	
	public void tick()
	{
		if(ticks >= tpf && !ended)
		{
			ticks = 0;
			index++;
			
			if(index >= frames.size())
			{
				if(loopable) index = 0; // loop back
				
				else
				{
					ended = true;
					index--;
				}
			}
		}
		ticks++;
	}
	
	public void reset()
	{
		index = 0;
		ended = false;
		ticks = 0;
	}
	
	public void addFrame(Sprite frame)
	{
		frames.add(frame);
	}
	
	public Sprite getFrame() // to draw the frame
	{
		return frames.get(index);
	}
	
	public int getIndex()
	{
		return index;
	}
}