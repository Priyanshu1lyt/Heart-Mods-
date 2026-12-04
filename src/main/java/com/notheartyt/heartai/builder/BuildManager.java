package com.notheartyt.heartai.builder;

import java.util.ArrayList;
import java.util.List;

public class BuildManager {

    private static final List<String> savedBuilds =
            new ArrayList<>();

    public static void saveBuild(String name) {
        if (name == null || name.isBlank()) {
            return;
        }

        if (!savedBuilds.contains(name)) {
            savedBuilds.add(name);
        }
    }

    public static List<String> getSavedBuilds() {
        return List.copyOf(savedBuilds);
    }

    public static void deleteBuild(String name) {
        savedBuilds.remove(name);
    }
}
