package dev.sid.entities;

import java.awt.Color;
import java.awt.Graphics;

import dev.sid.gfx.Animation;
import dev.sid.gfx.Rect;
import dev.sid.gfx.Sprite;
import dev.sid.gfx.SpriteSheet;
import dev.sid.gfx.Text;
import dev.sid.launcher.Game;
import dev.sid.level.Room;
import dev.sid.states.GameState;

public class SaltShaker extends Entity
{
	private SpriteSheet ss;
	private Sprite sprite;
	private Sprite spIdle, spPuffed, spSpraying; // temp
	private Animation anRelease;
	
	private enum State
	{
		PREPARING_HOP, HOPPING, IDLE_REST,
		PUFFED, SPRAYING, SPRAY_REST
	};
	private State state;
	private int dir;
	
	private float vx, vy;
	
	private int playerDetectionRadius, playerForgetRadius;
	private boolean playerDetected;
	
	private int hopPrepTimer, hopPrepTime;
	private int hopRestTimer, hopRestTime, chaseHopRestTime; // rest after each hop (less rest if chasing player)
	private boolean hopped; // to fix so that it doesnt sense grounded before even hopping bruv.. hoping to find a way around
	
	private int playerSprayRadius;
	private boolean playerInSprayProx;
	
	private int puffTimer, puffTime;
	private int sprayTimer, sprayTime;
	private int restTimer, restTime; // chill for a while after spraying
	private int sprayCooldownTimer, sprayCooldownTime;
	private boolean onSprayCooldown;
	
	public SaltShaker()
	{
		ss = new SpriteSheet("res/Images/Sprites/Enemies/SaltPepperShakerSS.png");
		ss.setUnit(16);
		spIdle = ss.get(1, 1, 4, 5);
		spPuffed = ss.get(5, 1, 4 ,5);
		spSpraying = ss.get(9, 1, 4, 5);
		anRelease = new Animation(10, true);
		anRelease.addFrame(spSpraying);
		anRelease.addFrame(spPuffed);
		sprite = spIdle;
		
		hitbox = new Rect(16, 16, 64-32, 80-16);
		cx = 30; cy = 48; 
		health = 50;
		
//		state = State.PREPARING_HOP;
		state = State.PUFFED;
		dir = -1;
		
		playerDetectionRadius = Game.UNIT * 6;
		playerForgetRadius = Game.UNIT * 8;
		playerSprayRadius = Game.UNIT * 4;
		playerDetected = playerInSprayProx = false;
		
		hopPrepTimer = hopPrepTime = 20; 
		hopped = false;
		hopRestTimer = 0; hopRestTime = 60; chaseHopRestTime = 5;
		
		puffTimer = 0; puffTime = 20;
		sprayTimer = 0; sprayTime = 40;
		restTimer = 0; restTime = 10;
		sprayCooldownTimer = 0; sprayCooldownTime = 60 * 3;
		onSprayCooldown = false; // initially true
		
//		addHurtbox(hitbox, 2);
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
		if(playerInRadius(playerDetectionRadius))
			playerDetected = true;
		if(playerDetected && !playerInRadius(playerForgetRadius))
			playerDetected = false;
		playerInSprayProx = playerInRadius(playerSprayRadius);
		
		if(state == State.PREPARING_HOP)
		{
			if(isGrounded())
				hopPrepTimer++;
			
			if(playerInSprayProx && !onSprayCooldown)
			{
				hopPrepTimer = 0;
				state = State.PUFFED;
			}
			
			else if(hopPrepTimer > hopPrepTime)
			{
				hopPrepTimer = 0;

				state = State.HOPPING;
				
				if(!playerDetected)
				{
					// hopping around randomly
					// TODO: use raytracing to check if wall ahead in jump direction
					dir = (int) Math.signum(Math.random() - 0.5f);
					vx = dir * (float) (1f + Math.random() * 3f);
					vy = -4f;
				}
				else if(playerDetected)
				{
					Player p = GameState.getPlayer();
					dir = (int) Math.signum(p.getX() + p.cx - cx - getX());
					vx = dir * 4f;
					vy = -4f;
				}
				yvel = vy;
			}
		}
		else if(state == State.HOPPING)
		{
			xMove = vx;
			
			if(!hopped && (!isGrounded() || bumpUp)) hopped = true;
			else if(isGrounded() && hopped)
			{
				vx = vy = 0;
				hopped = false;
				
				state = State.IDLE_REST;
			}
		}
		else if(state == State.IDLE_REST)
		{
			int rT;
			if(playerDetected) rT = chaseHopRestTime; // less rest
			else rT = hopRestTime;
			
			// occasionally change direction
			if(!playerDetected && (int) (Math.random() * 60) == 0) dir *= -1;
 			
			hopRestTimer++;
			if(hopRestTimer > rT)
			{
				hopRestTimer = 0;
				
				state = State.PREPARING_HOP;
			}
		}
		else if(state == State.PUFFED)
		{
			puffTimer++;
			if(puffTimer > puffTime)
			{
				puffTimer = 0;
				
				state = State.SPRAYING;
			}
		}
		else if(state == State.SPRAYING)
		{
			if(sprayTimer % 20 == 0)
			{ // spawn salt grains for every 20 frames
				int intensity = 2 + (int) (Math.random() * 6);
				for(int i = 0; i < intensity; i++)
					new SaltGrain(this);
			}
			
			sprayTimer++;
			if(sprayTimer > sprayTime)
			{
				sprayTimer = 0;
				
				state = State.SPRAY_REST;
				
				onSprayCooldown = true;
			}
		}
		else if(state == State.SPRAY_REST)
		{
			restTimer++;
			if(restTimer > restTime)
			{
				restTimer = 0;
				
				state = State.IDLE_REST;
			}
		}
		
		// timer
		if(onSprayCooldown)
		{
			sprayCooldownTimer++;
			if(sprayCooldownTimer > sprayCooldownTime)
			{
				onSprayCooldown = false;
				
				sprayCooldownTimer = 0;
			}
		}
	}
	
