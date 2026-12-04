package org.example;

import org.example.model.Model;
import org.example.model.ExplorerModel;
import org.example.model.ItemModel;
import org.example.model.MyTabbedPaneModel;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;

import java.awt.Rectangle;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ModelContractTest {

    @TempDir
    Path tempDir;

    private void verifyObserverContract(
            Model model, String property, Runnable trigger) {

        List<PropertyChangeEvent> generalEvents = new ArrayList<>();
        List<PropertyChangeEvent> namedEvents = new ArrayList<>();
        List<PropertyChangeEvent> unrelatedEvents = new ArrayList<>();

        PropertyChangeListener general = generalEvents::add;
        PropertyChangeListener named = namedEvents::add;
        PropertyChangeListener unrelated = unrelatedEvents::add;

        model.addPropertyChangeListener(general);
        model.addPropertyChangeListener(property, named);
        model.addPropertyChangeListener("unrelated", unrelated);

        trigger.run();

        assertEquals(1, generalEvents.size());
        assertEquals(1, namedEvents.size());
        assertTrue(unrelatedEvents.isEmpty());

        assertSame(model, namedEvents.get(0).getSource());
        assertEquals(property,
                namedEvents.get(0).getPropertyName());

        model.removePropertyChangeListener(general);
        model.removePropertyChangeListener(property, named);

        trigger.run();

        assertEquals(1, generalEvents.size());
        assertEquals(1, namedEvents.size());
        assertTrue(unrelatedEvents.isEmpty());

        model.removePropertyChangeListener("unrelated", unrelated);
    }

    @Test
    void explorerModelRespectsObserverContract() {
        ExplorerModel model = new ExplorerModel();

        verifyObserverContract(
                model,
                ExplorerModel.REMOVE_ALL_SELECTION,
                model::clearSelection);
    }

    @Test
    void tabbedPaneModelRespectsObserverContract() {
        MyTabbedPaneModel model = new MyTabbedPaneModel();

        verifyObserverContract(
                model,
                MyTabbedPaneModel.NEW_TAB,
                () -> model.addTab(TabPage.OTHER));
    }

    @Test
    @EnabledOnOs({OS.MAC, OS.LINUX})
    void itemModelRespectsObserverContract() throws Exception {
        String originalHome = System.getProperty("user.home");

        try {
            System.setProperty("user.home", tempDir.toString());
            DatabasesUtil.initDatabaseData();

            ItemModel model = new ItemModel(
                    Files.createFile(
                            tempDir.resolve("test.txt")).toFile());

            verifyObserverContract(
                    model,
                    ItemModel.NEW_SELECTION_STATUS,
                    () -> model.setSelected(true));

            ExplorerModel explorer = new ExplorerModel();

            List<PropertyChangeEvent> forwardedEvents =
                    new ArrayList<>();

            model.addPropertyChangeListener(
                    ExplorerModel.DRAGGING_SELECTION_ACTION,
                    forwardedEvents::add);

            model.subscribeToModel(explorer);

            Rectangle selection = new Rectangle(0, 0, 50, 50);
            explorer.draggingSelectionRectangle(selection);

            assertEquals(1, forwardedEvents.size());
            assertEquals(selection,
                    forwardedEvents.get(0).getNewValue());

        } finally {
            System.setProperty("user.home", originalHome);
        }
    }
}
