package dev.sid.entities;

import java.awt.Color;
import java.awt.Graphics;

import dev.sid.camera.CameraBound;
import dev.sid.entities.projectiles.SpellCast;
import dev.sid.gfx.Animation;
import dev.sid.gfx.Rect;
import dev.sid.gfx.Sprite;
import dev.sid.gfx.SpriteSheet;
import dev.sid.launcher.Game;
import dev.sid.level.Room;
import dev.sid.particles.SplashParticle;
import dev.sid.states.GameState;

public class Player extends Entity
{
	private SpriteSheet ss;
	private Sprite sprite;
	
	private Sprite spIdle, spJump, spFall, spSlide, spSpellCast;
	private Animation anWalk, anAttack; 
	
	// HUD Asset
	private SpriteSheet hudSS;
	private Sprite emptyHealth, healthIcon;
	private Sprite manaStarSprite, fullMana, twoMana, oneMana, emptyMana;
	
	public int maxHealth;
	
	public int dir;
	
	private int walkDir;
	private float sprintSpeed; // const
	private float sprintVel;
	
	private boolean clickedJump, holdingJump;
	private float jumpVel;
	
	private boolean holdingUp, holdingDown;
	
	private boolean clickedDash;
	private boolean isSliding; // dash + down = slide
	private Rect slideHitBox;
	private float slideSpeed, slideFriction, slideStopSpeed; // const
	private float slideVel;
	
	private Rect swingHurtBox;
	private Animation anSlash;
	private int slashXO;
	private boolean clickedAttack;
	private boolean canAttack, isAttacking;
	
	private int manaCount, maxManaCount; // temp
	
	private boolean clickedSpellCast;
	private boolean isCasting, spellCasted;
	private int spellCastTimer, spellCastTime, spellCastStunTime;
	
	private PlayerState walkState, jumpState, attackState;
	
	private static enum PlayerState
	{
		IDLE, STUNNED,
		SPRINTING, DASHING, SLIDING,
		JUMPING, FALLING,
		ATTACKING, CASTING
	}
	
	
	public Player()
	{
		super();
		
		health = maxHealth = 5;
		
		hitbox = new Rect(20, 23, 23, 41);
		cx = 32; cy = 36;
		
		invinceTime = 60;
		
		dir = walkDir = +1; // leftside (-1) by default as drawn in the assets
		
		// sprite work
		ss = new SpriteSheet("res/Images/Sprites/Player/PlayerSS.png");
		
		spIdle = ss.get(1, 1, 2, 2);
		
		anWalk = new Animation(10, true);
		anWalk.addFrame(ss.get(1, 3, 2, 2));
		anWalk.addFrame(ss.get(3, 3, 2, 2));
		anWalk.addFrame(ss.get(5, 3, 2, 2));
		anWalk.addFrame(ss.get(3, 3, 2, 2));
		
		spJump = ss.get(1, 5, 2, 2);
		spFall = ss.get(3, 5, 2, 2);
		spSpellCast = ss.get(5, 5, 2, 2);
		spSlide = ss.get(7, 5, 2, 2);
		
		anAttack = new Animation(5, false);
		anAttack.addFrame(ss.get(1, 7, 2, 2));
		anAttack.addFrame(ss.get(3, 7, 2, 2));
		anAttack.addFrame(ss.get(5, 7, 2, 2));
		anAttack.addFrame(ss.get(5, 7, 2, 2));
		anAttack.addFrame(ss.get(5, 7, 2, 2));
		anAttack.addFrame(ss.get(5, 7, 2, 2)); // extra frame where no slashing occurs
		
		anSlash = new Animation(5, false);
		anSlash.addFrame(ss.get(1, 9, 1, 1));
		anSlash.addFrame(ss.get(2, 9, 1, 2));
		anSlash.addFrame(ss.get(3, 9, 1, 2));
		anSlash.addFrame(ss.get(4, 9, 1, 2));
		
		sprite = spIdle;
		
		// HUD asset
		hudSS = new SpriteSheet("res/Images/Sprites/UI/HUD.png");
		emptyHealth = hudSS.get(1, 1);
		healthIcon = hudSS.get(2, 1);
		fullMana = hudSS.get(1, 2, 2, 2);
		twoMana = hudSS.get(1, 4, 2, 2);
		oneMana = hudSS.get(1, 6, 2, 2);
		emptyMana = hudSS.get(1, 8, 2, 2);
		
		// states
		holdingUp = holdingDown = false;
		
		walkState = PlayerState.IDLE;
		sprintSpeed = 2.5f;
		
		jumpState = PlayerState.IDLE;
		clickedJump = false;
		gravity = 0.5f;
		jumpVel = 11.8f;
		
		attackState = PlayerState.IDLE;
		slashXO = 16;
		clickedAttack = false;
		canAttack = true;
		
		slideSpeed = 8f; slideFriction = 0.2f; slideStopSpeed = 1f;
		slideHitBox = new Rect(6, 32, 52, 32);
		clickedDash = false;
		slideVel = 0;
		
		manaCount = maxManaCount = 3;
		
		clickedSpellCast = false;
		isCasting = false; spellCasted = false;
		spellCastTimer = 0; spellCastTime = 5; spellCastStunTime = 30;
	}
	
