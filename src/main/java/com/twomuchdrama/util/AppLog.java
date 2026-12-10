package com.twomuchdrama.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;

public final class AppLog {
    public static final Path FILE = Path.of("logs", "catalog.log");

    private AppLog() {
    }

    public static synchronized void log(String message) {
        System.err.println(message);
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, LocalDateTime.now() + "  " + message + System.lineSeparator(),
                    StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignored) {
        }
    }
}
