/**
 * @author ajaarsma
 * @createdOn 5/14/2026 at 9:00 AM
 * @projectName armAssembler
 * @packageName model;
 */
package model;

public class ExchangeInstruction extends Instruction {
    private final byte opReg;

    public ExchangeInstruction(String[] operands) {
        super("al");
        opReg = (byte) Math.clamp(Integer.parseInt(operands[1].substring(1)), (byte) 0x00, (byte) 0x0F);
    }

    @Override public byte[] convertInstructionToByteArray() {
        byte[] instructionByteArray = new byte[4];
        instructionByteArray[0] = (byte) (16 + opReg);
        instructionByteArray[1] = (byte) 0xFF;
        instructionByteArray[2] = (byte) 0x2F;
        instructionByteArray[3] = (byte) ((getInstructionConditional() << 4) + 0x01);
        return instructionByteArray;
    }
}
