package com.tankstars.game.weapons;

/**
 * Strategy pattern interface for weapons.
 * Each implementation provides its own damage-falloff behaviour.
 */
public interface WeaponStrategy {

    WeaponType getType();
    String     getName();
    float      getMaxDamage();
    float      getBlastRadius();
    float      getSpeedMultiplier();
    String     getProjectileTexture();
    String     getIconTexture();

    /**
     * Calculate the damage dealt to a target at the given distance
     * from the impact centre.  Each weapon has its own falloff curve.
     *
     * @param distanceFromImpact distance in world units
     * @return damage value (0 if out of range)
     */
    float calculateDamage(float distanceFromImpact);
}
