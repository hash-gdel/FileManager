package org.example;

import org.example.model.MyTabbedPaneModel;
import org.junit.jupiter.api.Test;

import java.beans.PropertyChangeEvent;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MyTabbedPaneModelTest {

    @Test
    void modelInitiallyContainsNoTabs() {
        MyTabbedPaneModel model = new MyTabbedPaneModel();

        assertEquals(0, model.getTabCount());
        assertTrue(model.getPages().isEmpty());
    }

    @Test
    void addingTabUpdatesModel() {
        MyTabbedPaneModel model = new MyTabbedPaneModel();

        model.addTab(TabPage.OTHER);

        assertEquals(1, model.getTabCount());
        assertEquals("Other", model.getTabToAdd().toString());
    }

    @Test
    void removingTabPreservesRemainingTabs() {
        MyTabbedPaneModel model = new MyTabbedPaneModel();

        model.addTab(TabPage.OTHER);
        TabPage first = model.getTabToAdd();

        model.addTab(TabPage.OTHER);
        TabPage second = model.getTabToAdd();

        model.removeTab(0);

        assertEquals(1, model.getTabCount());
        assertSame(second, model.getTabToAdd());
        assertFalse(model.getPages().contains(first));
    }

    @Test
    void removingTabPublishesRemovedIndex() {
        MyTabbedPaneModel model = new MyTabbedPaneModel();

        model.addTab(TabPage.OTHER);

        List<PropertyChangeEvent> events = new ArrayList<>();

        model.addPropertyChangeListener(
                MyTabbedPaneModel.REMOVE_TAB, events::add);

        model.removeTab(0);

        assertEquals(1, events.size());
        assertEquals(0, events.get(0).getNewValue());
        assertTrue(model.getPages().isEmpty());
    }

    @Test
    void addingTabPublishesCreatedPage() {
        MyTabbedPaneModel model = new MyTabbedPaneModel();

        List<PropertyChangeEvent> events = new ArrayList<>();

        model.addPropertyChangeListener(
                MyTabbedPaneModel.NEW_TAB, events::add);

        model.addTab(TabPage.OTHER);

        assertEquals(1, events.size());
        assertSame(model.getTabToAdd(),
                events.get(0).getNewValue());
    }
}
