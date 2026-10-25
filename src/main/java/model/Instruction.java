package model;

/** Acts as a template for various ARM instructions. */
public abstract class Instruction {
    // A conditional is a 4-bit value which is shared by all ARM instruction types.
    private byte instructionConditional;
    public byte getInstructionConditional() {
        return instructionConditional;
    }
    public void setInstructionConditional(byte instructionConditional) {
        this.instructionConditional = (byte) Math.clamp(instructionConditional, (byte) 0, (byte) 14);
    }

    protected Instruction(String instructionConditional) {
        setInstructionConditional(convertStringConditionToByte(instructionConditional));
    }

    protected byte convertStringConditionToByte(String condition) {
        return switch (condition.toLowerCase()) {
            case "eq" -> 0x0;
            case "ne" -> 0x1;
            case "cs" -> 0x2;
            case "cc" -> 0x3;
            case "mi" -> 0x4;
            case "pl" -> 0x5;
            case "vs" -> 0x6;
            case "vc" -> 0x7;
            case "hi" -> 0x8;
            case "ls" -> 0x9;
            case "ge" -> 0xA;
            case "lt" -> 0xB;
            case "gt" -> 0xC;
            case "le" -> 0xD;
            default   -> 0xE;
        };
    }

    public byte[] convertInstructionToByteArray() {
        return new byte[]{ 0x00, 0x00, 0x00, 0x00 };
    }
}