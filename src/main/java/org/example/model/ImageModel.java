package org.example.model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.io.File;

public class ImageModel {

    private final IntegerProperty currentIndex = new SimpleIntegerProperty(0);
    private final IntegerProperty totalCount = new SimpleIntegerProperty(0);
    private final StringProperty currentFileName = new SimpleStringProperty("");
    private final StringProperty currentFileInfo = new SimpleStringProperty("");

    private ImageIterator iterator;

    public ImageModel() {
        this.iterator = new ImageIterator();
    }

    public ImageIterator getIterator() {
        return iterator;
    }

    public void updateCounters() {
        currentIndex.set(iterator.getCurrentIndex());
        totalCount.set(iterator.getTotalCount());
        if (iterator.getCurrent() != null) {
            currentFileName.set(iterator.getCurrent().getName());
            updateFileInfo(iterator.getCurrent());
        } else {
            currentFileName.set("");
            currentFileInfo.set("Нет изображений");
        }
    }

    private void updateFileInfo(File file) {
        StringBuilder info = new StringBuilder();
        info.append("Имя: ").append(file.getName()).append(" | ");
        info.append("Размер: ").append(file.length() / 1024).append(" KB | ");
        info.append("Путь: ").append(file.getParent());
        currentFileInfo.set(info.toString());
    }

    public IntegerProperty currentIndexProperty() {
        return currentIndex;
    }

    public IntegerProperty totalCountProperty() {
        return totalCount;
    }

    public StringProperty currentFileNameProperty() {
        return currentFileName;
    }

    public StringProperty currentFileInfoProperty() {
        return currentFileInfo;
    }
}