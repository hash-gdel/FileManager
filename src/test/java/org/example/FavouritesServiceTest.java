package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FavouritesServiceTest {

    @TempDir
    Path tempDir;

    private static class InMemoryFavouritesRepository
            implements FavouritesRepository {

        private final List<FavouriteEntry> entries =
                new ArrayList<>();

        @Override
        public List<FavouriteEntry> findAll() {
            return List.copyOf(entries);
        }

        @Override
        public void save(boolean shortcut,
                         String displayName, String filePath) {
            entries.add(new FavouriteEntry(shortcut, filePath));
        }

        @Override
        public void remove(boolean shortcut, String filePath) {
            entries.removeIf(entry ->
                    entry.shortcut() == shortcut
                    && entry.filePath().equals(filePath));
        }
    }

    @Test
    void managesFavouritesWithoutSQLite() throws Exception {
        InMemoryFavouritesRepository repository =
                new InMemoryFavouritesRepository();

        FavouritesService service =
                new FavouritesService(repository);

        service.reload();

        File file = Files.createFile(
                tempDir.resolve("document.txt")).toFile();

        service.addFavourite(file.getName(), file.getPath());

        assertTrue(service.isFileFavourite(file));
        assertEquals(1, repository.findAll().size());

        service.reload();

        assertTrue(service.isFileFavourite(file));

        service.removeFavourite(file.getPath());

        assertFalse(service.isFileFavourite(file));
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void distinguishesShortcutsFromFavourites() throws Exception {
        InMemoryFavouritesRepository repository =
                new InMemoryFavouritesRepository();

        FavouritesService service =
                new FavouritesService(repository);

        File folder = Files.createDirectory(
                tempDir.resolve("folder")).toFile();

        repository.save(true, folder.getName(), folder.getPath());

        service.reload();

        assertTrue(service.getShortcutData().contains(folder));
        assertFalse(service.isFileFavourite(folder));

        service.removeShortcut(folder.getName(), folder.getPath());
        service.reload();

        assertFalse(service.getShortcutData().contains(folder));
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void removingShortcutImmediatelyUpdatesService() throws Exception {
        InMemoryFavouritesRepository repository =
                new InMemoryFavouritesRepository();

        FavouritesService service =
                new FavouritesService(repository);

        service.reload();

        File folder = Files.createDirectory(
                tempDir.resolve("folder")).toFile();

        service.addShortcut(folder.getName(), folder.getPath());

        assertTrue(service.getShortcutData().contains(folder));

        service.removeShortcut(folder.getName(), folder.getPath());

        assertFalse(service.getShortcutData().contains(folder));
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void reloadIdentifiesMissingPaths() {
        InMemoryFavouritesRepository repository =
                new InMemoryFavouritesRepository();

        File missing = tempDir.resolve("missing.txt").toFile();

        repository.save(false, missing.getName(), missing.getPath());

        FavouritesService service =
                new FavouritesService(repository);

        List<String> missingPaths = service.reload();

        assertEquals(List.of(missing.getPath()), missingPaths);
        assertFalse(service.isFileFavourite(missing));
    }

    @Test
    void removingShortcutDoesNotRemoveFavourite() throws Exception {
        InMemoryFavouritesRepository repository =
                new InMemoryFavouritesRepository();

        FavouritesService service =
                new FavouritesService(repository);

        service.reload();

        File folder = Files.createDirectory(
                tempDir.resolve("folder")).toFile();

        service.addShortcut(folder.getName(), folder.getPath());
        service.addFavourite(folder.getName(), folder.getPath());

        service.removeShortcut(folder.getName(), folder.getPath());

        assertTrue(service.isFileFavourite(folder));
        assertEquals(1, repository.findAll().size());
        assertFalse(repository.findAll().get(0).shortcut());
    }

}
