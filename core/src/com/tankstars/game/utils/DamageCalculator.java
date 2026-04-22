package com.tankstars.game.utils;

import com.badlogic.gdx.math.Vector2;
import com.tankstars.game.weapons.WeaponStrategy;

/**
 * Utility for computing damage from a weapon impact to a target.
 * Delegates to the weapon's own calculateDamage method (Strategy pattern).
 */
public final class DamageCalculator {

    private DamageCalculator() { }

    /**
     * @param weapon        the weapon that exploded
     * @param impactPoint   where the projectile hit
     * @param targetPos     the tank's world position
     * @return damage dealt to the tank (0 if out of blast radius)
     */
    public static float calculate(WeaponStrategy weapon,
                                  Vector2 impactPoint,
                                  Vector2 targetPos) {
        float distance = impactPoint.dst(targetPos);
        return weapon.calculateDamage(distance);
    }
}
