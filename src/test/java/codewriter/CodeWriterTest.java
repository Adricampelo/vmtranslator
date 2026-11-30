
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


    @Test
    void deveTraduzirEq() throws IOException {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            writer.writeArithmetic("eq");
        }

        assertEquals("""
            @SP
            AM=M-1
            D=M
            A=A-1
            D=M-D
            @COMP_TRUE_0
            D;JEQ
            @SP
            A=M-1
            M=0
            @COMP_END_0
            0;JMP
            (COMP_TRUE_0)
            @SP
            A=M-1
            M=-1
            (COMP_END_0)
            """, output.toString());
    }

    @Test
    void deveTraduzirGt() throws IOException {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            writer.writeArithmetic("gt");
        }

        assertTrue(output.toString().contains("D;JGT"));
    }

    @Test
    void deveTraduzirLt() throws IOException {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            writer.writeArithmetic("lt");
        }

        assertTrue(output.toString().contains("D;JLT"));
    }

    @Test
    void deveGerarRotulosUnicos() throws IOException {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            writer.writeArithmetic("eq");
            writer.writeArithmetic("gt");
        }

        String assembly = output.toString();

        assertTrue(assembly.contains("(COMP_TRUE_0)"));
        assertTrue(assembly.contains("(COMP_END_0)"));
        assertTrue(assembly.contains("(COMP_TRUE_1)"));
        assertTrue(assembly.contains("(COMP_END_1)"));
    }


}
