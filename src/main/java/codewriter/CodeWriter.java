package codewriter;

import java.io.IOException;
import java.io.Writer;

public class CodeWriter implements AutoCloseable {

    private final Writer output;
    private int labelCounter = 0;
    private String fileName;


    private String currentFunction = "global";

    public CodeWriter(Writer output) {
        this.output = output;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName.replaceFirst("\\.vm$", "");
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


    public void writePushPop(String command, String segment, int index)
            throws IOException {

        if (!command.equals("push") && !command.equals("pop")) {
            throw new IllegalArgumentException(
                    "Comando inválido: " + command
            );
        }

        if (index < 0 || index > 32767) {
            throw new IllegalArgumentException(
                    "Índice inválido: " + index
            );
        }

        if (segment.equals("constant")) {
            if (command.equals("pop")) {
                throw new IllegalArgumentException(
                        "Não é permitido executar pop constant."
                );
            }

            writePushConstant(index);
            return;
        }

        switch (segment) {
            case "local":
            case "argument":
            case "this":
            case "that":
                writeBaseSegment(command, segment, index);
                break;

            case "temp":
                if (index > 7) {
                    throw new IllegalArgumentException(
                            "Índice do segmento temp deve estar entre 0 e 7."
                    );
                }
                writeFixedSegment(command, 5 + index);
                break;

            case "pointer":
                if (index > 1) {
                    throw new IllegalArgumentException(
                            "Índice do segmento pointer deve ser 0 ou 1."
                    );
                }
                writeFixedSegment(command, 3 + index);
                break;

            case "static":
                if (index > 239) {
                    throw new IllegalArgumentException(
                            "Índice do segmento static deve estar entre 0 e 239."
                    );
                }

                if (fileName == null || fileName.isBlank()) {
                    throw new IllegalStateException(
                            "Nome do arquivo não definido para o segmento static."
                    );
                }

                writeStaticSegment(command, index);
                break;

            default:
                throw new IllegalArgumentException(
                        "Segmento desconhecido: " + segment
                );
        }
    }

    private void writeBaseSegment(
            String command, String segment, int index
    ) throws IOException {

        String base;

        switch (segment) {
            case "local":
                base = "LCL";
                break;
            case "argument":
                base = "ARG";
                break;
            case "this":
                base = "THIS";
                break;
            case "that":
                base = "THAT";
                break;
            default:
                throw new IllegalArgumentException("Segmento inválido.");
        }

        if (command.equals("push")) {
            output.write("@" + base + "\n");
            output.write("D=M\n");
            output.write("@" + index + "\n");
            output.write("A=D+A\n");
            output.write("D=M\n");

            writePushD();

        } else {
            // Calcula o endereço de destino
            output.write("@" + base + "\n");
            output.write("D=M\n");
            output.write("@" + index + "\n");
            output.write("D=D+A\n");
            output.write("@R13\n");
            output.write("M=D\n");

            // Retira o valor do topo da pilha
            writePopD();

            // Armazena no endereço calculado
            output.write("@R13\n");
            output.write("A=M\n");
            output.write("M=D\n");
        }
    }

    private void writeFixedSegment(String command, int address)
            throws IOException {

        if (command.equals("push")) {
            output.write("@" + address + "\n");
            output.write("D=M\n");

            writePushD();

        } else {
            writePopD();

            output.write("@" + address + "\n");
            output.write("M=D\n");
        }
    }

    private void writeStaticSegment(String command, int index)
            throws IOException {

        String symbol = fileName + "." + index;

        if (command.equals("push")) {
            output.write("@" + symbol + "\n");
            output.write("D=M\n");

            writePushD();

        } else {
            writePopD();

            output.write("@" + symbol + "\n");
            output.write("M=D\n");
        }
    }

    private void writePushD() throws IOException {
        output.write("@SP\n");
        output.write("A=M\n");
        output.write("M=D\n");
        output.write("@SP\n");
        output.write("M=M+1\n");
    }

    private void writePopD() throws IOException {
        output.write("@SP\n");
        output.write("AM=M-1\n");
        output.write("D=M\n");
    }


    // Controle de fluxo: label, goto e if-goto

    public void writeLabel(String label) throws IOException {
        output.write("(" + scopedLabel(label) + ")\n");
    }

    public void writeGoto(String label) throws IOException {
        output.write("@" + scopedLabel(label) + "\n");
        output.write("0;JMP\n");
    }

    public void writeIf(String label) throws IOException {
        // Desempilha a condição e salta se ela for diferente de zero
        writePopD();

        output.write("@" + scopedLabel(label) + "\n");
        output.write("D;JNE\n");
    }


    private String scopedLabel(String label) {
        if (label == null || !label.matches("[A-Za-z_.:][A-Za-z0-9_.:]*")) {
            throw new IllegalArgumentException(
                    "Rótulo inválido: " + label
            );
        }

        return currentFunction + "$" + label;
    }

    @Override
    public void close() throws IOException {
        output.close();
    }
}