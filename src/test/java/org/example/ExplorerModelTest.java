package org.example;

import org.example.model.ExplorerModel;
import org.example.model.ItemModel;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;

import java.nio.file.Path;
import java.nio.file.Files;
import java.io.File;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ExplorerModelTest {

    @Test
    void selectionAndDraggingListsCannotBeModified() {
        ExplorerModel model = new ExplorerModel();

        assertAll(
            () -> assertThrows(UnsupportedOperationException.class,
                    () -> model.getSelectedItems().clear()),

            () -> assertThrows(UnsupportedOperationException.class,
                    () -> model.getDraggingItems().clear())
        );
    }

    @Test
    void selectionEventDoesNotExposeMutableList() {
        ExplorerModel model = new ExplorerModel();

        model.addPropertyChangeListener(
                ExplorerModel.REMOVE_ALL_SELECTION, event -> {
                    List<?> selection = (List<?>) event.getNewValue();

                    assertThrows(UnsupportedOperationException.class,
                            selection::clear);
                });

        model.clearSelection();
    }

    @TempDir
    Path tempDir;

    private String originalHome;

    @BeforeEach
    void setupDatabase() {
        originalHome = System.getProperty("user.home");
        System.setProperty("user.home", tempDir.toString());
        DatabasesUtil.initDatabaseData();
    }

    @AfterEach
    void restoreHome() {
        System.setProperty("user.home", originalHome);
    }

    private ItemModel createItem(String name) throws Exception {
        return new ItemModel(
                Files.createFile(tempDir.resolve(name)).toFile());
    }

    @Test
    void selectingSameItemDoesNotCreateDuplicates() throws Exception {
        ExplorerModel model = new ExplorerModel();
        ItemModel item = createItem("document.txt");

        model.setItemSelected(true, item);
        model.setItemSelected(true, item);

        assertEquals(List.of(item), model.getSelectedItems());
    }

    @Test
    void deselectingItemRemovesItFromSelection() throws Exception {
        ExplorerModel model = new ExplorerModel();
        ItemModel item = createItem("document.txt");

        model.setItemSelected(true, item);
        model.setItemSelected(false, item);

        assertTrue(model.getSelectedItems().isEmpty());

        model.setItemSelected(false, item);

        assertTrue(model.getSelectedItems().isEmpty());
    }

    @Test
    void selectionWithoutControlReplacesPreviousSelection()
            throws Exception {

        ExplorerModel model = new ExplorerModel();

        ItemModel first = createItem("first.txt");
        ItemModel second = createItem("second.txt");

        model.newSelection(first, false);
        model.newSelection(second, false);

        assertEquals(List.of(second), model.getSelectedItems());
    }

    @Test
    void controlSelectionSupportsMultipleItems() throws Exception {
        ExplorerModel model = new ExplorerModel();

        ItemModel first = createItem("first.txt");
        ItemModel second = createItem("second.txt");

        model.newSelection(first, false);
        model.newSelection(second, true);

        assertEquals(List.of(first, second),
                model.getSelectedItems());

        model.newSelection(first, true);

        assertEquals(List.of(second), model.getSelectedItems());
    }

    @Test
    void draggingFilesUpdatesDraggingState() throws Exception {
        ExplorerModel model = new ExplorerModel();
        ItemModel item = createItem("document.txt");

        model.setItemSelected(true, item);
        model.setDraggingItems();

        assertEquals(List.of(item), model.getDraggingItems());
        assertTrue(model.getDraggedType());
    }

    @Test
    void draggingDirectoriesDoesNotSetFileFlag() throws Exception {
        ExplorerModel model = new ExplorerModel();

        ItemModel file = createItem("document.txt");

        ItemModel directory = new ItemModel(
                Files.createDirectory(
                        tempDir.resolve("folder")).toFile());

        model.newSelection(file, false);
        model.setDraggingItems();

        assertTrue(model.getDraggedType());

        model.newSelection(directory, false);
        model.setDraggingItems();

        assertEquals(List.of(directory), model.getDraggingItems());
        assertFalse(model.getDraggedType());
    }

    @Test
    void detectsDifferenceBetweenSelectionAndDragging()
            throws Exception {

        ExplorerModel model = new ExplorerModel();

        ItemModel first = createItem("first.txt");
        ItemModel second = createItem("second.txt");

        model.newSelection(first, false);
        model.setDraggingItems();

        assertNull(
                model.getDifferenceBetweenSelectedAndDraggingItems());

        model.newSelection(second, true);

        assertSame(second,
                model.getDifferenceBetweenSelectedAndDraggingItems());
    }

    @Test
    void clearSelectionRemovesAllSelectedItems() throws Exception {
        ExplorerModel model = new ExplorerModel();

        model.newSelection(createItem("first.txt"), false);
        model.newSelection(createItem("second.txt"), true);

        model.clearSelection();

        assertTrue(model.getSelectedItems().isEmpty());
    }

    @Test
    void openedFolderCanBeUpdated() {
        ExplorerModel model = new ExplorerModel();

        assertNull(model.getOpenedFolder());

        File folder = tempDir.toFile();
        model.setOpenedFolder(folder);

        assertEquals(folder, model.getOpenedFolder());
    }

}
