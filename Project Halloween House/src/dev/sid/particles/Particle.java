package dev.sid.particles;

import java.awt.Graphics;
import java.util.ArrayList;

public abstract class Particle
{
	public static ArrayList<Particle> particles = new ArrayList<Particle>(); // empties when room is changed
	
	protected int x, y; // reference point for any particle effect
	public boolean ended;
	
	public boolean overEntities;
	
	public Particle(int x, int y)
	{
		this.x = x;
		this.y = y;
		
		ended = false;
		
		particles.add(this);
		
		overEntities = true;
	}
	
	public abstract void tick();
	public abstract void render(Graphics g);
	
	
	// General
	
	public static void tickParticles()
	{
		for(int i = particles.size() - 1; i >= 0; i--)
			if(particles.get(i).ended)
				particles.remove(i);
		
		for(Particle p : particles)
			p.tick();
	}
	
	public static void renderParticlesUnder(Graphics g)
	{
		for(Particle p : particles)
			if(!p.overEntities)
				p.render(g);
	}
	public static void renderParticlesOver(Graphics g)
	{
		for(Particle p : particles)
			if(p.overEntities)
				p.render(g);
	}
}