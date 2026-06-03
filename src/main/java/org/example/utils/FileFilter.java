package org.example.utils;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FileFilter {

    private static final List<String> IMAGE_EXTENSIONS = Arrays.asList(
            ".jpg", ".jpeg", ".png", ".gif", ".bmp", ".webp"
    );

    public static boolean isImageFile(File file) {
        if (file == null || !file.isFile()) return false;
        String name = file.getName().toLowerCase();
        for (String ext : IMAGE_EXTENSIONS) {
            if (name.endsWith(ext)) {
                return true;
            }
        }
        return false;
    }

    public static List<File> filterByExtensions(List<File> files, String extension) {
        List<File> result = new ArrayList<>();
        for (File file : files) {
            if (extension.equals("Все") || extension.equals("All")) {
                if (isImageFile(file)) {
                    result.add(file);
                }
            } else {
                String ext = "." + extension.toLowerCase();
                if (file.getName().toLowerCase().endsWith(ext) && isImageFile(file)) {
                    result.add(file);
                }
            }
        }
        return result;
    }

    public static List<String> getAvailableExtensions(List<File> files) {
        List<String> extensions = new ArrayList<>();
        extensions.add("Все");
        for (File file : files) {
            if (isImageFile(file)) {
                String name = file.getName().toLowerCase();
                int dotIndex = name.lastIndexOf(".");
                if (dotIndex > 0) {
                    String ext = name.substring(dotIndex + 1);
                    if (!extensions.contains(ext)) {
                        extensions.add(ext);
                    }
                }
            }
        }
        return extensions;
    }
}