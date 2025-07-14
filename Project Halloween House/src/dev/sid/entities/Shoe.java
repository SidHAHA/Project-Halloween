package dev.sid.entities;

import java.awt.Graphics;

import dev.sid.gfx.Rect;
import dev.sid.gfx.Sprite;
import dev.sid.gfx.SpriteSheet;
import dev.sid.launcher.Game;
import dev.sid.states.GameState;

public class Shoe extends Entity
{
	private SpriteSheet ss;
	private Sprite spNormal, spSqueezed;
	
	private Sprite sprite;
	
	public int dir;
	
	private int type; // 0 => crawler, 1 => jumper
	
	private float crawlSpeed;
	private final int restTime = 15, crawlTime = 45;
	private int timer;
	private boolean resting, crawling;
	
	private float yvel;
	
	public Shoe(int type)
	{
		super();
		this.type = type;
		
		ss = new SpriteSheet("res/Images/Sprites/Enemies/ShoeSS.png");
		spNormal = ss.get(1, type + 1);
		spSqueezed = ss.get(2, type + 1);
		
		health = 2;
		hitbox = new Rect(0, 0, Game.UNIT, Game.UNIT);
		dir = 1;
		
		crawlSpeed = 0;
		crawling = resting = false;
		timer = 0;
		
		yvel = 0;
	}
	
	@Override
	public void tick()
	{
		behave();
		
		tickStandardTimers();
		
		animate();
		sprite.updateXDir(dir);
		
		move();
	}
	
	private void hurtPlayer()
	{
		Player p = GameState.getPlayer();
		int knockXdir = 0;
		
		if(hitbox.intersectsWith(p.hitbox, getX(), getY(), p.getX(), p.getY()))
		{
			if(p.getX() > getX()) knockXdir = 1;
			if(p.getX() < getX()) knockXdir = -1;
			
			p.knock(4 * knockXdir, 0);
			p.hurt(1);
		}
	}
	
	private void behave()
	{
		if(type == 0) {
			fall();
			if(!resting && playerInRange()) {
				crawling = true;
				crawlToPlayer();
			}
			if(crawling && !playerInRange())
			{
				timer = 0;
				crawling = false;
				resting = true;
			}
			
			if(resting)
			{
				timer++;
				if(timer > restTime) {
					timer = 0;
					resting = false;
				}
			}
		}
		
		if(type == 1) {
			fall();
			if(playerInRange())
				hopToPlayer();
			yMove = yvel;
		}
		
		hurtPlayer();
	}
	
	private void crawlToPlayer()
	{
		if(!crawling) return;
		
		Player p = GameState.getPlayer();
		
		final float initSpeed = 4f,
				retardation = 0.2f;
		
		if(timer == 0) {
			crawlSpeed = initSpeed; // initiate
			if(p.getX() > getX()) {
				dir = 1;
			}
			else if(p.getX() < getX()) {
				dir = -1;
			}
		}
		else crawlSpeed -= retardation; // deaccelerate
		if(crawlSpeed <= 0) crawlSpeed = 0;
		
		
		xMove = crawlSpeed * dir;
		
		timer++;
		if(timer > crawlTime)
		{
			timer = 0;
			crawling = false;
			resting = true;
		}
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
	
	private void hopToPlayer()
	{
		if(!playerInRange()) return;
		
		Player p = GameState.getPlayer();
		
		float jumpAcc = 8f,
				xspeed = 2f;
		
		if(isGrounded()) {
			yvel = -jumpAcc;
			if(p.getX() > getX()) dir = 1;
			else if(p.getX() < getX()) dir = -1;
		}
		else xMove = xspeed * dir;
	}
	
	private boolean playerInRange()
	{
		Player p = GameState.getPlayer();
		int xRange = 6;
		int yRange = 2;
		
		if(type == 0) {
			xRange = 6;
			yRange = 2;
		} else if(type == 1) {
			xRange = 6;
			yRange = 4;
		}
		
		return Math.abs(p.getX() - getX()) < Game.UNIT * xRange
				&& Math.abs(p.getY() - getY()) < Game.UNIT * yRange;
	}
	
	private void animate()
	{
		if (resting) sprite = spSqueezed;
		else sprite = spNormal;
	}

	@Override
	public void render(Graphics g)
	{
		sprite.draw(g, x, y);
	}
}