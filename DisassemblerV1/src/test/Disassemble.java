package test;

//Dependencies
import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;

//Packages
import data.*;
import utilities.*
;
public class Disassemble {
	private RandomAccessFile PE;
	private OpcodeTable opcodeTable = new OpcodeTable();
	private ByteOpcode[] allOpcodes = opcodeTable.getTable();
	private ArrayList<Prefix> legacyPrefixes = new ArrayList<>();
	private int[] prefixCodes = {0xF0, 0xF2, 0x2E, 0x36, 0x3E, 0x26, 0x64, 0x65, 0x3E, 0x66, 0x67};
	
	//Tentative values
	private Operand[] operandTable;
	private ModRM modrm;
	private SIB sib;
	
	//Debug "mode"
	private Debug debug = TestMain.getDebug();
	
	//All these are used to build the instruction post-parse
	private DecodeOperand decodedValue;
	private String operation;
	private String destRegister;
	private String srcRegister;
	private String sibAddress;
	
	private HashMap<Operand, String> instructionBuilder = new HashMap<Operand, String>();
	ArrayList<String> instruction = new ArrayList<String>();
	
	private int displacement = 0;
	
	REX rex = null;;
	
	public Disassemble(RandomAccessFile PE, int textOffset) {
		try {
			
			this.PE = PE;
			
			PE.seek(textOffset);
			
			long start, stop;
			
			for(int i = 0; i<50; i++)
			{
				start = System.currentTimeMillis();
				parsePrefix();
				
				parseREX();
				
				parseOpcode();
				
				buildInstruction(instruction);
				
				instruction.clear(); //Reset instruction list
				fullReset(); // Java, cleanup for me plz
				stop = System.currentTimeMillis();
				debug.output(3, "Time to parse instruction: " + (stop-start));
			}

		} //end of try block
		
		catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
			
	}
	
	/**
	 * Resets all tentative values to null, to make sure nothing explodes
	 * <p>These would all be dangling pointers if Java wasn't a real homie #thankyouJava</p>
	 */
	private void fullReset() {
		operandTable = null;
		sib = null;
	}
	
	private void parseSIB(ModRM modByte) {
		try {
			sib = new SIB(PE.readByte());
			debug.output(1, "In parseSIB");
			
			int displacement = modByte.getModDisplacement();
			
			sibAddress = sib.getFullSIBAddress();
			
			instructionBuilder.put(sib, sibAddress);
		} 
		
		catch (IOException e) {
			e.printStackTrace();
		}
		
	}


	private void parseOpcode() { 
		try {
			long startPointer = PE.getFilePointer();
			
			int hexCode = PE.read();
			debug.output(1, String.format("INSTRUCTION--------0x%02X--------", hexCode));
			
			ByteOpcode fullOpcode = allOpcodes[hexCode];
			
			this.operation = fullOpcode.getInstructionName().strip();
			
			this.operandTable = fullOpcode.getOperands();
			
			if(fullOpcode.hasModRM()) {
				parseModRM(fullOpcode);
			} else {
				parseNoModRM(fullOpcode);
			  }
		
		} 
		
		catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
	}

	private void parseNoModRM(ByteOpcode fullOpcode) {
		
		if(operandTable.length == 0) { //This should only run for the WAIT instruction
			this.destRegister = null;
			this.srcRegister = null;
			return;
		};
		decodedValue = new DecodeOperand(operandTable, rex);
		
		instruction.addAll(decodedValue.getInstruction());
		
		if(decodedValue.hasImmediate()) {parseImmediate();}
		
		if(decodedValue.hasRelative()) {
			parseRelative();
		}
		
	}


