package com.tankstars.game.weapons;

/**
 * Standard missile – linear damage falloff from impact centre.
 */
public class MissileWeapon implements WeaponStrategy {

    private static final WeaponType TYPE = WeaponType.MISSILE;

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
        // Linear falloff: 100 % at centre → 0 % at edge
        float ratio = 1f - (distanceFromImpact / getBlastRadius());
        return getMaxDamage() * ratio;
    }
}
