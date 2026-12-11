package data;

public class SIB implements Operand{ //Lazy way to make this work with instruction hashmap
	
	private int scaleValue;
	private int indexValue;
	private int baseValue;
	
	private int scaleSize;
	private String indexRegister;
	private String baseRegister;
	private String fullSIBAddress;
	
	public SIB(byte prefix) {
		this.scaleValue = ((Byte.toUnsignedInt(prefix) & 0xC0) >> 6);
		this.indexValue = ((Byte.toUnsignedInt(prefix) & 0x38) >> 3);
		this.baseValue = (Byte.toUnsignedInt(prefix) & 0x7);
		
		determineScale();
		
		determineIndex();
		
		determineBase();
		
		fullSIBAddress = buildAddress();
		
	}
	
	public void determineScale() {
		switch(scaleValue) 
		{
		case 0:
			scaleSize = 0;
			break;
		case 1:
			scaleSize = 2;
			break;
		case 2:
			scaleSize = 4;
			break;
		case 3:
			scaleSize = 8;
		
		}
	}
	
	public void determineIndex() {
		switch(indexValue)
		{
		case 0:
			indexRegister = "EAX";
			break;
		case 1:
			indexRegister = "ECX";
			break;
		case 2:
			indexRegister = "EDX";
			break;
		case 3:
			indexRegister = "EBX";
			break;
		case 4:
			indexRegister = "none";
			break;
		case 5: 
			indexRegister = "EBP";
			break;
		case 6:
			indexRegister = "ESI";
			break;
		case 7:
			indexRegister = "EDI";
			break;
		}
	}
	
	public void determineBase() {
		switch(baseValue)
		{
		case 0:
			baseRegister = "EAX";
			break;
		case 1:
			baseRegister = "ECX";
			break;
		case 2:
			baseRegister = "EDX";
			break;
		case 3:
			baseRegister = "EBX";
			break;
		case 4:
			baseRegister = "ESP";
			break;
		case 5:
			//KMS
			/*
			 * MOD == 00 -> [scaled index] + disp32
			 * MOD == 01 -> [scaled index] + disp8 + [EBP]
			 * MOD == 10 -> [scaled index] + disp32 + [EBP]
			 */
			break;
		case 6:
			baseRegister = "ESI";
			break;
		case 7:
			baseRegister = "EDI";
			break;
		}
	}
	
	
	public int getScaleBits() {
		return scaleValue;
	}
	
	public int getIndexBits() {
		return indexValue;
	}
	
	public int getBaseBits() {
		return baseValue;
	}
	
	public String getFullSIBAddress() {
		return fullSIBAddress;
	}
	
	public String buildAddress() {
		return String.format("%s + %s*%d", baseRegister, indexRegister, scaleSize);
	}
	
	@Override
	public String toString() {
		int binaryString = (scaleValue << 6) | (indexValue << 3) | (baseValue);
		
		return String.format("", Integer.toBinaryString(binaryString) + "b");
	}
}
