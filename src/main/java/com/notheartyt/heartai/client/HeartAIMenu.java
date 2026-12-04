package com.notheartyt.heartai.client;

import com.notheartyt.heartai.mining.MiningManager;
import com.notheartyt.heartai.mining.OreRegistry;
import com.notheartyt.heartai.enchantment.EnchantmentGuide;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;

import java.util.List;

public class HeartAIMenu extends Screen {

    private enum Page {
        MAIN,
        MINING,
        BUILDER,
        ENCHANTMENT
    }

    private Page page = Page.MAIN;
    private Block selectedOre;

    public HeartAIMenu() {
        super(Component.literal("HeartAI"));
    }

    @Override
    protected void init() {
        clearWidgets();

        int center = width / 2;
        int y = height / 2 - 45;

        if (page == Page.MAIN) {

            addButton("Mining", center, y,
                () -> openPage(Page.MINING));

            addButton("Builder", center, y + 28,
                () -> openPage(Page.BUILDER));

            addButton("Enchantments", center, y + 56,
                () -> openPage(Page.ENCHANTMENT));

            addButton("Close", center, y + 84,
                () -> onClose());

        } else if (page == Page.MINING) {

            List<Block> ores = OreRegistry.getOres();

            int startY = 42;

            for (int i = 0; i < ores.size(); i++) {
                Block ore = ores.get(i);
                int row = i;

                addRenderableWidget(
                    Button.builder(
                        ore.getName(),
                        button -> selectedOre = ore
                    ).bounds(
                        center - 100,
                        startY + row * 23,
                        200,
                        20
                    ).build()
                );
            }

            addButton("Confirm Selection",
                center, height - 52, () -> {
                    if (selectedOre != null) {
                        MiningManager.select(selectedOre);
                    }
                });

            addButton("Back", center, height - 26,
                () -> openPage(Page.MAIN));

        } else if (page == Page.BUILDER) {

            addButton("Save Build - Coming Soon",
                center, y, () -> {});

            addButton("Saved Builds - Coming Soon",
                center, y + 28, () -> {});

            addButton("Build It - Coming Soon",
                center, y + 56, () -> {});

            addButton("Back", center, y + 84,
                () -> openPage(Page.MAIN));

        } else if (page == Page.ENCHANTMENT) {

            addButton("View Enchantment Guide",
                center, y, () -> {});

            addButton("Back", center, y + 35,
                () -> openPage(Page.MAIN));
        }
    }

    private void addButton(
        String name,
        int center,
        int y,
        Runnable action
    ) {
        addRenderableWidget(
            Button.builder(
                Component.literal(name),
                button -> action.run()
            ).bounds(center - 100, y, 200, 20).build()
        );
    }

    private void openPage(Page next) {
        page = next;
        selectedOre = null;
        init();
    }

    @Override
    public void render(
        GuiGraphics graphics,
        int mouseX,
        int mouseY,
        float partialTick
    ) {
        graphics.fill(
            0, 0, width, height, 0xC0101010
        );

        graphics.drawCenteredString(
            font,
            Component.literal("HEARTAI"),
            width / 2,
            15,
            0xFFFFFF
        );

        graphics.drawCenteredString(
            font,
            Component.literal(
                "Page: " + page.name()
            ),
            width / 2,
            29,
            0xAAAAAA
        );

        if (page == Page.MINING && selectedOre != null) {
            graphics.drawCenteredString(
                font,
                Component.literal(
                    "Selected: " +
                    selectedOre.getName().getString()
                ),
                width / 2,
                height - 70,
                0x55FF55
            );
        }

        if (page == Page.ENCHANTMENT) {
            graphics.drawCenteredString(
                font,
                Component.literal(
                    EnchantmentGuide.getDescription()
                ),
                width / 2,
                height / 2 - 35,
                0xFFFFFF
            );
        }

        super.render(
            graphics, mouseX, mouseY, partialTick
        );
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
