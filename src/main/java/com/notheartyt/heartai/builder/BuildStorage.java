package com.notheartyt.heartai.builder;

import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Path;

public class BuildStorage {

    public static Path getStorageDirectory() {

        return FabricLoader.getInstance()
            .getConfigDir()
            .resolve("heartai")
            .resolve("builds");
    }
}
