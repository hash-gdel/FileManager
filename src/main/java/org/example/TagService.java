package org.example;

import java.io.File;
import java.sql.ResultSet;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

final class TagService {

    private static final Logger LOGGER =
            Logger.getLogger(TagService.class.getName());

    private Map<String, List<Integer>> filesTagMap;
    private Map<Integer, List<String>> tagIdPathMap;
    private Map<String, Integer> tagsMap;
    private Map<String, String> tagsColorMap;
    private int maxTagId = 0;

    void loadTagInfoData(ResultSet resultSet){
        tagsMap = new HashMap<>();
        tagsColorMap = new HashMap<>();
        maxTagId = 0;
        try {
            while (resultSet.next()){
                int id = resultSet.getInt("id");
                String tagName = resultSet.getString("TagName");
                String tagColor = resultSet.getString("TagColor");
                int taggedElements = resultSet.getInt("TaggedElements");
                maxTagId = Math.max(maxTagId, id);
                tagsMap.put(tagName, id);
                tagsColorMap.put(tagName, tagColor);
            }
        }catch (Exception e){
            LOGGER.log(Level.SEVERE, "Failed to load tag information", e);
        }
    }

    List<String> loadTagsData(ResultSet resultSet) {
        filesTagMap = new HashMap<>();
        tagIdPathMap = new HashMap<>();
        List<String> toDelete = new ArrayList<>();

        try {
            while (resultSet.next()) {
                int tagId = resultSet.getInt("TagID");
                String filePath = resultSet.getString("FilePath");

                if (!(new File(filePath)).exists()) {
                    toDelete.add(filePath);
                    continue;
                }

                addTagAssociation(filePath, tagId);
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to load file-tag associations", e);
        }

        return toDelete;
    }

    List<String> getSubsTags(File file){
        List<Integer> tagIds = filesTagMap.get(file.getPath());
        List<String> tagNames = new ArrayList<>();
        if(tagIds == null){return tagNames;}
        tagIds.forEach( (id) -> {
            tagNames.add(getTagStringFromID(id));
        });

        return tagNames;
    }

    void removeTagFromFile(String filePath, String tag){
        SQLiteManage sql = new SQLiteManage();
        sql.removeTagFromFile(filePath, getTagIdFromString(tag));

        List<Integer> fileTagIds = filesTagMap.get(filePath);
        fileTagIds.remove(fileTagIds.indexOf(getTagIdFromString(tag)));
        if(fileTagIds.isEmpty()){filesTagMap.remove(filePath);}
        else {filesTagMap.put(filePath, fileTagIds);}

        List<String> tagFilePaths = tagIdPathMap.get(getTagIdFromString(tag));
        tagFilePaths.remove(filePath);
        if(tagFilePaths.isEmpty()){tagIdPathMap.remove(getTagIdFromString(tag));}
        else {tagIdPathMap.put(getTagIdFromString(tag), tagFilePaths);}

        sql.closeConnection();
    }

    void  newTag(String tagName){
        SQLiteManage sql = new SQLiteManage();
        maxTagId++;
        String tagColor = generateNewColor();
        sql.insertRowIntoTagInfo(tagName, tagColor, -1);
        tagsMap.put(tagName, maxTagId);
        tagsColorMap.put(tagName, tagColor);
        sql.closeConnection();
    }

    void  newTag(String tagName, String tagColor){
        SQLiteManage sql = new SQLiteManage();
        maxTagId++;
        sql.insertRowIntoTagInfo(tagName, tagColor, -1);
        tagsMap.put(tagName, maxTagId);
        tagsColorMap.put(tagName, tagColor);
        sql.closeConnection();
    }

    List<String> deleteTag(String tagName){
        SQLiteManage sql = new SQLiteManage();
        sql.deleteTag(tagName, getTagIdFromString(tagName));

        loadTagInfoData(sql.getTableContent(SQLiteManage.TAG_INFO_TABLE));
        List<String> missingPaths =
                loadTagsData(sql.getTableContent(SQLiteManage.TAG_TABLE));

        sql.closeConnection();

        return missingPaths;
    }

    void newFileTag(String tagName, String filePath) {
        SQLiteManage sql = new SQLiteManage();

        int tagId = getTagIdFromString(tagName);

        sql.insertRowIntoTag(tagId, filePath);

        addTagAssociation(filePath, tagId);

        sql.closeConnection();
    }

    String getTagStringFromID(int tagId){
        String tagName = null;
        for (Map.Entry<String, Integer> entry : tagsMap.entrySet()) {
            if (entry.getValue() == tagId) {
                tagName = entry.getKey();
                break;
            }
        }
        return tagName;
    }

    int getTagIdFromString(String tag){return tagsMap.get(tag);}

    boolean tagExist(String tagName){return tagsMap.containsKey(tagName);}

    String getColorFromTag(String tag){return tagsColorMap.get(tag);}

    String generateNewColor() {
        return TagColorGenerator.generateNewColor(tagsColorMap.values());
    }

    Map<String, List<Integer>> getFilesTagMap() {
        Map<String, List<Integer>> copy = new LinkedHashMap<>();

        filesTagMap.forEach((path, tagIds) ->
                copy.put(path, Collections.unmodifiableList(
                        new ArrayList<>(tagIds))));

        return Collections.unmodifiableMap(copy);
    }

    Map<String, Integer> getTagsMap() {
        return Collections.unmodifiableMap(tagsMap);
    }

    Map<String, String> getTagsColorMap() {
        return Collections.unmodifiableMap(tagsColorMap);
    }

    List<File> getFilesFromTags(List<String> selectedTags){
        Set<File> matchingFiles = new HashSet<>();
        selectedTags.forEach((tag) -> {
            List<String> list = tagIdPathMap.get(getTagIdFromString(tag));
            if(list != null) {
                for (String path : list) {
                    File f = new File(path);
                    matchingFiles.add(f);
                }
            }
        });

        return matchingFiles.stream().toList();
    }

    private void addTagAssociation(String filePath, int tagId) {
        filesTagMap.computeIfAbsent(filePath, key -> new ArrayList<>())
                .add(tagId);

        tagIdPathMap.computeIfAbsent(tagId, key -> new ArrayList<>())
                .add(filePath);
    }
}
