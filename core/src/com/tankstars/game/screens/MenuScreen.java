package com.tankstars.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.tankstars.game.GameConfig;
import com.tankstars.game.TankStars;
import com.tankstars.game.assets.Assets;

/**
 * Opening splash / menu screen with animated start button.
 */
public class MenuScreen implements Screen {

    private final TankStars game;
    private final OrthographicCamera camera;
    private final SpriteBatch batch;
    private final Texture background;
    private final Texture playButton;
    private final Rectangle buttonBounds;

    public MenuScreen(TankStars game) {
        this.game = game;
        camera = new OrthographicCamera();
        camera.setToOrtho(false, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
        batch = new SpriteBatch();

        background  = Assets.getInstance().getTexture("op.png");
        playButton  = Assets.getInstance().getTexture("start.png");
        buttonBounds = new Rectangle(
            460, 100,
            playButton.getWidth() / 1.5f,
            playButton.getHeight() / 2f
        );
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        batch.setProjectionMatrix(camera.combined);

        batch.begin();
        batch.draw(background, 0, 0, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
        batch.draw(playButton, buttonBounds.x, buttonBounds.y,
                   buttonBounds.width, buttonBounds.height);
        batch.end();

        handleInput();
    }

    private void handleInput() {
        if (Gdx.input.justTouched()) {
            float tx = Gdx.input.getX();
            float ty = GameConfig.WORLD_HEIGHT - Gdx.input.getY();
            if (buttonBounds.contains(tx, ty)) {
                Assets.getInstance().playClick();
                game.setScreen(new HomeScreen(game));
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
    }
}
