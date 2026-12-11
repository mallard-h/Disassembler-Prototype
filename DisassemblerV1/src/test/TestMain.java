package test;

import data.*;
import utilities.*;

import java.io.*;
public class TestMain {

	public static Debug debug;
	private static int debugLevel = 0;
	
	public static void main(String[] args) {
		
		if(args.length != 0) {debugLevel = Integer.parseInt(args[0]);} //Must input debug level through Run-> Run Configurations-> Program arguments
		//1 = sanity check | 2 = something is probably wrong | 3 = very detailed outputs / god help me
		debug = new Debug(debugLevel);
		
		File f = new File("samples/autostart-helper.exe");
		try {
			RandomAccessFile PE = new RandomAccessFile(f, "r");
			
			Disassemble test = new Disassemble(PE, 0x600);
			
			
		} 
		
		
		catch (FileNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
	}
	
	public static Debug getDebug() {
		return debug;
	}
}
