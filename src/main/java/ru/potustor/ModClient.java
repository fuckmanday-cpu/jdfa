package ru.potustor;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;

public class ModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        PhoneItem.opener = () -> MinecraftClient.getInstance().setScreen(new PhoneScreen(false));
    }
}
