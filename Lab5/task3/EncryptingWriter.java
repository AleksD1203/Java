package task3;

import java.io.FilterWriter;
import java.io.IOException;
import java.io.Writer;

public class EncryptingWriter extends FilterWriter {
    private final int keyShift;

    public EncryptingWriter(Writer out, char key) {
        super(out);
        this.keyShift = key;
    }

    @Override
    public void write(int c) throws IOException {
        super.write((c + keyShift) & 0xFFFF);
    }

    @Override
    public void write(char[] cbuf, int off, int len) throws IOException {
        char[] encrypted = new char[len];
        for (int i = 0; i < len; i++) {
            encrypted[i] = (char) ((cbuf[off + i] + keyShift) & 0xFFFF);
        }
        super.write(encrypted, 0, len);
    }

    @Override
    public void write(String str, int off, int len) throws IOException {
        char[] encrypted = new char[len];
        for (int i = 0; i < len; i++) {
            encrypted[i] = (char) ((str.charAt(off + i) + keyShift) & 0xFFFF);
        }
        super.write(encrypted, 0, len);
    }
}