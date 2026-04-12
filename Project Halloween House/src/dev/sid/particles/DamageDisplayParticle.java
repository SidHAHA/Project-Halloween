package dev.sid.particles;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;

import dev.sid.entities.Entity;
import dev.sid.gfx.Text;
import dev.sid.launcher.Game;
import dev.sid.states.GameState;

public class DamageDisplayParticle extends Particle
{ // particle that shows amount of damage on enemies when attacked
	private String text;
//	private Color color;
	
	private int dmg;
	
	private float gravity, vx, vy;
	
	public DamageDisplayParticle(Entity entity, int dmg)
	{
		super(entity.getX(), entity.getY());
		
		this.dmg = dmg;
//		this.color = new Color(255, 50, 50);
		text = "" + dmg;
		
		x = entity.getX();
		y = entity.getY();
		
		vx = -4 + (float) (Math.random() * 8);
		vy = -4 - (float) (Math.random() * 4);
		gravity = 0.5f;
	}

	@Override
	public void tick()
	{
		vy += gravity;
		
		x += vx;
		y += vy;
		
		if(y - GameState.getCamera().camY > Game.WIDTH * Game.UNIT) ended = true;
	}

	@Override
	public void render(Graphics g)
	{
		g.setFont(new Font("Papyrus", Font.BOLD, textSize()));
		g.setColor(Color.BLACK);
		Text.drawText(g, text, x-1, y-1);
		Text.drawText(g, text, x+1, y+1);
		g.setColor(textColor());
		Text.drawText(g, text, x, y);
	}
	
	private Color textColor()
	{
		if(dmg >= 4) return new Color(255, 0, 0);
		else return new Color(250, 100, 0);
	}
	private int textSize()
	{
		if(dmg >= 4) return 48;
		else return 28;
	}
}