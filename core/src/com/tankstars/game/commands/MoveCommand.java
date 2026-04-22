package com.tankstars.game.commands;

import com.tankstars.game.model.Tank;
import com.badlogic.gdx.math.Vector2;

/**
 * Encapsulates a tank movement action.
 * Stores before/after positions for undo support.
 */
public class MoveCommand implements Command {

    private final Tank    tank;
    private final float   direction;
    private final float   dt;
    private final Vector2 positionBefore;

    public MoveCommand(Tank tank, float direction, float dt) {
        this.tank      = tank;
        this.direction = direction;
        this.dt        = dt;
        this.positionBefore = new Vector2(tank.getPosition());
    }

    @Override
    public void execute() {
        tank.move(direction, dt);
    }

    @Override
    public void undo() {
        if (tank.getBody() != null) {
            tank.getBody().setTransform(positionBefore, 0);
            tank.getBody().setLinearVelocity(0, 0);
        }
    }

    @Override
    public String describe() {
        return "Move " + tank.getType().getDisplayName()
             + (direction > 0 ? " right" : " left");
    }
}
