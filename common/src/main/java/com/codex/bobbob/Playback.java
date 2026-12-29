package com.codex.bobbob;

/** One shared timeline. Interpolate between observations from Minecraft's audio thread. */
public final class Playback {
    private record Cursor(int sample, long nanos) {}
    private volatile Cursor cursor;
    private long previous;
    private double seconds;
    private boolean paused;

    public void observe(int sample, long now) {
        if (sample >= 0 && sample < Motion.SAMPLES) cursor = new Cursor(sample, now);
    }

    public double advance(long now, boolean pause) {
        Cursor c = cursor;
        if (!pause && !paused) {
            if (c != null && now - c.nanos < 250_000_000L)
                seconds = (double)c.sample / Motion.RATE + Math.max(0, now - c.nanos) * 1e-9;
            else if (previous != 0)
                seconds += (now - previous) * 1e-9;
        }
        if (pause) cursor = null;
        previous = now;
        paused = pause;
        return seconds %= Motion.LENGTH;
    }

    public static float approach(float gain, float target) {
        // 350 ms in, 600 ms out at 20 ticks/s, reversible at the range boundary.
        return gain < target ? Math.min(target, gain + 1f/7) : Math.max(target, gain - 1f/12);
    }
}
