package com.tankstars.game;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

/**
 * Desktop launcher.
 * Configures the window and starts the libGDX application.
 */
public class DesktopLauncher {

    public static void main(String[] arg) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setWindowedMode((int) GameConfig.WORLD_WIDTH, (int) GameConfig.WORLD_HEIGHT);
        config.setForegroundFPS(60);
        config.setTitle("Tank Stars");
        config.setResizable(false);
        new Lwjgl3Application(new TankStars(), config);
    }
}
