package com.codex.bobbob;

/** Frame numbers refer to the 30 fps source. Values are normalized, independent of model size. */
public record Motion(float nod, float sway, float tilt, float wag, float point,
                     float lean, float glance, float shoulder, float wrist) {
    public static final int RATE = 44100;
    public static final int SAMPLES = 780288;
    public static final double LENGTH = (double) SAMPLES / RATE;

    // Local extrema of the tracked chin, corrected for the camera zoom at frames 68–128.
    private static final float[] CHIN = {
        0,-.92f, 6,.88f, 9,.85f, 17,-.96f, 23,1, 25,.96f, 33,-1,
        39,.92f, 41,.94f, 50,-1, 56,1, 58,.94f, 67,-.97f, 73,.94f,
        75,.88f, 83,-1, 89,1, 91,.93f, 100,-1, 106,.96f, 108,.93f,
        116,-1, 122,.9f, 124,.86f, 133,-.95f,
        139,1, 141,.97f, 150,-1, 156,.95f, 158,.94f, 166,-1,
        171,.94f, 174,.92f, 182,-1, 188,1, 190,.97f, 199,-1,
        204,1, 206,.98f, 215,-1, 220,.98f, 223,.90f, 231,-1,
        236,1, 238,.95f, 248,-.96f, 252,1, 255,.88f, 264,-1, 266,-.92f
    };
    private static final float[] SWAY = {
        0,.65f, 6,.78f, 18,-.96f, 34,.93f, 38,.9f, 51,-1, 65,.94f,
        68,.95f, 83,-.96f, 100,1, 114,-1, 129,.84f, 137,.64f,
        150,-.86f, 166,.92f, 183,-.85f, 198,.90f, 215,-.89f,
        230,.96f, 247,-.92f, 262,.91f, 266,.65f
    };
    private static final float[] WAG = {
        0,-1, 6,-.97f, 12,.39f, 17,1, 20,.92f, 26,-.84f, 33,-1,
        38,-.97f, 44,.56f, 49,1, 52,.91f, 58,-.88f, 65,-1,
        70,-.94f, 76,.48f, 82,.98f, 85,.86f, 91,-.86f, 98,-1,
        103,-.96f, 109,.61f, 113,1, 116,.86f, 122,-.9f, 128,-1
    };
    // Glances stand in for eye movement on fixed-texture faces.
    private static final float[] LOOK = {
        0,0, 134,0, 147,-.05f, 160,0, 200,0, 203,.08f, 205,1,
        208,.86f, 225,.88f, 228,.72f, 231,0, 234,-.16f, 237,-1,
        240,-.85f, 258,-.89f, 261,-.78f, 266,0
    };

    public static Motion sample(double seconds) {
        double time = seconds % LENGTH;
        if (time < 0) time += LENGTH;
        float f = (float)(time * 30);
        if (f >= 266) f -= 266;
        // The second pass ends a few frames early. Close on the first pose during the fade.
        float end = time > 16 ? (float)(LENGTH * 30 - 266) : 266;
        float reset = ease(f, end - 6, end);
        float nod = mix(curve(CHIN, f), CHIN[1], reset);
        float sway = mix(curve(SWAY, f), SWAY[1], reset);
        float lean = ease(f, 129, 138) * (1 - reset);
        // Lift the forearm before the flash so the hand settles on the first beat.
        float point = 1 - ease(f, 124, 135) + ease(f, end - 10, end);
        float shoulder = mix(curve(CHIN, f - 1.4f), CHIN[1], reset);
        float tilt = (1 - lean) * (.69f + .21f * nod) + sway * .24f;
        return new Motion(nod, sway, tilt, curve(WAG, f), point, lean,
                curve(LOOK, f) * (1 - reset), shoulder, curve(WAG, f - 1.15f));
    }

    /** Follow the chin into the dip, then let the shoulders catch up on the way out. */
    public float heightScale(float amount) {
        float pulse = mix(nod, shoulder, .36f);
        float delta = -pulse * (.030f + .006f * pulse) * (1 + .08f * lean);
        return 1 + Math.clamp(delta * amount, -.055f, .038f);
    }

    /** Blend in the opening pose when an audible loop takes over from the silent timeline. */
    public Motion enterFrom(Motion old, double seconds) {
        if (old == null || seconds >= .18) return this;
        float t = ease((float)seconds, 0, .18f);
        return new Motion(mix(old.nod, nod, t), mix(old.sway, sway, t), mix(old.tilt, tilt, t),
                mix(old.wag, wag, t), mix(old.point, point, t), mix(old.lean, lean, t),
                mix(old.glance, glance, t), mix(old.shoulder, shoulder, t), mix(old.wrist, wrist, t));
    }

    private static float curve(float[] keys, float frame) {
        int lo = 0, hi = keys.length / 2 - 1;
        while (hi - lo > 1) {
            int mid = (lo + hi) >>> 1;
            if (keys[2 * mid] <= frame) lo = mid;
            else hi = mid;
        }
        int i = lo * 2;
        float span = keys[i+2] - keys[i];
        float t = Math.clamp((frame - keys[i]) / span, 0f, 1f);
        float base = mix(keys[i+1], keys[i+3], t*t*(3 - 2*t));
        // Monotone Hermite interpolation carries velocity through intermediate keys.
        return base + span * t * (1-t) * ((1-t) * slope(keys, i) - t * slope(keys, i+2));
    }

    private static float slope(float[] keys, int i) {
        if (i == 0 || i+2 >= keys.length) return 0;
        float before = (keys[i+1] - keys[i-1]) / (keys[i] - keys[i-2]);
        float after = (keys[i+3] - keys[i+1]) / (keys[i+2] - keys[i]);
        return before * after <= 0 ? 0 : 2 * before * after / (before + after);
    }

    private static float ease(float x, float a, float b) {
        float t = Math.clamp((x - a)/(b - a), 0f, 1f);
        return t*t*(3 - 2*t);
    }

    private static float mix(float a, float b, float amount) {
        return a + (b - a) * amount;
    }
}
