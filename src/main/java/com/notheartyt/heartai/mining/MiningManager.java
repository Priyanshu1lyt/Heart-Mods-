package com.notheartyt.heartai.mining;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class MiningManager {

    private static Block selectedBlock;
    private static BlockPos targetPos;

    private static boolean running = false;
    private static boolean paused = false;

    private static String status = "Select a block";
    private static int cooldown = 0;

    private MiningManager() {}

    public static void select(Block block) {
        selectedBlock = block;
        targetPos = null;
        status = "Selected: " + block.getName().getString();
    }

    public static Block getSelectedBlock() {
        return selectedBlock;
    }

    public static void start() {
        if (selectedBlock == null) {
            status = "Select a block first";
            return;
        }

        running = true;
        paused = false;
        targetPos = null;
        status = "Searching nearby blocks...";
    }

    public static void pause() {
        if (!running) return;

        paused = !paused;
        status = paused ? "Paused" : "Resuming";
    }

    public static void stop() {
        running = false;
        paused = false;
        targetPos = null;
        status = "Stopped";

        Minecraft client = Minecraft.getInstance();

        if (client.gameMode != null) {
            client.gameMode.stopDestroyBlock();
        }
    }

    public static boolean isRunning() {
        return running && !paused;
    }

    public static boolean isPaused() {
        return paused;
    }

    public static String getStatus() {
        return status;
    }

    public static void tick(Minecraft client) {

        if (!running || paused ||
            client.player == null ||
            client.level == null ||
            client.gameMode == null) {
            return;
        }

        var player = client.player;

        if (player.getFoodData().getFoodLevel() <= 14) {

            if (player.isUsingItem()) {
                status = "Eating...";
                return;
            }

            int foodSlot = findFoodSlot(player.getInventory());

            if (foodSlot >= 0) {
                moveToHotbar(client, foodSlot);

                client.gameMode.useItem(
                    player,
                    InteractionHand.MAIN_HAND
                );

                status = "Eating food...";
                return;
            }

            status = "No food available!";
        }

        if (targetPos != null &&
            client.level.getBlockState(targetPos).isAir()) {

            targetPos = null;
            client.gameMode.stopDestroyBlock();

            status = "Block mined!";
            cooldown = 5;
        }

        if (targetPos == null) {

            if (cooldown > 0) {
                cooldown--;
                return;
            }

            targetPos = findTarget(client);

            if (targetPos == null) {
                status = "No nearby target found";
                cooldown = 10;
                return;
            }

            selectBestTool(
                client,
                client.level.getBlockState(targetPos)
            );

            client.gameMode.startDestroyBlock(
                targetPos,
                Direction.UP
            );

            status = "Mining block...";
            return;
        }

        client.gameMode.continueDestroyBlock(
            targetPos,
            Direction.UP
        );
    }

    private static BlockPos findTarget(Minecraft client) {

        var player = client.player;
        BlockPos origin = player.blockPosition();

        BlockPos best = null;
        double bestDistance = 25.0;

        for (int x = -5; x <= 5; x++) {
            for (int y = -4; y <= 4; y++) {
                for (int z = -5; z <= 5; z++) {

                    BlockPos pos = origin.offset(x, y, z);

                    if (!client.level.hasChunkAt(pos)) {
                        continue;
                    }

                    BlockState state =
                        client.level.getBlockState(pos);

                    if (!state.is(selectedBlock)) {
                        continue;
                    }

                    double distance =
                        player.distanceToSqr(
                            Vec3.atCenterOf(pos)
                        );

                    if (distance < bestDistance) {
                        bestDistance = distance;
                        best = pos.immutable();
                    }
                }
            }
        }

        return best;
    }

    private static void selectBestTool(
        Minecraft client,
        BlockState state
    ) {

        var inventory = client.player.getInventory();

        int bestSlot = -1;
        float bestSpeed = -1;

        for (int slot = 0; slot < 36; slot++) {

            ItemStack stack = inventory.getItem(slot);

            if (stack.isEmpty()) continue;

            float speed = stack.getDestroySpeed(state);

            if (stack.isCorrectToolForDrops(state)) {
                speed += 1000;
            }

            if (speed > bestSpeed) {
                bestSpeed = speed;
                bestSlot = slot;
            }
        }

        if (bestSlot >= 0) {
            moveToHotbar(client, bestSlot);
        }
    }

    private static int findFoodSlot(
        net.minecraft.world.entity.player.Inventory inventory
    ) {

        for (int slot = 0; slot < 36; slot++) {

            ItemStack stack = inventory.getItem(slot);

            if (!stack.isEmpty() &&
                stack.get(DataComponents.FOOD) != null) {
                return slot;
            }
        }

        return -1;
    }

    private static void moveToHotbar(
        Minecraft client,
        int inventorySlot
    ) {

        var inventory = client.player.getInventory();

        if (inventorySlot < 9) {
            inventory.setSelectedSlot(inventorySlot);
            return;
        }

        int hotbarSlot = inventory.getSelectedSlot();

        client.gameMode.handleInventoryMouseClick(
            client.player.inventoryMenu.containerId,
            inventorySlot,
            hotbarSlot,
            ClickType.SWAP,
            client.player
        );
    }
}
