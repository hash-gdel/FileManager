package org.example;

import java.io.File;
import java.util.*;

final class TagService {

    private final TagRepository repository;

    TagService(TagRepository repository) {
        this.repository = repository;
    }

    private Map<String, List<Integer>> filesTagMap;
    private Map<Integer, List<String>> tagIdPathMap;
    private Map<String, Integer> tagsMap;
    private Map<String, String> tagsColorMap;

    List<String> reload() {
        loadTagInfoData(repository.findAllTags());
        return loadTagsData(repository.findAllAssociations());
    }

    private void loadTagInfoData(
            List<TagRepository.TagData> tags) {

        tagsMap = new HashMap<>();
        tagsColorMap = new HashMap<>();

        for (TagRepository.TagData tag : tags) {
            tagsMap.put(tag.name(), tag.id());
            tagsColorMap.put(tag.name(), tag.color());
        }
    }

    private List<String> loadTagsData(
            List<TagRepository.FileTag> associations) {

        filesTagMap = new HashMap<>();
        tagIdPathMap = new HashMap<>();
        List<String> toDelete = new ArrayList<>();

        for (TagRepository.FileTag association : associations) {
            String filePath = association.filePath();

            if (!new File(filePath).exists()) {
                toDelete.add(filePath);
                continue;
            }

            addTagAssociation(filePath, association.tagId());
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

    void removeTagFromFile(String filePath, String tag) {
        int tagId = getTagIdFromString(tag);

        repository.removeAssociation(tagId, filePath);

        List<Integer> fileTagIds = filesTagMap.get(filePath);
        fileTagIds.remove(Integer.valueOf(tagId));

        if (fileTagIds.isEmpty()) {
            filesTagMap.remove(filePath);
        }

        List<String> tagFilePaths = tagIdPathMap.get(tagId);
        tagFilePaths.remove(filePath);

        if (tagFilePaths.isEmpty()) {
            tagIdPathMap.remove(tagId);
        }
    }

    void newTag(String tagName) {
        newTag(tagName, generateNewColor());
    }

    void newTag(String tagName, String tagColor) {
        int tagId = repository.createTag(tagName, tagColor);

        tagsMap.put(tagName, tagId);
        tagsColorMap.put(tagName, tagColor);
    }

    List<String> deleteTag(String tagName) {
        repository.deleteTag(
                tagName, getTagIdFromString(tagName));

        return reload();
    }

    void newFileTag(String tagName, String filePath) {
        int tagId = getTagIdFromString(tagName);

        repository.addAssociation(tagId, filePath);
        addTagAssociation(filePath, tagId);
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
