package com.notheartyt.heartai.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.notheartyt.heartai.mining.MiningManager;

import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;

import org.lwjgl.glfw.GLFW;

public class HeartAIClient implements ClientModInitializer {

    private static KeyMapping openMenuKey;

    private static final KeyMapping.Category CATEGORY =
        KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(
                "heartai", "main"
            )
        );

    @Override
    public void onInitializeClient() {

        openMenuKey = KeyBindingHelper.registerKeyBinding(
            new KeyMapping(
                "key.heartai.open_menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_O,
                CATEGORY
            )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            while (openMenuKey.consumeClick()) {

                if (client.player != null) {
                    client.setScreen(new HeartAIMenu());
                }
            }

            MiningManager.tick(client);
        });
    }
}
