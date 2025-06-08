package dev.sid.utils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

public class TextFile
{
	public static void createFile(String path)
	{
		try {
			new File(path);
		} catch(Exception e)
		{
			System.out.println("error in making da file????");
			e.printStackTrace();
		}
	}
	
	public static String readFile(String path)
	{
		String content = "";
		
		try {
			BufferedReader br = new BufferedReader(new FileReader(path));
			String line;
			while((line = br.readLine()) != null)
				content += line + "\n";
			br.close();
		} catch(Exception e)
		{
			e.printStackTrace();
			System.out.println("Error reading........");
			return "";
		}
		return content;
	}
	
	public static void writeFile(String path, String fileContent)
	{
		try {
			FileWriter writer = new FileWriter(path);
			writer.write(fileContent);
			writer.close();
		} catch(Exception e)
		{
			e.printStackTrace();
			System.out.println("error writing...........");
		}
	}
}