import controller.Assembler;

import java.util.Objects;

public class Main {
    public static void main(String[] args) {
        if (args.length < 1) System.out.println("No filename provided!");
        else System.out.println(new Assembler().run(args[0]));
    }
}