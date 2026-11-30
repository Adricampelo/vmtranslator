package main;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import codewriter.CodeWriter;
import parser.Parser;

public class Main {

    public static void main(String[] args) {

        if (args.length != 1) {
            System.out.println("Uso: java Main <arquivo.vm>");
            return;
        }

        Path inputPath = Paths.get(args[0]);

        // Verifica se o arquivo possui extensão .vm
        if (!inputPath.toString().endsWith(".vm")) {
            System.out.println("Erro: informe um arquivo .vm.");
            return;
        }

        if (!Files.exists(inputPath)) {
            System.out.println("Erro: arquivo não encontrado.");
            return;
        }

        // Define o nome do arquivo de saída
        String inputName = inputPath.getFileName().toString();
        String outputName = inputName.substring(
                0, inputName.length() - 3
        ) + ".asm";

        Path outputPath = inputPath.resolveSibling(outputName);

        try {
            Parser parser = new Parser(inputPath);

            try (BufferedWriter output =
                         Files.newBufferedWriter(outputPath);
                 CodeWriter writer = new CodeWriter(output)) {

                // Define o nome para os segmentos static
                writer.setFileName(inputName);

                // Percorre todos os comandos do arquivo VM
                while (parser.hasMoreCommands()) {

                    parser.advance();

                    String commandType = parser.commandType();

                    switch (commandType) {

                        case "C_ARITHMETIC":
                            writer.writeArithmetic(parser.arg1());
                            break;

                        case "C_PUSH":
                            writer.writePushPop(
                                    "push",
                                    parser.arg1(),
                                    parser.arg2()
                            );
                            break;

                        case "C_POP":
                            writer.writePushPop(
                                    "pop",
                                    parser.arg1(),
                                    parser.arg2()
                            );
                            break;

                        case "C_LABEL":
                            writer.writeLabel(parser.arg1());
                            break;

                        case "C_GOTO":
                            writer.writeGoto(parser.arg1());
                            break;

                        case "C_IF":
                            writer.writeIf(parser.arg1());
                            break;

                        case "C_FUNCTION":
                            writer.writeFunction(
                                    parser.arg1(),
                                    parser.arg2()
                            );
                            break;

                        case "C_CALL":
                            writer.writeCall(
                                    parser.arg1(),
                                    parser.arg2()
                            );
                            break;

                        case "C_RETURN":
                            writer.writeReturn();
                            break;

                        default:
                            throw new IllegalArgumentException(
                                    "Tipo de comando desconhecido: "
                                            + commandType
                            );
                    }
                }
            }

            System.out.println("Tradução concluída!");
            System.out.println("Arquivo gerado: " + outputPath);

        } catch (IOException | IllegalArgumentException |
                 IllegalStateException e) {

            System.err.println("Erro na tradução: " + e.getMessage());
        }
    }
}