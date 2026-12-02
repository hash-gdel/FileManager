package org.example;

import org.example.model.ExplorerModel;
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
}
