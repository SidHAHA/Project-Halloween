package dev.sid.objects;

import java.awt.Color;
import java.awt.Graphics;

import dev.sid.entities.Player;
import dev.sid.entities.Player.PlayerState;
import dev.sid.gfx.Rect;
import dev.sid.gfx.Sprite;
import dev.sid.gfx.SpriteSheet;
import dev.sid.launcher.Game;
import dev.sid.states.GameState;

public class ClingHook extends Object
{
	private SpriteSheet ss;
	private Sprite sprite, chainSprite;
	private Rect hitbox;
	
	public int hookPlayerX, hookPlayerY;
	
	public ClingHook()
	{
		ss = new SpriteSheet("res/Images/Sprites/Objects/HookSS.png");
		sprite = ss.get(1, 2); 
		chainSprite = ss.get(1, 1);
		hitbox = new Rect(11, 15, 16, 16);
	}
	
	@Override
	public void tick()
	{
		Player p = GameState.getPlayer();
		if(playerCanCling())
		{
			p.clingingHook = this;
//			p.isClinging() = true;
			p.jumpState = PlayerState.CLINGING;
			
		}
		if(p.clingingHook != null && p.clingingHook.equals(this))
		{
			if(p.dir == -1)
			{
				hookPlayerX = -4;
				hookPlayerY = 15;
			}
			else if(p.dir == 1)
			{
				hookPlayerX = 11 + 18 - 64 + 6;
				hookPlayerY = 15;
			}
		}
	}

	@Override
	public void render(Graphics g)
	{
		for(int i = 0; i < getChainLength(); i++)
			chainSprite.draw(g, x, i*Game.UNIT);
		sprite.draw(g, x,y);
		
		if(GameState.showHitbox)
		{
			g.setColor(new Color(255, 75, 75));
			hitbox.show(g, x, y);
		}
	}
	
	private int getChainLength()
	{
		return (int) y / Game.UNIT;
	}
	
	public boolean playerCanCling()
	{
		Player p = GameState.getPlayer();
		
		return (p.wandUpForCling &&
				p.wandClingHitbox.intersectsWith(hitbox, p.getX(), p.getY(), getX(), getY()));
	}
}