	private void parseModRM(ByteOpcode fullOpcode) {
		
		int modHex;
		int rmDisplacement = 0;
		try {
			modHex = PE.read();
		 
			modrm = new ModRM(modHex, rex);
			
			debug.output(3, "Mod BITS" + Integer.toString(modrm.getModBits()));
			debug.output(3, "R/M BITS: " + Integer.toString(modrm.getRmBits()));
			debug.output(3, "Reg BITS: " + Integer.toString(modrm.getRegBits()));
			
			if(modrm.hasRmDisplacement()) { //Account for R/M bits being 101 (5)
					
				rmDisplacement = (int) readAndConvert(PE, modrm.getRmDisplacement());
				
			}
			
			if(modrm.isSIBFollowup()) { //Check for SIB byte and parse it
				parseSIB(modrm);
			}
			
			decodedValue = new DecodeOperand(operandTable, modrm, rex);
			
			if(modrm.hasDisplacement() == true) {
				parseDisplacement(modrm.getModDisplacement());
			}
			
			instruction.addAll(decodedValue.getInstruction());
			
			
			if(decodedValue.hasImmediate()) {
				parseImmediate();
				}	
			debug.output(1, "HAS RELATIVE:" + decodedValue.hasRelative());
			if(decodedValue.hasRelative()) {
				parseRelative();
			}
			
			//Only instructions with a ModR/M byte can have Operand Extensions since they rely on the reg bits
			
			for(String s: DecodeOpExtension.GROUPCODES) //This could be a helper method, but it is only needed here
			{
				if(operation.equals(s)) {
					this.operation = DecodeOpExtension.decodeGroupNumber(operation,modrm); }
			}
			
			// Add R/M displacement if it exists
			if (rmDisplacement != 0 && instruction.size()>1) {
				instruction.set(1, "[" + instruction.get(1) + String.format(" + 0x%02X]", rmDisplacement));
			}
			// Handle the case for when the "dest" part of the instruction has R/M displacement
			//TODO: Handle overall instruction building way better than this ass
			else if (rmDisplacement != 0 && instruction.size() == 1) {
				instruction.set(0, "[" + instruction.get(0) + String.format(" + 0x%02X]", rmDisplacement));
			}
		} // End of try block
		
		catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}


