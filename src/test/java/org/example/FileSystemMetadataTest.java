package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileSystemMetadataTest {

    @TempDir
    Path tempDir;

    @Test
    void copiedFilePreservesModificationTime() throws IOException {
        Path source = tempDir.resolve("test.txt");
        Path destination = Files.createDirectory(tempDir.resolve("dest"));

        Files.writeString(source, "Content");

        FileTime time = FileTime.from(
                Instant.parse("2020-01-01T10:00:00Z"));

        Files.setLastModifiedTime(source, time);

        FileSystemUtil.copyItems(
                new ArrayList<>(List.of(source.toFile())),
                destination.toFile());

        Path copied = destination.resolve("test.txt");

        assertEquals("Content", Files.readString(copied));
        assertEquals(Files.getLastModifiedTime(source),
                Files.getLastModifiedTime(copied));
    }

    @Test
    void copiedDirectoryPreservesModificationTimes()
            throws IOException {

        Path source = Files.createDirectory(tempDir.resolve("folder"));
        Path nested = Files.createDirectory(source.resolve("nested"));
        Path file = nested.resolve("test.txt");

        Path destination = Files.createDirectory(tempDir.resolve("dest"));

        Files.writeString(file, "Content");

        FileTime time = FileTime.from(
                Instant.parse("2020-01-01T10:00:00Z"));

        Files.setLastModifiedTime(file, time);
        Files.setLastModifiedTime(nested, time);
        Files.setLastModifiedTime(source, time);

        FileSystemUtil.copyFolder(
                source.toFile(), destination.toFile());

        Path copied = destination.resolve("folder");

        assertEquals(Files.getLastModifiedTime(source),
                Files.getLastModifiedTime(copied));

        assertEquals(Files.getLastModifiedTime(nested),
                Files.getLastModifiedTime(copied.resolve("nested")));

        assertEquals(Files.getLastModifiedTime(file),
                Files.getLastModifiedTime(
                        copied.resolve("nested/test.txt")));
    }
}
