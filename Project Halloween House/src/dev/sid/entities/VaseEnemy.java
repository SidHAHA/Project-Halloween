package dev.sid.entities;

import java.awt.Graphics;

import dev.sid.gfx.Rect;
import dev.sid.gfx.Sprite;
import dev.sid.gfx.SpriteSheet;
import dev.sid.launcher.Game;
import dev.sid.level.Room;
import dev.sid.states.GameState;

public class VaseEnemy extends Entity
{
	private SpriteSheet ss;
	private Sprite sprite;
	
	private float yvel;
	
	private int shootTime, shootTimer;
	
	public VaseEnemy()
	{
		super();
		
		health = 5; 
		hitbox = new Rect(8, 39, 33, 25);
		
		ss = new SpriteSheet("res/Images/Sprites/Temp/mummy vase enemy.png");
		ss.setUnit(16);
		sprite = ss.get(1, 1, 3, 4);
		sprite.setDefaultXDir(1);
		
		yvel = 0;
		
		shootTimer = 0; shootTime = 60;
	}

	@Override
	public void tick()
	{
		fall();
		yMove = yvel;
		
		getInRange();
		
		if(canShoot() && shootTimer == 0) {
			Player p = GameState.getPlayer();
			Room.currentRoom.addEntity(new ThornBullet((int) Math.signum(p.getX() - getX())),
					getX() / Game.UNIT + 1, getY() / Game.UNIT + 1);
			shootTimer++;
		} else if(shootTimer > 0)
		{
			if(shootTimer > shootTime) shootTimer = 0;
			else shootTimer++;
		}
		
		move();
		tickStandardTimers();
	}
	
	private void fall()
	{
		if(isGrounded()) {
			yvel = 0;
			return;
		}
		
		float gravity = 0.3f,
				maxFallSpeed = 8f;
		
		yvel += gravity;
		if(yvel > maxFallSpeed) yvel = maxFallSpeed;
	}
	
	private void getInRange()
	{
		float speed = 0.25f;
		
		if(playerInRangeToWalk())
		{
			Player p = GameState.getPlayer();
			
			if(p.getX() - getX() != 0)
				sprite.updateXDir((int) Math.signum(p.getX() - getX()));
			
			if(!canShoot()) xMove = speed * Math.signum(p.getX() - getX());
			if(tooClose()) xMove = -speed * Math.signum(p.getX() - getX());
		}
	}
	private boolean playerInRangeToWalk()
	{
		Player p = GameState.getPlayer();
		int xRange = 8;
		int yRange = 4;
		
		return Math.abs(p.getX() - getX()) < Game.UNIT * xRange
				&& Math.abs(p.getY() - getY()) < Game.UNIT * yRange;
	}
	private boolean canShoot()
	{
		Player p = GameState.getPlayer();
		int xRange = 4;
		int yRange = 2;
		
		return Math.abs(p.getX() - getX()) < Game.UNIT * xRange
				&& Math.abs(p.getY() - getY()) < Game.UNIT * yRange;
	}
	private boolean tooClose()
	{
		Player p = GameState.getPlayer();
		int xRange = 3;
		int yRange = 2;
		
		return Math.abs(p.getX() - getX()) < Game.UNIT * xRange
				&& Math.abs(p.getY() - getY()) < Game.UNIT * yRange;
	}
	
	@Override
	public void render(Graphics g)
	{
		sprite.draw(g, x, y);
	}
}

class ThornBullet extends Entity
{
	private int dir;
	
	private SpriteSheet ss;
	private Sprite sprite;
	
	public ThornBullet(int dir)
	{
		super();
		this.dir = dir;
		
		hitbox = new Rect(3, 5, 12, 7);
		
		ss = new SpriteSheet("res/Images/Sprites/Temp/mummy vase enemy.png");
		ss.setUnit(16);
		
		sprite = ss.get(4, 1);
		sprite.setDefaultXDir(1);
		sprite.updateXDir(dir);
	}
	
	@Override
	public void tick()
	{
		float speed = 2f;
		
		xMove = speed * dir;
		
		Player p = GameState.getPlayer();
		if(hitbox.intersectsWith(p.hitbox, getX(), getY(), p.getX(), p.getY()))
		{
			p.knock(4 * dir, 0);
			p.hurt(1);
			dead = true; // despawn
		}
		
		move();
		if(bumpLeft || bumpRight) dead = true; // destroy when hit wall
	}

	@Override
	public void render(Graphics g)
	{
		sprite.draw(g, x, y);
	}
}