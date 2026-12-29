package com.codex.bobbob;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;

public final class SettingsScreen extends SettingsPanel {
    public static boolean isPress(int action, KeyEvent event) {
        return action == InputConstants.PRESS && !event.repeat();
    }

    @Override public void extractRenderState(GuiGraphicsExtractor graphics) {
        drawPanel(graphics);
        super.extractRenderState(graphics);
    }
}
