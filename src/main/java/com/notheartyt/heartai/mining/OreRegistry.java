package com.notheartyt.heartai.mining;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

public class OreRegistry {

    private static final List<Block> ORES = List.of(
        Blocks.COAL_ORE,
        Blocks.DEEPSLATE_COAL_ORE,

        Blocks.IRON_ORE,
        Blocks.DEEPSLATE_IRON_ORE,

        Blocks.COPPER_ORE,
        Blocks.DEEPSLATE_COPPER_ORE,

        Blocks.GOLD_ORE,
        Blocks.DEEPSLATE_GOLD_ORE,

        Blocks.REDSTONE_ORE,
        Blocks.DEEPSLATE_REDSTONE_ORE,

        Blocks.LAPIS_ORE,
        Blocks.DEEPSLATE_LAPIS_ORE,

        Blocks.DIAMOND_ORE,
        Blocks.DEEPSLATE_DIAMOND_ORE,

        Blocks.EMERALD_ORE,
        Blocks.DEEPSLATE_EMERALD_ORE,

        Blocks.NETHER_GOLD_ORE,
        Blocks.NETHER_QUARTZ_ORE,
        Blocks.ANCIENT_DEBRIS
    );

    public static List<Block> getOres() {
        return ORES;
    }
}
