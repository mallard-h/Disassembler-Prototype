package data;

/**
 * This class holds the value of the enums containing the Operand definitions, as well as allowing them to be instantiated.
 * <p>All OperandData enums implement the Operand interface for the sake of better storage and organization</p>
 */
public class OperandData {
	
	public enum OperandSource implements Operand{
		MODRM_RM, MODRM_REG, MODRM_MEM, IMMEDIATE, OPCODE, FIXED, RELATIVE}
	
	public enum OperandSize implements Operand{
		b8, b16, b32, b64, POINTER }
	
	public enum Registers implements Operand{
		AL, RAX, RCX, RDX, RBX,
        RSP, RBP, RSI, RDI,
        EAX, ECX, EDX, EBX,
        ESP, EBP, ESI, EDI,
        r8, r9, r10, r11,
        r12, r13, r14, r15
	}
}
