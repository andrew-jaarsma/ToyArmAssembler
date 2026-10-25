/**
 * @author ajaarsma
 * @createdOn 4/24/2026 at 12:08 PM
 * @projectName armAssembler
 * @packageName model;
 */
package model;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class SingleDataTransferInstruction extends Instruction {
    private final boolean loadStore;

    private final byte baseReg;
    private final byte destReg;

    private final short offset;

    private final boolean prePost;
    private final boolean upDown;

    public SingleDataTransferInstruction(String[] operands) {
        super("al");

        loadStore = operands[0].equals("ldr");

        baseReg = (byte) Math.clamp(Byte.parseByte(operands[1].substring(1)), (byte) 0x00, (byte) 0x0F);
        destReg = (byte) Math.clamp(Byte.parseByte(operands[2].substring(1)), (byte) 0x00, (byte) 0x0F);

        if (operands.length > 3) offset = (short) Math.clamp(Short.decode(operands[3]), (short) 0x0000, (short) 0x0FFF);
        else offset = 0;

        if (operands.length > 4) prePost = operands[4].equals("pre");
        else prePost = true;

        if (operands.length > 5) upDown = operands[5].equals("up");
        else upDown = true;
    }

    @Override
    public byte[] convertInstructionToByteArray() {
        byte[] instructionBytes = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(offset).array();
        instructionBytes[3] = (byte) ((getInstructionConditional() << 4) + 0x04 + (prePost ? 0x01 : 0x00));
        instructionBytes[2] = (byte) ((byte) ((((upDown) ? 8 : 0) + ((loadStore) ? 1 : 0)) << 4) + baseReg);
        instructionBytes[1] = (byte) (destReg << 4);
        return instructionBytes;
    }
}
