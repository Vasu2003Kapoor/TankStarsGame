package com.tankstars.game.save;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;
import com.tankstars.game.model.GameModel;
import com.tankstars.game.model.Player;
import com.tankstars.game.model.Tank;

/**
 * Manages saving and loading of game state using libGDX's Json serializer.
 * Replaces the broken original Serialize class.
 */
public final class SaveManager {

    private static final String SAVE_FILE = "tankstars_save.json";

    private SaveManager() { }

    /** Persist the current game state. */
    public static void save(GameModel model) {
        GameSaveData data = new GameSaveData();

        Player p1 = model.getPlayer1();
        Tank t1   = p1.getTank();
        data.player1TankType = t1.getType().name();
        data.player1Health   = t1.getHealth().getCurrent();
        data.player1Fuel     = t1.getFuel().getCurrent();
        data.player1X        = t1.getPosition().x;
        data.player1Y        = t1.getPosition().y;
        data.player1Score    = p1.getScore();

        Player p2 = model.getPlayer2();
        Tank t2   = p2.getTank();
        data.player2TankType = t2.getType().name();
        data.player2Health   = t2.getHealth().getCurrent();
        data.player2Fuel     = t2.getFuel().getCurrent();
        data.player2X        = t2.getPosition().x;
        data.player2Y        = t2.getPosition().y;
        data.player2Score    = p2.getScore();
        data.player2IsAI     = p2.isAI();

        data.isPlayer1Turn = (model.getCurrentPlayer() == p1);
        data.windStrength  = model.getWind().getStrength();

        Json json = new Json();
        FileHandle file = Gdx.files.local(SAVE_FILE);
        file.writeString(json.prettyPrint(data), false);

        Gdx.app.log("SaveManager", "Game saved to " + file.path());
    }

    /** Load a previously saved game state. Returns null if no save exists. */
    public static GameSaveData load() {
        FileHandle file = Gdx.files.local(SAVE_FILE);
        if (!file.exists()) return null;
        Json json = new Json();
        return json.fromJson(GameSaveData.class, file);
    }

    /** Check if a save file exists. */
    public static boolean hasSave() {
        return Gdx.files.local(SAVE_FILE).exists();
    }

    /** Delete the save file. */
    public static void deleteSave() {
        FileHandle file = Gdx.files.local(SAVE_FILE);
        if (file.exists()) file.delete();
    }
}
