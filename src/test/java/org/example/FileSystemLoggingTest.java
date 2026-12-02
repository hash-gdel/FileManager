package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.*;

import static org.junit.jupiter.api.Assertions.*;

class FileSystemLoggingTest {

    @TempDir
    Path tempDir;

    @Test
    void failedMoveProducesWarningAndPreservesSource() throws IOException {
        Path source = Files.createFile(tempDir.resolve("test.txt"));
        Path invalid = Files.createFile(tempDir.resolve("invalid"));

        Logger logger = Logger.getLogger(FileSystemUtil.class.getName());
        List<LogRecord> records = new ArrayList<>();

        Handler handler = new Handler() {
            @Override
            public void publish(LogRecord record) {
                records.add(record);
            }

            @Override
            public void flush() {}

            @Override
            public void close() {}
        };

        Level previousLevel = logger.getLevel();
        boolean previousParentHandlers = logger.getUseParentHandlers();

        handler.setLevel(Level.ALL);
        logger.setLevel(Level.ALL);
        logger.setUseParentHandlers(false);
        logger.addHandler(handler);

        try {
            FileSystemUtil.moveItems(
                    List.of(source.toFile()), invalid.toFile());

            assertAll(
                () -> assertTrue(Files.exists(source)),

                () -> assertTrue(records.stream().anyMatch(record ->
                        record.getLevel() == Level.WARNING
                        && record.getMessage().contains("move")
                        && record.getThrown() == null)),

                () -> assertTrue(records.stream().anyMatch(record ->
                        record.getLevel() == Level.FINE
                        && record.getThrown() instanceof IOException))
            );
        } finally {
            logger.removeHandler(handler);
            logger.setLevel(previousLevel);
            logger.setUseParentHandlers(previousParentHandlers);
        }
    }
}
