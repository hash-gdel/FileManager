package org.example;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

final class SQLiteTagRepository implements TagRepository {

    @Override
    public List<TagData> findAllTags() {
        List<TagData> tags = new ArrayList<>();

        try (SQLiteManage sql = new SQLiteManage();
             ResultSet rows = sql.getTableContent(
                     SQLiteManage.TAG_INFO_TABLE)) {

            if (rows == null) {
                throw new IllegalStateException("Could not load tags");
            }

            while (rows.next()) {
                tags.add(new TagData(
                        rows.getInt("id"),
                        rows.getString("TagName"),
                        rows.getString("TagColor")));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load tags", e);
        }

        return tags;
    }

    @Override
    public List<FileTag> findAllAssociations() {
        List<FileTag> associations = new ArrayList<>();

        try (SQLiteManage sql = new SQLiteManage();
             ResultSet rows = sql.getTableContent(
                     SQLiteManage.TAG_TABLE)) {

            if (rows == null) {
                throw new IllegalStateException(
                        "Could not load tag associations");
            }

            while (rows.next()) {
                associations.add(new FileTag(
                        rows.getInt("TagID"),
                        rows.getString("FilePath")));
            }
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Could not load tag associations", e);
        }

        return associations;
    }

    @Override
    public int createTag(String name, String color) {
        try (SQLiteManage sql = new SQLiteManage()) {
            return sql.insertRowIntoTagInfo(name, color, -1);
        }
    }

    @Override
    public void deleteTag(String name, int tagId) {
        try (SQLiteManage sql = new SQLiteManage()) {
            sql.deleteTag(name, tagId);
        }
    }

    @Override
    public void addAssociation(int tagId, String filePath) {
        try (SQLiteManage sql = new SQLiteManage()) {
            sql.insertRowIntoTag(tagId, filePath);
        }
    }

    @Override
    public void removeAssociation(int tagId, String filePath) {
        try (SQLiteManage sql = new SQLiteManage()) {
            sql.removeTagFromFile(filePath, tagId);
        }
    }
}
