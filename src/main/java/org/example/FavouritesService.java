package org.example;

import javax.swing.filechooser.FileSystemView;
import java.io.File;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

final class FavouritesService {

    private static final Logger LOGGER =
            Logger.getLogger(FavouritesService.class.getName());

    private List<File> shortcutFiles;
    private List<File> favouriteFiles;

    List<String> loadFavouritesData(ResultSet resultSet){

        shortcutFiles = new ArrayList<>();
        File file = new File("Favourite"){
            @Override
            public String getName() {
                return "Favourite";
            }
        };
        shortcutFiles.add(file);
        favouriteFiles = new ArrayList<>();
        List<String> toDelete = new ArrayList<>();

        try {
            while (resultSet.next()){
                boolean isShortcut = resultSet.getBoolean("isShortcut");
                String folderPath = resultSet.getString("FolderPath");
                if(!(new File(folderPath)).exists()){
                    toDelete.add(folderPath);
                    continue;
                }
                if(isShortcut){
                    shortcutFiles.add(new File(folderPath));
                }else {
                    favouriteFiles.add(new File(folderPath));
                }
            }
        }catch (Exception e){
            LOGGER.log(Level.SEVERE, "Failed to load favourites and shortcuts", e);
        }
        return toDelete;
    }

    void initShortcuts(SQLiteManage sql){

        List<File> defaultDir = new ArrayList<>();
        FileSystemView fsv = FileSystemView.getFileSystemView();

        File desktop = fsv.getHomeDirectory();
        if(desktop.exists()){defaultDir.add(desktop);}
        File documents = fsv.getDefaultDirectory();
        if(documents.exists()){defaultDir.add(documents);}
        File downloads = new File(System.getProperty("user.home") + "/Downloads");
        if(downloads.exists()){defaultDir.add(downloads);}
        File pictures = new File(System.getProperty("user.home") + "/Pictures");
        if(pictures.exists()){defaultDir.add(pictures);}

        defaultDir.forEach(file -> {
            sql.insertRowIntoFavourites(true, file.getName(), file.getPath());
        });

    }

    boolean isFileFavourite(File file){return favouriteFiles.contains(file);}

    void addShortcut(String displayName, String filePath){
        SQLiteManage sql = new SQLiteManage();
        shortcutFiles.add(new File(filePath));
        sql.insertRowIntoFavourites(true, "", filePath);
        sql.closeConnection();
    }

    void removeShortcut(String displayName, String filePath){
        SQLiteManage sql = new SQLiteManage();
        sql.removeFromFavouriteTable(filePath, true);
        sql.closeConnection();
    }

    void removeFavourite(String filePath){
        SQLiteManage sql = new SQLiteManage();
        sql.removeFromFavouriteTable(filePath, false);
        favouriteFiles.remove(new File(filePath));
        sql.closeConnection();
    }

    void addFavourite(String displayName, String filePath){
        SQLiteManage sql = new SQLiteManage();
        favouriteFiles.add(new File(filePath));
        sql.insertRowIntoFavourites(false, "", filePath);
        sql.closeConnection();
    }

    List<File> getShortcutData() {
        return Collections.unmodifiableList(shortcutFiles);
    }

    List<File> getFavouritesData() {
        return Collections.unmodifiableList(favouriteFiles);
    }
}