	public void tick()
	{
		input();
		manageState();
		
		hurtOnTouchingEnemy();
		
		handlePhysics();
		handleTimers();
		
		animate();
	}
	
	private void input()
	{
		holdingUp = Game.keyInput.up.pressing;
		holdingDown = Game.keyInput.down.pressing;
		
		// walk
		
		if(walkState != PlayerState.STUNNED && !isSliding)
		{
			walkState = PlayerState.IDLE;
			
			if(Game.keyInput.left.pressing && Game.keyInput.right.pressing) // pressing both
				walkState = PlayerState.IDLE;
			else if(Game.keyInput.right.pressing)
			{
				walkState = PlayerState.SPRINTING;
				walkDir = +1;
				
				if(attackState != PlayerState.ATTACKING) dir = +1;
			}
			else if(Game.keyInput.left.pressing)
			{
				walkState = PlayerState.SPRINTING;
				walkDir = -1;
				
				if(attackState != PlayerState.ATTACKING) dir = -1;
			}
		}
		
		
		// jump
		
		clickedJump = Game.keyInput.jump.clicked;
		
		holdingJump = Game.keyInput.jump.pressing;
		
		// attack
		
		clickedAttack = Game.keyInput.attack.clicked;
		
		// sliding & dashing
		
		clickedDash = Game.keyInput.dash.clicked;
		
		// spell casting
		
		clickedSpellCast = Game.keyInput.spell.clicked;
	}
	private void manageState()
	{
		// jumping
		if(jumpState != PlayerState.STUNNED)
		{
			if((clickedJump && isGrounded()) || (yvel < 0))
				jumpState = PlayerState.JUMPING;
			else if(yvel >= 0)
				jumpState = PlayerState.FALLING;
			
			if(isGrounded() && !clickedJump)
				jumpState = PlayerState.FALLING;
		}
		
		// attack
		if(clickedAttack && canAttack)
		{
			// dont attack if casting
			if(isCasting || isSliding)
				return;
			
			// raise mana on every hit
			// TODO: rn mana regenerates even if u hit air
			// TODO: make it so only happens when u hit an enemy
			if(manaCount < maxManaCount) manaCount++;
			
			attackState = PlayerState.ATTACKING;
			canAttack = false;
		}
		
		if(attackState == PlayerState.ATTACKING)
		{
			int xo = 0;
			if(dir == -1) xo = -slashXO+4;
			else if(dir == 1) xo = Game.UNIT*2 -slashXO+4 + 1;
			swingHurtBox = new Rect(xo, 6, 23, 55);
			
			if(anAttack.ended)
			{
				// end attack when animation ends
				attackState = PlayerState.IDLE;
				
				anAttack.reset();
				anSlash.reset();
				
				canAttack = true;
			}
		}
		
		isAttacking = (attackState == PlayerState.ATTACKING);
		
		// sliding & dashing
		if(holdingDown && clickedDash && isGrounded())
		{
			if(isSliding || isAttacking || isCasting)
				return;
			
			walkState = PlayerState.SLIDING;
			isSliding = true;
			
			slideVel = slideSpeed;
		}
		
		// spell cast
		if(clickedSpellCast)
		{
			if(manaCount <= 0) return; // no mana left
				
			// dont cast if
			if(isSliding || isAttacking || isCasting)
				return;
			
			attackState = PlayerState.CASTING;
			walkState = jumpState = PlayerState.STUNNED;
			isCasting = true;
			
			manaCount--;
		}
	}
	private void handlePhysics()
	{
		// walking & sprinting
		if(!isSliding)
		{
			if(walkState == PlayerState.SPRINTING)
				sprintVel = walkDir * sprintSpeed;
			else if(walkState == PlayerState.IDLE || isAttacking)
				sprintVel = 0;
			
			if(!isCasting)
				xMove = sprintVel;
		}
		
		
		// jumping & falling
		fall();
		
		if(clickedJump && isGrounded())
		{
			if(isSliding) return;
			
			yvel = -jumpVel;
		}
		
		if(jumpState == PlayerState.JUMPING && !holdingJump)
			yvel = 0;

		if(isCasting) yvel = 0;
		
		yMove = yvel;
		
		
		// attack
		if(isAttacking && anAttack.getIndex() < 4)
		{
			for(Entity e : Room.currentRoom.entities)
			{
				if(!e.equals(this) && e.hitbox.intersectsWith(swingHurtBox, e.getX(), e.getY(), getX(), getY()))
				{
					int dmg = 1;
					float kb = 2 + (float) (Math.random()*2);
					
					e.knock(kb * dir, 0);
					e.hurt(dmg);
					
					new SplashParticle(e, new Color(100, 0, 0));
				}
			}
		}
		
		// sliding
		if(isSliding)
		{
			slideVel -= slideFriction;
			
			if(slideVel < slideStopSpeed)
			{ // end sliding
				walkState = PlayerState.IDLE;
				isSliding = false;
			}
			
			xMove = slideVel * dir;
		}
		
		// spell casting
		if(spellCastTimer > spellCastTime && !spellCasted)
		{
			if(dir == -1)
				Room.currentRoom.addEntityAtUnit(new SpellCast(dir), getX()/Game.UNIT, getY()/Game.UNIT);
			else if(dir == +1)
				Room.currentRoom.addEntityAtUnit(new SpellCast(dir), getX()/Game.UNIT+1, getY()/Game.UNIT);
			spellCasted = true;
		}
		
		
		// general
		
		move();
	}
	
