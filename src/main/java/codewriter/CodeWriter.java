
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

    @Override
    public void close() throws IOException {
        output.close();
    }
}
