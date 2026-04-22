package com.tankstars.game.assets;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Disposable;
import com.tankstars.game.GameConfig;

import java.util.HashMap;
import java.util.Map;

/**
 * Singleton asset manager.
 * Loads textures and sounds once, caches them, and disposes properly.
 * Eliminates the original problem of creating Textures everywhere.
 */
public class Assets implements Disposable {

    private static Assets instance;
    private final Map<String, Texture> textures = new HashMap<>();
    private Sound clickSound;

    private Assets() { }

    public static Assets getInstance() {
        if (instance == null) {
            instance = new Assets();
        }
        return instance;
    }

    /** Pre-load all shared textures. */
    public void load() {
        loadTex("op.png");
        loadTex("start.png");
        loadTex("bg.png");
        loadTex("purple.png");
        loadTex("yellow.png");
        loadTex("newGame.png");
        loadTex("resume.png");
        loadTex("quit.png");
        loadTex("load.png");
        loadTex("exit.png");
        loadTex("save.png");
        loadTex("pause.png");
        loadTex("sound.png");
        loadTex("select.png");
        loadTex("arrow.png");
        loadTex("back.png");
        loadTex("Frame 1.png");
        loadTex("Frame 2.png");
        loadTex("Helios.png");
        loadTex("Toxic.png");
        loadTex("missile.png");
        loadTex("Ellipse.png");
        loadTex("wep1.png");
        loadTex("wep2.png");
        loadTex("wep3.png");
        loadTex("Game_Over_logo.png");
        loadTex("Rectangle 1.png");
        loadTex("Rectangle 2.png");
        loadTex("player1.png");
        loadTex("player2.png");

        clickSound = Gdx.audio.newSound(Gdx.files.internal("click.mp3"));

        Gdx.app.log("Assets", "All assets loaded.");
    }

    private void loadTex(String name) {
        try {
            textures.put(name, new Texture(Gdx.files.internal(name)));
        } catch (Exception e) {
            Gdx.app.error("Assets", "Failed to load texture: " + name, e);
        }
    }

    public Texture getTexture(String name) {
        Texture t = textures.get(name);
        if (t == null) {
            Gdx.app.error("Assets", "Texture not loaded: " + name);
        }
        return t;
    }

    public Sound getClickSound() {
        return clickSound;
    }

    public void playClick() {
        if (clickSound != null) {
            clickSound.play(GameConfig.sfxVolume * GameConfig.masterVolume);
        }
    }

    @Override
    public void dispose() {
        for (Texture t : textures.values()) {
            t.dispose();
        }
        textures.clear();
        if (clickSound != null) clickSound.dispose();
        instance = null;
        Gdx.app.log("Assets", "All assets disposed.");
    }
}
