
package codewriter;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.*;
class CodeWriterTest {

    @Test
    void deveTraduzirPushConstant() throws IOException {
        StringWriter output = new StringWriter();

        try (CodeWriter codeWriter = new CodeWriter(output)) {
            codeWriter.writePushConstant(7);
        }

        String assemblyEsperado = """
                @7
                D=A
                @SP
                A=M
                M=D
                @SP
                M=M+1
                """;

        assertEquals(assemblyEsperado, output.toString());
    }

    @Test
    void deveTraduzirOutroValorConstant() throws IOException {
        StringWriter output = new StringWriter();

        try (CodeWriter codeWriter = new CodeWriter(output)) {
            codeWriter.writePushConstant(15);
        }

        assertEquals("""
                @15
                D=A
                @SP
                A=M
                M=D
                @SP
                M=M+1
                """, output.toString());
    }


    @Test
    void deveTraduzirAdd() throws IOException {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            writer.writeArithmetic("add");
        }

        assertEquals("""
            @SP
            AM=M-1
            D=M
            A=A-1
            M=M+D
            """, output.toString());
    }

    @Test
    void deveTraduzirSub() throws IOException {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            writer.writeArithmetic("sub");
        }

        assertEquals("""
            @SP
            AM=M-1
            D=M
            A=A-1
            M=M-D
            """, output.toString());
    }

    @Test
    void deveTraduzirNeg() throws IOException {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            writer.writeArithmetic("neg");
        }

        assertEquals("""
            @SP
            A=M-1
            M=-M
            """, output.toString());
    }

    @Test
    void deveTraduzirAnd() throws IOException {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            writer.writeArithmetic("and");
        }

        assertTrue(output.toString().contains("M=M&D"));
    }

    @Test
    void deveTraduzirOr() throws IOException {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            writer.writeArithmetic("or");
        }

        assertTrue(output.toString().contains("M=M|D"));
    }

    @Test
    void deveTraduzirNot() throws IOException {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            writer.writeArithmetic("not");
        }

        assertEquals("""
            @SP
            A=M-1
            M=!M
            """, output.toString());
    }

    @Test
    void deveRejeitarComandoDesconhecido() {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> writer.writeArithmetic("multiply")
            );
        } catch (IOException e) {
            fail("Não deveria ocorrer erro de escrita.", e);
        }
    }

}
