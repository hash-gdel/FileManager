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

class FileSystemSafetyTest {

    @TempDir
    Path tempDir;

    @Test
    void moveToSameDirectoryPreservesFile() throws IOException {
        Path source = tempDir.resolve("test.txt");
        Files.writeString(source, "Original");

        FileSystemUtil.moveItems(
                List.of(source.toFile()), tempDir.toFile());

        assertTrue(Files.exists(source));
        assertEquals("Original", Files.readString(source));
    }

    @Test
    void copyDoesNotOverwriteExistingFile() throws IOException {
        Path source = tempDir.resolve("test.txt");
        Path destination = Files.createDirectory(tempDir.resolve("dest"));
        Path existing = destination.resolve("test.txt");

        Files.writeString(source, "Source");
        Files.writeString(existing, "Existing");

        FileSystemUtil.copyItems(
                new ArrayList<>(List.of(source.toFile())),
                destination.toFile());

        assertEquals("Source", Files.readString(source));
        assertEquals("Existing", Files.readString(existing));
    }

    @Test
    void moveDoesNotOverwriteExistingFile() throws IOException {
        Path source = tempDir.resolve("test.txt");
        Path destination = Files.createDirectory(tempDir.resolve("dest"));
        Path existing = destination.resolve("test.txt");

        Files.writeString(source, "Source");
        Files.writeString(existing, "Existing");

        FileSystemUtil.moveItems(
                List.of(source.toFile()), destination.toFile());

        assertTrue(Files.exists(source));
        assertEquals("Source", Files.readString(source));
        assertEquals("Existing", Files.readString(existing));
    }

    @Test
    void copyDoesNotReplaceExistingFolder() throws IOException {
        Path source = Files.createDirectory(tempDir.resolve("folder"));
        Path destination = Files.createDirectory(tempDir.resolve("dest"));
        Path existing = Files.createDirectory(destination.resolve("folder"));

        Files.writeString(source.resolve("new.txt"), "New");
        Files.writeString(existing.resolve("old.txt"), "Existing");

        FileSystemUtil.copyItems(
                new ArrayList<>(List.of(source.toFile())),
                destination.toFile());

        assertEquals("Existing",
                Files.readString(existing.resolve("old.txt")));
        assertFalse(Files.exists(existing.resolve("new.txt")));
        assertTrue(Files.exists(source.resolve("new.txt")));
    }

    @Test
    void movingFilesWithSameNameDoesNotOverwrite() throws IOException {
        Path first = Files.createDirectory(tempDir.resolve("first"));
        Path second = Files.createDirectory(tempDir.resolve("second"));
        Path destination = Files.createDirectory(tempDir.resolve("dest"));

        Path firstFile = first.resolve("test.txt");
        Path secondFile = second.resolve("test.txt");

        Files.writeString(firstFile, "First");
        Files.writeString(secondFile, "Second");

        FileSystemUtil.moveItems(
                List.of(firstFile.toFile(), secondFile.toFile()),
                destination.toFile());

        assertFalse(Files.exists(firstFile));
        assertEquals("First",
                Files.readString(destination.resolve("test.txt")));
        assertEquals("Second", Files.readString(secondFile));
    }

    @Test
    void deletingSymbolicLinkPreservesTarget() throws IOException {
        Path target = Files.createDirectory(tempDir.resolve("target"));
        Path file = target.resolve("test.txt");
        Files.writeString(file, "Protected");

        Path link = tempDir.resolve("link");

        try {
            Files.createSymbolicLink(link, target);
        } catch (IOException | UnsupportedOperationException e) {
            assumeTrue(false, "Symbolic links unavailable");
        }

        assertTrue(FileSystemUtil.deleteItem(link.toFile()));

        assertFalse(Files.isSymbolicLink(link));
        assertTrue(Files.exists(target));
        assertEquals("Protected", Files.readString(file));
    }

    @Test
    void copyIntoDescendantIsRejected() throws IOException {
        Path source = Files.createDirectory(tempDir.resolve("folder"));
        Path child = Files.createDirectory(source.resolve("child"));

        Files.writeString(source.resolve("test.txt"), "Original");

        FileSystemUtil.copyItems(
                new ArrayList<>(List.of(source.toFile())),
                child.toFile());

        assertFalse(Files.exists(child.resolve("folder")));
        assertEquals("Original",
                Files.readString(source.resolve("test.txt")));
    }

    @Test
    void moveFolderPreservesContents() throws IOException {
        Path source = Files.createDirectory(tempDir.resolve("folder"));
        Path nested = Files.createDirectory(source.resolve("nested"));
        Path destination = Files.createDirectory(tempDir.resolve("dest"));

        Files.writeString(nested.resolve("test.txt"), "Content");

        FileSystemUtil.moveItems(
                List.of(source.toFile()), destination.toFile());

        assertFalse(Files.exists(source));
        assertEquals("Content", Files.readString(
                destination.resolve("folder/nested/test.txt")));
    }
}
