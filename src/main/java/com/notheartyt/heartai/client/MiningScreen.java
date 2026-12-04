package com.notheartyt.heartai.client;

import com.notheartyt.heartai.mining.MiningManager;
import com.notheartyt.heartai.mining.OreRegistry;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.Locale;

public class MiningScreen extends Screen {

    private final Screen parent;

    private EditBox searchBox;
    private String search = "";

    private Block selectedBlock;

    private int page = 0;

    private static final int PAGE_SIZE = 8;

    public MiningScreen(Screen parent) {
        super(Component.literal("HeartAI Mining"));
        this.parent = parent;
    }

    private List<Block> getFilteredBlocks() {
        return OreRegistry.getMineableBlocks()
            .stream()
            .filter(block ->
                block.getName().getString()
                    .toLowerCase(Locale.ROOT)
                    .contains(search.toLowerCase(Locale.ROOT))
            )
            .toList();
    }

    @Override
    protected void init() {

        if (searchBox == null) {
            searchBox = new EditBox(
                font, 12, 42, 220, 20,
                Component.literal("Search")
            );

            searchBox.setResponder(value -> {
                search = value;
                page = 0;
                rebuildList();
            });
        }

        rebuildList();
    }

    private void rebuildList() {

        clearWidgets();

        addRenderableWidget(searchBox);

        List<Block> blocks = getFilteredBlocks();

        int maxPages = Math.max(
            1,
            (blocks.size() + PAGE_SIZE - 1) / PAGE_SIZE
        );

        page = Math.min(page, maxPages - 1);

        int start = page * PAGE_SIZE;

        for (int i = 0; i < PAGE_SIZE; i++) {

            int index = start + i;

            if (index >= blocks.size()) break;

            Block block = blocks.get(index);

            int row = i;
            int y = 70 + row * 25;

            addRenderableWidget(
                Button.builder(
                    Component.empty(),
                    button -> selectedBlock = block
                ).bounds(
                    12, y, 220, 23
                ).build()
            );
        }

        int rightX = Math.max(245, width - 190);

        addRenderableWidget(
            Button.builder(
                Component.literal("Previous"),
                button -> {
                    if (page > 0) {
                        page--;
                        rebuildList();
                    }
                }
            ).bounds(12, height - 52, 105, 20).build()
        );

        addRenderableWidget(
            Button.builder(
                Component.literal("Next"),
                button -> {
                    if ((page + 1) * PAGE_SIZE < blocks.size()) {
                        page++;
                        rebuildList();
                    }
                }
            ).bounds(127, height - 52, 105, 20).build()
        );

        addRenderableWidget(
            Button.builder(
                Component.literal("CONFIRM MINING"),
                button -> {
                    if (selectedBlock != null) {
                        MiningManager.select(selectedBlock);
                        MiningManager.start();
                    }
                }
            ).bounds(rightX, height - 110, 170, 22).build()
        );

        addRenderableWidget(
            Button.builder(
                Component.literal("Pause / Resume"),
                button -> MiningManager.pause()
            ).bounds(rightX, height - 82, 170, 20).build()
        );

        addRenderableWidget(
            Button.builder(
                Component.literal("STOP MINING"),
                button -> MiningManager.stop()
            ).bounds(rightX, height - 56, 170, 20).build()
        );

        addRenderableWidget(
            Button.builder(
                Component.literal("Back"),
                button -> minecraft.setScreen(parent)
            ).bounds(rightX, height - 30, 170, 20).build()
        );
    }

    @Override
    public void render(
        GuiGraphics graphics,
        int mouseX,
        int mouseY,
        float partialTick
    ) {

        graphics.fill(
            0, 0, width, height, 0xFF202020
        );

        graphics.fill(
            5, 35, 240, height - 25, 0xFF303030
        );

        graphics.drawString(
            font,
            "HEARTAI MINING",
            12, 18, 0xFFFFFFFF
        );

        graphics.drawString(
            font,
            "Block Catalogue: " +
            getFilteredBlocks().size(),
            12, 59, 0xFFFFFFFF
        );

        super.render(
            graphics, mouseX, mouseY, partialTick
        );

        List<Block> blocks = getFilteredBlocks();

        int start = page * PAGE_SIZE;

        // Actual Minecraft item icons.
        for (int i = 0; i < PAGE_SIZE; i++) {

            int index = start + i;

            if (index >= blocks.size()) break;

            Block block = blocks.get(index);

            int y = 70 + i * 25;

            graphics.renderItem(
                new ItemStack(block.asItem()),
                17, y + 3
            );

            graphics.drawString(
                font,
                block.getName(),
                40, y + 7,
                0xFFFFFFFF
            );
        }

        int rightX = Math.max(245, width - 190);

        graphics.fill(
            rightX - 8, 35,
            width - 5, height - 25,
            0xFF303030
        );

        graphics.drawString(
            font,
            "SELECTED BLOCK",
            rightX, 45,
            0xFFFFFF00
        );

        if (selectedBlock != null) {

            graphics.renderItem(
                new ItemStack(selectedBlock.asItem()),
                rightX + 70, 85
            );

            graphics.drawCenteredString(
                font,
                selectedBlock.getName(),
                rightX + 85,
                112,
                0xFFFFFFFF
            );

        } else {

            graphics.drawString(
                font,
                "No block selected",
                rightX, 90,
                0xFFAAAAAA
            );
        }

        graphics.drawString(
            font,
            "Status:",
            rightX, 155,
            0xFFFFFF00
        );

        graphics.drawString(
            font,
            MiningManager.getStatus(),
            rightX, 170,
            0xFFFFFFFF
        );

        graphics.drawString(
            font,
            "Mining range: 5 blocks",
            rightX, 195,
            0xFFAAAAAA
        );

        graphics.drawString(
            font,
            "Page: " + (page + 1),
            12, height - 68,
            0xFFFFFFFF
        );
    }

    @Override
    public boolean mouseScrolled(
        double mouseX,
        double mouseY,
        double scrollX,
        double scrollY
    ) {
        if (mouseX < 240) {
            if (scrollY < 0 &&
                (page + 1) * PAGE_SIZE < getFilteredBlocks().size()) {
                page++;
                rebuildList();
            } else if (scrollY > 0 && page > 0) {
                page--;
                rebuildList();
            }
            return true;
        }

        return super.mouseScrolled(
            mouseX, mouseY, scrollX, scrollY
        );
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
