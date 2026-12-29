package com.codex.bobbob;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;

import java.io.IOException;
import java.nio.file.Path;

import static com.codex.bobbob.Settings.Group;

public final class MobboB implements ClientModInitializer {
    static final Settings settings = new Settings();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("mobbob.properties");
    private static final System.Logger LOG = System.getLogger("MobboB");
    private static ClientLevel world;
    private static Playback clock = new Playback();
    private static HamburgerSound sound;
    private static Motion motion;
    private static Motion previousPose;
    private static int retry;

    @Override public void onInitializeClient() {
        try { settings.initialize(FILE); }
        catch (IOException | IllegalArgumentException ex) {
            LOG.log(System.Logger.Level.WARNING, "Cannot initialize MobboB settings", ex);
        }
    }

    static void save() {
        try { settings.save(FILE); }
        catch (IOException ex) { LOG.log(System.Logger.Level.WARNING, "Cannot save MobboB settings", ex); }
    }

    private static Group group(LivingEntity entity) {
        if (entity instanceof Player) return Group.PLAYERS;
        if (entity instanceof AbstractVillager) return Group.VILLAGERS;
        var category = entity.getType().getCategory();
        if (entity instanceof Animal || (category != MobCategory.MONSTER && category != MobCategory.MISC))
            return Group.ANIMALS;
        return Group.MOBS;
    }

    private static boolean eligible(LivingEntity e) {
        return !(e instanceof ArmorStand) && e.isAlive() && !e.isInvisible()
                && !e.isSpectator() && !e.isSleeping() && !e.isAutoSpinAttack() && !e.isFallFlying()
                && (!(e instanceof Player) || !e.isVisuallySwimming()) && settings.groups.contains(group(e));
    }

    public static void capture(LivingEntity entity, Dancer state) {
        Motion frame = motion;
        if (frame == null || entity.level() != world || !settings.enabled() || !eligible(entity)) {
            state.mobbob$set(null, 0, false);
            return;
        }
        boolean busy = entity.isUsingItem() || PoseApi.swinging(entity);
        float amount = settings.intensity * .01f;
        if (entity.isCrouching() || entity.isPassenger() || busy) amount *= .35f;
        boolean free = !busy && !entity.isCrouching() && !entity.isPassenger()
                && entity.getMainHandItem().isEmpty() && entity.getOffhandItem().isEmpty();
        state.mobbob$set(frame, amount, free);
    }

    public static void frame(Minecraft client) {
        if (world != client.level) {
            stop(client);
            world = client.level;
            clock = new Playback();
            previousPose = null;
            retry = 0;
        }
        if (world == null || !settings.enabled()) {
            motion = previousPose = null;
            return;
        }
        double phase = clock.advance(System.nanoTime(), client.isPaused());
        motion = Motion.sample(phase).enterFrom(previousPose, phase);
        if (phase >= .18) previousPose = null;
    }

    private static boolean nearby(Minecraft client) {
        if (client.player == null || !settings.enabled() || !settings.music || settings.volume == 0
                || client.options.getFinalSoundSourceVolume(SoundSource.RECORDS) <= 0) return false;
        double r2 = settings.radius * settings.radius;
        for (Entity e : world.entitiesForRendering()) {
            if (e != client.player && e instanceof LivingEntity living
                    && client.player.distanceToSqr(e) <= r2 && eligible(living)) return true;
        }
        return false;
    }

    public static void tick(Minecraft client) {
        if (world == null || world != client.level || client.isPaused()) return;
        var manager = client.getSoundManager();
        if (sound != null && !manager.isActive(sound)) {
            sound.finish();
            sound = null;
            retry = 20;
        }
        if (retry > 0) { retry--; return; }
        boolean play = nearby(client);
        if (play && sound == null) {
            var candidate = new HamburgerSound();
            if (manager.play(candidate) == SoundEngine.PlayResult.NOT_STARTED) {
                retry = 40;
                return;
            }
            sound = candidate;
            previousPose = motion;
            clock = sound.clock;
        }
        if (sound != null && !sound.fade(play, settings.volume * .01f)) stop(client);
    }

    public static void stop(Minecraft client) {
        if (sound != null) {
            sound.finish();
            client.getSoundManager().stop(sound);
            sound = null;
        }
    }
}
