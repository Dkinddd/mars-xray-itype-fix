# Chuong trinh kiem chung MIPS X-Ray sau khi sua MipsXRayOpcode.xml
# Tools -> MIPS X-Ray -> Connect to MIPS, roi Assemble va chay tung buoc.

	.data
val:	.word	7

	.text
main:
	addiu	$s1, $zero, 2		# I-type: RegDst=0 (xam), ALUSrc=1 (do), MUX dich -> rt
	addiu	$s4, $zero, 6		# I-type, rt = 10100
	add	$t0, $s1, $s4		# R-type: RegDst=1 (do), ALUSrc=0 (xam), MUX dich -> rd
	lw	$t1, val		# LOAD: RegDst=0, ALUSrc=1
	sw	$t1, val		# STORE: ALUSrc=1
	li	$v0, 10
	syscall
