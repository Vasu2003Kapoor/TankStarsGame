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
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.tankstars.game.GameConfig;
import com.tankstars.game.TankStars;
import com.tankstars.game.assets.Assets;
import com.tankstars.game.model.TankType;

/**
 * Tank selection screen.  Both players (or player + AI) choose a tank type.
 * Demonstrates proper state management and data flow.
 */
public class SelectScreen implements Screen {

    private final TankStars game;
    private final boolean   vsAI;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final SpriteBatch batch;
    private final BitmapFont  font;

    private final TankType[] tankOptions = TankType.values();
    private int p1Selection = 0;
    private int p2Selection = 1;
    private boolean player1Done = false;
    private boolean player2Done = false;

    // Textures
    private final Texture bg;
    private final Texture purple;
    private final Texture selectTex;
    private final Texture arrowTex;
    private final Texture wep1, wep2, wep3;

    // Layout
    private final Rectangle selectBtn;
    private final Rectangle arrowLeft;
    private final Rectangle arrowRight;

    public SelectScreen(TankStars game, boolean vsAI) {
        this.game = game;
        this.vsAI = vsAI;

        camera = new OrthographicCamera();
        camera.setToOrtho(false, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
        viewport = new ScreenViewport(camera);
        batch = new SpriteBatch();
        font  = new BitmapFont();
        font.getData().setScale(3f);

        Assets a = Assets.getInstance();
        bg        = a.getTexture("yellow.png");
        purple    = a.getTexture("purple.png");
        selectTex = a.getTexture("select.png");
        arrowTex  = a.getTexture("arrow.png");
        wep1 = a.getTexture("wep1.png");
        wep2 = a.getTexture("wep2.png");
        wep3 = a.getTexture("wep3.png");

        selectBtn  = new Rectangle(200, 30, 200, 60);
        arrowLeft  = new Rectangle(100, 250, 60, 60);
        arrowRight = new Rectangle(550, 250, 60, 60);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.2f, 0.2f, 0.2f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        batch.setProjectionMatrix(camera.combined);

        int currentSel = player1Done ? p2Selection : p1Selection;
        TankType currentType = tankOptions[currentSel];

        batch.begin();
        batch.draw(bg, 0, 0, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
        batch.draw(purple, 750, 0, 450, 600);

        // Title
        font.setColor(Color.WHITE);
        if (!player1Done) {
            font.draw(batch, "PLAYER 1 - Select", 150, 560);
        } else if (!player2Done) {
            font.draw(batch, vsAI ? "AI Tank" : "PLAYER 2 - Select", 150, 560);
        }

        // Tank preview
        Texture preview = Assets.getInstance().getTexture(currentType.getSelectTexture());
        if (preview != null) {
            batch.draw(preview, 100, 100, 450, 350);
        }

        // Tank name
        font.getData().setScale(2f);
        font.draw(batch, currentType.getDisplayName(), 230, 120);
        font.getData().setScale(1.2f);
        font.draw(batch, "HP: " + (int) currentType.getBaseHealth()
                       + "  SPD: " + (int) currentType.getBaseSpeed()
                       + "  Fuel: " + (int) currentType.getBaseFuel(),
                  150, 85);
        font.getData().setScale(3f);

        // Arrows
        batch.draw(arrowTex, arrowLeft.x, arrowLeft.y, arrowLeft.width, arrowLeft.height);
        // Flip arrow for right
        batch.draw(arrowTex, arrowRight.x + arrowRight.width, arrowRight.y,
                   -arrowRight.width, arrowRight.height);

        // Select button
        batch.draw(selectTex, selectBtn.x, selectBtn.y, selectBtn.width, selectBtn.height);

        // Weapon info panel
        font.getData().setScale(1.5f);
        font.setColor(Color.WHITE);
        font.draw(batch, "Weapons", 830, 560);
        if (wep1 != null) batch.draw(wep1, 800, 400, 80, 80);
        if (wep2 != null) batch.draw(wep2, 930, 400, 80, 80);
        if (wep3 != null) batch.draw(wep3, 860, 280, 80, 80);
        font.getData().setScale(1f);
        font.draw(batch, "Missile",      790, 390);
        font.draw(batch, "Shotgun",      920, 390);
        font.draw(batch, "Cluster Bomb", 835, 270);
        font.draw(batch, "All tanks get Laser too!", 790, 220);
        font.getData().setScale(3f);

        batch.end();

        handleInput();
    }

    private void handleInput() {
        if (!Gdx.input.justTouched()) return;

        Vector2 touch = viewport.unproject(new Vector2(Gdx.input.getX(), Gdx.input.getY()));
        Assets.getInstance().playClick();

        if (arrowLeft.contains(touch)) {
            cycleCurrent(-1);
        } else if (arrowRight.contains(touch)) {
            cycleCurrent(1);
        } else if (selectBtn.contains(touch)) {
            confirmSelection();
        }
    }

    private void cycleCurrent(int dir) {
        if (!player1Done) {
            p1Selection = (p1Selection + dir + tankOptions.length) % tankOptions.length;
        } else {
            p2Selection = (p2Selection + dir + tankOptions.length) % tankOptions.length;
        }
    }

    private void confirmSelection() {
        if (!player1Done) {
            player1Done = true;
            if (vsAI) {
                // Auto-select for AI
                p2Selection = (p1Selection + 1) % tankOptions.length;
                player2Done = true;
                startGame();
            }
        } else {
            player2Done = true;
            startGame();
        }
    }

    private void startGame() {
        game.setScreen(new GameScreen(game,
            tankOptions[p1Selection], tankOptions[p2Selection], vsAI, null));
    }

    @Override public void show() { }
    @Override public void resize(int w, int h) { viewport.update(w, h); }
    @Override public void pause() { }
    @Override public void resume() { }
    @Override public void hide() { dispose(); }

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
    }
}
