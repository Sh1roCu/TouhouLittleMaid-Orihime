package com.github.tartaricacid.simplebedrockmodel.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ClientSetupEvent {
    public static void onClientSetup() {
        // SodiumCompat.init();
    }
}