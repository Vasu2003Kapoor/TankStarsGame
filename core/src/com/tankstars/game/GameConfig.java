package com.tankstars.game;

/**
 * Central configuration holding all game constants.
 * Eliminates magic numbers throughout the codebase.
 */
public final class GameConfig {

    // ── Screen ──────────────────────────────────────────────
    public static final float WORLD_WIDTH  = 1200f;
    public static final float WORLD_HEIGHT = 600f;

    // ── Physics ─────────────────────────────────────────────
    public static final float GRAVITY_Y           = -20f;
    public static final float MAP_SCALE            = 1.5f;
    public static final int   VELOCITY_ITERATIONS  = 6;
    public static final int   POSITION_ITERATIONS  = 2;

    // ── Tank ────────────────────────────────────────────────
    public static final float TANK_WIDTH       = 50f;
    public static final float TANK_HEIGHT      = 40f;
    public static final float TANK_BODY_RADIUS = 15f;
    public static final float TANK_MAX_SPEED   = 120f;
    public static final float TANK_MOVE_IMPULSE = 5f;
    public static final float DEFAULT_MAX_FUEL  = 100f;
    public static final float FUEL_RATE         = 0.3f;

    // ── Weapon / Aiming ─────────────────────────────────────
    public static final float POWER_MULTIPLIER = 4f;
    public static final float DEFAULT_AIM_ANGLE = 45f;
    public static final float DEFAULT_AIM_POWER = 50f;
    public static final float MIN_ANGLE         = 5f;
    public static final float MAX_ANGLE         = 175f;
    public static final float MIN_POWER         = 10f;
    public static final float MAX_POWER         = 100f;
    public static final float ANGLE_SPEED       = 60f;   // degrees per second
    public static final float POWER_SPEED       = 40f;   // units per second

    // ── Projectile ──────────────────────────────────────────
    public static final float PROJECTILE_RADIUS = 3f;
    public static final float PROJECTILE_OFFSET = 25f;

    // ── Combat ──────────────────────────────────────────────
    public static final float TERRAIN_DESTROY_DEPTH = 20f;

    // ── Collision Categories (bitmasks) ─────────────────────
    public static final short CATEGORY_TERRAIN    = 0x0001;
    public static final short CATEGORY_TANK       = 0x0002;
    public static final short CATEGORY_PROJECTILE = 0x0004;

    // ── Turn ────────────────────────────────────────────────
    public static final float TURN_TIME        = 30f;
    public static final float RESOLUTION_DELAY = 1.5f;

    // ── Wind ────────────────────────────────────────────────
    public static final float MAX_WIND = 3f;

    // ── AI ──────────────────────────────────────────────────
    public static final float AI_ACCURACY = 0.85f;

    // ── Audio (mutable settings) ────────────────────────────
    public static float masterVolume = 1.0f;
    public static float sfxVolume    = 1.0f;
    public static float musicVolume  = 0.5f;

    // ── Player spawn positions ──────────────────────────────
    public static final float P1_SPAWN_X = 150f;
    public static final float P1_SPAWN_Y = 235f;
    public static final float P2_SPAWN_X = 1000f;
    public static final float P2_SPAWN_Y = 235f;

    private GameConfig() { /* non-instantiable */ }
}
