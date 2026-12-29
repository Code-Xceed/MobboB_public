package com.codex.bobbob;

import net.minecraft.client.Minecraft;

public final class GuiAccess {
    public static boolean open(Minecraft client) {
        if (client.screen != null || client.getOverlay() != null) return false;
        client.setScreen(new SettingsScreen());
        return true;
    }
}
