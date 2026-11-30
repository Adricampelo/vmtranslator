
package parser;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ParserTest {

    @TempDir
    Path tempDir;

    @Test
    void deveIgnorarComentariosELinhasVazias() throws IOException {
        Path arquivo = tempDir.resolve("Teste.vm");

        Files.writeString(arquivo, """
                // Comentário
                push constant 10

                add // Soma
                """);

        Parser parser = new Parser(arquivo);

        assertTrue(parser.hasMoreCommands());

        parser.advance();
        assertEquals("C_PUSH", parser.commandType());
        assertEquals("constant", parser.arg1());
        assertEquals(10, parser.arg2());

        parser.advance();
        assertEquals("C_ARITHMETIC", parser.commandType());
        assertEquals("add", parser.arg1());

        assertFalse(parser.hasMoreCommands());
    }

    @Test
    void deveIdentificarComandoPop() throws IOException {
        Path arquivo = tempDir.resolve("Pop.vm");

        Files.writeString(arquivo, "pop local 2");

        Parser parser = new Parser(arquivo);

        parser.advance();

        assertEquals("C_POP", parser.commandType());
        assertEquals("local", parser.arg1());
        assertEquals(2, parser.arg2());
    }
}
