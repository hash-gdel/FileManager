package org.example;

import org.example.controller.ExplorerController;
import org.example.model.ExplorerModel;
import org.example.view.ExplorerView;
import org.example.Icons.CircleIcon;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;

import javax.swing.*;
import java.awt.event.MouseEvent;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

@EnabledOnOs({OS.MAC, OS.LINUX})
class ExplorerControllerTest {

    @TempDir
    Path tempDir;

    private String originalHome;

    @BeforeEach
    void setup() {
        originalHome = System.getProperty("user.home");
        System.setProperty("user.home", tempDir.toString());
        DatabasesUtil.initDatabaseData();
    }

    @AfterEach
    void restoreHome() {
        System.setProperty("user.home", originalHome);
    }

    @Test
    void tagCreationAndDeletionUpdateViewAndModel()
            throws Exception {

        DatabasesUtil.newTag("Existing", "#123456");
        DatabasesUtil.initDatabaseData();

        SwingUtilities.invokeAndWait(() -> {
            ExplorerView view = new ExplorerView();
            ExplorerModel model = new ExplorerModel();

            new ExplorerController(view, model);

            assertEquals(1,
                    view.insideTagPanel.getComponentCount());

            view.colorButton.setIcon(new CircleIcon("#654321"));

            view.getNewTagText().setText("Work");
            view.getNewTagText().postActionEvent();

            assertTrue(model.isTagDuplicated("Work"));

            assertEquals(2,
                    view.insideTagPanel.getComponentCount());

            view.getNewTagText().setText("Work");
            view.getNewTagText().postActionEvent();

            assertEquals(2,
                    view.insideTagPanel.getComponentCount());

            JToggleButton tag = Arrays.stream(
                    view.insideTagPanel.getComponents())
                    .filter(JToggleButton.class::isInstance)
                    .map(JToggleButton.class::cast)
                    .filter(button -> button.getText().equals("Work"))
                    .findFirst()
                    .orElseThrow();

            MouseEvent event = new MouseEvent(
                    tag, MouseEvent.MOUSE_CLICKED,
                    System.currentTimeMillis(),
                    0, 0, 0, 1, false,
                    MouseEvent.BUTTON2);

            Arrays.stream(tag.getMouseListeners())
                    .forEach(listener -> listener.mouseClicked(event));

            assertFalse(model.isTagDuplicated("Work"));

            assertEquals(1,
                    view.insideTagPanel.getComponentCount());
        });
    }

    @Test
    void savedShortcutsAndDisksAppearInSidebar()
            throws Exception {

        File shortcut = Files.createDirectory(
                tempDir.resolve("shortcut")).toFile();

        DatabasesUtil.addShortcut(
                shortcut.getName(), shortcut.getPath());

        SwingUtilities.invokeAndWait(() -> {
            ExplorerView view = new ExplorerView();
            ExplorerModel model = new ExplorerModel();

            new ExplorerController(view, model);

            assertTrue(Arrays.stream(
                    view.shortcutListBar.getComponents())
                    .filter(JButton.class::isInstance)
                    .map(JButton.class::cast)
                    .anyMatch(button ->
                            button.toString().equals(shortcut.getPath())
                            && button.getActionListeners().length > 0));

            for (File root : File.listRoots()) {
                assertTrue(Arrays.stream(
                        view.disksListBar.getComponents())
                        .filter(JButton.class::isInstance)
                        .map(JButton.class::cast)
                        .anyMatch(button ->
                                button.toString().equals(root.getPath())
                                && button.getActionListeners().length > 0));
            }
        });
    }
}
