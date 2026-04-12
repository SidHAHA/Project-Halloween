package dev.sid.entities;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

import dev.sid.camera.CameraBound;
import dev.sid.entities.projectiles.StarSlice;
import dev.sid.gfx.Animation;
import dev.sid.gfx.Rect;
import dev.sid.gfx.Sprite;
import dev.sid.gfx.SpriteSheet;
import dev.sid.gfx.Text;
import dev.sid.launcher.Game;
import dev.sid.level.Room;
import dev.sid.objects.ClingHook;
import dev.sid.particles.StarReleaseParticle;
import dev.sid.particles.StarSliceLineTrailParticle;
import dev.sid.particles.TeleportParticle;
import dev.sid.particles.DamageDisplayParticle;
import dev.sid.states.GameState;

public class Player extends Entity
{
	public int maxHealth;
	private int combo, maxCombo = 30;
	private int mana, maxMana = 30;
	
	public int dir;
	
	private Rect defaultHitbox;
	private int walkDir;
	private float sprintSpeed; // const
	private float sprintVel;
	
	// jump
	private float jumpVel;
	
	// input keys
	private boolean clickedJump, holdingJump, holdingInteract;
	
	private boolean holdingLeft, holdingRight, holdingUp, holdingDown;
	
	// ABILITIES
	
		// COMBAT
	
	// attack
	private Rect slashHurtBox;
	private Animation anSlashParticle;
	private boolean clickedAttack;
//	private boolean canAttack, isAttacking;
		
	// kick
	private Rect frontKickRect;
	
	// starslice
	public StarSlice activeStarSlice;
	public boolean chargingStarSlice;//, starSlicing;
	public int starSliceChargeTimer, starSliceChargeTime;
	public boolean startedChargingParticle;
	private int starSliceCost;
	
	
	// dash
	private boolean clickedDash; // by default, the Q button
	private int dashComboCost = 5, teleportDashManaCost = 10;
//	private boolean isDashing, isTeleportDashing; // for teleport: hold E + press Q
	private float dashInitSpeed, dashAclr, dashMaxSpeed;
	private float xDashVel, yDashVel;
	private int xDashDir, yDashDir;
	private int teleportFreezeTimer, teleportFreezeTime;
	private boolean teleportFreeze;
	
	// slide
//	private boolean isSliding; // hold down + press dash (Q) = roll slide
	private boolean clickedSlide;
	private int slideComboCost = 10;
	private Rect slideHitBox;
	private float slideSpeed, slideFriction, slideStopSpeed; // const
	private float slideVel;
	
	// ground bash
	private boolean clickedGroundBash;
	private float groundBashVel;
	private boolean bashed;
	
	// swing
	public boolean wandUpForCling; //, isClinging;
	public ClingHook clingingHook;
	public Rect wandClingHitbox;
	
	private int clingX0 = 13, clingY0 = 7; // reference pixel in sprite for axis of rotation
	private float theta; // for reference: | is 0rad, '- is +ve PI/2 and -' is -ve PI/2 (' = hook point)
	private float angVel, angAcc;
	
	// old sprites
	private SpriteSheet ss;
	private Sprite spWand, spCling;
	
	// new sprites & animations
	private SpriteSheet newSS;
	private Sprite sprite;
	
	private Sprite spNewIdle;
	private Animation anNewSprint;
	private Animation anJumpPrep, anJump, anAirTime, anFall, anLandSquish;
	private Animation anSlash1;
	private Animation anFrontKick, anSpinKick;
	private Animation anDodgeRoll, anSlide;
	private Animation anGroundAir, anGroundFall, anGroundBash;
	
    // booleans for checking animation transitions
	private boolean airTimed, shouldLandSquish, landSquishing;
	
	// HUD Asset
	private SpriteSheet hudSS;
	private Sprite emptyHealth, healthIcon;
	private Sprite manaComboBars;
	
	// DEBUG TOOLS
	public float ghostSpeed;
	
	public PlayerState walkState, jumpState, attackState;
	
	public static enum PlayerState
	{
		IDLE,
		SPRINTING, DASHING, TELEPORT_DASHING, SLIDING, DODGE_ROLLING,		 // walk states
		JUMPING, FALLING, CLINGING, 										 // jump states
		ATTACKING, FRONT_KICKING, SPIN_KICKING, GROUND_BASHING, STAR_SLICING // atck states
	}
	
