package com.tankstars.game.model;

/**
 * Represents a player in the game.
 */
public class Player {

    private final String  name;
    private final boolean isAI;
    private Tank  tank;
    private int   score;

    public Player(String name, boolean isAI) {
        this.name = name;
        this.isAI = isAI;
        this.score = 0;
    }

    public String  getName()  { return name;  }
    public boolean isAI()     { return isAI;  }
    public Tank    getTank()  { return tank;   }
    public int     getScore() { return score;  }

    public void setTank(Tank tank)   { this.tank = tank;       }
    public void addScore(int points) { this.score += points;   }
    public void setScore(int score)  { this.score = score;     }
}
