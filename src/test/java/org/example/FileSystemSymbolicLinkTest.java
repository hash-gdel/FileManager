package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class FileSystemSymbolicLinkTest {

    @TempDir
    Path tempDir;

    private void createLink(Path link, Path target) {
        try {
            Files.createSymbolicLink(link, target);
        } catch (IOException | UnsupportedOperationException e) {
            assumeTrue(false, "Symbolic links unavailable");
        }
    }

    @Test
    void deletingDirectoryPreservesExternalTarget()
            throws IOException {

        Path external = Files.createDirectory(
                tempDir.resolve("external"));

        Path file = external.resolve("test.txt");
        Files.writeString(file, "Protected");

        Path source = Files.createDirectory(
                tempDir.resolve("source"));

        createLink(source.resolve("link"), external);

        assertTrue(FileSystemUtil.deleteItem(source.toFile()));

        assertFalse(Files.exists(source));
        assertEquals("Protected", Files.readString(file));
    }

    @Test
    void copyingDirectoryPreservesSymbolicLink()
            throws IOException {

        Path external = Files.createDirectory(
                tempDir.resolve("external"));

        Files.writeString(external.resolve("test.txt"), "Content");

        Path source = Files.createDirectory(
                tempDir.resolve("source"));

        Path destination = Files.createDirectory(
                tempDir.resolve("dest"));

        createLink(source.resolve("link"), external);

        FileSystemUtil.copyFolder(
                source.toFile(), destination.toFile());

        Path copiedLink = destination.resolve("source/link");

        assertTrue(Files.isSymbolicLink(copiedLink));
        assertEquals(external, Files.readSymbolicLink(copiedLink));
        assertEquals("Content",
                Files.readString(external.resolve("test.txt")));
    }

    @Test
    void copyingBrokenLinkPreservesLink() throws IOException {
        Path link = tempDir.resolve("link");
        Path target = Path.of("missing.txt");

        Path destination = Files.createDirectory(
                tempDir.resolve("dest"));

        createLink(link, target);

        FileSystemUtil.copyItems(
                new ArrayList<>(List.of(link.toFile())),
                destination.toFile());

        Path copied = destination.resolve("link");

        assertTrue(Files.isSymbolicLink(copied));
        assertEquals(target, Files.readSymbolicLink(copied));
        assertTrue(Files.isSymbolicLink(link));
    }

    @Test
    void movingSymbolicLinkPreservesTarget() throws IOException {
        Path target = tempDir.resolve("test.txt");
        Files.writeString(target, "Protected");

        Path link = tempDir.resolve("link");

        Path destination = Files.createDirectory(
                tempDir.resolve("dest"));

        createLink(link, target);

        FileSystemUtil.moveItems(
                List.of(link.toFile()), destination.toFile());

        Path moved = destination.resolve("link");

        assertFalse(Files.isSymbolicLink(link));
        assertTrue(Files.isSymbolicLink(moved));
        assertEquals(target, Files.readSymbolicLink(moved));
        assertEquals("Protected", Files.readString(target));
    }

    @Test
    void descendantAliasIsRejected() throws IOException {
        Path source = Files.createDirectory(
                tempDir.resolve("source"));

        Path child = Files.createDirectory(
                source.resolve("child"));

        Path file = source.resolve("test.txt");
        Files.writeString(file, "Original");

        Path alias = tempDir.resolve("alias");
        createLink(alias, child);

        assertThrows(IOException.class, () ->
                FileSystemUtil.copyFolder(
                        source.toFile(), alias.toFile()));

        assertFalse(Files.exists(child.resolve("source")));
        assertEquals("Original", Files.readString(file));
    }

    @Test
    void overlappingSelectionThroughAliasIsRejected()
            throws IOException {

        Path source = Files.createDirectory(
                tempDir.resolve("source"));

        Path child = source.resolve("test.txt");
        Files.writeString(child, "Original");

        Path alias = tempDir.resolve("alias");
        createLink(alias, source);

        Path destination = Files.createDirectory(
                tempDir.resolve("dest"));

        FileSystemUtil.moveItems(
                List.of(source.toFile(),
                        alias.resolve("test.txt").toFile()),
                destination.toFile());

        assertEquals("Original", Files.readString(child));

        try (var entries = Files.list(destination)) {
            assertEquals(0L, entries.count());
        }
    }
}
