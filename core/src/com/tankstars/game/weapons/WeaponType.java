package com.tankstars.game.weapons;

/**
 * Enum cataloging every weapon type with its base statistics.
 */
public enum WeaponType {

    MISSILE      ("Missile",       40f, 60f,  1.0f, "missile.png", "wep1.png"),
    SHOTGUN      ("Shotgun",       25f, 35f,  1.2f, "missile.png", "wep2.png"),
    CLUSTER_BOMB ("Cluster Bomb",  50f, 80f,  0.8f, "missile.png", "wep3.png"),
    LASER        ("Laser",         60f, 25f,  1.5f, "missile.png", "wep1.png");

    private final String name;
    private final float  damage;
    private final float  blastRadius;
    private final float  speedMultiplier;
    private final String projectileTexture;
    private final String iconTexture;

    WeaponType(String name, float damage, float blastRadius,
               float speedMultiplier, String projectileTexture, String iconTexture) {
        this.name              = name;
        this.damage            = damage;
        this.blastRadius       = blastRadius;
        this.speedMultiplier   = speedMultiplier;
        this.projectileTexture = projectileTexture;
        this.iconTexture       = iconTexture;
    }

    public String getName()              { return name;              }
    public float  getDamage()            { return damage;            }
    public float  getBlastRadius()       { return blastRadius;       }
    public float  getSpeedMultiplier()   { return speedMultiplier;   }
    public String getProjectileTexture() { return projectileTexture; }
    public String getIconTexture()       { return iconTexture;       }
}
