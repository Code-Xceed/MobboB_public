package com.codex.bobbob;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.EnumSet;
import java.util.Properties;

public final class Settings {
    public enum Group {
        PLAYERS("Players"), VILLAGERS("Villagers"), ANIMALS("Animals"), MOBS("Other mobs");
        public final String label;
        Group(String label) { this.label = label; }
    }

    public boolean animation = true;
    public boolean music = true;
    public int volume = 60;
    public int intensity = 100;
    public int radius = 16;
    public final EnumSet<Group> groups = EnumSet.allOf(Group.class);

    public boolean enabled() { return animation && intensity > 0 && !groups.isEmpty(); }

    public void initialize(Path file) throws IOException {
        if (Files.notExists(file)) save(file);
        else load(file);
    }

    public void load(Path file) throws IOException {
        if (!Files.isRegularFile(file)) return;
        Properties p = new Properties();
        try (var reader = Files.newBufferedReader(file)) { p.load(reader); }
        animation = flag(p, "animation");
        music = flag(p, "music");
        volume = read(p, "volume", 60, 0, 100);
        intensity = read(p, "intensity", 100, 0, 150);
        radius = read(p, "radius", 16, 2, 64);
        groups.clear();
        for (Group group : Group.values())
            if (flag(p, group.name())) groups.add(group);
    }

    private static boolean flag(Properties p, String key) {
        return !"false".equalsIgnoreCase(p.getProperty(key, "true").trim());
    }

    private static int read(Properties p, String key, int fallback, int min, int max) {
        try { return Math.clamp(Integer.parseInt(p.getProperty(key)), min, max); }
        catch (NumberFormatException ignored) { return fallback; }
    }

    public void save(Path file) throws IOException {
        Properties p = new Properties();
        p.setProperty("animation", String.valueOf(animation));
        p.setProperty("music", String.valueOf(music));
        p.setProperty("volume", String.valueOf(volume));
        p.setProperty("intensity", String.valueOf(intensity));
        p.setProperty("radius", String.valueOf(radius));
        for (Group group : Group.values()) p.setProperty(group.name(), String.valueOf(groups.contains(group)));
        Path dir = Files.createDirectories(file.toAbsolutePath().getParent());
        Path tmp = Files.createTempFile(dir, "mobbob-", ".tmp");
        try {
            try (var writer = Files.newBufferedWriter(tmp)) {
                p.store(writer, "MobboB by CodeXceed | K opens settings\n"
                        + "volume 0-100%, intensity 0-150%, radius 2-64 blocks | switches true/false");
            }
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(tmp);
        }
    }
}
