package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class FileSystemRecoveryTest {

    @TempDir
    Path tempDir;

    @Test
    void failedCopyLeavesNoPartialDestination()
            throws IOException {

        Path source = Files.createDirectory(tempDir.resolve("source"));
        Path destination = Files.createDirectory(tempDir.resolve("dest"));

        Path readable = source.resolve("readable.txt");
        Path blocked = source.resolve("blocked.txt");

        Files.writeString(readable, "Readable content");
        Files.writeString(blocked, "Protected content");

        assumeTrue(Files.getFileStore(blocked)
                .supportsFileAttributeView("posix"));

        Set<PosixFilePermission> originalPermissions =
                Files.getPosixFilePermissions(blocked);

        try {
            Files.setPosixFilePermissions(blocked, Set.of());

            assumeTrue(!Files.isReadable(blocked),
                    "Cannot simulate unreadable file");

            FileSystemUtil.copyItems(
                    new ArrayList<>(List.of(source.toFile())),
                    destination.toFile());

            assertTrue(Files.exists(source));
            assertTrue(Files.exists(blocked));

            assertEquals("Readable content",
                    Files.readString(readable));

            assertFalse(Files.exists(destination.resolve("source")));

            try (var entries = Files.list(destination)) {
                assertEquals(0L, entries.count());
            }

        } finally {
            Files.setPosixFilePermissions(
                    blocked, originalPermissions);
        }

        assertEquals("Protected content",
                Files.readString(blocked));
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void overlappingMoveSelectionIsRejected(boolean childFirst)
            throws IOException {

        Path parent = Files.createDirectory(tempDir.resolve("parent"));
        Path child = parent.resolve("child.txt");
        Path destination = Files.createDirectory(tempDir.resolve("dest"));

        Files.writeString(child, "Original content");

        var items = childFirst
                ? List.of(child.toFile(), parent.toFile())
                : List.of(parent.toFile(), child.toFile());

        FileSystemUtil.moveItems(items, destination.toFile());

        assertTrue(Files.exists(parent));

        assertEquals("Original content",
                Files.readString(child));

        try (var entries = Files.list(destination)) {
            assertEquals(0L, entries.count());
        }
    }

    @Test
    void moveDoesNotReplaceExistingDirectory() throws IOException {
        Path source = Files.createDirectory(tempDir.resolve("folder"));
        Path destination = Files.createDirectory(tempDir.resolve("dest"));
        Path existing = Files.createDirectory(destination.resolve("folder"));

        Files.writeString(source.resolve("new.txt"), "Source");
        Files.writeString(existing.resolve("old.txt"), "Existing");

        FileSystemUtil.moveItems(
                List.of(source.toFile()), destination.toFile());

        assertEquals("Source",
                Files.readString(source.resolve("new.txt")));
        assertEquals("Existing",
                Files.readString(existing.resolve("old.txt")));
        assertFalse(Files.exists(existing.resolve("new.txt")));
    }
}
