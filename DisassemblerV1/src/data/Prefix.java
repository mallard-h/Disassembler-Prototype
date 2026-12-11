package data;


public class Prefix {
	private String name;
	private int hexcode;
	
	//All types of instruction prefixes 
	private int[] group1Prefix = {0xF0, 0xF2};
	private int[] group2Prefix = {0x2E, 0x36, 0x3E, 0x26, 0x64, 0x65, 0x3E};
	private int group3Prefix = 0x66;
	private int group4Prefix = 0x67;
	
	public Prefix(int hex) {
		
		if(hex == group3Prefix || hex == group4Prefix) 
		{
			this.hexcode = hex;
			return;
		}
		
		for(int h : group1Prefix)
		{
			if(h == hex)
			{
				this.hexcode = hex;
				return;
			}
		}
		
		for(int h : group2Prefix)
		{
			if(h == hex)
			{
				this.hexcode = hex;
				return;
			}
		}
		
		
	}
	
	public String getName() {
		
		return this.name;
	}
	
	public int getHexcode() {
		return this.hexcode;
	}
}