	private void handleTimers()
	{
		if(isCasting)
		{
			spellCastTimer++;
			
			if(spellCastTimer > spellCastStunTime)
			{
				isCasting = false;
				spellCasted = false;
				
				attackState = PlayerState.IDLE;
				jumpState = walkState = PlayerState.IDLE;
				
				spellCastTimer = 0;
			}
		}
	
		tickInvinceTimer();
	}
	
	private void hurtOnTouchingEnemy()
	{
		for(Entity e : Room.currentRoom.entities)
		{
			if(e instanceof Enemy == false) return;
			if(((Enemy) (e)).damageOnContact())
			if((((Enemy) (e)).getHurtbox().intersectsWith(hitbox, e.getX(), e.getY(), getX(), getY())))
			{
				hurt(1);
				// change hurt dmg and knockback thru interface
			}
		}
	}
	
	private void animate()
	{
		if(walkState == PlayerState.SPRINTING)
		{
			sprite = anWalk.getFrame();
			anWalk.tick();
		}
		else
		{
			anWalk.reset();
			sprite = spIdle;
		}
		
		if(!isGrounded())
		{
			if(jumpState == PlayerState.JUMPING)
				sprite = spJump;
			else if(jumpState == PlayerState.FALLING)
				sprite = spFall;
		}
		
		if(isAttacking)
		{
			sprite = anAttack.getFrame();
			anAttack.tick();
			anSlash.tick();
			anSlash.getFrame().updateXDir(dir);
		}
		
		if(isSliding)
		{
			sprite = spSlide;
		}
		
		if(isCasting)
		{
			sprite = spSpellCast;
		}
		
		sprite.updateXDir(dir);
	}
	
	public void render(Graphics g)
	{
		sprite.draw(g, x, y);
		
		if(attackState == PlayerState.ATTACKING && !anSlash.ended)
		{
			if(dir == -1) anSlash.getFrame().draw(g, x - slashXO, y);
			if(dir == +1) anSlash.getFrame().draw(g, x - slashXO + (Game.UNIT*2), y);
		}
		
		
		// debug
		if(GameState.showHitbox)
			if(attackState == PlayerState.ATTACKING && !anSlash.ended) {
				g.setColor(Color.red);
				swingHurtBox.show(g, x, y);
			}
	}
	
	public void drawInterface(Graphics g)
	{
		if(manaCount == 3) manaStarSprite = fullMana;
		else if(manaCount == 2) manaStarSprite = twoMana;
		else if(manaCount == 1) manaStarSprite = oneMana;
		else manaStarSprite = emptyMana;
		
		manaStarSprite.drawOnScreen(g, 0, 0);
		
		for(int i = 0; i < maxHealth; i++)
			emptyHealth.drawOnScreen(g, (i+2) * Game.UNIT / 2, Game.UNIT / 2);
		for(int i = 0; i < health; i++)
			healthIcon.drawOnScreen(g, (i+2) * Game.UNIT / 2, Game.UNIT / 2);
	}
	
	public CameraBound getCurrentBound()
	{
		for(CameraBound cb : Room.currentRoom.getCamBoundsList()) {
			Rect cbRect = new Rect(0, 0, cb.widthUnit * Game.UNIT, cb.heightUnit * Game.UNIT);
			if(hitbox.intersectsWith(cbRect, (int) x, (int) y, cb.xUnit * Game.UNIT, cb.yUnit * Game.UNIT))
				return cb;
		}
		return null;
	}
}