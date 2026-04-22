package com.tankstars.game.model;

/**
 * Represents the distinct phases within a single game turn.
 * Implements a phase-based State pattern for the game loop.
 */
public enum GamePhase {
    MOVEMENT,
    AIMING,
    FIRING,
    RESOLUTION,
    GAME_OVER
}
