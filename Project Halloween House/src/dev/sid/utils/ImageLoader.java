package dev.sid.utils;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

import javax.imageio.ImageIO;

public class ImageLoader
{
	public static BufferedImage loadImage(String path)
	{
		try {
			return ImageIO.read(new FileInputStream(path));
		} catch(IOException e) {
			e.printStackTrace();
			System.out.println("Failed to load \'" + path + "\' image");
			// no exit, jus go without it
			return null;
		}
	}
	
	public static void saveImage(BufferedImage img, String path)
	{
		File outputfile = new File(path);
		try {
			ImageIO.write(img, "png", outputfile);
		} catch (IOException e) {
			System.out.println("Error in path");
			e.printStackTrace();
		}
	}
}