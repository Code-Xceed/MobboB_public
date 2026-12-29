package com.codex.bobbob;

import net.minecraft.client.Minecraft;

public final class GuiAccess {
    public static boolean open(Minecraft client) {
        if (client.gui.screen() != null || client.gui.overlay() != null) return false;
        client.gui.setScreen(new SettingsScreen());
        return true;
    }
}
