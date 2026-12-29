package com.codex.bobbob;

import com.codex.bobbob.mixins.ChannelAccessor;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import org.lwjgl.openal.AL11;

public final class HamburgerSound extends AbstractTickableSoundInstance {
    final Playback clock = new Playback();
    private ChannelAccess.ChannelHandle handle;
    private float gain;

    HamburgerSound() {
        super(SoundEvent.createVariableRangeEvent(Identifier.parse("mobbob:hamburger")),
                SoundSource.RECORDS, SoundInstance.createUnseededRandom());
        relative = true;
        attenuation = Attenuation.NONE;
        looping = true;
        volume = .001f;
    }

    public void attach(ChannelAccess.ChannelHandle channel) { handle = channel; }

    boolean fade(boolean inRange, float level) {
        gain = Playback.approach(gain, inRange ? 1 : 0);
        float smooth = gain * gain * (3 - 2 * gain);
        volume = smooth * (level > 0 ? level : 0);
        return gain > 0;
    }

    @Override public void tick() {
        if (handle == null || handle.isStopped()) return;
        // The entire clip is one static buffer, so this cursor wraps at the end of the clip.
        handle.execute(channel -> {
            if (channel.playing()) {
                int source = ((ChannelAccessor)(Object) channel).mobbob$source();
                clock.observe(AL11.alGetSourcei(source, AL11.AL_SAMPLE_OFFSET), System.nanoTime());
            }
        });
    }

    void finish() { stop(); handle = null; }
}
