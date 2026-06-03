package org.example.model;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ImageIterator {

    private List<File> images;
    private int currentIndex;

    public ImageIterator() {
        this.images = new ArrayList<>();
        this.currentIndex = 0;
    }

    public void setImages(List<File> images) {
        this.images = new ArrayList<>(images);
        this.currentIndex = 0;
    }

    public boolean hasNext() {
        return !images.isEmpty();
    }

    public File next() {
        if (images.isEmpty()) return null;
        currentIndex = (currentIndex + 1) % images.size();
        return images.get(currentIndex);
    }

    public File previous() {
        if (images.isEmpty()) return null;
        currentIndex = (currentIndex - 1 + images.size()) % images.size();
        return images.get(currentIndex);
    }

    public File first() {
        if (images.isEmpty()) return null;
        currentIndex = 0;
        return images.get(currentIndex);
    }

    public File last() {
        if (images.isEmpty()) return null;
        currentIndex = images.size() - 1;
        return images.get(currentIndex);
    }

    public File getCurrent() {
        if (images.isEmpty() || currentIndex < 0 || currentIndex >= images.size()) return null;
        return images.get(currentIndex);
    }

    public int getCurrentIndex() {
        return currentIndex + 1;
    }

    public int getTotalCount() {
        return images.size();
    }

    public boolean isEmpty() {
        return images.isEmpty();
    }
}