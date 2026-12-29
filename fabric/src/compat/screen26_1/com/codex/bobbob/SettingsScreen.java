package com.codex.bobbob;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;

public final class SettingsScreen extends SettingsPanel {
    public static boolean isPress(int action, KeyEvent event) {
        return action == InputConstants.PRESS;
    }

    @Override public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        drawPanel(graphics);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }
}
