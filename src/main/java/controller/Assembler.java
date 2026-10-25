package controller;

import model.*;

import java.io.*;
import java.util.*;
import java.util.function.Function;

import static java.lang.System.out;

public final class Assembler {
    private static final String OUTPUT_FILE_PATH = "src/main/resources/outputImg/kernel7.img";
    private static final int MAX_VALUE = 16777215; // Used to calculate offsets for branch instructions.

    /** Stores label initializations and their location. */
    private final HashMap<String, Integer> labels =  new HashMap<>();
    /** Stores defined names for registers. */
    private final HashMap<String, String> registerNames = new HashMap<>();

    /** Stores all mnemonics and their respective instruction subclass. */
    private final Map<String, Function<String[], Instruction>> instructionFactoryMap = new HashMap<>() {{
        put("branch", BranchInstruction::new);

        put("exchange", ExchangeInstruction::new);

        put("add",  DataProcessInstruction::new);
        put("orr",  DataProcessInstruction::new);
        put("subs", DataProcessInstruction::new);

        put("mov_lower", MoveInstruction::new);
        put("mov_upper", MoveInstruction::new);

        put("ldr", SingleDataTransferInstruction::new);
        put("str", SingleDataTransferInstruction::new);
    }};

    public String run(String filePath) {
        String[] contents = readAssemblyFileIntoMemory(filePath);
        if (contents == null) return "No valid assembly instructions were found! Exiting...";

        ByteArrayOutputStream binaryInstructions = new ByteArrayOutputStream();
        int lineNumber = 0;

        try {
            for (String line : contents) {
                byte[] nextInstruction = parseLine(line, lineNumber);
                for (byte b : nextInstruction) out.printf("%02X%s", b, "  ");
                out.println();

                binaryInstructions.write(nextInstruction);
                lineNumber++;
            }
        } catch (IOException e) {
            return "Error writing to file: " + OUTPUT_FILE_PATH;
        }

        for (String key : labels.keySet()) {
            out.println(key + ", " + labels.get(key));
        }

        out.println("Writing byte array to kernel7.img in resources/outputImg...");
        return (writeBinaryFile(binaryInstructions.toByteArray())) ? "File written successfully!" : "File write failed.";
    }

    private String[] readAssemblyFileIntoMemory(String filePath) {
        InputStream is = Assembler.class.getClassLoader().getResourceAsStream(filePath);
        if (is == null) return null;

        Scanner scanner = new Scanner(is);

        int lineNumber = 0;
        List<String> fileContents = new ArrayList<>();

        while(scanner.hasNextLine()) {
            // Read lines into memory, marking label initializations and skipping comment/blank lines.
            String line = scanner.nextLine();
            if (checkLineForSpecials(line, lineNumber)) continue;

            fileContents.add(line);
            lineNumber++;
        }

        return fileContents.toArray(new String[0]);
    }

    private boolean checkLineForSpecials(String line, int lineNumber) {
        if (line.isEmpty() || line.trim().startsWith("#")) return true;
        else if (line.trim().startsWith("@")) {
            labels.put(line.substring(1), lineNumber - 1); // Add the new label to the hashmap.
            return true;
        }
        else if (line.trim().startsWith("$DEFINE")) {
            String[] defineParts = line.toLowerCase().split("\\s+");
            if (defineParts.length != 3) System.out.println("Invalid $DEFINE statement: " + line);
            registerNames.put(defineParts[2], defineParts[1]);

            return true;
        }

        return false;
    }

    private byte[] parseLine(String line, int lineNumber) {
        String[] instructionParts = replaceInlineLabels(divideLine(line), lineNumber);
        return instructionFactoryMap.get(instructionParts[0]).apply(instructionParts).convertInstructionToByteArray();
    }

    /** Removes inline comments and divides the instruction into operands. */
    private String[] divideLine(String line) {
        return line.split("#")[0].trim().toLowerCase().split("\\s+");
    }

    /** Checks each instruction operand for label markers and replaces it with the proper offset. */
    private String[] replaceInlineLabels(String[] instructionParts, int lineNumber) {
        return Arrays.stream(instructionParts)
                .map(operand -> {
                    if (operand.startsWith("@")) return String.valueOf(MAX_VALUE + (labels.get(operand.substring(1)) - lineNumber));
                    else if (operand.startsWith("$")) return registerNames.get(operand.substring(1));
                    return operand;
                })
                .toArray(String[]::new);
    }

    /** Writes the provided byte array to the given file path. Returns true on success; false otherwise. */
    private boolean writeBinaryFile(byte[] contents) {
        try {
            OutputStream outputStream = new FileOutputStream(OUTPUT_FILE_PATH);
            outputStream.write(contents);
            outputStream.close();
        } catch (IOException ioe) {
            System.out.println("Error writing to file: " + OUTPUT_FILE_PATH);
            System.out.println("Error: " + ioe.getMessage());
            return false;
        }
        return true;
    }
}