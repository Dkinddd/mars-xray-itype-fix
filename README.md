This repository is MARS at upstream commit `1cacc52`, plus one fix.

The MIPS X-Ray tool coloured the I-type datapath wrongly. The output of the
write-register MUX showed the rd path, the RegDst control wire was drawn active
and the ALUSrc wire inactive. All three are wrong for an instruction such as
`addiu`, where RegDst is 0 and ALUSrc is 1. Eleven colour values in
`MipsXRayOpcode.xml` were corrected.

Where to look:

* [xray-fix/](xray-fix/) explains the three bugs, lists every changed line and
  shows before and after images of the datapath. Written in Vietnamese.
* [Commit 9923a4a](https://github.com/Dkinddd/mars-xray-itype-fix/commit/9923a4a)
  is the diff on its own.
* [xray_test.asm](xray_test.asm) is a short program for checking the fix in the
  X-Ray window.

The original MARS README follows.

---

# MARS
MARS (official) MIPS Assembler and Runtime Simulator

 MARS is a lightweight interactive development environment (IDE) for programming in MIPS assembly language, intended for educational-level use with Patterson and Hennessy's Computer Organization and Design.

 It is available for you to download as an executable JAR file.  Click the MARS v.4.5 link at right, under Releases, to access the download.

 We have relocated the MARS website to  https://dpetersanderson.github.io/    There are still a couple of display issues to work out but all website content is there.  This includes all documentation and the JAR download.  We are not experienced in github so if you know a way we can host the website in this MARS repository let us know.

 This is the original MARS, developed by Pete Sanderson and Ken Vollmar.  Developed while Pete was professor at Otterbein University and Ken was professor at Missouri State University.  Both are now retired. This is a legacy application but is very stable and continues to be used by universities throughout the world as of 2024. The last release was MARS 4.5 in August 2014.  
 
 Until October 2024 the MARS website, including executable JAR file download, was hosted by Missouri State University. That is no longer the case. That's why it is here.
