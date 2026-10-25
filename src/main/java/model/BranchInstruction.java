package model;

import java.nio.ByteBuffer;
import java.util.Objects;

/** Handles the unique values and encoding for branch instructions. */
public class BranchInstruction extends Instruction {
    private boolean linkBit; // Link bit writes the old PC into the link register (R14) of the current bank.
    private int offsetValue; // Determines destination of the branch instruction with respect to the current location.

    // BRANCH [link bit ("U" for unlinked; "L" for linked)] [offset] [conditional]
    public BranchInstruction(String[] operands) { // Mnemonic isn't used here currently.
        super(operands[3]);
        setLinkBit((Objects.equals(operands[1], "l")));
        setOffsetValue((operands[2].startsWith("0x")) ? Integer.parseInt(operands[2].substring(2), 16) : Integer.parseInt(operands[2]));
    }

    public boolean getLinkBit() {
        return linkBit;
    }

    public void setLinkBit(boolean linkBit) {
        this.linkBit = linkBit;
    }

    public int getOffsetValue() {
        return offsetValue;
    }

    public void setOffsetValue(int offsetValue) {
        this.offsetValue = offsetValue;
    }

    @Override public byte[] convertInstructionToByteArray() {
        // The offset value is converted into a 4 byte array.
        // The instruction conditional is shifted up a nibble and added to 101 (5) and the link bit value.
        byte[] instructionByteArray = ByteBuffer.allocate(4).putInt(offsetValue).array();
        instructionByteArray[0] = instructionByteArray[3];
        instructionByteArray[3] = (byte) ((getInstructionConditional() << 4) + ((getLinkBit()) ? 11 : 10));
        return instructionByteArray;
    }
}
