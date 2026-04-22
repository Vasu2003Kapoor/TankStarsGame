package com.tankstars.game.utils;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.tankstars.game.GameConfig;

/**
 * Calculates trajectory preview points for the aiming HUD.
 * Uses kinematic equations matching the Box2D physics simulation.
 */
public final class TrajectoryCalculator {

    private TrajectoryCalculator() { }

    /**
     * Compute trajectory preview points.
     *
     * @param start     launch position
     * @param angleDeg  aim angle in degrees
     * @param power     aim power (0–100)
     * @param facing    +1 or -1
     * @param wind      wind force vector
     * @param numPoints number of dots to compute
     * @return array of world-space positions along the predicted arc
     */
    public static Vector2[] calculate(Vector2 start, float angleDeg, float power,
                                      int facing, Vector2 wind, int numPoints) {
        float speed = power * GameConfig.POWER_MULTIPLIER;
        float vx = speed * MathUtils.cosDeg(angleDeg) * facing;
        float vy = speed * MathUtils.sinDeg(angleDeg);

        float dt = 0.08f; // time step per sample
        Vector2[] points = new Vector2[numPoints];

        for (int i = 0; i < numPoints; i++) {
            float t = (i + 1) * dt;
            float px = start.x + vx * t + 0.5f * wind.x * t * t;
            float py = start.y + vy * t + 0.5f * GameConfig.GRAVITY_Y * t * t;
            points[i] = new Vector2(px, py);
        }
        return points;
    }
}