	private void managePhysics()
	{
		fall();
		yMove = yvel;
		
		move();
		
		GameState.getPlayer().hurtContactDamage(this, hitbox, 1);
		
		tickInvinceTimer();
	}
	
	@Override
	protected void fall()
	{
		if(bumpUp) yvel = 0;
		
		if(isGrounded() && hopped)
		{
			yvel = 0;
			return;
		}
		
		yvel += gravity;
		if(yvel > maxFallSpeed)
			yvel = maxFallSpeed; // capping max vel
	}
	
	// display 
	private void animate()
	{
		if(state == State.PREPARING_HOP || state == State.PUFFED)
			sprite = spPuffed;
		else if(state == State.SPRAYING)
		{
			anRelease.tick();
			sprite = anRelease.getFrame();
		}
		else sprite = spIdle;
		
		sprite.updateXDir(dir);
	}
	
	@Override
	public void render(Graphics g)
	{
		sprite.draw(g, x, y);
		
		if(GameState.showHitbox)
		{
			Player p = GameState.getPlayer();
			
			if(playerInSprayProx) g.setColor(Color.BLACK);
			else if(playerDetected) g.setColor(Color.RED);
			else g.setColor(Color.BLUE);
			g.drawLine((getX() + cx - GameState.getCamera().camX) * Game.SCALE,
					(getY() + cy - GameState.getCamera().camY) * Game.SCALE,
					(p.getX() + p.cx - GameState.getCamera().camX) * Game.SCALE,
					(p.getY() + p.cy - GameState.getCamera().camY) * Game.SCALE);
			
			g.setColor(Color.PINK);
			Text.drawText(g, state.toString(), getX(), getY());
			Text.drawText(g, String.valueOf(onSprayCooldown), getX(), getY()-16);
		}
	}
	
	// ENEMY PROPERTIES
//	@Override public boolean damageOnContact() {return true;}
//	@Override public Rect getHurtbox() {return hitbox;}
	
	private boolean playerInRadius(float radius)
	{
		Player p = GameState.getPlayer();
		
		float radial = (float) Math.sqrt(Math.pow(getX()+cx-p.getX()-p.cx, 2) + Math.pow(getY()+cy - p.getY()-p.cy, 2));
		
		return radial <= radius;
	}
}

class SaltGrain extends Entity
{
	private int size = 8; // common size
	
	private float vx, vy;
	private float fallSpeed;
	
	private float x0; // mean position for sinusodial floating
	private int tick;
	private int colorOpacity;
	
	public SaltGrain(SaltShaker source)
	{
		isSolid = false;
		
		if((int) (Math.random() * 8) == 0) size = 4; // 1 in 8 would be big sized
		hitbox = new Rect(0, 0, size, size);
		
		Room.currentRoom.addEntity(this);
		x = source.x + 21 + (int) (Math.random() * 18);
		y = source.y + 11 + (int) (Math.random() * 13);
		
		vx = (float) (0.5f - Math.random()) * 5;
		vy = -3 - (int) (Math.random() * 3);
		
		gravity = 0.15f; // only for before it hits vy=0
		fallSpeed = 7 + (int) (Math.random() * 2);
		fallSpeed /= 10;
		
		tick = 0;
		
		colorOpacity = 255;
		
//		addHurtbox(hitbox, 2);
	}
	
	@Override
	public void tick()
	{
		if(vy < 0) // only deaccelerate while rising
		{
			vy += gravity;
			if(vy > -1) // to freeze the grains for a little in midair before falling
			{
				vx = 0;
				gravity = 0.025f;
				
				x0 = x;
			}
		}
		else // falling
		{
			vx = 0;
			vy = fallSpeed; // fall w const vertical speed
			
			tick++;
			x = x0 + (float) Math.sin((float) tick / 32) * 16; // sine wave
			
			if(tick > 60) // start fading after 1 sec
			{
				colorOpacity = 255 - (tick - 60) * 2;
				
				if(colorOpacity < 0) die();
			}
		}
		
		xMove = vx;
		yMove = vy;
		move();
		
		GameState.getPlayer().hurtContactDamage(this, hitbox, 1);
	}

	@Override
	public void render(Graphics g) {
		g.setColor(new Color(255, 255, 255, colorOpacity));
		Rect.drawFilledRectangle(g, getX(), getY(), size, size);
		g.setColor(new Color(189, 154, 223, colorOpacity));
		if(size == 4)
			Rect.drawFilledRectangle(g, getX()+size/2, getY(), size/2, size);
		else if(size == 8)
			Rect.drawFilledRectangle(g, getX()+size/2, getY()+size/2, size/2, size/2);
	}

	// enemy methods
//	@Override
//	public boolean damageOnContact() {
//		return true;
//	}
//	@Override
//	public Rect getHurtbox() {
//		return new Rect(0, 0, size, size);
//	}
}