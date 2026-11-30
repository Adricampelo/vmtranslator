
package codewriter;

import java.io.IOException;
import java.io.Writer;

public class CodeWriter implements AutoCloseable {

    private final Writer output;
    private int labelCounter = 0;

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

            case "eq":
                writeComparison("JEQ");
                break;

            case "gt":
                writeComparison("JGT");
                break;

            case "lt":
                writeComparison("JLT");
                break;

            default:
                throw new IllegalArgumentException(
                        "Comando aritmético desconhecido: " + command
                );
        }
    }


    private void writeComparison(String jump) throws IOException {
        int label = labelCounter++;

        String trueLabel = "COMP_TRUE_" + label;
        String endLabel = "COMP_END_" + label;

        // Retira o valor do topo da pilha
        output.write("@SP\n");
        output.write("AM=M-1\n");
        output.write("D=M\n");

        // Calcula o primeiro valor menos o segundo
        output.write("A=A-1\n");
        output.write("D=M-D\n");

        // Salta para o rótulo verdadeiro se a condição for satisfeita
        output.write("@" + trueLabel + "\n");
        output.write("D;" + jump + "\n");

        // Resultado falso: 0
        output.write("@SP\n");
        output.write("A=M-1\n");
        output.write("M=0\n");

        // Pula o bloco verdadeiro
        output.write("@" + endLabel + "\n");
        output.write("0;JMP\n");

        // Resultado verdadeiro: -1
        output.write("(" + trueLabel + ")\n");
        output.write("@SP\n");
        output.write("A=M-1\n");
        output.write("M=-1\n");


        output.write("(" + endLabel + ")\n");
    }


    @Override
    public void close() throws IOException {
        output.close();
    }
}
