package dev.sid.objects;

import java.awt.Graphics;

import dev.sid.entities.Player;
import dev.sid.gfx.Sprite;
import dev.sid.gfx.SpriteSheet;
import dev.sid.launcher.Game;
import dev.sid.states.GameState;

public class PeepingPainting extends Object
{
	private int wUnit;
	
	private SpriteSheet ss;
	private Sprite sprBefore, sprAfter;
	
	public PeepingPainting(int type)
	{
		super();
		
		ss = new SpriteSheet("res/Images/Sprites/Objects/EntrancePaintings.png");
		
		if(type == 0) { // square
			wUnit = 2;
			sprBefore = ss.get(1, 1, 2, 2);
			sprAfter = ss.get(1, 3, 2, 2);
		}
		if(type == 1) { // long
			wUnit = 3;
			sprBefore = ss.get(3, 4, 3, 2);
			sprAfter = ss.get(6, 4, 3, 2);
		}
		if(type == 2) { // tall
			wUnit = 2;
			sprBefore = ss.get(3, 1, 2, 3);
			sprAfter = ss.get(5, 1, 2, 3);
		}
	}
	
	@Override
	public void tick() {}

	public boolean canPeep()
	{
		Player p = GameState.getPlayer();
		
		// if player is ahead and not facing back
		return (p.getLeftX() > getX() + wUnit * Game.UNIT) && (p.dir == 1);
	}
	@Override
	public void render(Graphics g)
	{
		if(!canPeep()) sprBefore.draw(g, x, y);
		else sprAfter.draw(g, x, y);
	}
}