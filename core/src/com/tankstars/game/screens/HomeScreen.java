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
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.tankstars.game.GameConfig;
import com.tankstars.game.TankStars;
import com.tankstars.game.assets.Assets;
import com.tankstars.game.model.TankType;
import com.tankstars.game.save.GameSaveData;
import com.tankstars.game.save.SaveManager;

/**
 * Home / main-menu screen: New Game, Load Game, Settings, Exit.
 * Animated tank slides in from the left.
 */
public class HomeScreen implements Screen {

    private final TankStars game;
    private final OrthographicCamera camera;
    private final SpriteBatch batch;
    private final Stage stage;

    private final Texture bg;
    private final Texture purple;

    // Buttons as simple rectangles
    private final Rectangle newGameBtn;
    private final Rectangle vsAIBtn;
    private final Rectangle loadBtn;
    private final Rectangle settingsBtn;
    private final Rectangle exitBtn;

    private final Texture newGameTex;
    private final Texture loadTex;
    private final Texture settingsTex; // reuse resume texture for settings label
    private final Texture exitTex;

    public HomeScreen(TankStars game) {
        this.game = game;
        camera = new OrthographicCamera();
        camera.setToOrtho(false, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
        batch = new SpriteBatch();
        stage = new Stage(new ScreenViewport(camera));

        Assets a = Assets.getInstance();
        bg     = a.getTexture("bg.png");
        purple = a.getTexture("purple.png");

        newGameTex  = a.getTexture("newGame.png");
        loadTex     = a.getTexture("load.png");
        settingsTex = a.getTexture("resume.png");
        exitTex     = a.getTexture("quit.png");

        float bx = 825, bw = 250, bh = 60;
        newGameBtn  = new Rectangle(bx, 440, bw, bh);
        vsAIBtn     = new Rectangle(bx, 360, bw, bh);
        loadBtn     = new Rectangle(bx, 280, bw, bh);
        settingsBtn = new Rectangle(bx, 200, bw, bh);
        exitBtn     = new Rectangle(bx, 120, bw, bh);

        // Animated tank image using Scene2D
        Texture tankTex = a.getTexture("Helios.png");
        if (tankTex != null) {
            Image tankImg = new Image(tankTex);
            tankImg.setSize(600, 600);
            tankImg.setPosition(-600, -10);
            tankImg.addAction(Actions.moveTo(100, -10, 1f));
            stage.addActor(tankImg);
        }
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        batch.setProjectionMatrix(camera.combined);

        batch.begin();
        batch.draw(bg, 0, 0, 750, 600);
        batch.draw(purple, 750, 0, 450, 600);
        batch.draw(newGameTex,  newGameBtn.x,  newGameBtn.y,  newGameBtn.width,  newGameBtn.height);
        // vs AI button - draw using the player2 texture as icon
        batch.draw(loadTex,     vsAIBtn.x,     vsAIBtn.y,     vsAIBtn.width,     vsAIBtn.height);
        batch.draw(loadTex,     loadBtn.x,     loadBtn.y,     loadBtn.width,     loadBtn.height);
        batch.draw(settingsTex, settingsBtn.x, settingsBtn.y, settingsBtn.width, settingsBtn.height);
        batch.draw(exitTex,     exitBtn.x,     exitBtn.y,     exitBtn.width,     exitBtn.height);

        // Label the vs AI button with text overlay
        BitmapFont labelFont = new BitmapFont();
        labelFont.getData().setScale(1.5f);
        labelFont.setColor(Color.WHITE);
        labelFont.draw(batch, "vs AI", vsAIBtn.x + 85, vsAIBtn.y + 40);
        labelFont.dispose();
        batch.end();

        stage.act(delta);
        stage.draw();

        handleInput();
    }

    private void handleInput() {
        if (!Gdx.input.justTouched()) return;
        float tx = Gdx.input.getX();
        float ty = GameConfig.WORLD_HEIGHT - Gdx.input.getY();

        Assets.getInstance().playClick();

        if (newGameBtn.contains(tx, ty)) {
            game.setScreen(new SelectScreen(game, false));
        } else if (vsAIBtn.contains(tx, ty)) {
            game.setScreen(new SelectScreen(game, true));
        } else if (loadBtn.contains(tx, ty)) {
            loadGame();
        } else if (settingsBtn.contains(tx, ty)) {
            game.setScreen(new SettingsScreen(game));
        } else if (exitBtn.contains(tx, ty)) {
            Gdx.app.exit();
        }
    }

    private void loadGame() {
        GameSaveData data = SaveManager.load();
        if (data == null) {
            Gdx.app.log("HomeScreen", "No save file found.");
            return;
        }
        TankType t1 = TankType.valueOf(data.player1TankType);
        TankType t2 = TankType.valueOf(data.player2TankType);
        game.setScreen(new GameScreen(game, t1, t2, data.player2IsAI, data));
    }

    @Override public void show() { }
    @Override public void resize(int w, int h) { }
    @Override public void pause() { }
    @Override public void resume() { }
    @Override public void hide() { dispose(); }

    @Override
    public void dispose() {
        batch.dispose();
        stage.dispose();
    }
}
