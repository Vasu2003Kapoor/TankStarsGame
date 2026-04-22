package com.tankstars.game.commands;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Stores executed commands, enabling undo functionality.
 */
public class CommandHistory {

    private final Deque<Command> history = new ArrayDeque<>();
    private final Deque<Command> undone  = new ArrayDeque<>();

    /** Execute a command and record it in history. */
    public void execute(Command command) {
        command.execute();
        history.push(command);
        undone.clear();
    }

    /** Undo the last executed command. */
    public boolean undo() {
        if (history.isEmpty()) return false;
        Command cmd = history.pop();
        cmd.undo();
        undone.push(cmd);
        return true;
    }

    /** Redo the last undone command. */
    public boolean redo() {
        if (undone.isEmpty()) return false;
        Command cmd = undone.pop();
        cmd.execute();
        history.push(cmd);
        return true;
    }

    /** Clear all history. */
    public void clear() {
        history.clear();
        undone.clear();
    }

    public int size() {
        return history.size();
    }
}
