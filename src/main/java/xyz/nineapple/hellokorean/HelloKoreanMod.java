package xyz.nineapple.hellokorean;

import net.fabricmc.api.ClientModInitializer;
import xyz.nineapple.hellokorean.client.ImeModeManager;

public class HelloKoreanMod implements ClientModInitializer {
    public static final String MOD_ID = "hellokorean";

    @Override
    public void onInitializeClient() {
        ImeModeManager.INSTANCE.initialize();
    }
}
