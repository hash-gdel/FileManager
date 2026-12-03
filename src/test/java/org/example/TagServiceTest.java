package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TagServiceTest {

    @TempDir
    Path tempDir;

    private static class InMemoryTagRepository
            implements TagRepository {

        private final List<TagData> tags = new ArrayList<>();
        private final List<FileTag> associations = new ArrayList<>();
        private int nextId = 42;

        @Override
        public List<TagData> findAllTags() {
            return List.copyOf(tags);
        }

        @Override
        public List<FileTag> findAllAssociations() {
            return List.copyOf(associations);
        }

        @Override
        public int createTag(String name, String color) {
            int id = nextId++;
            tags.add(new TagData(id, name, color));
            return id;
        }

        @Override
        public void deleteTag(String name, int tagId) {
            tags.removeIf(tag -> tag.id() == tagId);
            associations.removeIf(tag -> tag.tagId() == tagId);
        }

        @Override
        public void addAssociation(int tagId, String filePath) {
            associations.add(new FileTag(tagId, filePath));
        }

        @Override
        public void removeAssociation(int tagId, String filePath) {
            associations.removeIf(tag ->
                    tag.tagId() == tagId
                    && tag.filePath().equals(filePath));
        }
    }

    @Test
    void usesRepositoryGeneratedIdentifier() {
        InMemoryTagRepository repository =
                new InMemoryTagRepository();

        TagService service = new TagService(repository);
        service.reload();

        service.newTag("Work", "#123456");

        assertEquals(42, service.getTagIdFromString("Work"));
        assertEquals("#123456", service.getColorFromTag("Work"));
        assertTrue(service.tagExist("Work"));

        assertEquals(42, repository.findAllTags().get(0).id());
    }

    @Test
    void managesAssociationsWithoutSQLite() throws Exception {
        InMemoryTagRepository repository =
                new InMemoryTagRepository();

        TagService service = new TagService(repository);
        service.reload();

        File file = Files.createFile(
                tempDir.resolve("document.txt")).toFile();

        service.newTag("Work", "#123456");
        service.newFileTag("Work", file.getPath());

        assertEquals(List.of("Work"), service.getSubsTags(file));

        service.reload();

        assertEquals(List.of(file),
                service.getFilesFromTags(List.of("Work")));

        service.removeTagFromFile(file.getPath(), "Work");

        assertTrue(service.getSubsTags(file).isEmpty());
        assertTrue(repository.findAllAssociations().isEmpty());

        service.newFileTag("Work", file.getPath());
        service.deleteTag("Work");

        assertFalse(service.tagExist("Work"));
        assertTrue(service.getSubsTags(file).isEmpty());
        assertTrue(repository.findAllAssociations().isEmpty());
    }
}
