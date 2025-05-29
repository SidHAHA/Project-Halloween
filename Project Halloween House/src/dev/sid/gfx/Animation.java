package dev.sid.gfx;

import java.util.ArrayList;

public class Animation
{
	private ArrayList<Sprite> frames;
	
	private int tpf; // ticks per frame
	private int ticks, index;
	
	public Animation(int tpf)
	{
		frames = new ArrayList<Sprite>();
			
		this.tpf = tpf;
		ticks = 0;
		index = 0;
	}
	
	public void tick()
	{
		if(ticks >= tpf)
		{
			ticks = 0;
			index++;
			if(index >= frames.size())
				index = 0; // loop back
		}
		ticks++;
	}
	
	public void addFrame(Sprite frame)
	{
		frames.add(frame);
	}
	
	public Sprite getFrame() // to draw the frame
	{
		return frames.get(index);
	}
}