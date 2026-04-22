package com.tankstars.game.model;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.tankstars.game.GameConfig;

/**
 * Represents the wind acting on projectiles each turn.
 */
public class Wind {

    private float strength; // negative = left, positive = right

    public Wind() {
        randomize();
    }

    /** Generate a new random wind for the next turn. */
    public void randomize() {
        strength = MathUtils.random(-GameConfig.MAX_WIND, GameConfig.MAX_WIND);
    }

    /** Wind force vector applied to projectile bodies each frame. */
    public Vector2 getForce() {
        return new Vector2(strength, 0);
    }

    public float getStrength() {
        return strength;
    }

    /** Direction string for HUD display. */
    public String getDirectionLabel() {
        if (Math.abs(strength) < 0.3f) return "Calm";
        return strength < 0 ? "← Wind" : "Wind →";
    }

    public void setStrength(float s) {
        this.strength = MathUtils.clamp(s, -GameConfig.MAX_WIND, GameConfig.MAX_WIND);
    }
}
