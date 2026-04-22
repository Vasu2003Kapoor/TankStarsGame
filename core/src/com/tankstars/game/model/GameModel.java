package com.tankstars.game.model;

import com.tankstars.game.GameConfig;
import com.tankstars.game.commands.CommandHistory;

/**
 * Central game state model (MVC "model").
 * Holds all mutable game state and exposes operations on it.
 */
public class GameModel {

    private Player   player1;
    private Player   player2;
    private Player   currentPlayer;
    private Wind     wind;
    private Terrain  terrain;
    private Projectile activeProjectile;
    private GamePhase  phase;
    private float      turnTimer;
    private boolean    gameOver;
    private Player     winner;
    private final CommandHistory commandHistory = new CommandHistory();

    public GameModel() {
        this.wind      = new Wind();
        this.phase     = GamePhase.MOVEMENT;
        this.turnTimer = GameConfig.TURN_TIME;
        this.gameOver  = false;
    }

    // ── Turn management ───────────────────────────────────

    public void switchTurn() {
        currentPlayer = (currentPlayer == player1) ? player2 : player1;
        currentPlayer.getTank().onTurnStart();
        currentPlayer.getTank().setAimAngle(GameConfig.DEFAULT_AIM_ANGLE);
        currentPlayer.getTank().setAimPower(GameConfig.DEFAULT_AIM_POWER);
        wind.randomize();
        turnTimer = GameConfig.TURN_TIME;
        phase     = GamePhase.MOVEMENT;
    }

    public Player getOpponent() {
        return (currentPlayer == player1) ? player2 : player1;
    }

    public void decrementTurnTimer(float dt) {
        turnTimer -= dt;
    }

    // ── Win condition ─────────────────────────────────────

    public void checkWinCondition() {
        if (player1.getTank().getHealth().isDead()) {
            gameOver = true;
            winner   = player2;
            phase    = GamePhase.GAME_OVER;
        } else if (player2.getTank().getHealth().isDead()) {
            gameOver = true;
            winner   = player1;
            phase    = GamePhase.GAME_OVER;
        }
    }

    // ── Getters / Setters ─────────────────────────────────

    public Player       getPlayer1()          { return player1;          }
    public Player       getPlayer2()          { return player2;          }
    public Player       getCurrentPlayer()    { return currentPlayer;    }
    public Wind         getWind()             { return wind;             }
    public Terrain      getTerrain()          { return terrain;          }
    public Projectile   getActiveProjectile() { return activeProjectile; }
    public GamePhase    getPhase()            { return phase;            }
    public float        getTurnTimer()        { return turnTimer;        }
    public boolean      isGameOver()          { return gameOver;         }
    public Player       getWinner()           { return winner;           }
    public CommandHistory getCommandHistory()  { return commandHistory;   }

    public void setPlayer1(Player p)          { this.player1 = p;          }
    public void setPlayer2(Player p)          { this.player2 = p;          }
    public void setCurrentPlayer(Player p)    { this.currentPlayer = p;    }
    public void setTerrain(Terrain t)         { this.terrain = t;          }
    public void setActiveProjectile(Projectile p) { this.activeProjectile = p; }
    public void setPhase(GamePhase phase)     { this.phase = phase;        }
    public void setTurnTimer(float t)         { this.turnTimer = t;        }
    public void setGameOver(boolean go)       { this.gameOver = go;        }
    public void setWinner(Player w)           { this.winner = w;           }
}
