package com.tankstars.game.model;

/**
 * Enum representing distinct tank types, each with unique base stats.
 * Demonstrates the use of enums as lightweight value objects.
 */
public enum TankType {

    ABRAMS ("Abrams",  "Frame 1.png", "Frame 1.png", 120f, 80f,  100f),
    HELIOS ("Helios",  "Frame 2.png", "Helios.png",  100f, 100f, 120f),
    TOXIC  ("Toxic",   "Frame 1.png", "Toxic.png",    80f, 120f,  90f);

    private final String displayName;
    private final String gameTexture;     // used during gameplay
    private final String selectTexture;   // used on selection screen
    private final float  baseHealth;
    private final float  baseSpeed;
    private final float  baseFuel;

    TankType(String displayName, String gameTexture, String selectTexture,
             float baseHealth, float baseSpeed, float baseFuel) {
        this.displayName   = displayName;
        this.gameTexture   = gameTexture;
        this.selectTexture = selectTexture;
        this.baseHealth    = baseHealth;
        this.baseSpeed     = baseSpeed;
        this.baseFuel      = baseFuel;
    }

    public String getDisplayName()   { return displayName;   }
    public String getGameTexture()   { return gameTexture;   }
    public String getSelectTexture() { return selectTexture; }
    public float  getBaseHealth()    { return baseHealth;    }
    public float  getBaseSpeed()     { return baseSpeed;     }
    public float  getBaseFuel()      { return baseFuel;      }
}
