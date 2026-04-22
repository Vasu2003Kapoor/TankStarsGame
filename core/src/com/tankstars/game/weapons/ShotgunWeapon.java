package com.tankstars.game.weapons;

/**
 * Shotgun – spread pattern: consistent moderate damage across
 * the blast zone with a sharp drop-off at the edge.
 */
public class ShotgunWeapon implements WeaponStrategy {

    private static final WeaponType TYPE = WeaponType.SHOTGUN;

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
        // Flat damage within 70 % of radius, then sharp drop-off
        float innerRadius = getBlastRadius() * 0.7f;
        if (distanceFromImpact <= innerRadius) {
            return getMaxDamage();
        }
        float outerRange = getBlastRadius() - innerRadius;
        float ratio = 1f - ((distanceFromImpact - innerRadius) / outerRange);
        return getMaxDamage() * ratio * 0.5f;
    }
}
