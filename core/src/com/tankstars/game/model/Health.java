package com.tankstars.game.model;

import com.badlogic.gdx.math.MathUtils;

/**
 * Encapsulates a tank's health with proper clamping and queries.
 */
public class Health {

    private float current;
    private final float max;

    public Health(float max) {
        this.max     = max;
        this.current = max;
    }

    public void takeDamage(float amount) {
        if (amount <= 0) return;
        current = MathUtils.clamp(current - amount, 0f, max);
    }

    public void heal(float amount) {
        if (amount <= 0) return;
        current = MathUtils.clamp(current + amount, 0f, max);
    }

    public boolean isDead()       { return current <= 0; }
    public float   getCurrent()   { return current;      }
    public float   getMax()       { return max;          }
    public float   getPercentage(){ return current / max;}

    /** Used when loading a saved game. */
    public void setCurrent(float value) {
        this.current = MathUtils.clamp(value, 0f, max);
    }
}
