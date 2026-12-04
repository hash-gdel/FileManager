package org.example;

import org.example.model.ItemModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.io.TempDir;

import javax.swing.ImageIcon;
import java.awt.Point;
import java.beans.PropertyChangeEvent;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ItemModelTest {

    @TempDir
    Path tempDir;

    private String originalHome;
    private File file;
    private ItemModel model;

    @BeforeEach
    void setup() throws Exception {
        originalHome = System.getProperty("user.home");
        System.setProperty("user.home", tempDir.toString());

        DatabasesUtil.initDatabaseData();

        file = Files.createFile(
                tempDir.resolve("document.txt")).toFile();

        model = new ItemModel(file);
    }

    @AfterEach
    void restoreHome() {
        System.setProperty("user.home", originalHome);
    }

    @Test
    void favouriteStateIsPersisted() {
        assertFalse(model.isFavourite());

        model.setFavourite(true);

        assertTrue(model.isFavourite());
        assertTrue(DatabasesUtil.isFileFavourite(file));

        DatabasesUtil.initDatabaseData();

        assertTrue(new ItemModel(file).isFavourite());

        model.setFavourite(false);

        assertFalse(model.isFavourite());
        assertFalse(DatabasesUtil.isFileFavourite(file));

        DatabasesUtil.initDatabaseData();

        assertFalse(new ItemModel(file).isFavourite());
    }

    @Test
    void tagsCanBeAddedAndRemoved() {
        DatabasesUtil.newTag("Work", "#123456");

        model.newTagSelected("Work");

        assertTrue(
                DatabasesUtil.getSubsTags(file).contains("Work"));

        model.removeTag("Work");

        assertFalse(
                DatabasesUtil.getSubsTags(file).contains("Work"));
    }

    @Test
    void refreshingTagsPublishesUpdatedTags() {
        DatabasesUtil.newTag("Work", "#123456");
        model.newTagSelected("Work");

        List<PropertyChangeEvent> events = new ArrayList<>();

        model.addPropertyChangeListener(
                ItemModel.REFRESH_TAGS, events::add);

        model.refreshTags();

        assertEquals(1, events.size());
        assertEquals(List.of("Work"),
                events.get(0).getNewValue());
    }

    @Test
    void itemSelectionPublishesControlState() {
        List<PropertyChangeEvent> events = new ArrayList<>();

        model.addPropertyChangeListener(
                ItemModel.ITEM_SELECTED, events::add);

        model.itemSelected(true);
        model.itemSelected(false);

        assertEquals(2, events.size());

        assertEquals(true, events.get(0).getOldValue());
        assertEquals(false, events.get(1).getOldValue());

        assertSame(model, events.get(0).getNewValue());
        assertSame(model, events.get(1).getNewValue());
    }

    @Test
    void openingFolderPublishesFolderEvent() {
        List<PropertyChangeEvent> events = new ArrayList<>();

        model.addPropertyChangeListener(
                ItemModel.NEW_ITEM, events::add);

        File folder = tempDir.toFile();

        model.lastOpenedFolder(folder);

        assertEquals(1, events.size());
        assertEquals(folder, events.get(0).getNewValue());
    }

    @Test
    void draggingPublishesPositionAndIcon() {
        List<PropertyChangeEvent> events = new ArrayList<>();

        model.addPropertyChangeListener(
                ItemModel.ITEM_DRAGGING, events::add);

        Point position = new Point(20, 30);
        ImageIcon icon = new ImageIcon();

        model.dragItem(position, icon);

        assertEquals(1, events.size());
        assertEquals(position, events.get(0).getNewValue());
        assertSame(icon, events.get(0).getOldValue());
    }

    @Test
    void finishingDragPublishesCompletionEvent() {
        List<PropertyChangeEvent> events = new ArrayList<>();

        model.addPropertyChangeListener(
                ItemModel.DRAGGING_FINISHED, events::add);

        Point position = new Point(50, 60);

        model.dragFinish(position);

        assertEquals(1, events.size());
        assertEquals(position, events.get(0).getNewValue());
    }

    @Test
    void stoppingDragPublishesResetEvent() {
        List<PropertyChangeEvent> events = new ArrayList<>();

        model.addPropertyChangeListener(
                ItemModel.ITEM_DRAGGING, events::add);

        model.stopDrag();

        assertEquals(1, events.size());
        assertNull(events.get(0).getNewValue());
    }
}
