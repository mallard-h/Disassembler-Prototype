package data;

/**
 * Represents an entire REX prefix. W, R, X, and B bytes are represented as boolean.
 * 
 */
public class REX {
	
	private int rexID;
	private boolean w; // 0 = operand size determined by CS.B : 1 = 64-bit operand size
	private boolean r; // Extension of ModR/M reg field
	private boolean x; // Extension of SIB index field
	private boolean b; // Extension of the ModR/M r/m field, SIB base field, or Opcode reg field
	
	
	public REX(int prefix) {
		this.w = (prefix & 0x8) != 0;
		this.r = (prefix & 0x4) != 0;
		this.x = (prefix & 0x2) != 0;
		this.b = (prefix & 0x1) != 0;
		
	}

	public boolean isW() {
		return w;
	}

	public boolean isR() {
		return r;
	}

	public boolean isX() {
		return x;
	}

	public boolean isB() {
		return b;
	}
	
	
}
