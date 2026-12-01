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


    @Test
    void deveTraduzirPushLocal() throws IOException {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            writer.writePushPop("push", "local", 2);
        }

        assertEquals("""
            @LCL
            D=M
            @2
            A=D+A
            D=M
            @SP
            A=M
            M=D
            @SP
            M=M+1
            """, output.toString());
    }

    @Test
    void deveTraduzirPopArgument() throws IOException {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            writer.writePushPop("pop", "argument", 1);
        }

        assertEquals("""
            @ARG
            D=M
            @1
            D=D+A
            @R13
            M=D
            @SP
            AM=M-1
            D=M
            @R13
            A=M
            M=D
            """, output.toString());
    }

    @Test
    void deveTraduzirPushThis() throws IOException {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            writer.writePushPop("push", "this", 0);
        }

        assertTrue(output.toString().contains("@THIS"));
        assertTrue(output.toString().contains("A=D+A"));
    }

    @Test
    void deveTraduzirPopThat() throws IOException {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            writer.writePushPop("pop", "that", 3);
        }

        assertTrue(output.toString().contains("@THAT"));
        assertTrue(output.toString().contains("@R13"));
    }

    @Test
    void deveTraduzirPushTemp() throws IOException {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            writer.writePushPop("push", "temp", 3);
        }

        assertTrue(output.toString().startsWith("@8\nD=M\n"));
    }

    @Test
    void deveTraduzirPopPointer() throws IOException {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            writer.writePushPop("pop", "pointer", 1);
        }

        assertTrue(output.toString().contains("@4\nM=D\n"));
    }

    @Test
    void deveTraduzirPushStatic() throws IOException {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            writer.setFileName("Main.vm");
            writer.writePushPop("push", "static", 2);
        }

        assertTrue(output.toString().startsWith("@Main.2\nD=M\n"));
    }

    @Test
    void deveTraduzirPopStatic() throws IOException {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            writer.setFileName("Main.vm");
            writer.writePushPop("pop", "static", 3);
        }

        assertTrue(output.toString().contains("@Main.3\nM=D\n"));
    }

    @Test
    void deveRejeitarPopConstant() {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> writer.writePushPop("pop", "constant", 1)
            );
        } catch (IOException e) {
            fail("Não deveria ocorrer erro de escrita.", e);
        }
    }

    @Test
    void deveRejeitarIndiceInvalidoDePointer() {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> writer.writePushPop("push", "pointer", 2)
            );
        } catch (IOException e) {
            fail("Não deveria ocorrer erro de escrita.", e);
        }
    }


    @Test
    void deveTraduzirLabel() throws IOException {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            writer.writeLabel("LOOP_START");
        }

        assertEquals("(global$LOOP_START)\n", output.toString());
    }

    @Test
    void deveTraduzirGoto() throws IOException {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            writer.writeGoto("LOOP_START");
        }

        assertEquals("""
                @global$LOOP_START
                0;JMP
                """, output.toString());
    }

    @Test
    void deveTraduzirIfGoto() throws IOException {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            writer.writeIf("END");
        }

        assertEquals("""
                @SP
                AM=M-1
                D=M
                @global$END
                D;JNE
                """, output.toString());
    }

    @Test
    void deveRejeitarRotuloInvalido() {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> writer.writeLabel("1INVALIDO")
            );
            assertThrows(
                    IllegalArgumentException.class,
                    () -> writer.writeGoto("com espaço")
            );
        } catch (IOException e) {
            fail("Não deveria ocorrer erro de escrita.", e);
        }
    }


    @Test
    void deveTraduzirFunctionSemVariaveisLocais() throws IOException {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            writer.writeFunction("Main.main", 0);
        }

        assertEquals("(Main.main)\n", output.toString());
    }

    @Test
    void deveInicializarVariaveisLocaisComZero() throws IOException {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            writer.writeFunction("SimpleFunction.test", 2);
        }

        assertEquals("""
                (SimpleFunction.test)
                @SP
                A=M
                M=0
                @SP
                M=M+1
                @SP
                A=M
                M=0
                @SP
                M=M+1
                """, output.toString());
    }

    @Test
    void deveEscoparRotulosNaFuncaoCorrente() throws IOException {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            writer.writeFunction("Main.f", 0);
            writer.writeLabel("LOOP");
            writer.writeFunction("Main.g", 0);
            writer.writeLabel("LOOP");
        }

        String assembly = output.toString();

        assertTrue(assembly.contains("(Main.f$LOOP)"));
        assertTrue(assembly.contains("(Main.g$LOOP)"));
    }

    @Test
    void deveRejeitarFunctionInvalida() {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> writer.writeFunction("1Main", 0)
            );
            assertThrows(
                    IllegalArgumentException.class,
                    () -> writer.writeFunction("Main.f", -1)
            );
        } catch (IOException e) {
            fail("Não deveria ocorrer erro de escrita.", e);
        }
    }

    @Test
    void deveTraduzirCall() throws IOException {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            writer.writeFunction("Main.main", 0);
            writer.writeCall("Main.soma", 2);
        }

        assertEquals("""
                (Main.main)
                @Main.main$ret.0
                D=A
                @SP
                A=M
                M=D
                @SP
                M=M+1
                @LCL
                D=M
                @SP
                A=M
                M=D
                @SP
                M=M+1
                @ARG
                D=M
                @SP
                A=M
                M=D
                @SP
                M=M+1
                @THIS
                D=M
                @SP
                A=M
                M=D
                @SP
                M=M+1
                @THAT
                D=M
                @SP
                A=M
                M=D
                @SP
                M=M+1
                @SP
                D=M
                @7
                D=D-A
                @ARG
                M=D
                @SP
                D=M
                @LCL
                M=D
                @Main.soma
                0;JMP
                (Main.main$ret.0)
                """, output.toString());
    }

    @Test
    void deveGerarRotulosDeRetornoUnicos() throws IOException {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            writer.writeFunction("Main.main", 0);
            writer.writeCall("Main.f", 0);
            writer.writeCall("Main.f", 0);
        }

        String assembly = output.toString();

        assertTrue(assembly.contains("(Main.main$ret.0)"));
        assertTrue(assembly.contains("(Main.main$ret.1)"));
    }

    @Test
    void deveRejeitarCallInvalido() {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> writer.writeCall("Main.f", -1)
            );
            assertThrows(
                    IllegalArgumentException.class,
                    () -> writer.writeCall("com espaço", 0)
            );
        } catch (IOException e) {
            fail("Não deveria ocorrer erro de escrita.", e);
        }
    }

    @Test
    void deveTraduzirReturn() throws IOException {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            writer.writeReturn();
        }

        assertEquals("""
                @LCL
                D=M
                @R13
                M=D
                @5
                A=D-A
                D=M
                @R14
                M=D
                @SP
                AM=M-1
                D=M
                @ARG
                A=M
                M=D
                @ARG
                D=M+1
                @SP
                M=D
                @R13
                AM=M-1
                D=M
                @THAT
                M=D
                @R13
                AM=M-1
                D=M
                @THIS
                M=D
                @R13
                AM=M-1
                D=M
                @ARG
                M=D
                @R13
                AM=M-1
                D=M
                @LCL
                M=D
                @R14
                A=M
                0;JMP
                """, output.toString());
    }


    @Test
    void deveTraduzirBootstrap() throws IOException {
        StringWriter output = new StringWriter();

        try (CodeWriter writer = new CodeWriter(output)) {
            writer.writeInit();
        }

        String assembly = output.toString();

        // SP = 256 logo no início
        assertTrue(assembly.startsWith("""
                // bootstrap
                @256
                D=A
                @SP
                M=D
                """));

        // seguido de um call Sys.init 0 completo
        assertTrue(assembly.contains("@Bootstrap$ret.0\nD=A\n"));
        assertTrue(assembly.contains("@5\nD=D-A\n@ARG\nM=D\n"));
        assertTrue(assembly.contains("@Sys.init\n0;JMP\n"));
        assertTrue(assembly.endsWith("(Bootstrap$ret.0)\n"));
    }
}