package com.tankstars.game.ai;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.tankstars.game.GameConfig;
import com.tankstars.game.model.Tank;
import com.tankstars.game.model.Wind;

/**
 * Simple heuristic-based AI controller.
 * Computes a reasonable (but imperfect) shot towards the enemy.
 */
public class AIController {

    private final float accuracy;

    public AIController(float accuracy) {
        this.accuracy = MathUtils.clamp(accuracy, 0f, 1f);
    }

    /**
     * Decide whether and how far to move.
     * @return movement direction (-1, 0, or +1)
     */
    public int decideMovement(Tank aiTank, Tank enemyTank) {
        float dist = Math.abs(aiTank.getPosition().x - enemyTank.getPosition().x);
        // Prefer being at medium range (300-500 units)
        if (dist < 250) return aiTank.getFacingDirection() * -1; // back away
        if (dist > 600) return aiTank.getFacingDirection();       // approach
        return 0; // stay put
    }

    /**
     * Calculate aim angle in degrees for hitting the enemy.
     */
    public float calculateAngle(Tank aiTank, Tank enemyTank, Wind wind) {
        Vector2 me   = aiTank.getPosition();
        Vector2 them = enemyTank.getPosition();

        float dx = them.x - me.x;
        float dy = them.y - me.y;

        // Basic angle from horizontal aiming
        float baseAngle = MathUtils.atan2(dy, Math.abs(dx)) * MathUtils.radiansToDegrees;
        // Lob it: bias upward
        float angle = Math.max(25f, baseAngle + 30f);

        // Add noise inversely proportional to accuracy
        float noise = (1f - accuracy) * MathUtils.random(-15f, 15f);
        angle = MathUtils.clamp(angle + noise, GameConfig.MIN_ANGLE, GameConfig.MAX_ANGLE);
        return angle;
    }

    /**
     * Calculate aim power for reaching the enemy.
     */
    public float calculatePower(Tank aiTank, Tank enemyTank, float angle, Wind wind) {
        float dx = Math.abs(enemyTank.getPosition().x - aiTank.getPosition().x);
        float g  = Math.abs(GameConfig.GRAVITY_Y);
        float rad = angle * MathUtils.degreesToRadians;
        float sin2a = (float) Math.sin(2 * rad);

        // Solve range formula: R = v² sin(2θ) / g  →  v = sqrt(R * g / sin(2θ))
        float denominator = Math.max(sin2a, 0.1f);
        float v = (float) Math.sqrt(dx * g / denominator);
        float power = v / GameConfig.POWER_MULTIPLIER;

        // Wind compensation (rough)
        power -= wind.getStrength() * aiTank.getFacingDirection() * 2f;

        // Add noise
        float noise = (1f - accuracy) * MathUtils.random(-8f, 8f);
        power = MathUtils.clamp(power + noise, GameConfig.MIN_POWER, GameConfig.MAX_POWER);
        return power;
    }

    /**
     * Select a random weapon index (AI doesn't optimize weapon choice).
     */
    public int chooseWeapon(Tank aiTank) {
        return MathUtils.random(aiTank.getWeapons().size() - 1);
    }
}
