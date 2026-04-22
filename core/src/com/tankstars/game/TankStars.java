package com.tankstars.game;

import com.badlogic.gdx.Game;
import com.tankstars.game.assets.Assets;
import com.tankstars.game.events.EventBus;
import com.tankstars.game.screens.MenuScreen;

/**
 * Main entry point for the libGDX game.
 * Extends {@link Game} to leverage built-in screen management.
 * Assets are loaded once here and shared globally via the singleton.
 */
public class TankStars extends Game {

    @Override
    public void create() {
        // Load all shared assets up-front
        Assets.getInstance().load();

        // Start with the splash / menu screen
        setScreen(new MenuScreen(this));
    }

    @Override
    public void dispose() {
        super.dispose();
        Assets.getInstance().dispose();
        EventBus.getInstance().clear();
    }
}
