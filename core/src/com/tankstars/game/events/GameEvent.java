package com.tankstars.game.events;

/**
 * Base class for all game events dispatched through the {@link EventBus}.
 */
public class GameEvent {

    private final long timestamp;

    public GameEvent() {
        this.timestamp = System.currentTimeMillis();
    }

    public long getTimestamp() {
        return timestamp;
    }

    // ── Concrete event types as static inner classes ────────

    /** Fired when a tank receives damage. */
    public static class DamageEvent extends GameEvent {
        private final String tankName;
        private final float  damage;

        public DamageEvent(String tankName, float damage) {
            this.tankName = tankName;
            this.damage   = damage;
        }

        public String getTankName() { return tankName; }
        public float  getDamage()   { return damage;   }
    }

    /** Fired when a turn ends and passes to the next player. */
    public static class TurnEndEvent extends GameEvent {
        private final String nextPlayerName;

        public TurnEndEvent(String nextPlayerName) {
            this.nextPlayerName = nextPlayerName;
        }

        public String getNextPlayerName() { return nextPlayerName; }
    }

    /** Fired when the game ends with a winner. */
    public static class GameOverEvent extends GameEvent {
        private final String winnerName;

        public GameOverEvent(String winnerName) {
            this.winnerName = winnerName;
        }

        public String getWinnerName() { return winnerName; }
    }
}
