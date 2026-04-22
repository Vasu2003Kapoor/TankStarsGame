package com.tankstars.game.weapons;

/**
 * Laser – extreme damage but tiny blast radius.
 * Rewards precision aiming.  Quadratic falloff makes near-misses
 * almost worthless.
 */
public class LaserWeapon implements WeaponStrategy {

    private static final WeaponType TYPE = WeaponType.LASER;

    @Override public WeaponType getType()              { return TYPE;                    }
    @Override public String     getName()              { return TYPE.getName();           }
    @Override public float      getMaxDamage()         { return TYPE.getDamage();         }
    @Override public float      getBlastRadius()       { return TYPE.getBlastRadius();    }
    @Override public float      getSpeedMultiplier()   { return TYPE.getSpeedMultiplier();}
    @Override public String     getProjectileTexture() { return TYPE.getProjectileTexture(); }
    @Override public String     getIconTexture()       { return TYPE.getIconTexture();    }

    @Override
    public float calculateDamage(float distanceFromImpact) {
        if (distanceFromImpact >= getBlastRadius()) return 0f;
        // Quadratic falloff – very steep
        float ratio = 1f - (distanceFromImpact / getBlastRadius());
        return getMaxDamage() * ratio * ratio;
    }
}
