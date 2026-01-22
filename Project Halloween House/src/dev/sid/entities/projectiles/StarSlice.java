package dev.sid.entities.projectiles;

import java.awt.Color;
import java.awt.Graphics;

import dev.sid.entities.Entity;
import dev.sid.entities.Player;
import dev.sid.gfx.Rect;
import dev.sid.gfx.Sprite;
import dev.sid.gfx.SpriteSheet;
import dev.sid.launcher.Game;
import dev.sid.level.Room;
import dev.sid.objects.BrickBlock;
import dev.sid.objects.Object;
import dev.sid.states.GameState;

public class StarSlice
{
	private Player player;

	public float x, y;
	private int dir;
	private float v, a;
	private int ticks;
	
	// hurtbox (dynamic)
	private int x0, y0;
	private int hbWidth, hbHeight, hbXOffset;
	private Rect hurtbox;
	
	private SpriteSheet ss;
	private Sprite spStar;
	
	// trail effect
	private Sprite[] trailSprite;
	private int trailMemory, frequency, trailCount;
	private int[][] trailPos;
	
	public StarSlice(Player player)
	{
		this.player = player;
		
		dir = player.dir;
		ticks = 0;
		
		if(player.dir == 1)
			x = player.getX() + 2 * Game.UNIT;
		else if(player.dir == -1)
			x = player.getX() - Game.UNIT;
		
		y = player.getY() - (int) (Game.UNIT * 2.5);
		
		v = 0;
		a = +0.5f;
		
		// hurtbox
		x0 = (int) x; y0 = (int) y;
		if(dir == 1) hbXOffset = -Game.UNIT;
		else if(dir == -1) hbXOffset = -2 * Game.UNIT;
		hbWidth = 4*Game.UNIT;
		hbHeight = 0;
		hurtbox = new Rect(x0+hbXOffset, y0, hbWidth, hbHeight);
		
		//spritework
		ss = new SpriteSheet("res/Images/Sprites/Player/PlayerSS.png");
		spStar = ss.get(5, 1, 1, 1);
		
		// trail
		trailSprite = new Sprite[3];
		for(int i = 0; i < 3; i++)
			trailSprite[i] = ss.get(6+i, 1, 1, 1);
		trailMemory = 3;
		trailCount = 0; frequency = 4;
		trailPos = new int[trailMemory][2];
		
		player.activeStarSlice = this;
	}
	
	public void tick()
	{
		// motion equation
		if(v >= 8) a = -0.4f;
		v += a;
		y += v;
		// x += v/4 * dir;
		x = x0 + (Game.UNIT/2 + (float) Math.sin((float) ticks / 4) * Game.UNIT) * dir;
		ticks++;
		
		// hurtbox work
		hbHeight = (int) (Math.abs(y - y0) / Game.UNIT + 1) * Game.UNIT;
		hurtbox = new Rect(hbXOffset, 0, hbWidth, hbHeight);
		
		// break brick blocks
		for(Object o : Room.currentRoom.objects)
		{
			if(o instanceof BrickBlock) {
				if(hurtbox.intersectsWith(((BrickBlock) o).box, x0, y0, (int) o.x, (int) o.y))
					((BrickBlock) o).broken = true;
			}
		}
		
		// hurt enemies
		for(Entity e : Room.currentRoom.entities)
		{
			if(e == player) continue;
			
			if(hurtbox.intersectsWith(e.hitbox, x0, y0, e.getX(), e.getY()))
			{
				e.knock(0.4f * player.dir, 0); // TODO: fix kb
				e.hurt(4);
			}
		}
		
		
		// trail work
		if(trailCount % frequency == 0)
		{
			trailPos[trailCount % trailMemory][0] = (int) x;
			trailPos[trailCount % trailMemory][1] = (int) y;
		}
		trailCount++;
		
		// end
		if(v < 0) // changes direction (temp condition)
			endSlice();
	}
	
	private void endSlice()
	{
		player.activeStarSlice = null;
	}
	
	public void renderSlice(Graphics g)
	{
		if(GameState.showHitbox) {
			g.setColor(new Color(0, 150, 200, 100));
			Rect.drawFilledRectangle(g, x0+hbXOffset, y0, hbWidth, hbHeight);
//			hurtbox.show(g, x0, y0);
		}
		
		for(int i = 0; i < 3; i++)
			if(trailPos[i] != null)
				trailSprite[i].draw(g, trailPos[i][0], trailPos[i][1]);
		
		spStar.draw(g, x, y);
	}
	
	public void renderPlayerEffect(Graphics g)
	{
		// TODO: some particle effect idk
//		g.setColor(Color.MAGENTA);
//		Rect.drawFilledRectangle(g, player.getX()-Game.UNIT, player.getY(), Game.UNIT*4, Game.UNIT*2);
	}
}