package com.codex.bobbob;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;

abstract class SettingsPanel extends Screen {
    private final Settings settings = MobboB.settings;
    private int x, y;

    SettingsPanel() { super(Component.literal("MobboB")); }

    @Override protected void init() {
        x = width / 2 - 112;
        y = height / 2 - 99;
        toggle("Animation", x, y + 19, () -> settings.animation, () -> settings.animation = !settings.animation,
                "Enable the dance for selected entities.");
        toggle("Music", x + 114, y + 19, () -> settings.music, () -> settings.music = !settings.music,
                "Play near other dancers. Uses the Jukebox & Note Blocks volume.");
        slider("Intensity", 43, settings.intensity, 0, 150, "%", n -> settings.intensity = n);
        slider("Volume", 66, settings.volume, 0, 100, "%", n -> settings.volume = n);
        slider("Music radius", 89, settings.radius, 2, 64, " blocks", n -> settings.radius = n);
        for (var group : Settings.Group.values()) {
            int i = group.ordinal();
            toggle(group.label, x + i % 2 * 114, y + 129 + i / 2 * 23, () -> settings.groups.contains(group),
                    () -> { if (!settings.groups.remove(group)) settings.groups.add(group); }, null);
        }
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose())
                .bounds(x, y + 178, 224, 20).build());
    }

    private static Component label(String name, boolean enabled) {
        return Component.literal(name + "  ").append(Component.literal(enabled ? "ON" : "OFF")
                .withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.GRAY));
    }

    private void toggle(String name, int left, int top, BooleanSupplier enabled, Runnable flip, String tip) {
        Button b = Button.builder(label(name, enabled.getAsBoolean()), button -> {
            flip.run();
            button.setMessage(label(name, enabled.getAsBoolean()));
        }).bounds(left, top, 110, 20).build();
        if (tip != null) b.setTooltip(Tooltip.create(Component.literal(tip)));
        addRenderableWidget(b);
    }

    private void slider(String name, int offset, int initial, int min, int max, String suffix, IntConsumer change) {
        addRenderableWidget(new AbstractSliderButton(x, y + offset, 224, 20, Component.literal(name),
                (initial - min) / (double)(max - min)) {
            { updateMessage(); }
            private int number() { return min + (int)Math.round(value * (max - min)); }
            @Override protected void applyValue() { change.accept(number()); }
            @Override protected void updateMessage() { setMessage(Component.literal(name + "  " + number() + suffix)); }
        });
    }

    final void drawPanel(GuiGraphicsExtractor g) {
        int cx = width / 2;
        g.fill(x - 10, y - 10, x + 234, y + 208, 0xb0090a10);
        g.fill(x - 10, y - 10, x + 234, y - 9, 0xffe5ad56);
        // Pixel bun, lettuce, patty and base beside the title.
        int u = cx - 32;
        g.fill(u + 2, y, u + 10, y + 1, 0xffffce72);
        g.fill(u, y + 1, u + 12, y + 4, 0xffeda348);
        g.fill(u - 1, y + 4, u + 13, y + 6, 0xff9acd50);
        g.fill(u, y + 6, u + 12, y + 9, 0xff91452b);
        g.fill(u, y + 9, u + 12, y + 11, 0xffeda348);
        g.centeredText(font, title, cx + 7, y + 2, 0xffffd483);
        g.fill(x, y + 119, x + 78, y + 120, 0x60ffffff);
        g.fill(x + 146, y + 119, x + 224, y + 120, 0x60ffffff);
        g.centeredText(font, "Dancers", cx, y + 115, 0xffededed);
    }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void removed() { MobboB.save(); super.removed(); }
}
