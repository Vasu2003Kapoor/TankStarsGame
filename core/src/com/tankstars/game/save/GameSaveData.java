package com.tankstars.game.save;

/**
 * Plain data object for serializing / deserializing game state.
 * All fields are public for libGDX Json compatibility.
 */
public class GameSaveData {

    public String  player1TankType;
    public float   player1Health;
    public float   player1Fuel;
    public float   player1X;
    public float   player1Y;
    public int     player1Score;

    public String  player2TankType;
    public float   player2Health;
    public float   player2Fuel;
    public float   player2X;
    public float   player2Y;
    public int     player2Score;
    public boolean player2IsAI;

    public boolean isPlayer1Turn;
    public float   windStrength;
}
