package com.tankstars.game.weapons;

/**
 * Cluster Bomb – two-tier damage: high damage in inner zone,
 * moderate damage in outer zone, rewarding area denial.
 */
public class ClusterBombWeapon implements WeaponStrategy {

    private static final WeaponType TYPE = WeaponType.CLUSTER_BOMB;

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
        float innerRadius = getBlastRadius() * 0.4f;
        if (distanceFromImpact <= innerRadius) {
            return getMaxDamage();          // full damage
        }
        return getMaxDamage() * 0.45f;     // outer ring half-damage
    }
}