	private static enum Moves
	{
		// low energy
		SWING1L, SWING2L, SWING3L, // TODO: make low energy swings have a buildup
		LOWKICK, 
		// mid energy
		SWING1M, SWING2M, SWING3M,
		SPINKICK, BOUNCEOFF // (both for both mid and high)
		// high energy
	}
	
	
	public Player()
	{
		super();
		
		health = maxHealth = 5;
		
		defaultHitbox = new Rect(29, 36, 35, 54);

		hitbox = defaultHitbox;
		cx = 32; cy = 36;
		
		invinceTime = 60;
		
		dir = walkDir = +1; // leftside (-1) by default as drawn in the assets
		
		// sprite work
		ss = new SpriteSheet("res/Images/Sprites/Player/PlayerSS.png"); //
		newSS = new SpriteSheet("res/Images/Sprites/Player/PlayerNewSS.png");
		newSS.setUnit(Game.UNIT * 3);
		
		spNewIdle = newSS.get(1, 1);
		
		anNewSprint = new Animation(5, true);
		anNewSprint.addFrame(newSS.get(3, 1));
		anNewSprint.addFrame(newSS.get(4, 1));
		anNewSprint.addFrame(newSS.get(5, 1));
		anNewSprint.addFrame(newSS.get(6, 1));
		anNewSprint.addFrame(newSS.get(3, 1));
		anNewSprint.addFrame(newSS.get(7, 1));
		anNewSprint.addFrame(newSS.get(8, 1));
		
		// jump: jump -> airtime -> fall -> squish
		
		anJumpPrep = new Animation(5, false);
		anJumpPrep.addFrame(newSS.get(1, 2));
		anJumpPrep.addFrame(newSS.get(2, 2));
		anJumpPrep.addFrame(newSS.get(3, 2));
		
		anJump = new Animation(5, true);
		anJump.addFrame(newSS.get(1, 3));
		anJump.addFrame(newSS.get(2, 3));
		
		airTimed = false;
		anAirTime = new Animation(2, false);
		anAirTime.addFrame(newSS.get(5, 2));
		anAirTime.addFrame(newSS.get(6, 2));
		anAirTime.addFrame(newSS.get(7, 2));
		
		anFall = new Animation(5, true);
		anFall.addFrame(newSS.get(4, 3));
		anFall.addFrame(newSS.get(5, 3));
		
		shouldLandSquish = false; landSquishing = false;
		anLandSquish = new Animation(5, false);
		anLandSquish.addFrame(newSS.get(7, 3));
		
		spWand = ss.get(7, 3, 2, 2);
		spCling = ss.get(9, 3, 2, 2);
		
		anSlashParticle = new Animation(4, false);
		newSS.setUnit(Game.UNIT);
		anSlashParticle.addFrame(new Sprite(new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB))); // empty
		anSlashParticle.addFrame(newSS.get(16, 13, 4, 3));
		anSlashParticle.addFrame(newSS.get(16+4, 13, 4, 3));
		anSlashParticle.addFrame(newSS.get(16+4*2, 13, 4, 3));
		anSlashParticle.addFrame(newSS.get(16+4*3, 13, 4, 3));
		newSS.setUnit(Game.UNIT * 3);
		
		anSlash1 = new Animation(4, false);
		anSlash1.addFrame(newSS.get(1, 5));
		anSlash1.addFrame(newSS.get(2, 5));
		anSlash1.addFrame(newSS.get(3, 5));
		anSlash1.addFrame(newSS.get(4, 5));
		anSlash1.addFrame(newSS.get(5, 5));
		
		anFrontKick = new Animation(2, false); // down + attack
		anFrontKick.addFrame(newSS.get(1, 4));
		anFrontKick.addFrame(newSS.get(2, 4));
		anFrontKick.addFrame(newSS.get(2, 4));
		anFrontKick.addFrame(newSS.get(3, 4));
		anFrontKick.addFrame(newSS.get(3, 4));
		anFrontKick.addFrame(newSS.get(3, 4));
		anFrontKick.addFrame(newSS.get(3, 4));
		anFrontKick.addFrame(newSS.get(3, 4));
		
		anSpinKick = new Animation(4, false);
		anSpinKick.addFrame(newSS.get(4, 4));
		anSpinKick.addFrame(newSS.get(5, 4));
		anSpinKick.addFrame(newSS.get(6, 4));
		anSpinKick.addFrame(newSS.get(7, 4));
		anSpinKick.addFrame(newSS.get(8, 4));
		anSpinKick.addFrame(newSS.get(9, 4));
		anSpinKick.addFrame(newSS.get(9, 4));
		anSpinKick.addFrame(newSS.get(9, 4));
		
		anDodgeRoll = new Animation(4, false);
		anDodgeRoll.addFrame(newSS.get(1, 6));
		anDodgeRoll.addFrame(newSS.get(2, 6));
		anDodgeRoll.addFrame(newSS.get(3, 6));
		anDodgeRoll.addFrame(newSS.get(4, 6));
		anDodgeRoll.addFrame(newSS.get(5, 6));
		
		anSlide = new Animation(4, true);
		anSlide.addFrame(newSS.get(5, 6));
		anSlide.addFrame(newSS.get(5, 6));
		anSlide.addFrame(newSS.get(6, 6));
		anSlide.addFrame(newSS.get(6, 6));
		
		anGroundAir = new Animation(4, false);
		anGroundAir.addFrame(newSS.get(8, 2));
		anGroundAir.addFrame(newSS.get(9, 2));
		anGroundFall = new Animation(4, true);
		anGroundFall.addFrame(newSS.get(8, 3));
		anGroundFall.addFrame(newSS.get(9, 3));
		anGroundBash = new Animation(10, false);
		anGroundBash.addFrame(newSS.get(10, 2));
		anGroundBash.addFrame(newSS.get(10, 3));
		
