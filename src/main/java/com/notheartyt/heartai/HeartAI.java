package com.notheartyt.heartai;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HeartAI implements ModInitializer {

    public static final String MOD_ID = "heartai";

    public static final Logger LOGGER =
            LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("HeartAI initialized!");
    }
}
