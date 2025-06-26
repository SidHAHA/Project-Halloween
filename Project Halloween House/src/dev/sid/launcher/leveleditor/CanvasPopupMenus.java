package dev.sid.launcher.leveleditor;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;

public class CanvasPopupMenus implements ActionListener
{
	// Camera Mode
	private static JPopupMenu camCanvasMenu = new JPopupMenu();
	private static JMenuItem addBound = new JMenuItem("Add Bound"), 
							editBound = new JMenuItem("Edit Bound"), 
							removeBound = new JMenuItem("Remove Bound");
	
	public void initMenus()
	{
		addBound.addActionListener(this);
		editBound.addActionListener(this);
		removeBound.addActionListener(this);
		camCanvasMenu.add(addBound);
		camCanvasMenu.add(editBound);
		camCanvasMenu.add(removeBound);
	}
	
	public static JPopupMenu getMenu()
	{
		// return the menu upon right clicking dependign on the mode of canvas
		
		if(CanvasArea.canvasMode == CanvasArea.Mode.CAMERA)
			return camCanvasMenu;
		else return null;
	}
	
	public void actionPerformed(ActionEvent e)
	{
		if(e.getSource() == addBound) CanvasArea.addCamBounds();
		if(e.getSource() == removeBound) CanvasArea.removeCamBounds();
	}
}