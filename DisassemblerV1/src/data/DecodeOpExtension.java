package data;

import java.util.*;

/**
 * Responsible for decoding any opcode extensions belonging to a particular group 
 */
public class DecodeOpExtension {
	public final static String[] GROUPCODES = {"GROUP_1", "GROUP_1A","GROUP_2", "GROUP_3", "GROUP_4", "GROUP_5"};
	
	/**
	 * 
	 * @param groupNumber
	 * @param modrm
	 * @return
	 */
	public static String decodeGroupNumber(String groupNumber, ModRM modrm) {
		int regBits = modrm.getRegBits();
		switch(groupNumber)
		{
		case "GROUP_1":
			return decodeGroup1(regBits);
			
		case "GROUP_1A":
			return null;
		
		case "GROUP_2":
			return null;
		case "GROUP_3":
			return null;
		
		case "GROUP_4":
			return null;
			
		case "GROUP_5": //Group 5 has different operands depending on the R/M bit values because Intel
			return decodeGroup5(regBits);
			
		default:
			return null;
		}
		
	}


	private static String decodeGroup1(int regBits) {
		switch(regBits)
		{
		case 0:
			return "ADD";
		case 1:
			return "OR";
		case 2:
			return "ADC";
		case 3:
			return "SBB";
		case 4:
			return "AND";
		case 5:
			return "SUB";
		case 6:
			return "XOR";
		case 7:
			return "CMP";
		default:
			return null;
		
		}
		
	}
	
	private static String decodeGroup1A(int regBits) { // instruction hex: 8F
		switch(regBits) 
		{
		case 0:
			return "POP"; //1A can only be POP, but keep this in case Intel adds more
		default:
			return null;
		}
	}
	
	private static String decodeGroup2(int regBits) {
		switch(regBits)
		{
		case 0:
			return "ROL";
		case 1:
			return "ROR";
		case 2:
			return "RCL";
		case 3:
			return "RCR";
		case 4:
			return "SHL";
		case 5:
			return "SHR"; //There is no extension for reg = 6
		case 7:
			return "SAR";
		default:
			return null;
		}
	}
	
	private static String decodeGroup3(int regBits) {
		switch(regBits)
		{
		case 0:
			return "TEST";
		case 2: //Skips reg = 1, because Intel.
			return "NOT";
		case 3:
			return "NEG";
		case 4:
			return "MUL";
		case 5:
			return "IMUL";
		case 6:
			return "DIV";
		case 7:
			return "IDIV";
		default: //There is no extension for reg = 7
			return null;
		}
	}
	
	private static String decodeGroup4(int regBits) {
		switch(regBits) 
		{
		case 0:
			return "INC";
		case 1:
			return "DEC";
		default:
			return null;
		}
	}
	
	
	private static String decodeGroup5(int regBits) {
		switch(regBits)
		{
		case 0:
			return "INC";
		case 1:
			return "DEC";
		case 2:
			return "CALL";
		case 3:
			return "CALL";
		case 4:
			return "JMP";
		case 5:
			return "JMP";
		case 6:
			return "PUSH";
		default: //There is no extension for reg = 7
			return null;
		}
	}

}
