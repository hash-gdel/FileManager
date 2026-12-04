package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;

import java.nio.file.Path;
import java.nio.file.Files;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

@EnabledOnOs({OS.MAC, OS.LINUX})
class SQLiteRepositoryTest {

    @TempDir
    Path tempDir;

    private String originalHome;

    @BeforeEach
    void setup() {
        originalHome = System.getProperty("user.home");
        System.setProperty("user.home", tempDir.toString());

        try (SQLiteManage sql = new SQLiteManage()) {
            sql.createNewTable(SQLiteManage.TAG_INFO_TABLE);
            sql.createNewTable(SQLiteManage.TAG_TABLE);
            sql.createNewTable(SQLiteManage.FAVOURITES_TABLE);
        }
    }

    @AfterEach
    void restoreHome() {
        System.setProperty("user.home", originalHome);
    }

    @Test
    void serviceUsesActualDatabaseGeneratedId() throws Exception {
        TagRepository repository = new SQLiteTagRepository();

        int firstId = repository.createTag("First", "#123456");

        TagService service = new TagService(repository);
        service.reload();

        int secondId = new SQLiteTagRepository()
                .createTag("Second", "#654321");

        service.newTag("Third", "#112233");

        int thirdId = service.getTagIdFromString("Third");

        assertNotEquals(firstId, thirdId);
        assertNotEquals(secondId, thirdId);

        assertTrue(new SQLiteTagRepository().findAllTags()
                .contains(new TagRepository.TagData(
                        thirdId, "Third", "#112233")));

        String filePath = Files.createFile(
                tempDir.resolve("document.txt")).toString();

        service.newFileTag("Third", filePath);

        assertEquals(
                List.of(new TagRepository.FileTag(thirdId, filePath)),
                new SQLiteTagRepository().findAllAssociations());
    }

    @Test
    void deletingAssociationsPreservesUnrelatedTags() {
        TagRepository repository = new SQLiteTagRepository();

        int work = repository.createTag("Work", "#123456");
        int personal = repository.createTag("Personal", "#654321");

        String first = tempDir.resolve("first.txt").toString();
        String second = tempDir.resolve("second.txt").toString();

        repository.addAssociation(work, first);
        repository.addAssociation(work, second);
        repository.addAssociation(personal, first);

        repository.removeAssociation(work, first);

        assertEquals(
                Set.of(
                        new TagRepository.FileTag(work, second),
                        new TagRepository.FileTag(personal, first)),
                new HashSet<>(
                        new SQLiteTagRepository().findAllAssociations()));

        repository.deleteTag("Work", work);

        assertEquals(
                List.of(new TagRepository.FileTag(personal, first)),
                new SQLiteTagRepository().findAllAssociations());

        assertEquals(
                List.of(new TagRepository.TagData(
                        personal, "Personal", "#654321")),
                new SQLiteTagRepository().findAllTags());
    }

    @Test
    void shortcutAndFavouriteAreIndependent() {
        FavouritesRepository repository =
                new SQLiteFavouritesRepository();

        String path = tempDir.resolve("folder").toString();

        repository.save(true, "Folder", path);
        repository.save(false, "Folder", path);

        assertEquals(
                Set.of(
                        new FavouritesRepository.FavouriteEntry(true, path),
                        new FavouritesRepository.FavouriteEntry(false, path)),
                new HashSet<>(
                        new SQLiteFavouritesRepository().findAll()));

        repository.remove(true, path);

        assertEquals(
                List.of(new FavouritesRepository.FavouriteEntry(false, path)),
                new SQLiteFavouritesRepository().findAll());

        repository.remove(false, path);

        assertTrue(
                new SQLiteFavouritesRepository().findAll().isEmpty());
    }

    @Test
    void invalidTagInsertionReportsFailure() {
        TagRepository repository = new SQLiteTagRepository();

        assertThrows(IllegalStateException.class,
                () -> repository.createTag(null, "#123456"));

        assertTrue(repository.findAllTags().isEmpty());
    }

    @Test
    void missingTablesReportFailure() {
        System.setProperty("user.home",
                tempDir.resolve("uninitialized").toString());

        TagRepository tags = new SQLiteTagRepository();
        FavouritesRepository favourites =
                new SQLiteFavouritesRepository();

        assertThrows(IllegalStateException.class,
                tags::findAllTags);

        assertThrows(IllegalStateException.class,
                tags::findAllAssociations);

        assertThrows(IllegalStateException.class,
                favourites::findAll);
    }
}
