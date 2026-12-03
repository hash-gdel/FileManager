package org.example.controller;

import org.example.DatabasesUtil;
import org.example.model.ExplorerModel;
import org.example.view.ExplorerView;

import javax.swing.*;
import java.awt.Color;
import java.awt.event.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

final class TagController {

    private final ExplorerView view;
    private final ExplorerModel model;
    private final Consumer<List<File>> showFiles;

    private final List<String> selectedTags = new ArrayList<>();

    TagController(ExplorerView view, ExplorerModel model,
                  Consumer<List<File>> showFiles) {
        this.view = view;
        this.model = model;
        this.showFiles = showFiles;
    }

    void initializeTagInput() {
        view.getNewTagText().addActionListener(this::newTagConfirmed);
        view.getNewTagText().addKeyListener(new KeyListener() {
            @Override
            public void keyTyped(KeyEvent e) {
                if(model.isTagDuplicated(view.getNewTagText().getText() + e.getKeyChar())){
                    System.out.println("DUPLICATED");
                    view.getNewTagText().setForeground(Color.RED);
                }else {
                    view.getNewTagText().setForeground((Color) UIManager.get("TextField.foreground"));
                }
            }

            @Override
            public void keyPressed(KeyEvent e) {

            }

            @Override
            public void keyReleased(KeyEvent e) {

            }
        });
    }

    /**
     * Confirms the creation of a new tag.
     *
     * @param e the ActionEvent triggered by the new tag text field
     */
    private void newTagConfirmed(ActionEvent e){
        JTextField field = ((JTextField)e.getSource());
        String newTag = field.getText();

        if(model.isTagDuplicated(newTag)){return;}
        field.setText("");
        field.setFocusable(false); field.setFocusable(true);

        model.newTag(newTag, view.getNewTagColor());
        newTag(newTag, view.getNewTagColor());
    }

    /**
     * Refreshes the list of tags.
     */
    void refreshTagsList(){

        for (Map.Entry<String, String> elem : DatabasesUtil.getTagsColorMap().entrySet()){
            newTag(elem.getKey(), elem.getValue());
        }
    }

    /**
     * Add tag to left panel with filtering feature by clicking it.
     * Object will be added with mouse listener implemented, on 3rd mouse button
     * tag will be deleted
     * @param tagName tag name
     * @param tagColor tag color
     */
    private void newTag(String tagName, String tagColor){
        JToggleButton tmp = view.addTagItem(tagName, tagColor);
        tmp.addActionListener(this::tagFilterChanges);
        tmp.addMouseListener(new MouseListener() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if(SwingUtilities.isRightMouseButton(e)){

                }else if(SwingUtilities.isMiddleMouseButton(e)){
                    view.removeTagElement(tagName);
                    model.deleteTag(tagName);
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {

            }

            @Override
            public void mouseReleased(MouseEvent e) {

            }

            @Override
            public void mouseEntered(MouseEvent e) {

            }

            @Override
            public void mouseExited(MouseEvent e) {

            }
        });
    }

    /**
     * Handles changes in tag filters.
     *
     * @param e the ActionEvent triggered by the tag filter change
     */
    private void tagFilterChanges(ActionEvent e){
        JToggleButton source = (JToggleButton) e.getSource();
        if(source.isSelected()){
            selectedTags.add(source.getText());
        }else {
            selectedTags.remove(source.getText());
        }
        showFiles.accept(DatabasesUtil.getFilesFromTags(selectedTags));
    }
}
