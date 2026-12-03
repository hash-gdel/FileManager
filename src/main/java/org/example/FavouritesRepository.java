package org.example;

import java.util.List;

interface FavouritesRepository {

    record FavouriteEntry(boolean shortcut, String filePath) {}

    List<FavouriteEntry> findAll();

    void save(boolean shortcut, String displayName, String filePath);

    void remove(boolean shortcut, String filePath);
}
