package com.tankstars.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.tankstars.game.GameConfig;
import com.tankstars.game.TankStars;
import com.tankstars.game.assets.Assets;
import com.tankstars.game.model.Player;

/**
 * Displays the winner, final scores, and options to play again or exit.
 */
public class GameOverScreen implements Screen {

    private final TankStars game;
    private final Player winner;
    private final int p1Score, p2Score;
    private final OrthographicCamera camera;
    private final SpriteBatch batch;
    private final BitmapFont font;
    private final Texture gameOverTex;

    private final Rectangle playAgainBtn;
    private final Rectangle exitBtn;

    public GameOverScreen(TankStars game, Player winner, int p1Score, int p2Score) {
        this.game    = game;
        this.winner  = winner;
        this.p1Score = p1Score;
        this.p2Score = p2Score;

        camera = new OrthographicCamera();
        camera.setToOrtho(false, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
        batch = new SpriteBatch();
        font  = new BitmapFont();

        gameOverTex = Assets.getInstance().getTexture("Game_Over_logo.png");

        playAgainBtn = new Rectangle(350, 100, 200, 60);
        exitBtn      = new Rectangle(650, 100, 200, 60);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.1f, 0.05f, 0.1f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        batch.setProjectionMatrix(camera.combined);

        batch.begin();
        if (gameOverTex != null) {
            batch.draw(gameOverTex, 300, 350, 600, 200);
        }

        font.setColor(Color.GOLD);
        font.getData().setScale(3f);
        String winText = winner != null ? winner.getName() + " WINS!" : "DRAW!";
        font.draw(batch, winText, 420, 340);

        font.getData().setScale(1.8f);
        font.setColor(Color.WHITE);
        font.draw(batch, "P1 Score: " + p1Score, 400, 270);
        font.draw(batch, "P2 Score: " + p2Score, 400, 240);

        // Buttons
        font.getData().setScale(2f);
        font.setColor(Color.GREEN);
        font.draw(batch, "Play Again", playAgainBtn.x + 10, playAgainBtn.y + 42);
        font.setColor(Color.RED);
        font.draw(batch, "Exit", exitBtn.x + 50, exitBtn.y + 42);

        batch.end();

        handleInput();
    }

    private void handleInput() {
        if (!Gdx.input.justTouched()) return;
        float tx = Gdx.input.getX();
        float ty = GameConfig.WORLD_HEIGHT - Gdx.input.getY();

        if (playAgainBtn.contains(tx, ty)) {
            Assets.getInstance().playClick();
            game.setScreen(new HomeScreen(game));
        } else if (exitBtn.contains(tx, ty)) {
            Gdx.app.exit();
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
        font.dispose();
    }
}
