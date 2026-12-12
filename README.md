# Disassembler-Prototype
A passion project of attempting to implement my own disassembler in Java. This was meant to be inside of my other project, PEel.

Currently works at parsing Intel x86-64 1-byte opcodes ONLY, and even then not the full range of them.
When the parser reaches something outside of those accepted instructions it will throw a null-pointer exception.
If you want to test it yourself, you will need to input your own test .exe/.dll file in /samples, and then change the file path in TestMain.

I can't remember if I fully implemented SIB-byte parsing either, in my testing I almost never ran into a SIB byte, so it might just parse one and do nothing with it. Oh well!

**Why upload it to GitHub if it's unfinshed?**
I probably won't touch it for a while (...or ever again), I've got other projects in the works that are more fun than reading Intel documentation.
I want to showcase what I have done, and save it in a place other than my shoddy laptop's hard drive.

**Why'd you stop at 1-byte opcodes?**
That's a great question that I'm sure you didn't actually ask! If you'd like to go take a look at Intel's official documentation on 2-byte and 3-byte opcodes you would understand. Apart from dealing with vector registers (ew) of varying sizes (double ew), the insane amount of different instructions that can exist for 2-byte opcodes alone are too many for one novice programmer such as myself. This project was more of a proof-of-concept, as well as a way for me to better understand how a CPU turns binary into assembly.
