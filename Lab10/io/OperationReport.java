package io;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class OperationReport implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String operation;
    private final String source;
    private final String details;
    private final LocalDateTime createdAt;

    public OperationReport(String operation, String source, String details) {
        this.operation = operation;
        this.source = source;
        this.details = details;
        this.createdAt = LocalDateTime.now();
    }

    public String getOperation() {
        return operation;
    }

    public String getSource() {
        return source;
    }

    public String getDetails() {
        return details;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return "Operation: " + operation + "\n"
                + "Source: " + source + "\n"
                + "Created: " + createdAt.format(formatter) + "\n"
                + "Details:\n" + details;
    }
}
