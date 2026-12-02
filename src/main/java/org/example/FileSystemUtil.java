package org.example;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import static java.nio.file.FileVisitResult.CONTINUE;
import static java.nio.file.LinkOption.NOFOLLOW_LINKS;

public class FileSystemUtil {

    private static final Logger LOGGER =
            Logger.getLogger(FileSystemUtil.class.getName());

    public static void copyFolder(File folderSrc, File folderDest)
            throws IOException {

        Path source = folderSrc.toPath();

        if (!Files.isDirectory(source, NOFOLLOW_LINKS)) {
            throw new IOException("Source is not a directory");
        }

        Path target = validateDestination(source, folderDest.toPath());
        copyWithStaging(source, target);
    }

    public static boolean deleteItem(File item) {
        try {
            Files.walkFileTree(item.toPath(), new SimpleFileVisitor<Path>() {

                @Override
                public FileVisitResult visitFile(
                        Path file, BasicFileAttributes attrs)
                        throws IOException {

                    Files.delete(file);
                    return CONTINUE;
                }

                @Override
                public FileVisitResult postVisitDirectory(
                        Path directory, IOException exception)
                        throws IOException {

                    if (exception != null) {
                        throw exception;
                    }

                    Files.delete(directory);
                    return CONTINUE;
                }
            });

            LOGGER.fine("Deleted: " + item);
            return true;

        } catch (IOException e) {
            LOGGER.warning("Failed to delete " + item
                    + ": " + e.getMessage());
            LOGGER.log(Level.FINE, "Deletion failure details", e);
            return false;
        }
    }

    public static void moveItems(List<File> items, File destination) {
        try {
            validateMoveSelection(items);
        } catch (IOException e) {
            LOGGER.warning("Move rejected: " + e.getMessage());
            LOGGER.log(Level.FINE, "Selection validation failure", e);
            return;
        }

        for (File file : items) {
            moveItem(file, destination);
        }
    }

    private static void moveItem(File file, File destination) {
        try {
            Path source = file.toPath();
            Path target = validateDestination(
                    source, destination.toPath());

            Path storePath = Files.isSymbolicLink(source)
                    ? source.toAbsolutePath().getParent()
                    : source;

            FileStore sourceStore = Files.getFileStore(storePath);
            FileStore targetStore = Files.getFileStore(target.getParent());

            if (sourceStore.equals(targetStore)) {
                Files.move(source, target);
            } else {
                copyWithStaging(source, target);

                if (!deleteItem(file)) {
                    LOGGER.warning(
                            "Copy completed but source removal failed: "
                                    + file);
                }
            }

        } catch (IOException e) {
            LOGGER.warning("Failed to move " + file
                    + " to " + destination + ": " + e.getMessage());
            LOGGER.log(Level.FINE, "Move failure details", e);
        }
    }

    private static void validateMoveSelection(List<File> items)
            throws IOException {

        List<Path> paths = new ArrayList<>();
        List<Path> requestedPaths = new ArrayList<>();

        for (File item : items) {
            Path source = item.toPath().toAbsolutePath();

            Path resolved;

            if (Files.isSymbolicLink(source)) {
                resolved = source.getParent().toRealPath()
                        .resolve(source.getFileName());
            } else {
                resolved = source.toRealPath();
            }

            Path requested = source.normalize();

            for (int i = 0; i < paths.size(); i++) {
                Path previous = paths.get(i);
                Path previousRequested = requestedPaths.get(i);

                if (resolved.startsWith(previous)
                        || previous.startsWith(resolved)
                        || requested.startsWith(previousRequested)
                        || previousRequested.startsWith(requested)) {
                    throw new IOException(
                            "Overlapping move selection: "
                                    + previous + " and " + resolved);
                }
            }

            paths.add(resolved);
            requestedPaths.add(requested);
        }
    }

    public static void copyItems(ArrayList<File> items, File destination) {
        for (File file : items) {
            copyItem(file, destination);
        }
    }

    private static boolean copyItem(File file, File destination) {
        try {
            Path source = file.toPath();
            Path target = validateDestination(
                    source, destination.toPath());

            copyWithStaging(source, target);

            return true;

        } catch (IOException e) {
            LOGGER.warning("Failed to copy " + file
                    + " to " + destination + ": " + e.getMessage());
            LOGGER.log(Level.FINE, "Copy failure details", e);
            return false;
        }
    }

    private static Path validateDestination(
            Path source, Path destination) throws IOException {

        if (!Files.exists(source, NOFOLLOW_LINKS)) {
            throw new NoSuchFileException(source.toString());
        }

        Path destinationPath = destination.toRealPath();

        if (!Files.isDirectory(destinationPath)) {
            throw new IOException("Destination is not a directory");
        }

        Path name = source.toAbsolutePath().getFileName();

        if (name == null || name.toString().equals(".")
                || name.toString().equals("..")) {
            throw new IOException("Invalid source name");
        }

        Path target = destinationPath.resolve(name);

        if (Files.isDirectory(source, NOFOLLOW_LINKS)
                && target.startsWith(source.toRealPath())) {
            throw new IOException(
                    "Cannot copy a directory into itself");
        }

        if (Files.exists(target, NOFOLLOW_LINKS)) {
            throw new FileAlreadyExistsException(target.toString());
        }

        return target;
    }

    private static void copyWithStaging(Path source, Path target)
            throws IOException {

        Path stagingDirectory = Files.createTempDirectory(
                target.getParent(), ".filemanager-");

        Path stagedItem = stagingDirectory.resolve("content");

        try {
            if (Files.isDirectory(source, NOFOLLOW_LINKS)) {
                copyDirectory(source, stagedItem);
            } else {
                Files.copy(source, stagedItem,
                        StandardCopyOption.COPY_ATTRIBUTES,
                        NOFOLLOW_LINKS);
            }

            Files.move(stagedItem, target);

        } finally {
            deleteItem(stagingDirectory.toFile());
        }
    }

    private static void copyDirectory(Path source, Path target)
            throws IOException {

        Files.walkFileTree(source, new SimpleFileVisitor<Path>() {

            @Override
            public FileVisitResult preVisitDirectory(
                    Path directory, BasicFileAttributes attrs)
                    throws IOException {

                Files.createDirectory(
                        target.resolve(source.relativize(directory)));

                return CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(
                    Path file, BasicFileAttributes attrs)
                    throws IOException {

                Files.copy(
                        file,
                        target.resolve(source.relativize(file)),
                        StandardCopyOption.COPY_ATTRIBUTES,
                        NOFOLLOW_LINKS);

                return CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(
                    Path directory, IOException exception)
                    throws IOException {

                if (exception != null) {
                    throw exception;
                }

                Path copiedDirectory =
                        target.resolve(source.relativize(directory));

                Files.setLastModifiedTime(
                        copiedDirectory,
                        Files.getLastModifiedTime(
                                directory, NOFOLLOW_LINKS));

                return CONTINUE;
            }
        });
    }
}
