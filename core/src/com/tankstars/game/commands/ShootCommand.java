package com.tankstars.game.commands;

import com.tankstars.game.model.Tank;
import com.tankstars.game.weapons.WeaponStrategy;

/**
 * Encapsulates a shoot action.
 * Records the parameters for replay / logging purposes.
 * Undo is not meaningful for shots, but the interface is satisfied.
 */
public class ShootCommand implements Command {

    private final Tank           tank;
    private final float          angle;
    private final float          power;
    private final WeaponStrategy weapon;
    private Runnable             fireAction;

    public ShootCommand(Tank tank, float angle, float power,
                        WeaponStrategy weapon, Runnable fireAction) {
        this.tank       = tank;
        this.angle      = angle;
        this.power      = power;
        this.weapon     = weapon;
        this.fireAction = fireAction;
    }

    @Override
    public void execute() {
        if (fireAction != null) fireAction.run();
    }

    @Override
    public void undo() {
        // Shots cannot be undone in gameplay
    }

    @Override
    public String describe() {
        return tank.getType().getDisplayName() + " fires "
             + weapon.getName() + " at " + (int) angle + "° power " + (int) power;
    }
}
