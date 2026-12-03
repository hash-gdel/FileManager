package org.example;

import java.util.List;

interface TagRepository {

    record TagData(int id, String name, String color) {}

    record FileTag(int tagId, String filePath) {}

    List<TagData> findAllTags();

    List<FileTag> findAllAssociations();

    int createTag(String name, String color);

    void deleteTag(String name, int tagId);

    void addAssociation(int tagId, String filePath);

    void removeAssociation(int tagId, String filePath);
}
