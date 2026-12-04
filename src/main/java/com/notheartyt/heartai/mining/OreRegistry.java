package com.notheartyt.heartai.mining;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Comparator;
import java.util.List;

public final class OreRegistry {

    private static final List<Block> BLOCKS =
        BuiltInRegistries.BLOCK.stream()
            .filter(block ->
                block != Blocks.AIR
                && block != Blocks.CAVE_AIR
                && block != Blocks.VOID_AIR
                && block != Blocks.BEDROCK
                && block != Blocks.BARRIER
                && block != Blocks.COMMAND_BLOCK
                && block != Blocks.CHAIN_COMMAND_BLOCK
                && block != Blocks.REPEATING_COMMAND_BLOCK
                && block != Blocks.STRUCTURE_BLOCK
                && block != Blocks.JIGSAW
                && block != Blocks.STRUCTURE_VOID
                && block != Blocks.END_PORTAL
                && block != Blocks.END_GATEWAY
                && block != Blocks.NETHER_PORTAL
                && block != Blocks.END_PORTAL_FRAME
                && block.asItem() != Items.AIR
            )
            .sorted(Comparator.comparing(
                block -> BuiltInRegistries.BLOCK
                    .getKey(block).toString()
            ))
            .toList();

    private OreRegistry() {}

    public static List<Block> getMineableBlocks() {
        return BLOCKS;
    }

    public static List<Block> getOres() {
        return BLOCKS;
    }

    public static int getCount() {
        return BLOCKS.size();
    }
}
