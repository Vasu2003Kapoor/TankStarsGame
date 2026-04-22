package com.tankstars.game.commands;

/**
 * Command pattern interface.
 * Enables undo/redo, replay, and action logging.
 */
public interface Command {
    void execute();
    void undo();
    String describe();
}
