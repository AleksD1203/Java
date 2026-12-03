package task3;

import java.io.FilterReader;
import java.io.IOException;
import java.io.Reader;

public class DecryptingReader extends FilterReader {
    private final int keyShift;

    public DecryptingReader(Reader in, char key) {
        super(in);
        this.keyShift = key;
    }

    @Override
    public int read() throws IOException {
        int ch = super.read();
        if (ch == -1) {
            return -1;
        }
        return (ch - keyShift) & 0xFFFF;
    }

    @Override
    public int read(char[] cbuf, int off, int len) throws IOException {
        int count = super.read(cbuf, off, len);
        if (count == -1) {
            return -1;
        }
        for (int i = off; i < off + count; i++) {
            cbuf[i] = (char) ((cbuf[i] - keyShift) & 0xFFFF);
        }
        return count;
    }
}