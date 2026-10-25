package model;

import java.util.Objects;

public class MoveInstruction extends Instruction {
    private final byte opcode, destReg;
    private final short opValue;

    public MoveInstruction(String[] operands) {
        super("al");

        if (Objects.equals(operands[0], "mov_lower")) opcode = 0x0;
        else if (Objects.equals(operands[0], "mov_upper")) opcode = 0x4;
        else opcode = 0x7F;

        opValue = (short) Math.clamp(Short.decode(operands[1]), (short) 0x0000, (short) 0x7FFF);
        destReg = (byte) Math.clamp(Byte.decode(operands[3].substring(1)), (byte) 0x00, (byte) 0x0F);
    }

    @Override public byte[] convertInstructionToByteArray() {
        return new byte[] {
            (byte) (opValue & 0x00FF),
            (byte) (((destReg << 4) & 0xF0) + ((opValue >> 8) & 0x0F)),
            (byte) ((opcode << 4) + ((opValue >> 12) & 0x0F)),
            (byte) ((getInstructionConditional() << 4) + 0x3),
        };
    }
}