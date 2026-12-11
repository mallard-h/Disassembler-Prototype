package data;

/**
 * Represents a ModR/M byte of the assembly instruction.
 * <p>This class is also responsible for interpreting the meaning of the ModR/M bits supplied to it</p>
 */
public class ModRM {
	
	private int mod;
	private int rm;
	private int reg;
	private REX rex;
	
	private int displacement;
	private int rmDisplacement = 0;
	private String rmAddress;
	private String fullRmAddress;
	private String fullRegAddress;
	private boolean SIBFollowup = false;
	private boolean hasDisplacement = false;
	private boolean hasRmDisplacement = false;
	
	private static final String[][] REGISTERS = { //Register lookup table for "reg" value
		    {"AL", "AX", "EAX", "RAX"},
		    {"CL", "CX", "ECX", "RCX"},
		    {"DL", "DX", "EDX", "RDX"},
		    {"BL", "BX", "EBX", "RBX"},
		    {"AH", "SP", "ESP", "RSP"},
		    {"CH", "BP", "EBP", "RBP"},
		    {"DH", "SI", "ESI", "RSI"},
		    {"BH", "DI", "EDI", "RDI"}
		};
	
	public ModRM(int prefix, REX rex) {
		this.mod = ((prefix & 0xC0) >> 6);
		this.reg = ((prefix & 0x38) >> 3);
		this.rm = (prefix & 0x7);
		this.rex = rex;
		
		setModDisplacement();
		
		determineRmAddress();
		
		setRmMeaning();
		
		
	}
	
	public int getModDisplacement() {
		return displacement;
	}
	
	public String getFullRmAddress() {
		return fullRmAddress;
	}
	
	public int getRegBits() {
		return reg;
	}
	
	public int getRmBits() {
		return rm;
		
	}
	
	public int getModBits() {
		return mod;
	}
	
	public boolean isSIBFollowup() {
		return SIBFollowup;
	}
	
	public boolean hasDisplacement() {
		return hasDisplacement;
	}
	
	public boolean hasRmDisplacement() {
		return hasRmDisplacement;
	}
	
	public int getRmDisplacement() {
		return rmDisplacement;
	}
	
	/**
	 * Determines the destination half of assembly instruction based on mod displacement and r\m fields combined
	 * 
	 */
	private void setRmMeaning() {
		
		switch(mod) //How the R/M bits get interpreted depends on Mod bit value
		{
		//This has to be separate from case 3 for reasons I don't yet understand
		case 0:
			this.fullRmAddress = rmAddress;
			break;
			
		//Both of these cases return address + displacement
		case 1, 2:
			this.fullRmAddress = String.format("[%s + ", rmAddress);
			break;
			
		//Register-direct
		case 3:
			this.fullRmAddress = rmAddress;

		}
	}
	
	/**
	 * Determines if the Mod bits represent a byte displacement, and if they do, setting the displacement variable's size in bytes
	 */
	private void setModDisplacement() {
		switch(mod) 
		{
		case(0):
			displacement = 0;
			break;
		case(1):
			displacement = 8;
			hasDisplacement = true;
			break;
		case(2):
			displacement = 32;
			hasDisplacement = true;
			break;
		case(3):
			displacement = 0;
		}
	}
	
	/**
	 * Determines which register is the destination register based on R/M field
	 */
	private void determineRmAddress() {
		
		switch(rm)
		{
		case(0):
			rmAddress = "EAX";
			break;
			
		case(1):
			rmAddress = "ECX";
			break;
			
		case(2):
			rmAddress = "EDX";
			break;
			
		case(3):
			rmAddress = "EBX";
			break;
			
		case(4):
			if(mod != 3) {this.SIBFollowup = true;}
			else {rmAddress = "ESP";}
			break;
		
			
		case 5: //I hate case 5
			
			//I hate this specific permutation of case 5 very much
		    if (mod == 0) { //32 bit displacement follows up ModR/M byte
		    	hasRmDisplacement = true;
		    	rmAddress = "RIP"; //Calculated memory address, which I am not calculating for the time being
		        rmDisplacement = 4;
		    }
		    else if (mod == 1) {
		        rmAddress = "EBP";
		        rmDisplacement = 1;
		    }
		    else if (mod == 2) {
		        rmAddress = "EBP";
		        rmDisplacement = 4;
		    }
		    else { // mod == 3
		        rmAddress = "EBP";
		    }

		    break;
		
		case(6):
			this.rmAddress = "ESI";
			break;
		
		case(7):
			this.rmAddress = "EDI";
			break;
		}
		
	}
	
	/**
	 * This method is used to determine which source register and register size is being interpreted from the reg bits.
	 * <p>Note that the operand value based on the initial parsed hex code is required to find this value.</p>
	 * @param bitSize (determined by Operand value)
	 * @return Register name as a string, calculated from 2D array REGISTERS.
	 */
	public void setRegMeaning(int bitSize) {
		
		//THIS REQUIRES THE OPERAND VALUES FROM OPCODE TABLE CLASS, FUCK 
		int sizeIndex;
		
		switch(bitSize)
		{
		case 8:
			sizeIndex = 0;
			break;
		case 16:
			sizeIndex = 1;
			break;
		case 32:
			sizeIndex = 2;
			break;
		case 64:
			sizeIndex = 3;
			break;
		default:
			System.out.println("reg byte fucky wucky");
			return;
			
		}
		this.fullRegAddress = REGISTERS[reg][sizeIndex];
	}
	
	/**
	 * 
	 * @return
	 */
	public String getfullRegAddress() {
		if(displacement != 0) {return fullRegAddress;}
		return fullRegAddress;
	}

	@Override
	public String toString() {
		int binaryString = (mod << 6) | (reg << 3) | (rm);
		
	return (Integer.toBinaryString(binaryString) + "b");
	}
}
