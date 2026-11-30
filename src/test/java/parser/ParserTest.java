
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

    @Test
    void deveIdentificarComandosDeFluxo() throws IOException {
        Path arquivo = tempDir.resolve("Fluxo.vm");

        Files.writeString(arquivo, """
                label LOOP
                goto LOOP
                if-goto LOOP
                """);

        Parser parser = new Parser(arquivo);

        String[] tipos = {"C_LABEL", "C_GOTO", "C_IF"};

        for (String tipo : tipos) {
            assertTrue(parser.hasMoreCommands());
            parser.advance();

            assertEquals(tipo, parser.commandType());
            assertEquals("LOOP", parser.arg1());
        }

        assertFalse(parser.hasMoreCommands());
    }

    @Test
    void deveIdentificarComandosFunctionECall() throws IOException {
        Path arquivo = tempDir.resolve("Funcoes.vm");

        Files.writeString(arquivo, """
                function Main.main 2
                call Main.main 2
                """);

        Parser parser = new Parser(arquivo);

        parser.advance();

        assertEquals("C_FUNCTION", parser.commandType());
        assertEquals("Main.main", parser.arg1());
        assertEquals(2, parser.arg2());

        parser.advance();

        assertEquals("C_CALL", parser.commandType());
        assertEquals("Main.main", parser.arg1());
        assertEquals(2, parser.arg2());

        assertFalse(parser.hasMoreCommands());
    }

    @Test
    void deveIdentificarReturnSemArgumentos() throws IOException {
        Path arquivo = tempDir.resolve("Return.vm");

        Files.writeString(arquivo, "return");

        Parser parser = new Parser(arquivo);

        parser.advance();

        assertEquals("C_RETURN", parser.commandType());

        assertThrows(
                IllegalStateException.class,
                parser::arg1
        );

        assertThrows(
                IllegalStateException.class,
                parser::arg2
        );
    }
}
