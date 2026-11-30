
package codewriter;

import java.io.IOException;
import java.io.Writer;

public class CodeWriter implements AutoCloseable {

    private final Writer output;

    public CodeWriter(Writer output) {
        this.output = output;
    }

    public void writePushConstant(int value) throws IOException {
        output.write("@" + value + "\n");
        output.write("D=A\n");

        output.write("@SP\n");
        output.write("A=M\n");
        output.write("M=D\n");

        output.write("@SP\n");
        output.write("M=M+1\n");
    }

    public void writeArithmetic(String command) throws IOException {

        switch (command) {

            case "add":
            case "sub":
            case "and":
            case "or":

                // Acessa o segundo operando da pilha
                output.write("@SP\n");
                output.write("AM=M-1\n");
                output.write("D=M\n");

                // Acessa o primeiro operando e executa a operação
                output.write("A=A-1\n");

                switch (command) {
                    case "add":
                        output.write("M=M+D\n");
                        break;

                    case "sub":
                        output.write("M=M-D\n");
                        break;

                    case "and":
                        output.write("M=M&D\n");
                        break;

                    case "or":
                        output.write("M=M|D\n");
                        break;
                }
                break;

            case "neg":
                output.write("@SP\n");
                output.write("A=M-1\n");
                output.write("M=-M\n");
                break;

            case "not":
                output.write("@SP\n");
                output.write("A=M-1\n");
                output.write("M=!M\n");
                break;

            default:
                throw new IllegalArgumentException(
                        "Comando aritmético desconhecido: " + command
                );
        }
    }

    @Override
    public void close() throws IOException {
        output.close();
    }
}
