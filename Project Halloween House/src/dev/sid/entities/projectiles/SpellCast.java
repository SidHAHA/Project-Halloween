package dev.sid.entities.projectiles;

import java.awt.Graphics;

import dev.sid.entities.Entity;
import dev.sid.gfx.Animation;
import dev.sid.gfx.Rect;
import dev.sid.gfx.SpriteSheet;
import dev.sid.launcher.Game;
import dev.sid.level.Room;
import dev.sid.particles.Explosion;
import dev.sid.states.GameState;

public class SpellCast extends Entity
{
	private SpriteSheet ss;
	private Animation anim;
	
	private int dir;
	
	private float speed;
	
	private int pierceCount, maxPierce;
	
	public SpellCast(int dir)
	{
		super();
		
		this.dir = dir;
		
		ss = new SpriteSheet("res/Images/Sprites/Player/PlayerSS.png");
		anim = new Animation(5, true);
		anim.addFrame(ss.get(7, 9, 2, 2));
		anim.addFrame(ss.get(9, 9, 2, 2));
		
		if(dir == -1)
			hitbox = new Rect(0, 32, 32, 29);
		else if(dir == +1)
			hitbox = new Rect(Game.UNIT*2 - 32, 32, 32, 29);
		
		speed = 6;
		
		pierceCount = 0; maxPierce = 5;
	}

	@Override
	public void tick()
	{
		xMove = speed * dir;
		move();
		
		hurtOnPierce();
		
		if(bumpLeft || bumpRight || pierceCount >= maxPierce)
			destroyOnHit();
		
		animate();
	}
	
	private void animate()
	{
		anim.tick();
		anim.getFrame().updateXDir(dir);
	}
	
	private void hurtOnPierce()
	{
		for(Entity e : Room.currentRoom.entities)
		{
			if(!e.equals(this) && !e.equals(GameState.getPlayer()) && e.hitbox.intersectsWith(hitbox, e.getX(), e.getY(), getX(), getY()))
			{
				int dmg = 2;
				float kb = 1 + (float) Math.random();
				
				e.knock(kb * dir, 0);
				e.hurt(dmg);
				
				pierceCount++;
			}
		}
	}

	private void destroyOnHit()
	{
		// TODO: add explosion particle & camera shake effect on destroy
		
		die();
		new Explosion(getX()+Game.UNIT/2, getY()-Game.UNIT/2);
	}
	
	@Override
	public void render(Graphics g)
	{
		anim.getFrame().draw(g, x, y);
	}
}