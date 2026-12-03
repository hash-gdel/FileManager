package org.example;

import java.awt.Color;
import java.io.File;
import java.util.List;
import java.util.Map;

public final class DatabasesUtil {

    private static final TagService TAGS = new TagService();

    private static final FavouritesService FAVOURITES =
            new FavouritesService();

    public static void initDatabaseData() {
        SQLiteManage sql = new SQLiteManage();

        ensureTableExists(sql, SQLiteManage.TAG_INFO_TABLE);
        ensureTableExists(sql, SQLiteManage.TAG_TABLE);
        ensureTableExists(sql, SQLiteManage.FAVOURITES_TABLE);

        TAGS.loadTagInfoData(
                sql.getTableContent(SQLiteManage.TAG_INFO_TABLE));

        TAGS.loadTagsData(
                sql.getTableContent(SQLiteManage.TAG_TABLE))
                .forEach(DatabasesUtil::removeFileFromTables);

        FAVOURITES.loadFavouritesData(
                sql.getTableContent(SQLiteManage.FAVOURITES_TABLE))
                .forEach(DatabasesUtil::removeFileFromTables);

        if (FAVOURITES.getShortcutData().isEmpty()) {
            FAVOURITES.initShortcuts(sql);
        }

        sql.closeConnection();
    }

    private static void ensureTableExists(
            SQLiteManage sql, String table) {

        if (!sql.checkTableExist(table)) {
            sql.createNewTable(table);
        }
    }

    private static void removeFileFromTables(String filePath) {
        SQLiteManage sql = new SQLiteManage();
        sql.removeFile(filePath);
        sql.closeConnection();
    }

    public static void newTag(String tagName) {
        TAGS.newTag(tagName);
    }

    public static void newTag(String tagName, String tagColor) {
        TAGS.newTag(tagName, tagColor);
    }

    public static void deleteTag(String tagName) {
        TAGS.deleteTag(tagName)
                .forEach(DatabasesUtil::removeFileFromTables);
    }

    public static void newFileTag(String tagName, String filePath) {
        TAGS.newFileTag(tagName, filePath);
    }

    public static void removeTagFromFile(String filePath, String tag) {
        TAGS.removeTagFromFile(filePath, tag);
    }

    public static List<String> getSubsTags(File file) {
        return TAGS.getSubsTags(file);
    }

    public static String getTagStringFromID(int tagId) {
        return TAGS.getTagStringFromID(tagId);
    }

    public static int getTagIdFromString(String tag) {
        return TAGS.getTagIdFromString(tag);
    }

    public static boolean tagExist(String tagName) {
        return TAGS.tagExist(tagName);
    }

    public static String getColorFromTag(String tag) {
        return TAGS.getColorFromTag(tag);
    }

    public static Map<String, List<Integer>> getFilesTagMap() {
        return TAGS.getFilesTagMap();
    }

    public static Map<String, Integer> getTagsMap() {
        return TAGS.getTagsMap();
    }

    public static Map<String, String> getTagsColorMap() {
        return TAGS.getTagsColorMap();
    }

    public static List<File> getFilesFromTags(List<String> selectedTags) {
        return TAGS.getFilesFromTags(selectedTags);
    }

    public static String generateNewColor() {
        return TAGS.generateNewColor();
    }

    public static String colorToHEX(Color color) {
        return TagColorGenerator.colorToHEX(color);
    }

    public static void addFavourite(String displayName, String filePath) {
        FAVOURITES.addFavourite(displayName, filePath);
    }

    public static void removeFavourite(String filePath) {
        FAVOURITES.removeFavourite(filePath);
    }

    public static boolean isFileFavourite(File file) {
        return FAVOURITES.isFileFavourite(file);
    }

    public static List<File> getFavouritesData() {
        return FAVOURITES.getFavouritesData();
    }

    public static void addShortcut(String displayName, String filePath) {
        FAVOURITES.addShortcut(displayName, filePath);
    }

    public static void removeShortcut(String displayName, String filePath) {
        FAVOURITES.removeShortcut(displayName, filePath);
    }

    public static List<File> getShortcutData() {
        return FAVOURITES.getShortcutData();
    }
}
