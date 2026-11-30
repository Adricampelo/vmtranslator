
package parser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Parser {

    private final List<String> commands;
    private int currentIndex;
    private String currentCommand;

    public Parser(Path filePath) throws IOException {
        this.commands = new ArrayList<>();
        this.currentIndex = -1;
        this.currentCommand = null;

        List<String> lines = Files.readAllLines(filePath);

        for (String line : lines) {
            // Remove comentários
            int commentIndex = line.indexOf("//");

            if (commentIndex != -1) {
                line = line.substring(0, commentIndex);
            }

            // Remove espaços desnecessários
            line = line.trim();

            // Ignora linhas vazias
            if (!line.isEmpty()) {
                commands.add(line);
            }
        }
    }

    public boolean hasMoreCommands() {
        return currentIndex + 1 < commands.size();
    }

    public void advance() {
        if (hasMoreCommands()) {
            currentIndex++;
            currentCommand = commands.get(currentIndex);
        }
    }

    public String commandType() {
        if (currentCommand == null) {
            throw new IllegalStateException("Nenhum comando foi carregado.");
        }

        String[] parts = currentCommand.split("\\s+");

        switch (parts[0]) {
            case "push":
                return "C_PUSH";

            case "pop":
                return "C_POP";

            case "add":
            case "sub":
            case "neg":
            case "eq":
            case "gt":
            case "lt":
            case "and":
            case "or":
            case "not":
                return "C_ARITHMETIC";

            case "label":
                return "C_LABEL";

            case "goto":
                return "C_GOTO";

            case "if-goto":
                return "C_IF";

            case "function":
                return "C_FUNCTION";

            case "call":
                return "C_CALL";

            case "return":
                return "C_RETURN";

            default:
                throw new IllegalArgumentException(
                        "Comando VM desconhecido: " + parts[0]
                );
        }
    }

    public String arg1() {
        if (currentCommand == null) {
            throw new IllegalStateException("Nenhum comando foi carregado.");
        }

        String[] parts = currentCommand.split("\\s+");
        String type = commandType();

        if (type.equals("C_RETURN")) {
            throw new IllegalStateException(
                    "O comando return não possui primeiro argumento."
            );
        }

        if (type.equals("C_ARITHMETIC")) {
            return parts[0];
        }

        if (parts.length >= 2) {
            return parts[1];
        }

        throw new IllegalArgumentException(
                "Comando sem argumento: " + currentCommand
        );
    }

    public int arg2() {
        if (currentCommand == null) {
            throw new IllegalStateException("Nenhum comando foi carregado.");
        }

        String type = commandType();

        if (!type.equals("C_PUSH")
                && !type.equals("C_POP")
                && !type.equals("C_FUNCTION")
                && !type.equals("C_CALL")) {
            throw new IllegalStateException(
                    "Este comando não possui segundo argumento."
            );
        }

        String[] parts = currentCommand.split("\\s+");

        if (parts.length != 3) {
            throw new IllegalArgumentException(
                    "Quantidade incorreta de argumentos: " + currentCommand
            );
        }

        return Integer.parseInt(parts[2]);
    }
}
