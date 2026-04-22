package com.tankstars.game.model;

import com.badlogic.gdx.math.MathUtils;

/**
 * Encapsulates a tank's fuel with consumption and refill logic.
 */
public class Fuel {

    private float current;
    private final float max;

    public Fuel(float max) {
        this.max     = max;
        this.current = max;
    }

    /** Consume fuel. Returns the amount actually consumed (may be less if tank is low). */
    public float consume(float amount) {
        float actual = Math.min(amount, current);
        current = MathUtils.clamp(current - actual, 0f, max);
        return actual;
    }

    public void refill() {
        current = max;
    }

    public boolean isEmpty()      { return current <= 0;  }
    public float   getCurrent()   { return current;       }
    public float   getMax()       { return max;           }
    public float   getPercentage(){ return current / max; }

    public void setCurrent(float value) {
        this.current = MathUtils.clamp(value, 0f, max);
    }
}
