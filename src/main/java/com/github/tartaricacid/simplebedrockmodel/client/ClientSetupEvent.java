package com.github.tartaricacid.simplebedrockmodel.client;

import com.github.tartaricacid.simplebedrockmodel.client.compat.sodium.SodiumCompat;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ClientSetupEvent {
    public static void onClientSetup() {
        SodiumCompat.init();
    }
}