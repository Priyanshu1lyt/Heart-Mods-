package com.notheartyt.heartai.mining;

import net.minecraft.world.level.block.Block;

public class MiningManager {

    private static Block selectedOre;

    private static boolean running = false;

    public static void select(Block ore) {
        selectedOre = ore;
    }

    public static Block getSelectedOre() {
        return selectedOre;
    }

    public static void start() {
        if (selectedOre == null) {
            return;
        }

        running = true;
    }

    public static void stop() {
        running = false;
    }

    public static boolean isRunning() {
        return running;
    }
}