		sprite = spNewIdle;
		
		// HUD asset
		hudSS = new SpriteSheet("res/Images/Sprites/UI/HUD.png");
		emptyHealth = hudSS.get(1, 1);
		healthIcon = hudSS.get(2, 1);
		manaComboBars = hudSS.get(1, 2, 5, 2);
		
		// states
		holdingUp = holdingDown = false;
		
		walkState = PlayerState.IDLE;
		sprintSpeed = 2.75f; // 2.5f
		
		jumpState = PlayerState.IDLE;
		clickedJump = false;
		gravity = 0.5f;
		jumpVel = 11.8f;
		
		attackState = PlayerState.IDLE;
		clickedAttack = false;
//		canAttack = true;
		
		dashInitSpeed = 0f;
		dashAclr = 1f;
		dashMaxSpeed = 16f;
		teleportFreeze = false;
		teleportFreezeTimer = 0; teleportFreezeTime = 15;
		
		slideSpeed = 8f; slideFriction = 0.2f; slideStopSpeed = 1f;
		slideHitBox = new Rect(32+7, 66, 33, 24);
		clickedDash = false;
		slideVel = 0;
		
//		wandUpForCling = isClinging = false;
		wandUpForCling = false;
		clingingHook = null;
		wandClingHitbox = new Rect(0, 0, Game.UNIT, Game.UNIT);
		
		theta = 0 * (float) Math.PI / 180;
		
		chargingStarSlice = false;
		starSliceChargeTimer = 0; starSliceChargeTime = 90;
		activeStarSlice = null;
		startedChargingParticle = false;
		
