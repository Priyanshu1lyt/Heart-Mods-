package com.notheartyt.heartai.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Type;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;

import org.lwjgl.glfw.GLFW;

public class HeartAIClient implements ClientModInitializer {

    private static KeyMapping openMenuKey;

    private static final KeyMapping.Category HEARTAI_CATEGORY =
        KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(
                "heartai",
                "main"
            )
        );

    @Override
    public void onInitializeClient() {

        openMenuKey = KeyBindingHelper.registerKeyBinding(
            new KeyMapping(
                "key.heartai.open_menu",
                Type.KEYSYM,
                GLFW.GLFW_KEY_O,
                HEARTAI_CATEGORY
            )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            while (openMenuKey.consumeClick()) {

                if (client.player != null) {
                    client.setScreen(new HeartAIMenu());
                }
            }
        });
    }
}
