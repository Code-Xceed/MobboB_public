package com.codex.bobbob;

/** Attached to each extracted living render state, shared by the base model and its layers. */
public interface Dancer {
    void mobbob$set(Motion frame, float amount, boolean free);
    Motion mobbob$frame();
    float mobbob$amount();
    boolean mobbob$free();
}
