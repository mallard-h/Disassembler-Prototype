package data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import data.OperandData.*;

/**
 * The purpose of this class is to apply meaning to the Operands and how they affect the opcode, as well as the overall instruction format.
 * <p>All methods here are static, as they affect all operand types the same</p>
 * <p>Welcome to switch statement hell</p>
 */
public class DecodeOperand {
	
	private Operand[] operands;
	private ModRM modrm;
	private REX rex;
	private ArrayList<String> instruction = new ArrayList<>();
	private HashMap<Operand, String> instructionMap = new HashMap<>();
	private boolean hasImmediate = false;
	private int immediateSize;
	private boolean hasRelative = false;
	private int relativeSize;
	private String groupOperation;
	
	
	public DecodeOperand(Operand[] operands, ModRM modrm, REX rex) {
		this.operands = operands;
		this.modrm = modrm;
		this.rex = rex;
		decode();
	}
	
	public DecodeOperand(Operand[] operands, REX rex) { //No ModR/M byte
		this.operands = operands;
		this.rex = rex;
		if(rex == null) {this.rex = new REX(0);}; // Sloppy solution to handling null value
		decode();
	}
	
	public void decode() {

	    for (int i = 0; i < operands.length; i++) {

	        Operand op = operands[i];

	        if (op instanceof OperandData.OperandSource source) {

	            switch (source) {

	                case MODRM_RM: {
	                	OperandData.OperandSize size = (OperandData.OperandSize) operands[++i];
	                	decodeModrmRM(source, size);
	                	break;
	                }
	                	
	                case MODRM_REG: { // Apparently you can add some {} to give each case it's own scope which is a genius idea thanks Java
	                	
	                	OperandData.OperandSize size = (OperandData.OperandSize) operands[++i];
	                    decodeModrmReg(source, size);
	                    break;
	                }
	                case MODRM_MEM: {
	                	decodeModrmMemory(source);
	                	break;
	                }
	                case IMMEDIATE: {
	                	hasImmediate = true;
	                    OperandData.OperandSize size = (OperandData.OperandSize) operands[++i];

	                    decodeImmediate(source, size);
	                    break; }

	                case OPCODE:
	                    decodeOpcode();
	                    break;

	                case FIXED:
	                	// Give up
	                    break;
	                case RELATIVE:
	                	OperandData.OperandSize size = (OperandData.OperandSize) operands[++i];
	                	decodeRelative(source, size);
	            }
	            
	        }
	        
	        else if (op instanceof Registers register) { //TODO: Un-spagettify

	            if (i + 1 < operands.length &&
	                operands[i + 1] instanceof Registers reg) { // Note to future me: I'm just as confused as you

	                decodeFixed(register, reg);
	                i++;
	            } else {
	                decodeFixed(register);
	            }
	        }
	    }
	}
	
	private void decodeModrmRM(OperandSource source, OperandSize s) {
		
		// NEED TO ACCOUNT FOR SIB BYTE SOMEWHERE FUCK
		int size = decodeSize(s);
		
		instruction.add(modrm.getFullRmAddress());
		instructionMap.put(OperandData.OperandSource.MODRM_RM, modrm.getFullRmAddress());
		
	}
	
	private void decodeModrmMemory(OperandSource source) { //For "M" operand. ModR/M byte only refers to memory
		
		instruction.add(modrm.getFullRmAddress());
	}
	
	private void decodeModrmReg(OperandSource source, OperandSize s) { //Reg bytes select direct register
		int size = decodeSize(s);
		
		modrm.setRegMeaning(size);
		
		instructionMap.put(OperandData.OperandSource.MODRM_REG, modrm.getfullRegAddress());
		this.instruction.add(modrm.getfullRegAddress());
		
	}

	private void decodeFixed(Registers register) {
		instruction.add(register.toString());
		instructionMap.put(register, register.toString());
	}
	
	//Overloaded to handle 2 registers if necessary. (Some Operand descriptors do have 2)
	private void decodeFixed(Registers register1, Registers register2) {
		if(rex.isB()) {
			instruction.add(register2.toString());
			instructionMap.put(register2, register2.toString());
		}
		instruction.add(register1.toString());
		instructionMap.put(register1, register1.toString());
	}

	private void decodeOpcode() {
		
	}
	
	private void decodeRelative(OperandSource source, OperandSize s) {
		hasRelative = true;
		relativeSize = decodeSize(s);
		instruction.add("RIP + ");
	}
	
	private void decodeImmediate(OperandSource source, OperandSize s) {
		immediateSize = decodeSize(s);
	}

	
	
	private static int decodeSize(OperandSize bigBoySize) {
		
		switch(bigBoySize) {
		case b8:
			return 8;
		case b16:
			return 16;
		case b32:
			return 32;
		case b64:
			return 64;
		case POINTER:
			//Give up and cry
			return 0;
		default:
			return 0;
		}
		
	}
	
	public ArrayList<String> getInstruction() {
		return instruction;
	}
	
	public HashMap<Operand, String> getInstructionMap() {
		return instructionMap;
	}
	
	public int getImmediateSize() {
		return immediateSize;
	}
	
	public int getRelativeSize() {
		return relativeSize;
	}
	
	public boolean hasRelative() {
		return hasRelative;
	}
	
	public boolean hasImmediate() {
		return hasImmediate;
	}
	
	public String getGroupOperation() {
		return groupOperation;
	}
}
