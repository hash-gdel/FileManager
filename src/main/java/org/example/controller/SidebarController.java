package org.example.controller;

import org.example.DatabasesUtil;
import org.example.Utilities.CloudPathFinder;
import org.example.view.ExplorerView;

import javax.swing.JButton;
import java.awt.event.ActionListener;
import java.io.File;

final class SidebarController {

    private final ExplorerView view;
    private final ActionListener navigationListener;

    SidebarController(ExplorerView view,
                      ActionListener navigationListener) {
        this.view = view;
        this.navigationListener = navigationListener;
    }

    void refresh() {
        refreshShortcutList();
        refreshDisksList();
        refreshCloudList();
    }

    private void refreshShortcutList() {
        DatabasesUtil.getShortcutData()
                .forEach(this::addShortcutItem);
    }

    void addShortcutItem(File file) {
        JButton button = view.addShortcutItem(file);
        button.addActionListener(navigationListener);
    }

    private void refreshDisksList() {
        for (File file : File.listRoots()) {
            JButton button = view.addDiskItem(file);
            button.addActionListener(navigationListener);
        }
    }

    private void refreshCloudList() {
        for (String path : CloudPathFinder.getCloudPaths()) {
            JButton button = view.addCloudItem(new File(path));
            button.addActionListener(navigationListener);
        }
    }
}
