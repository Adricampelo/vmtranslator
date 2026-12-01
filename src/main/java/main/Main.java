package main;

import codewriter.CodeWriter;
import parser.Parser;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

public class Main {

    public static void main(String[] args) {

        if (args.length != 1) {
            System.err.println("Uso: java main.Main <arquivo.vm | diretório>");
            System.exit(1);
        }

        try {
            Path outputPath = translate(Paths.get(args[0]));

            System.out.println("Tradução concluída!");
            System.out.println("Arquivo gerado: " + outputPath);

        } catch (IOException | IllegalArgumentException |
                 IllegalStateException e) {

            System.err.println("Erro na tradução: " + e.getMessage());
            System.exit(1);
        }
    }

    /**
     * Traduz um arquivo .vm ou todos os .vm de um diretório para um único
     * arquivo .asm e devolve o caminho do arquivo gerado.
     */
    static Path translate(Path input) throws IOException {

        if (!Files.exists(input)) {
            throw new IllegalArgumentException(
                    "arquivo ou diretório não encontrado: " + input
            );
        }

        List<Path> vmFiles;
        Path outputPath;
        boolean bootstrap;

        if (Files.isDirectory(input)) {
            // Diretório: Xxx/ gera Xxx/Xxx.asm com todos os .vm em ordem
            String dirName = input.toAbsolutePath().normalize()
                    .getFileName().toString();

            try (Stream<Path> stream = Files.list(input)) {
                vmFiles = stream
                        .filter(p -> p.getFileName().toString().endsWith(".vm"))
                        .sorted()
                        .toList();
            }

            if (vmFiles.isEmpty()) {
                throw new IllegalArgumentException(
                        "nenhum arquivo .vm encontrado em: " + input
                );
            }

            outputPath = input.resolve(dirName + ".asm");

            // O bootstrap só é gerado se o diretório tiver Sys.vm
            bootstrap = vmFiles.stream().anyMatch(
                    p -> p.getFileName().toString().equals("Sys.vm")
            );

        } else {
            // Arquivo único: Xxx.vm gera Xxx.asm, sem bootstrap
            String inputName = input.getFileName().toString();

            if (!inputName.endsWith(".vm")) {
                throw new IllegalArgumentException(
                        "informe um arquivo .vm ou um diretório."
                );
            }

            vmFiles = List.of(input);
            outputPath = input.resolveSibling(
                    inputName.substring(0, inputName.length() - 3) + ".asm"
            );
            bootstrap = false;
        }

        try (BufferedWriter output = Files.newBufferedWriter(outputPath);
             CodeWriter writer = new CodeWriter(output)) {

            if (bootstrap) {
                writer.writeInit();
            }

            for (Path vmFile : vmFiles) {
                // O nome do arquivo é o prefixo dos símbolos static
                writer.setFileName(vmFile.getFileName().toString());
                translateFile(new Parser(vmFile), writer);
            }
        }

        return outputPath;
    }

    /** Percorre todos os comandos de um arquivo VM e escreve o assembly. */
    private static void translateFile(Parser parser, CodeWriter writer)
            throws IOException {

        while (parser.hasMoreCommands()) {

            parser.advance();

            String commandType = parser.commandType();

            switch (commandType) {

                case "C_ARITHMETIC":
                    writer.writeArithmetic(parser.arg1());
                    break;

                case "C_PUSH":
                    writer.writePushPop("push", parser.arg1(), parser.arg2());
                    break;

                case "C_POP":
                    writer.writePushPop("pop", parser.arg1(), parser.arg2());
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
                    writer.writeFunction(parser.arg1(), parser.arg2());
                    break;

                case "C_CALL":
                    writer.writeCall(parser.arg1(), parser.arg2());
                    break;

                case "C_RETURN":
                    writer.writeReturn();
                    break;

                default:
                    throw new IllegalArgumentException(
                            "Tipo de comando desconhecido: " + commandType
                    );
            }
        }
    }
}