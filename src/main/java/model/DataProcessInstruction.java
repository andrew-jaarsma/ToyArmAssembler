package model;

import java.nio.ByteBuffer;

public class DataProcessInstruction extends Instruction {
    private final byte opcode, opReg;
    private final short opValue;
    private final byte destReg;

    // <mnemonic> <operand register> <operand value> <destination register>
    public DataProcessInstruction(String[] operands) {
        super("al");

        opcode = instructionToOpcode(operands[0]);

        opReg = (byte) Math.clamp(Byte.parseByte(operands[1].substring(1)), (byte) 0x00, (byte) 0x0F);
        opValue = (short) Math.clamp(Short.decode(operands[2]), (short) 0x0000, (short) 0x7FFF);
        destReg = (byte) Math.clamp(Byte.parseByte(operands[3].substring(1)), (byte) 0x00, (byte) 0x0F);
    }

    private static byte instructionToOpcode(String mnemonic) {
        return switch (mnemonic) {
            case "add"  -> 0x04;
            case "orr"  -> 0x0C;
            case "subs" -> 0x02;
            default     -> 0x7F;
        };
    }

    private byte[] firstSecByteInInstruction() {
        String conditionalStr = String.format("%4s", Integer.toBinaryString(getInstructionConditional())).replace(' ', '0');
        String opcodeStr = String.format("%4s", Integer.toBinaryString(opcode)).replace(' ', '0');
        String opRegStr = String.format("%4s", Integer.toBinaryString(opReg)).replace(' ', '0');

        byte bit = 0;
        if (opcode == 0x02) bit = 1;

        String binaryStr = conditionalStr + "001" + opcodeStr + bit + opRegStr;
        binaryStr = binaryStr.substring(8) + binaryStr.substring(0, 8);

        return ByteBuffer.allocate(4).putInt(Integer.parseInt(binaryStr, 2)).array();
    }

    @Override public byte[] convertInstructionToByteArray() {
        byte[] instructionByteArray = firstSecByteInInstruction();
        instructionByteArray[1] = instructionByteArray[2];
        instructionByteArray[2] = instructionByteArray[1];
        instructionByteArray[0] = (byte) (opValue & 0x00FF);
        instructionByteArray[1] = (byte) (((destReg << 4) & 0xF0) + ((opValue >> 8) & 0x0F));
        return instructionByteArray;
    }
}
