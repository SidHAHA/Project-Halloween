package dev.sid.entities;

import dev.sid.gfx.Rect;

public interface Enemy
{
	public boolean damageOnContact();
	public Rect getHurtbox();
	
	// TODO: contact dmg
	// TODO: kb
	
	// TODO: whether to load if far away or not
}