	/**
	 * Parses the legacy prefix section of the instruction and creates corresponding Prefix objects if any are found. 
	 * <p>Found Prefixes are stored in <pre>legacyPrefixes</pre></p>
	 */
	private void parsePrefix() {
		try {
			long startPointer = PE.getFilePointer();
			int parsedPrefix = PE.read();
			boolean foundPrefix = false;
			
			while(foundPrefix == false)
			{
				
				for(int prefix: prefixCodes)
				{
					if(parsedPrefix == prefix) {
						legacyPrefixes.add(new Prefix(parsedPrefix));
						foundPrefix = true;
					}
				}
				
				//If file prefixes are done / don't exist
				if(foundPrefix == false && PE.getFilePointer() != 0) {
					PE.seek(startPointer); //Reverse 1 byte 
					break;
				}
			}
			
		} //end of try block
		
		
		catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	/**
	 * Looks for the REX prefix field of the instruction, and if found creates an REX object.
	 */
	private void parseREX() {
		try {
			long startPointer = PE.getFilePointer();
			
			int parsedREX = PE.read();
			
			if(parsedREX >= 0x40 && parsedREX <= 0x4F  ) //REX field is present 
			{
				this.rex = new REX(parsedREX);
				debug.output(1, "IN REX: " + rex.toString());
			}
			else //REX field not present
			{
				PE.seek(startPointer);
			}
			
		} 
		
		catch (IOException e) {
			e.printStackTrace();
		}
		
		
	}
	
	/**
	 * Parses the immediate field of the instruction and adds it's value to the instruction ArrayList
	 * <p>This code will only run if the immediate field exists within the instruction's opcode definitions</p>
	 * <p>This is the last possible field of the instruction, and after parsing this, can begin building the full instruction from parsed information</p> 
	 */
	private void parseImmediate() {
		
		decodedValue = new DecodeOperand(operandTable, modrm, rex);
		
		int immSize = decodedValue.getImmediateSize(); //Convert to byte size for readAndConvert method
		try {
			int immediateValue;
			if(immSize == 8) {
				immediateValue = PE.read();
			}
			else {
			immSize /= 8;
			immediateValue = (int) readAndConvert(PE, immSize);
			}
			
			instruction.add(String.format("0x%02X", immediateValue));
			 
		} //End of Try block	
		
			catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
	}
	
	private void parseRelative() {
		debug.output(1, "In PARSE RELATIVE");
		int relSize = decodedValue.getRelativeSize();
		String relativeHex = null;
		try {
			int relativeValue;
			if(relSize == 8) {
				relativeValue = PE.read();
			}
			else {
			relSize /= 8;
			relativeValue = (int) readAndConvert(PE, relSize);
			}
			relativeHex = String.format("0x%02X", relativeValue);
			int i = 0;
			for(String s: instruction)
			{
				if(s.contains("+")) { 
					instruction.set(i, (s + relativeHex));} 
				i++;
			}
		}
		
		catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	private void parseDisplacement(int displacement) {

		try {
			switch(displacement) 
			{
			case 8:
				this.displacement = PE.read();
				
				break;
			case 32:
				this.displacement = (int) readAndConvert(PE, 4);
			}
			
		} //End of try block
		
		 catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
	}
	
	
	private void buildInstruction(ArrayList<String> instruction) { //TODO: Un-spagettify
		
		int i = 0;
		
		String displacementHex = String.format("0x%02X", displacement);
		
		
		for(String s: instruction)
		{
			if(s == null) {continue;}
			debug.output(3, s); //debug only
			
			//All registers that require displacement bytes after them get prefixed with +, hence the following code
			if(s.contains("+") && !modrm.hasRmDisplacement()) { //Wrote this before learning that RM displacement was it's own thing
				instruction.set(i, (s + displacementHex + "]"));} //Put displacement after wherever there is a "+"
			i++;
		}
		
		switch(instruction.size())
		{
		case 0:
			System.out.println(operation); //WAIT
			break;
			
		case 1:
			this.destRegister = instruction.getFirst();
			
			if(displacement != 0) {System.out.println(String.format("%s, %s",operation, destRegister));}
			else {System.out.println(String.format("%s, %s",operation, destRegister));}
			break;
			
		case 2:
			this.destRegister = instruction.get(0);
			this.srcRegister = instruction.get(1);
			
			if(displacement != 0 ) {System.out.println(String.format("%s, %s, %s ",operation, destRegister, srcRegister, displacement));}
			else {System.out.println(String.format("%s, %s, %s", operation, destRegister, srcRegister));}
			break;
			
		case 3:
			if(displacement != 0 ) {System.out.println(String.format("%s, %s, %s ",operation, destRegister, srcRegister));}
			else {System.out.println(String.format("%s, %s, %s", operation, destRegister, srcRegister));}
			break;
		}	
	}
	
	
	//TODO: After importing disassembler into PEel, just use PEFile method and delete this
	
	public static long readAndConvert(RandomAccessFile f, int sizeToRead) throws IOException {
		long readData = 0; //"read" as in past-tense, like "I read a book yesterday". English sucks man.
		switch(sizeToRead)
		{
		case 1:
			readData = (f.read());
			break;
			
		case 2:
			readData = Short.toUnsignedLong(Short.reverseBytes(f.readShort()));
			break;
		
		case 3:
			//Manual 3-byte read, fml 
			//These must be int so we can read an unsigned byte, since we only read values 0-255, fml
			int bh = f.readUnsignedByte();
			int bm = f.readUnsignedByte();
			int bl = f.readUnsignedByte();
			
			//Order bytes and convert to Little-endian, fml
			readData = (bl << 16) | (bm << 8) | bh;
			break;
		case 4:
			readData = Integer.toUnsignedLong(Integer.reverseBytes(f.readInt()));
			break;
		
		case 8:
			readData = Long.reverseBytes(f.readLong());
			break;
			
		default:
			System.out.println("Invalid size selection");
		}
		
		return readData;
	}

}
