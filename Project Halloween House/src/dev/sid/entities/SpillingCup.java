package dev.sid.entities;

import java.awt.Color;
import java.awt.Graphics;

import dev.sid.gfx.Animation;
import dev.sid.gfx.Rect;
import dev.sid.gfx.Sprite;
import dev.sid.gfx.SpriteSheet;
import dev.sid.launcher.Game;
import dev.sid.states.GameState;

public class SpillingCup extends Entity
{
	private enum State
	{
		WALKING, IDLE,
		CHASING_PLAYER, SPILLING_COFFEE
	}
	
	private boolean hasKettleMother = false; // kettle mother child follows kettle mother and attacks systematically
	
	private State state;
	private int dir;
	
	private int playerDetectRadius, playerForgetRadius;
	private boolean playerDetected;
	private float rushSpeed;
	
	private float walkSpeed;
	private float walkBounceForce;
	private int jumpCount;
	
	private int playerSpillRadius;
	
	private SpriteSheet ss;
	private Sprite sprite;
	private Animation anIdle, anSpilling;
	private Sprite heat;
	private Animation anHeat;
	
	public SpillingCup()
	{
		super();
		
		health = 4;
		hitbox = new Rect(0, 0, Game.UNIT, Game.UNIT);
		cx = cy = Game.UNIT / 2;
		
//		state = State.WALKING;
		dir = -1;
		
		walkSpeed = 0.45f;
		gravity = 0.2f;
		
		rushSpeed = 1;
		playerDetectRadius = 4 * Game.UNIT; playerForgetRadius = 6 * Game.UNIT;
		playerDetected = false;
		
		playerSpillRadius = 2 * Game.UNIT;
		
		ss = new SpriteSheet("res/Images/Sprites/Enemies/MugCupSS.png");
		ss.setUnit(16);
		
		anIdle = new Animation(18, true);
		anIdle.addFrame(ss.get(4, 1, 4, 2));
		anIdle.addFrame(ss.get(4, 3, 4, 2));
		anIdle.addFrame(ss.get(4, 1, 4, 2));
		anHeat = new Animation(18, true);
		anHeat.addFrame(ss.get(1, 11, 3, 1));
		anHeat.addFrame(ss.get(4, 11, 3, 1));
		anHeat.addFrame(ss.get(1, 11, 3, 1));
	}
	
	@Override
	public void tick()
	{
		manageState();
		
		managePhysics();
		
		animate();
	}
	
	private void manageState()
	{
		if(playerInRadius(playerDetectRadius))
		{
			playerDetected = true;
			state = State.CHASING_PLAYER;
		}
		else if(playerDetected && !playerInRadius(playerForgetRadius))
		{
			playerDetected = false;
			state = State.WALKING;
		}
		
		
		if(state == State.CHASING_PLAYER)
		{
			Player p = GameState.getPlayer();
			dir = (int) Math.signum(p.getX() - getX());
			xMove = rushSpeed * dir;
			
			walkBounceForce = 4f;
			if(isGrounded())
				yvel = -walkBounceForce;
			
//			if(playerInRadius(playerSpillRadius))
//			{
//				state = State.SPILLING_COFFEE;
//			}
		}
		else if(state == State.SPILLING_COFFEE)
		{
			// ??
		}
		else if(state == State.WALKING)
		{
			if(bumpLeft) dir = 1;
			
			xMove = walkSpeed * dir;
			if(isGrounded())
			{
				jumpCount++;
				walkBounceForce = jumpCount % 5 == 0 ? 4 : 2.5f;
				yvel = -walkBounceForce;
			}
		}
	}
	
	private void managePhysics()
	{
		yMove = yvel;
		fall();
		
		move();
		
		GameState.getPlayer().hurtContactDamage(this, hitbox, 1);
		
		tickInvinceTimer();
	}
	
	private void animate()
	{
		anIdle.tick();
		sprite = anIdle.getFrame();
		
		anHeat.tick();
		heat = anHeat.getFrame();
		
		sprite.updateXDir(dir);
		heat.updateXDir(dir);
	}
	
	@Override
	public void render(Graphics g)
	{
//		g.setColor(new Color(255, 220, 220));
//		hitbox.showFilled(g, x, y);
		sprite.draw(g, x, y);
		heat.draw(g, x, y - 16);
		
		if(GameState.showHitbox)
		{
			Player p = GameState.getPlayer();
			
			if(state == State.SPILLING_COFFEE) g.setColor(Color.BLACK);
			else if(playerDetected) g.setColor(Color.RED);
			else g.setColor(Color.BLUE);
			g.drawLine((getX() + cx - GameState.getCamera().camX) * Game.SCALE,
					(getY() + cy - GameState.getCamera().camY) * Game.SCALE,
					(p.getX() + p.cx - GameState.getCamera().camX) * Game.SCALE,
					(p.getY() + p.cy - GameState.getCamera().camY) * Game.SCALE);
		}
	}
	
	private boolean playerInRadius(float radius)
	{
		Player p = GameState.getPlayer();
		
		float radial = (float) Math.sqrt(Math.pow(getX()+cx-p.getX()-p.cx, 2) + Math.pow(getY()+cy - p.getY()-p.cy, 2));
		
		return radial <= radius;
	}
}

