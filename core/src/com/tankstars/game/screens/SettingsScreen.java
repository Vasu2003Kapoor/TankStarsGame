package com.tankstars.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.tankstars.game.GameConfig;
import com.tankstars.game.TankStars;
import com.tankstars.game.assets.Assets;

/**
 * Settings screen – volume sliders for master, SFX, and music.
 * Demonstrates programmatic UI rendering with ShapeRenderer.
 */
public class SettingsScreen implements Screen {

    private final TankStars game;
    private final OrthographicCamera camera;
    private final SpriteBatch batch;
    private final ShapeRenderer sr;
    private final BitmapFont font;

    private final Rectangle masterSlider;
    private final Rectangle sfxSlider;
    private final Rectangle musicSlider;
    private final Rectangle backBtn;

    public SettingsScreen(TankStars game) {
        this.game = game;
        camera = new OrthographicCamera();
        camera.setToOrtho(false, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
        batch = new SpriteBatch();
        sr    = new ShapeRenderer();
        font  = new BitmapFont();
        font.getData().setScale(2f);

        float sx = 400, sw = 400, sh = 20;
        masterSlider = new Rectangle(sx, 420, sw, sh);
        sfxSlider    = new Rectangle(sx, 330, sw, sh);
        musicSlider  = new Rectangle(sx, 240, sw, sh);
        backBtn      = new Rectangle(500, 80, 200, 60);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.15f, 0.15f, 0.2f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        sr.setProjectionMatrix(camera.combined);
        batch.setProjectionMatrix(camera.combined);

        // Sliders
        drawSlider(masterSlider, GameConfig.masterVolume, "Master Volume");
        drawSlider(sfxSlider,    GameConfig.sfxVolume,    "SFX Volume");
        drawSlider(musicSlider,  GameConfig.musicVolume,  "Music Volume");

        // Back button
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(Color.GRAY);
        sr.rect(backBtn.x, backBtn.y, backBtn.width, backBtn.height);
        sr.end();

        batch.begin();
        font.setColor(Color.WHITE);
        font.getData().setScale(3f);
        font.draw(batch, "SETTINGS", 450, 560);
        font.getData().setScale(2f);
        font.draw(batch, "Back", backBtn.x + 60, backBtn.y + 42);
        batch.end();

        handleInput();
    }

    private void drawSlider(Rectangle r, float value, String label) {
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(Color.DARK_GRAY);
        sr.rect(r.x, r.y, r.width, r.height);
        sr.setColor(Color.ORANGE);
        sr.rect(r.x, r.y, r.width * value, r.height);
        // Knob
        sr.setColor(Color.WHITE);
        sr.circle(r.x + r.width * value, r.y + r.height / 2f, 12);
        sr.end();

        batch.begin();
        font.setColor(Color.WHITE);
        font.getData().setScale(1.5f);
        font.draw(batch, label + ": " + (int)(value * 100) + "%", r.x, r.y + r.height + 30);
        batch.end();
    }

    private void handleInput() {
        if (Gdx.input.isTouched()) {
            float tx = Gdx.input.getX();
            float ty = GameConfig.WORLD_HEIGHT - Gdx.input.getY();

            adjustSlider(masterSlider, tx, ty, 0);
            adjustSlider(sfxSlider,    tx, ty, 1);
            adjustSlider(musicSlider,  tx, ty, 2);
        }
        if (Gdx.input.justTouched()) {
            float tx = Gdx.input.getX();
            float ty = GameConfig.WORLD_HEIGHT - Gdx.input.getY();
            if (backBtn.contains(tx, ty)) {
                Assets.getInstance().playClick();
                game.setScreen(new HomeScreen(game));
            }
        }
    }

    private void adjustSlider(Rectangle r, float tx, float ty, int which) {
        // Expand hit area vertically
        if (tx >= r.x && tx <= r.x + r.width && ty >= r.y - 15 && ty <= r.y + r.height + 15) {
            float val = (tx - r.x) / r.width;
            val = Math.max(0, Math.min(1, val));
            switch (which) {
                case 0: GameConfig.masterVolume = val; break;
                case 1: GameConfig.sfxVolume    = val; break;
                case 2: GameConfig.musicVolume  = val; break;
            }
        }
    }

    @Override public void show() { }
    @Override public void resize(int w, int h) { }
    @Override public void pause() { }
    @Override public void resume() { }
    @Override public void hide() { dispose(); }

    @Override
    public void dispose() {
        batch.dispose();
        sr.dispose();
        font.dispose();
    }
}