		// DEBUG
		ghostSpeed = 4;
	}
	
	public void tick()
	{
		input();
		
		manageState();
		
		handlePhysics();
		
		handleTimers();
		
		animate();
	}
	
	private boolean canWandSlash()
	{
//		if(isSliding() || isStarSlicing() ||
//				(chargingStarSlice && starSliceChargeTimer >= starSliceChargeTime))
//			return;
		
		return !(isWandSlashing() || isFrontKicking() || isStarSlicing()
				|| isDashing() || isTeleportDashing() || isSliding() || isSlideRolling());
	}
	private boolean isWandSlashing()
	{
		return attackState == PlayerState.ATTACKING;
	}
	private boolean isFrontKicking()
	{
		return attackState == PlayerState.FRONT_KICKING;
	}
	private boolean canSpinKick()
	{
		return mana >= 20 && canWandSlash(); // high energy move
	}
	private boolean isSpinKicking()
	{
		return attackState == PlayerState.SPIN_KICKING;
	}
	
	private boolean isClinging()
	{
		return jumpState == PlayerState.CLINGING;
	}
	
	private boolean canSlide()
	{
		return isGrounded() && !isWandSlashing()
				&& !isSliding() && !isSlideRolling()
				&& !isDashing() && !isTeleportDashing() && !isGroundBashing();
	}
	private boolean isSliding()
	{
		return walkState == PlayerState.SLIDING;
	}
	private boolean canSlideRoll()
	{
		return canSlide() && hasCombo(15);
	}
	private boolean isSlideRolling()
	{
		return walkState == PlayerState.DODGE_ROLLING;
	}
	
	private boolean canDash()
	{
		return !isDashing() && !isTeleportDashing() && !isGroundBashing() && !isClinging();
	}
	private boolean isDashing()
	{
		return walkState == PlayerState.DASHING;
	}
	private boolean canTeleportDash()
	{
		return canDash() && hasMana(teleportDashManaCost);
	}
	private boolean isTeleportDashing()
	{
		return walkState == PlayerState.TELEPORT_DASHING;
	}
	
	private boolean canGroundBash()
	{
		return !isGrounded();
	}
	private boolean isGroundBashing()
	{
		return jumpState == PlayerState.GROUND_BASHING;
	}
	
	private boolean canStarSlice()
	{
		return (mana >= 15);
	}
	public boolean isStarSlicing()
	{
		return attackState == PlayerState.STAR_SLICING;
	}
	
	private void manageComboMana()
	{
		if(combo > maxCombo)
		{
			combo = 0;
			mana += 5;
		}
		if(combo < 0)
		{
			mana -= 5;
		}
		
		if(mana < 0) mana = 0;
		if(mana > maxMana) mana = maxMana;
	}
	
	private boolean hasCombo(int comboCost)
	{
		return (int) (mana/5)*maxCombo + combo >= comboCost;
	}
	private void costCombo(int comboCost)
	{
		if(combo >= comboCost)
			combo -= comboCost;
		else if((int) (mana/5)*maxCombo + combo >= comboCost) // EVERY 5 MANA POINTS = FULL COMBO BAR
		{
			combo = maxCombo - (comboCost - combo);
			mana -= 5;
		}
		else
			System.out.println("NOT ENOUGH COMBO!!! FALSE COST CALL!!!");
	}
	private boolean hasMana(int manaCost)
	{
		return mana >= manaCost;
	}
	private void costMana(int manaCost)
	{
		if(mana > manaCost) mana -= manaCost;
		else System.out.println("NOT ENOUGH MANA!!! FALSE COST CALL!!!");
	}
	private void updateMovesQueue()
	{
		
	}
	
	private void updateDirectionOffsets()
	{
		// TODO: also include hitbox if new sprites are assymetrical
		
		// swing hurt box
		if(dir == -1)
		{ // was gonna make switch cases for each switch index to make it dynamic hitbox...
			// but eh it looks unnoticable
			slashHurtBox = new Rect(-32 + 1, 62, 88, 26);
			frontKickRect = new Rect(1, 61, 22, 32);
		}
		else if(dir == 1)
		{
			slashHurtBox = new Rect(-48+88, 62, 88, 26);
			frontKickRect = new Rect(96-22-1, 61, 22, 32);
		}
		
		// wand cling box
		int clingBoxXO = 0,clingBoxYO = 1;
		if(dir == -1)
			clingBoxXO = 6;
		else if(dir == 1)
			clingBoxXO = 2*Game.UNIT-6-17;
		wandClingHitbox = new Rect(clingBoxXO, clingBoxYO, 17, 9);
	}
	
	private void input()
	{
		holdingLeft = Game.keyInput.left.pressing;
		holdingRight = Game.keyInput.right.pressing;
		holdingUp = Game.keyInput.up.pressing;
		holdingDown = Game.keyInput.down.pressing;
		holdingInteract = Game.keyInput.cling.pressing;
		
		// walk
		
		if(!isDashing() && !isTeleportDashing() && !isSliding() && !isSlideRolling() && !isClinging())
		{
			walkState = PlayerState.IDLE;
			
			if(Game.keyInput.left.pressing && Game.keyInput.right.pressing) // pressing both
				walkState = PlayerState.IDLE;
			else if(Game.keyInput.right.pressing)
			{
				walkState = PlayerState.SPRINTING;
				walkDir = +1;
				
				if(attackState != PlayerState.ATTACKING
						&& attackState != PlayerState.STAR_SLICING)
					dir = +1;
			}
			else if(Game.keyInput.left.pressing)
			{
				walkState = PlayerState.SPRINTING;
				walkDir = -1;
				
				if(attackState != PlayerState.ATTACKING
						&& attackState != PlayerState.STAR_SLICING)
					dir = -1;
			}
		}
		
		
		// jump
		
		clickedJump = Game.keyInput.jump.clicked;
		
		holdingJump = Game.keyInput.jump.pressing;
		
		// attack
		
		clickedAttack = Game.keyInput.attack.clicked;
		
		// cling
		
		wandUpForCling = holdingInteract && !isGrounded();
		
		// sliding, ground bashing & dashing/teleport dashing
		
		clickedSlide = Game.keyInput.ground.clicked && isGrounded();
		
		clickedGroundBash = Game.keyInput.ground.clicked && !isGrounded();
		
		clickedDash = Game.keyInput.dash.clicked;
		if(clickedDash && !isDashing()) // dash direction deciding
		{
			if(holdingLeft || holdingRight) xDashDir = dir;
			if(holdingUp) yDashDir = -1;
			else if(holdingDown)
			{
//				yDashDir = +1;
			}
			else
			{
				yDashDir = 0;
				xDashDir = dir;
			}
		}
		
		// star slice
		
		if(Game.keyInput.spell.pressing
				&& (!isSliding() && !isWandSlashing()))
			chargingStarSlice = true;
		else
			chargingStarSlice = false;
		
		
		// spell casting. TODO: remove this
//		clickedSpellCast = Game.keyInput.spell.clicked;
	}
	private void manageState()
	{
		updateDirectionOffsets();
		
		// jumping
		if(!isClinging() && !isGroundBashing())
		{
			if((clickedJump && isGrounded()) || (yvel < 0))
				jumpState = PlayerState.JUMPING;
			else if(yvel >= 0)
				jumpState = PlayerState.FALLING;
			
			if(isGrounded() && !clickedJump)
				jumpState = PlayerState.FALLING;
		}
		
		// star slice
		  // charging
		if(chargingStarSlice)
		{
			starSliceChargeTimer++;
			
			if(!startedChargingParticle)
			{
				new StarSliceChargingParticle(this);
				startedChargingParticle = true;
			}
		}
		if(!chargingStarSlice)
		{
			if(starSliceChargeTimer >= starSliceChargeTime)
			{
				attackState = PlayerState.STAR_SLICING;
				new StarSlice(this); // initiate star slice
				
				new StarSliceLineTrailParticle(this); // starslice white trail
				new StarReleaseParticle(this); // player particle (might delete later)
			}
			starSliceChargeTimer = 0;
			startedChargingParticle = false;
		}
		  // end
		if(attackState == PlayerState.STAR_SLICING && activeStarSlice == null)
		{
			attackState = PlayerState.IDLE;
//			starSlicing = false;
		}
		
		
		// wand slash attack
		
		if(clickedAttack && holdingDown && canWandSlash()) // TODO: for now, if u can wand slash, u can kick
		{
//			if(isSliding() || isStarSlicing() ||
//					(chargingStarSlice && starSliceChargeTimer >= starSliceChargeTime))
//				return;
			
			attackState = PlayerState.FRONT_KICKING;
//			canAttack = false;
			
		}
		
		else if(clickedAttack && canWandSlash())
		{
			// dont attack if casting
//			if(isSliding() || isStarSlicing() ||
//					(chargingStarSlice && starSliceChargeTimer >= starSliceChargeTime))
//				return;
			
			
//			if(manaCount < maxManaCount) manaCount++; // temporary way to increade mana by just hitting oof
			
			attackState = PlayerState.ATTACKING;
//			canAttack = false;
		}
		
		if(attackState == PlayerState.ATTACKING)
		{
			if(anSlash1.ended)
			{
				// end attack when animation ends
				attackState = PlayerState.IDLE;
//				canAttack = true;
				
				anSlash1.reset();
				anSlashParticle.reset();
			}
		}
		if(attackState == PlayerState.FRONT_KICKING)
		{
			if(anFrontKick.ended)
			{
				attackState = PlayerState.IDLE;
//				canAttack = true;
				
				anFrontKick.reset();
			}
		}
		
//		isAttacking = (attackState == PlayerState.ATTACKING);
		
		// clinging & swinging
		if(jumpState == PlayerState.CLINGING)
		{
			// swinging controling
			
			float swingTorque = 0.0015f; // 0.00075f
			float angGrav = 0.001f, angRes = 0.0002f; // angular gravity 0.0001f & angular air resistance 0.0001f
			
			// input
			angAcc = 0;
			
			if(holdingRight) angAcc = swingTorque * (float) Math.signum(Math.cos(theta)); // dont keep adding when held tho, add for only first click
			else if(holdingLeft) angAcc = -swingTorque * (float) Math.signum(Math.cos(theta));
			
			// swing (angAcc manage)
			angAcc += -angGrav * (float) Math.sin(theta) -
					(angRes * (float) Math.signum(angVel));
			
			if(Math.abs(angVel) < 0.0001f) angVel = 0;
			if(Math.abs(theta) < 0.0001f) theta = 0;
			
			// angVel & angle change
			angVel += angAcc;
			float angVelCap = 0.1f;
			if(angVel > angVelCap) angVel = angVelCap;
			if(angVel < -angVelCap) angVel = -angVelCap;
			
			theta += angVel;
			if(theta > Math.PI) theta = (float) (-Math.PI+theta%Math.PI); // did this to keep theta
			if(theta < -Math.PI) theta = (float) (Math.PI - theta%Math.PI); // btwn -pi to +pi
			
			
			// ending clinging
			if(clickedJump) // jump from clinging TODO: jump off with velocity of spinning
			{
				jumpState = PlayerState.JUMPING;
				yvel = -jumpVel;
//				isClinging = false;
				clingingHook = null;
				
//				yvel = angVel * (float) Math.sin(theta);
				angVel = theta = 0;
			}
			if(attackState == PlayerState.ATTACKING)
			{
				jumpState = PlayerState.FALLING;
				yvel = 0;
				angVel = theta = 0;
//				isClinging = false;
				clingingHook = null;
			}
		}
		
		// sliding & slide dodge rolling
//		if(holdingDown && clickedDash && isGrounded() && canSlide()) // (old controls)
		
		if(clickedSlide && canSlide())
		{
//			if(isSliding() || isWandSlashing())
//				return;
			
			if(canSlideRoll())
			{
				walkState = PlayerState.DODGE_ROLLING; //  PRIORITY TO SLIDE DODGE ROLL
				costCombo(15);
			}
			else if(canSlide())
				walkState = PlayerState.SLIDING;
			
			slideVel = slideSpeed;
		}
		// ground bashing
//		else if(holdingDown && clickedDash && canGroundBash()) // (old controls)
		
		else if(clickedGroundBash && canGroundBash())
		{
			jumpState = PlayerState.GROUND_BASHING;
			
			bashed = false;
			
			float bashVel0 = -8f; // a little rise to show build up
			groundBashVel = bashVel0;
		}
		// teleport dashing
		else if(chargingStarSlice && clickedDash && canTeleportDash())
		{
			if(isDashing() || isTeleportDashing() || isSliding() || isWandSlashing())
				return;
			
			walkState = PlayerState.TELEPORT_DASHING;
			teleportFreeze = true;
			
			costMana(teleportDashManaCost);
			
			xDashVel = dashInitSpeed;
		}
		// dashing
		else if(clickedDash && canDash())
		{
			if(isDashing() || isTeleportDashing() || isSliding() || isWandSlashing())
				return;
			
			walkState = PlayerState.DASHING;
			
			
			xDashVel = dashInitSpeed;
		}
		
		manageComboMana();
	}
	private void handlePhysics()
	{
		// walking & sprinting
		if(!isSliding() && !isDashing() && !isFrontKicking())
		{
			if(walkState == PlayerState.SPRINTING)
				sprintVel = walkDir * sprintSpeed;
			else if(walkState == PlayerState.IDLE || isWandSlashing())
				sprintVel = 0;
			
			if(!isStarSlicing()) // move only if
			{
				if(!GameState.debugGhost)
					xMove = sprintVel; // dont do xmove like this if in ghost mode
			}
		}
		
		
		// jumping & falling
		fall();
		
		if(clickedJump && isGrounded())
		{
			if(isSliding()) return;
			
			yvel = -jumpVel;
		}
		
		if(jumpState == PlayerState.JUMPING && !holdingJump) // quit rising if released jump halfway
			yvel = 0;
		
		if(isDashing() || isTeleportDashing() || isGroundBashing() || isStarSlicing() || isClinging()) // freeze in air if
			yvel = 0;
		
		if(!GameState.debugGhost)
			yMove = yvel;
		if(GameState.debugGhost)
		{
			if(holdingLeft) xMove = -ghostSpeed;
			if(holdingRight) xMove = ghostSpeed;
			if(holdingUp) yMove = -ghostSpeed;
			if(holdingDown) yMove = ghostSpeed;
		}
		
		
		// ATTACKS
		
		if(isWandSlashing() && anSlashParticle.getIndex() >= 2)
		{
			for(Entity e : Room.currentRoom.entities)
			{
				if(!e.equals(this) &&
						e.hitbox.intersectsWith(slashHurtBox, e.getX(), e.getY(), getX(), getY()))
				{
					int dmg = 1 + (int) (Math.random() * 4);
					
					float kb = 2 + (float) (Math.random()*2);
					
					e.knock(kb * dir, 0);
					e.hurt(dmg);
					
					combo += 2;
					
					new DamageDisplayParticle(e, dmg);
				}
			}
		}
		
		if(attackState == PlayerState.FRONT_KICKING && anFrontKick.getIndex() > 0)
		{ // low range high kb and dmg
			// idea: when an enemy is kicked, while under kb it also does small dmg to other enemies that it hits
			for(Entity e : Room.currentRoom.entities)
			{
				if(!e.equals(this) &&
						e.hitbox.intersectsWith(frontKickRect, e.getX(), e.getY(), getX(), getY()))
				{
					int dmg = 1 + (int) (Math.random() * 2);
					float kb = 4 + (float) (Math.random()*2);
					
					e.knock(kb * dir, 0);
					e.hurt(dmg);
					
					combo++;
					
					new DamageDisplayParticle(e, dmg);
				}
			}
		}
		
		
		// ground bashing
		if(isGroundBashing())
		{
			float bashAcc = 0.6f;
			float maxBashVel = 16f;
			
			groundBashVel += bashAcc;
			groundBashVel = Math.min(groundBashVel, maxBashVel);
			
			yMove = groundBashVel;
			
			if(isGrounded())
			{
				if(!bashed)
				{
					GameState.getCamera().initiateScreenShake(30, 0, 2);
				}
				bashed = true;
			}
		}
		
		// dashing/teleport dashing
		if(isDashing())
		{
			xDashVel += dashAclr;
			
			if(xDashVel >= dashMaxSpeed)
			{ // end dash
				xDashVel = 0;
				xDashDir = yDashDir = 0;
				walkState = PlayerState.IDLE;
			}
			
			xMove = xDashVel * xDashDir;
			yMove = xDashVel * yDashDir; // TODO: temp using xDashVel... make yDashVel different
		}
		if(isTeleportDashing())
		{
			if(teleportFreeze)
			{
				teleportFreezeTimer++;
				if(teleportFreezeTimer > teleportFreezeTime)
				{ // after freezing done
					new TeleportParticle(getX() - Game.UNIT, getY() - Game.UNIT);
					
					teleportFreeze = false;
					teleportFreezeTimer = 0;
				}
			}
			else
			{
				xDashVel += dashAclr;
				isInvincible = true; // i-frames for teleport
				
				if(xDashVel >= dashMaxSpeed)
				{ // end dash
					xDashVel = 0;
					xDashDir = yDashDir = 0;
					walkState = PlayerState.IDLE;
					isInvincible = false;
					
					new TeleportParticle(getX() - Game.UNIT, getY() - Game.UNIT);
				}
			}
			
			xMove = xDashVel * xDashDir;
			yMove = xDashVel * yDashDir; // TODO: temp using xDashVel... make yDashVel different
		}
		
		// sliding 
		if(isSliding() || isSlideRolling())
		{
			hitbox = slideHitBox; // slide hitbox
			slideVel -= slideFriction;
			
			if(slideVel < slideStopSpeed)
			{ // end sliding
				hitbox = defaultHitbox; // back to default
				walkState = PlayerState.IDLE;
				
				anDodgeRoll.reset();
				
//				isSliding = false;
			}
			
			xMove = slideVel * dir;
		}
		
		// clinging & swining
		if(jumpState == PlayerState.CLINGING)
		{
			x = clingingHook.getX() + clingingHook.hookPlayerX;
			y = clingingHook.getY() + clingingHook.hookPlayerY;
			xMove = yMove = 0;
		}
		
		// star slice
		if(activeStarSlice != null)
			activeStarSlice.tick();
		
		// general
		
		move();
	}
	
	private void handleTimers()
	{
//		if(isCasting)
//		{
//			spellCastTimer++;
//			
//			if(spellCastTimer > spellCastStunTime)
//			{
//				isCasting = false;
//				spellCasted = false;
//				
//				attackState = PlayerState.IDLE;
//				jumpState = walkState = PlayerState.IDLE;
//				
//				spellCastTimer = 0;
//			}
//		}
	
		tickInvinceTimer();
	}
	
	public void hurtContactDamage(Entity enemy, Rect hurtbox, int dmg, float kbx, float kby)
	{
		if(hurtbox.intersectsWith(hitbox, enemy.getX(), enemy.getY(), getX(), getY()))
		{
			int knockXdir = 0;
			if(getX() + cx > enemy.getX() + enemy.cx) knockXdir = 1;
			if(getX() + cx < enemy.getX() + enemy.cx) knockXdir = -1;
			
			knock(kbx * knockXdir, kby);
			hurt(dmg);
		}
	}
	public void hurtContactDamage(Entity enemy, Rect hurtbox, int dmg)
	{
		hurtContactDamage(enemy, hurtbox, dmg, 2.5f, -0.5f);
	}
	
	private void animate()
	{
		if(walkState == PlayerState.SPRINTING)
		{
			sprite = anNewSprint.getFrame();
			anNewSprint.tick();
		}
		
		else
		{
			anNewSprint.reset();
			sprite = spNewIdle;
		}
		
		if(wandUpForCling || isClinging())
		{
			sprite = spCling;
			
			int hookX;
			if(dir == -1) hookX = 19;
			else hookX = 64-19;
			sprite.rotateTo(-theta, hookX, 9); // theta is in radian
		}
		
		if(!isGrounded())
		{
			shouldLandSquish = true;
			
			if(wandUpForCling || jumpState == PlayerState.CLINGING)
				sprite = spCling;
			else if(jumpState == PlayerState.JUMPING)
			{
//				sprite = spJump;
				sprite = anJump.getFrame();
				anJump.tick();
				
				airTimed = false;
			}
			else if(jumpState == PlayerState.FALLING)
			{
//				sprite = spFall;
				if(!airTimed)
				{
					if(anAirTime.ended)
					{
						airTimed = true;
						anAirTime.reset();
						
						sprite = anFall.getFrame();
						anFall.tick();
					}
					else
					{
						sprite = anAirTime.getFrame();
						anAirTime.tick();
					}
				}
				else
				{
					sprite = anFall.getFrame();
					anFall.tick();
				}
			}
			else
			{
				anJump.reset();
				anFall.reset();	
			}
		}
		else // when grounded
		{
			if(shouldLandSquish)
				landSquishing = true;
		}
		
		if(landSquishing)
		{
			sprite = anLandSquish.getFrame();
			anLandSquish.tick();
			
			if(anLandSquish.ended)
			{
				shouldLandSquish = false;
				landSquishing = false;
				anLandSquish.reset();
			}
		}
		
		if(isFrontKicking())
		{
			sprite = anFrontKick.getFrame();
			anFrontKick.tick();
		}
		if(isWandSlashing())
		{
//			sprite = anAttack.getFrame();
			sprite = anSlash1.getFrame();
			anSlash1.tick();
			anSlashParticle.tick(); // slash particle
			anSlashParticle.getFrame().updateXDir(dir);
		}
		
		if(isDashing())
		{
			sprite = spWand; // TODO: temp
		}
		if(isTeleportDashing())
		{
			if(teleportFreeze)
				sprite = spWand;
			else// TODO: teleport animation (disappears during dash)
				sprite = new Sprite(new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB)); // empty image
		}
		if(isSliding())
		{
			sprite = anSlide.getFrame();
			anSlide.tick();
		}
		if(isSlideRolling())
		{
			sprite = anDodgeRoll.getFrame();
			anDodgeRoll.tick();
			if(anDodgeRoll.ended)
			{
				sprite = anSlide.getFrame();
				anSlide.tick();
			}
		}
		
		if(isGroundBashing()) // TODO: prolly shud be handled differently soon
		{
			if(!anGroundAir.ended && !isGrounded())
			{
				sprite = anGroundAir.getFrame();
				anGroundAir.tick();
			}
			else
			{
				if(!isGrounded()) // TODO: move ts to handle physics bruh
				{
					sprite = anGroundFall.getFrame();
					anGroundFall.tick();
				}
				else
				{
					sprite = anGroundBash.getFrame();
					anGroundBash.tick();
					
					if(anGroundBash.ended)
					{
						anGroundAir.reset();
						anGroundFall.reset();
						anGroundBash.reset();
						
						jumpState = PlayerState.IDLE;
					}
				}
			}
		}
		
		sprite.updateXDir(dir);
	}
	
	public void render(Graphics g)
	{
		if(activeStarSlice != null)
		{
			activeStarSlice.renderPlayerEffect(g); // happens behind player
		}
		
		
		sprite.draw(g, x, y);
		
		if(attackState == PlayerState.ATTACKING && !anSlashParticle.ended) // slash
		{
			if(dir == -1) anSlashParticle.getFrame().draw(g, getX()-32, getY());
			if(dir == +1) anSlashParticle.getFrame().draw(g, getX(), getY());
		}
		
		if(GameState.showHitbox && starSliceChargeTimer > 0)
		{
			g.setColor(Color.GRAY);
			Rect.drawFilledRectangle(g, getX()+cx+Game.UNIT, getY()+cy-Game.UNIT,
					8, 20);
			g.setColor(Color.ORANGE);
			if(starSliceChargeTimer >= starSliceChargeTime) g.setColor(new Color(255, 100, 0));
			int part = (int) (((float) starSliceChargeTimer/ (float) starSliceChargeTime) * 20);
			Rect.drawFilledRectangle(g, getX()+cx+Game.UNIT, getY()+cy-Game.UNIT+20-part,
					8, part);
		}
		
		// TODO: bring this back here instead of on UI
//		if(activeStarSlice != null)
//		{
//			activeStarSlice.renderSlice(g);
//		}
		
		
		// debug
		if(GameState.showHitbox)
		{
			if(attackState == PlayerState.ATTACKING && anSlashParticle.getIndex() >= 2 && !anSlashParticle.ended) {
				g.setColor(Color.red);
				slashHurtBox.show(g, x, y);
			}
			if(attackState == PlayerState.FRONT_KICKING) {
				g.setColor(Color.red);
				frontKickRect.show(g, x, y);
			}
			
			if(wandUpForCling) {
				g.setColor(new Color(255, 50, 50));
				wandClingHitbox.show(g, x, y);
			}
				
			if(isClinging())
			{
				int x0 = (int) (x + clingX0 - GameState.getCamera().camX);
				int y0 = (int) (y + clingY0 - GameState.getCamera().camY);
				if(dir == 1)
					x0 = (int) (x + Game.UNIT*2-clingX0 - GameState.getCamera().camX);
					
				g.setColor(Color.GREEN);
				for(int i = 0; i < 4; i++) // for thickness (OPTIONAL LOL IM THE GOAT)
					for(int j = 0; j < 4; j++)
						g.drawLine((x0+i), (y0+j),
								(int) ((x0+i) + ( 48 * Math.sin(theta)) ),
								(int) ( (y0+j) + (48 * Math.cos(theta)) ));
						
//				g.drawLine(x0 * Game.SCALE, y0 * Game.SCALE,
//						(int) (x0 + ( 48 * Math.sin(theta)) ) * Game.SCALE,
//						(int) ( y0 + (48 * Math.cos(theta)) ) * Game.SCALE);

			}
		}
	}
	
	public void drawInterface(Graphics g)
	{
		g.setColor(new Color(218, 224, 234));
		g.fillRect(5, 10, 52, 49);
		g.fillRect(48, 43, 85, 13);
		
		// combo bar
		g.setColor(new Color(255, 0, 77));
		g.fillRect(48, 43, (int) ((float) combo/maxCombo * 85), 13);
		
		// mana bar
		g.setColor(new Color(255, 204, 36));
		g.fillRect(5, 10, 52, (int) ((float) mana/maxMana * 49));
		
		manaComboBars.drawOnScreen(g, 0, 0);
		
		g.setFont(new Font("Papyrus", Font.BOLD, 28));
		g.setColor(Color.RED);
		Text.drawTextOnScreen(g, ""+mana, Game.UNIT/2 -1, Game.UNIT*8/5 -1);
		g.setColor(Color.BLUE);
		Text.drawTextOnScreen(g, ""+mana, Game.UNIT/2, Game.UNIT*8/5);
		
		g.setColor(Color.RED);
		Text.drawTextOnScreen(g, ""+combo, Game.UNIT*10/3 -1, Game.UNIT*2 -1);
		g.setColor(Color.BLUE);
		Text.drawTextOnScreen(g, ""+combo, Game.UNIT*10/3, Game.UNIT*2);
		
		
		
		// health hats
		for(int i = 0; i < maxHealth; i++) {
			int dy = i%2==1 ? 4 : 0; // to create zig-zag look
			emptyHealth.drawOnScreen(g, (i+2) * Game.UNIT / 2, Game.UNIT * 1/4+ dy);
		}
		for(int i = 0; i < health; i++) {
			int dy = i%2==1 ? 4 : 0; // to create zig-zag look
			healthIcon.drawOnScreen(g, (i+2) * Game.UNIT / 2, Game.UNIT * 1/4 + dy);
		}
		
		if(activeStarSlice != null)
			activeStarSlice.renderSlice(g);
		// TODO: did this here so thestar sprite somehow draws over the white trail line particles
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