package org.example;

import javax.swing.filechooser.FileSystemView;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class FavouritesService {

    private final FavouritesRepository repository;

    FavouritesService(FavouritesRepository repository) {
        this.repository = repository;
    }

    private List<File> shortcutFiles;
    private List<File> favouriteFiles;

    List<String> reload() {
        List<FavouritesRepository.FavouriteEntry> entries =
                repository.findAll();

        shortcutFiles = new ArrayList<>();

        File file = new File("Favourite") {
            @Override
            public String getName() {
                return "Favourite";
            }
        };

        shortcutFiles.add(file);
        favouriteFiles = new ArrayList<>();

        List<String> toDelete = new ArrayList<>();

        for (FavouritesRepository.FavouriteEntry entry : entries) {
            File storedFile = new File(entry.filePath());

            if (!storedFile.exists()) {
                toDelete.add(entry.filePath());
                continue;
            }

            if (entry.shortcut()) {
                shortcutFiles.add(storedFile);
            } else {
                favouriteFiles.add(storedFile);
            }
        }

        return toDelete;
    }

    void initShortcuts(){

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
            repository.save(true, file.getName(), file.getPath());
        });

    }

    boolean isFileFavourite(File file){return favouriteFiles.contains(file);}

    void addShortcut(String displayName, String filePath) {
        repository.save(true, "", filePath);
        shortcutFiles.add(new File(filePath));
    }

    void removeShortcut(String displayName, String filePath) {
        repository.remove(true, filePath);
        shortcutFiles.remove(new File(filePath));
    }

    void removeFavourite(String filePath) {
        repository.remove(false, filePath);
        favouriteFiles.remove(new File(filePath));
    }

    void addFavourite(String displayName, String filePath) {
        repository.save(false, "", filePath);
        favouriteFiles.add(new File(filePath));
    }

    List<File> getShortcutData() {
        return Collections.unmodifiableList(shortcutFiles);
    }

    List<File> getFavouritesData() {
        return Collections.unmodifiableList(favouriteFiles);
    }
}
