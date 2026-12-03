package org.example;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

final class SQLiteFavouritesRepository
        implements FavouritesRepository {

    @Override
    public List<FavouriteEntry> findAll() {
        List<FavouriteEntry> entries = new ArrayList<>();

        try (SQLiteManage sql = new SQLiteManage();
             ResultSet rows = sql.getTableContent(
                     SQLiteManage.FAVOURITES_TABLE)) {

            if (rows == null) {
                throw new IllegalStateException(
                        "Could not load favourites");
            }

            while (rows.next()) {
                entries.add(new FavouriteEntry(
                        rows.getBoolean("isShortcut"),
                        rows.getString("FolderPath")));
            }
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Could not load favourites", e);
        }

        return entries;
    }

    @Override
    public void save(boolean shortcut,
                     String displayName, String filePath) {

        try (SQLiteManage sql = new SQLiteManage()) {
            sql.insertRowIntoFavourites(
                    shortcut, displayName, filePath);
        }
    }

    @Override
    public void remove(boolean shortcut, String filePath) {
        try (SQLiteManage sql = new SQLiteManage()) {
            sql.removeFromFavouriteTable(filePath, shortcut);
        }
    }
}
