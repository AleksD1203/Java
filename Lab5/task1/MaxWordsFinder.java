package task1;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class MaxWordsFinder {

    public static class Result {
        private final int lineNumber;
        private final int wordCount;
        private final String text;

        public Result(int lineNumber, int wordCount, String text) {
            this.lineNumber = lineNumber;
            this.wordCount = wordCount;
            this.text = text;
        }

        public int getLineNumber() {
            return lineNumber;
        }

        public int getWordCount() {
            return wordCount;
        }

        public String getText() {
            return text;
        }
    }

    public Result findMaxWordsLine(String filePath) throws IOException {
        Result best = null;

        try (BufferedReader reader = Files.newBufferedReader(Path.of(filePath), StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }

                int count = trimmed.split("\\s+").length;
                if (best == null || count > best.getWordCount()) {
                    best = new Result(lineNumber, count, line);
                }
            }
        }

        return best;
    }
}