
package codewriter;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
