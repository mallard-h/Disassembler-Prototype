package data;

public class ByteOpcode {
	private int hexCode;
	private String instructionName;
	private Operand[] operands = null;
	private boolean modRM;
	
	
	public ByteOpcode(int hex, String name) { //Still needed in case of instruction with no operands (WAIT, all JMP commands)
		this.hexCode = hex;
		this.instructionName = name;
	}
	
	public ByteOpcode(int hex, String name, Operand[] o) {
		this.hexCode = hex;
		this.instructionName = name;
		this.operands = o;
		
		for (Operand op: o)
		{
			if(op == OperandData.OperandSource.MODRM_RM || op == OperandData.OperandSource.MODRM_REG)
			{
				this.modRM = true;
				break;
			}
		}
	}
	

	public int getHexCode() {
		return hexCode;
	}


	public String getInstructionName() {
		return instructionName;
	}

	public Operand[] getOperands() {
		return operands;
	}

	public boolean hasModRM() {
		return modRM;
	}
	
	public void setModRM(boolean x) {
		this.modRM = x;
	}
	
	
	
}
