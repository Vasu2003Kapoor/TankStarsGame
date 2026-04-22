package com.tankstars.game.model;

import com.badlogic.gdx.physics.box2d.World;
import com.tankstars.game.GameConfig;

/**
 * Factory pattern – creates fully configured Tank instances.
 */
public final class TankFactory {

    private TankFactory() { }

    /**
     * Create a tank of the given type positioned in the world.
     *
     * @param world  Box2D world
     * @param type   tank archetype
     * @param x      initial x position
     * @param y      initial y position
     * @param facing +1 = facing right, -1 = facing left
     */
    public static Tank create(World world, TankType type, float x, float y, int facing) {
        Tank tank = new Tank(type, facing);
        tank.createBody(world, x, y);
        return tank;
    }

    /** Convenience: create player 1 (left side, facing right). */
    public static Tank createPlayer1(World world, TankType type) {
        return create(world, type,
                      GameConfig.P1_SPAWN_X, GameConfig.P1_SPAWN_Y, 1);
    }

    /** Convenience: create player 2 (right side, facing left). */
    public static Tank createPlayer2(World world, TankType type) {
        return create(world, type,
                      GameConfig.P2_SPAWN_X, GameConfig.P2_SPAWN_Y, -1);
    }
}
