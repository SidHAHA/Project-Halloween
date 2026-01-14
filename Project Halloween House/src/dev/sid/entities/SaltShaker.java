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

public class SaltShaker extends Entity implements Enemy
{
	private SpriteSheet ss;
	private Sprite sprite;
	private Sprite spIdle, spPuffed; // temp
	private Animation anRelease;
	
	private enum State
	{
		PREPARING_HOP, HOPPING, IDLE_REST,
		PUFFED, SPRAYING, SPRAY_REST
	};
	private State state;
	private int dir;
	
	private float vx, vy;
	
	private int playerDetectionRadius;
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
		anRelease = new Animation(10, true);
		anRelease.addFrame(spIdle);
		anRelease.addFrame(spPuffed);
		sprite = spIdle;
		
		hitbox = new Rect(16, 16, 64-32, 80-16);
		cx = 30; cy = 48; 
		health = 4;
		
		state = State.PREPARING_HOP;
		dir = -1;
		
		playerDetectionRadius = Game.UNIT * 6;
		playerSprayRadius = Game.UNIT * 4;
		playerDetected = playerInSprayProx = false;
		
		hopPrepTimer = hopPrepTime = 20; 
		hopped = false;
		hopRestTimer = 0; hopRestTime = 120; chaseHopRestTime = 30;
		
		puffTimer = 0; puffTime = 60;
		sprayTimer = 0; sprayTime = 60;
		restTimer = 0; restTime = 30;
		sprayCooldownTimer = 0; sprayCooldownTime = 60 * 4;
		onSprayCooldown = false; // initially true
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
		playerDetected = playerInRadius(playerDetectionRadius);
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
			if((int) (Math.random() * 60) == 0) dir *= -1;
			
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
				new SaltParticle(this); // spawn new salt particle for every 20 frames
			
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
		g.setColor(Color.PINK);
		Text.drawText(g, state.toString(), getX(), getY());
		Text.drawText(g, String.valueOf(onSprayCooldown), getX(), getY()-16);
		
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
		}
	}
	
	// enemy properties
	@Override
	public boolean damageOnContact() {
		return true;
	}
	@Override
	public Rect getHurtbox()
	{
		return hitbox;
	}
	
	private boolean playerInRadius(float radius)
	{
		Player p = GameState.getPlayer();
		
		float radial = (float) Math.sqrt(Math.pow(getX()+cx-p.getX()-p.cx, 2) + Math.pow(getY()+cy - p.getY()-p.cy, 2));
		
		return radial <= radius;
	}
}

class SaltParticle extends Entity implements Enemy
{
	public SaltParticle(SaltShaker source)
	{
		x = source.cx;
		y = source.cy + (int) (Math.random() * 16);
		
		Room.currentRoom.addEntity(this);
	}
	
	@Override
	public void tick() {
		yMove = -0.1f;
		move();
		System.out.println("im alive");
	}

	@Override
	public void render(Graphics g) {
		g.setColor(Color.WHITE);
		Rect.drawFilledRectangle(g, getX(), getY(), 10, 10);
	}

	// enemy methods
	@Override
	public boolean damageOnContact() {
		return true;
	}
	@Override
	public Rect getHurtbox() {
		return new Rect(0, 0, 1, 1);
	}
}