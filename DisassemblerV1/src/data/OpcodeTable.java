package data;

import java.io.*;
import java.util.*;

/**
 * This class is responsible for storing and representing a table of all possible opcodes given their proper operands.
 * <p>All ByteOpcode objects get instantiated here and then stored into their corresponding table depending on byte size. Currently, only 1-byte opcodes are being handled</p>
 * <p>This is also where all Operands get parsed from the "registers-enum.txt" file and given to the ByteOpcode class</p>
 */
public class OpcodeTable {

	private ByteOpcode[] byteOpcodeTable = new ByteOpcode[256]; //Size of 256 allows opcodes to be stored at their corresponding hexcode within the array
	private static final Map<String, Operand> OPERANDS = new HashMap<>();

	static { // Creating a map lookup table to store OperandData values
	    for (OperandData.OperandSource o : OperandData.OperandSource.values())
	        OPERANDS.put(o.name(), o);

	    for (OperandData.OperandSize o : OperandData.OperandSize.values())
	        OPERANDS.put(o.name(), o);

	    for (OperandData.Registers o : OperandData.Registers.values())
	        OPERANDS.put(o.name(), o);
	}
	/**
	 * On instantiation, loads the .txt file from the /res folder and loads all of the opcodes with their corresponding hexcode into an array.
	 * <p>The text file must be updated in order to include more instructions. The current focus is on basic 64 bit instructions, and single byte opcodes</p>
	 * <p>Not all operands are followed up by operand codes, some are followed up by REX prefixes</p>
	 */
	public OpcodeTable() {
		
		InputStream input = getClass()
	            .getClassLoader()
	            .getResourceAsStream("registers-enum.txt");
		
		Scanner file = new Scanner(input);
		
		while(file.hasNextLine())
		{
			String line = file.nextLine();
			String[] data = line.split(",");
			
			int hexCode = Integer.decode(data[0]);
			
			String instruction = data[1];
			
			Operand[] operands = new Operand[data.length - 2]; // Create new array with length of everything after instruction name

            for (int i = 2; i < data.length; i++) { // Loop through everything after instruction name and store in array
                operands[i - 2] = parseOperand(data[i]);
            }
            
            byteOpcodeTable[hexCode] = new ByteOpcode (
            		hexCode, instruction, operands);
            		
		}
		file.close();
	}
	
	/**
	 * 
	 * @return The table of opcodes loaded from registers-enum.txt
	 */
	public ByteOpcode[] getTable() {
		return byteOpcodeTable;
		
	}
	
	/**
	 * Helper method for parsing operands read from text file and determining which type they are.
	 * @param text
	 * @return Operand given its enum type
	 */
	private Operand parseOperand(String text) {

	    text = text.trim();

	    Operand operand = OPERANDS.get(text); // This is why I made the map instead of converting to operand from string

	    if (operand == null)
	        throw new IllegalArgumentException("Unknown Operand: " + text);

	    return operand;
		} 
	}

