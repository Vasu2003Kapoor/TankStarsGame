package com.tankstars.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.utils.Array;
import com.tankstars.game.GameConfig;
import com.tankstars.game.TankStars;
import com.tankstars.game.ai.AIController;
import com.tankstars.game.assets.Assets;
import com.tankstars.game.commands.CommandHistory;
import com.tankstars.game.commands.ShootCommand;
import com.tankstars.game.events.EventBus;
import com.tankstars.game.events.GameEvent;
import com.tankstars.game.model.*;
import com.tankstars.game.save.GameSaveData;
import com.tankstars.game.save.SaveManager;
import com.tankstars.game.ui.HUD;
import com.tankstars.game.utils.DamageCalculator;
import com.tankstars.game.utils.TrajectoryCalculator;

/**
 * Main gameplay screen.
 *
 * Implements a phase-based turn system:
 *   MOVEMENT → AIMING → FIRING → RESOLUTION → (switch turn) → MOVEMENT …
 *
 * Uses a single Box2D World with collision-category filtering.
 * Supports AI opponent, destructible terrain, wind, fuel, multiple weapons,
 * trajectory preview, save/load, and a full HUD.
 */
public class GameScreen implements Screen {

    // ── Core references ─────────────────────────────────────
    private final TankStars game;
    private final GameModel model;
    private final HUD       hud;

    // ── Rendering ───────────────────────────────────────────
    private final OrthographicCamera camera;
    private final SpriteBatch        batch;
    private final ShapeRenderer      shapeRenderer;
    private final BitmapFont         font;

    // ── Map ─────────────────────────────────────────────────
    private final TiledMap                   map;
    private final OrthogonalTiledMapRenderer mapRenderer;

    // ── Physics ─────────────────────────────────────────────
    private final World              world;
    private final Box2DDebugRenderer debugRenderer;
    private final ContactHandler     contactHandler;
    private final Array<Body>        bodiesToDestroy = new Array<>();

    // ── AI ──────────────────────────────────────────────────
    private final AIController aiController;
    private final boolean      vsAI;
    private float              aiTimer;        // delay before AI acts
    private boolean            aiMoved;
    private boolean            aiAimed;
    private int                aiMoveDir;

    // ── Pause menu ──────────────────────────────────────────
    private boolean paused;
    private final Texture pauseTex;
    private final Texture saveTex;
    private final Texture resumeTex;
    private final Texture exitTex;
    private final Rectangle pauseBtn;
    private final Rectangle saveBtn;
    private final Rectangle resumeBtn;
    private final Rectangle exitBtn;

    // ── Explosion effect ────────────────────────────────────
    private boolean showExplosion;
    private Vector2 explosionPos;
    private float   explosionTimer;
    private float   explosionRadius;

    // ── Resolution phase timer ──────────────────────────────
    private float resolutionTimer;

    // ────────────────────────────────────────────────────────
    //  CONSTRUCTORS
    // ────────────────────────────────────────────────────────

    /**
     * @param game     main game instance
     * @param p1Type   player 1 tank choice
     * @param p2Type   player 2 tank choice
     * @param vsAI     true if player 2 is AI
     * @param saveData non-null to restore a saved game
     */
    public GameScreen(TankStars game, TankType p1Type, TankType p2Type,
                      boolean vsAI, GameSaveData saveData) {
        this.game = game;
        this.vsAI = vsAI;

        // Camera
        camera = new OrthographicCamera();
        camera.setToOrtho(false, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);

        // Rendering tools
        batch         = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        font          = new BitmapFont();
        font.getData().setScale(1.5f);

        // Map
        TmxMapLoader loader = new TmxMapLoader();
        map         = loader.load("TS2_back.tmx");
        mapRenderer = new OrthogonalTiledMapRenderer(map, GameConfig.MAP_SCALE);

        // Single physics world (fixes the original 3-world bug)
        world         = new World(new Vector2(0, GameConfig.GRAVITY_Y), true);
        debugRenderer = new Box2DDebugRenderer();
        contactHandler = new ContactHandler();
        world.setContactListener(contactHandler);

        // Model
        model = new GameModel();

        // Terrain
        Terrain terrain = new Terrain();
        terrain.createFromMap(world, map, GameConfig.MAP_SCALE);
        model.setTerrain(terrain);

        // Players & Tanks
        Player p1 = new Player("Player 1", false);
        Player p2 = new Player(vsAI ? "AI" : "Player 2", vsAI);
        p1.setTank(TankFactory.createPlayer1(world, p1Type));
        p2.setTank(TankFactory.createPlayer2(world, p2Type));
        model.setPlayer1(p1);
        model.setPlayer2(p2);
        model.setCurrentPlayer(p1);
        model.getCurrentPlayer().getTank().onTurnStart();

        // Restore saved state if provided
        if (saveData != null) {
            restoreSave(saveData);
        }

        // AI
        aiController = new AIController(GameConfig.AI_ACCURACY);
        aiTimer      = 0f;
        aiMoved      = false;
        aiAimed      = false;
        aiMoveDir    = 0;

        // HUD
        hud = new HUD();

        // Pause menu
        Assets a   = Assets.getInstance();
        pauseTex   = a.getTexture("pause.png");
        saveTex    = a.getTexture("save.png");
        resumeTex  = a.getTexture("resume.png");
        exitTex    = a.getTexture("exit.png");
        pauseBtn   = new Rectangle(0, 510, 90, 70);
        resumeBtn  = new Rectangle(450, 380, 220, 70);
        saveBtn    = new Rectangle(450, 280, 220, 70);
        exitBtn    = new Rectangle(450, 180, 220, 70);
        paused     = false;

        // Explosion
        showExplosion  = false;
        explosionPos   = new Vector2();
        explosionTimer = 0f;
    }

    // ────────────────────────────────────────────────────────
    //  SAVE / LOAD
    // ────────────────────────────────────────────────────────

    private void restoreSave(GameSaveData d) {
        Tank t1 = model.getPlayer1().getTank();
        t1.getHealth().setCurrent(d.player1Health);
        t1.getFuel().setCurrent(d.player1Fuel);
        if (t1.getBody() != null) t1.getBody().setTransform(d.player1X, d.player1Y, 0);
        model.getPlayer1().setScore(d.player1Score);

        Tank t2 = model.getPlayer2().getTank();
        t2.getHealth().setCurrent(d.player2Health);
        t2.getFuel().setCurrent(d.player2Fuel);
        if (t2.getBody() != null) t2.getBody().setTransform(d.player2X, d.player2Y, 0);
        model.getPlayer2().setScore(d.player2Score);

        model.setCurrentPlayer(d.isPlayer1Turn ? model.getPlayer1() : model.getPlayer2());
        model.getWind().setStrength(d.windStrength);
    }

    // ────────────────────────────────────────────────────────
    //  MAIN RENDER LOOP
    // ────────────────────────────────────────────────────────

    @Override
    public void render(float delta) {
        // 1. Update logic (skip if paused)
        if (!paused && model.getPhase() != GamePhase.GAME_OVER) {
            updateGame(delta);
        }

        // 2. Clear
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // 3. Render map
        camera.update();
        mapRenderer.setView(camera);
        mapRenderer.render();

        // 4. Render sprites
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        model.getPlayer1().getTank().draw(batch);
        model.getPlayer2().getTank().draw(batch);
        renderProjectile();
        // Pause icon
        if (pauseTex != null) batch.draw(pauseTex, pauseBtn.x, pauseBtn.y, pauseBtn.width, pauseBtn.height);
        batch.end();

        // 5. Shape-based overlays
        if (showExplosion) renderExplosion(delta);
        if (model.getPhase() == GamePhase.AIMING && !model.getCurrentPlayer().isAI()) {
            renderTrajectory();
        }

        // 6. HUD
        hud.render(model, delta);

        // 7. Game over overlay
        if (model.getPhase() == GamePhase.GAME_OVER) {
            renderGameOverPrompt();
        }

        // 8. Pause overlay
        if (paused) renderPauseMenu();

        // 9. Global input (pause toggle)
        handleGlobalInput();
    }

    // ────────────────────────────────────────────────────────
    //  UPDATE
    // ────────────────────────────────────────────────────────

    private void updateGame(float delta) {
        // Destroy flagged bodies before stepping
        for (Body b : bodiesToDestroy) {
            world.destroyBody(b);
        }
        bodiesToDestroy.clear();

        // Physics step
        world.step(delta, GameConfig.VELOCITY_ITERATIONS, GameConfig.POSITION_ITERATIONS);

        // Apply wind to active projectile
        Projectile proj = model.getActiveProjectile();
        if (proj != null && proj.isActive()) {
            proj.applyWind(model.getWind());
        }

        // Phase dispatch
        Player current = model.getCurrentPlayer();
        if (current.isAI() && model.getPhase() != GamePhase.FIRING
                           && model.getPhase() != GamePhase.RESOLUTION) {
            updateAI(delta);
        } else {
            switch (model.getPhase()) {
                case MOVEMENT:   updateMovement(delta); break;
                case AIMING:     updateAiming(delta);   break;
                case FIRING:     updateFiring(delta);   break;
                case RESOLUTION: updateResolution(delta); break;
                default: break;
            }
        }

        // Turn timer (movement + aiming only)
        if (model.getPhase() == GamePhase.MOVEMENT || model.getPhase() == GamePhase.AIMING) {
            model.decrementTurnTimer(delta);
            if (model.getTurnTimer() <= 0) {
                if (model.getPhase() == GamePhase.AIMING) {
                    fireWeapon();
                } else {
                    model.setPhase(GamePhase.AIMING);
                }
            }
        }
    }

    // ── MOVEMENT phase ──────────────────────────────────────

    private void updateMovement(float delta) {
        Tank tank = model.getCurrentPlayer().getTank();
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            tank.move(1, delta);
        } else if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            tank.move(-1, delta);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) || tank.getFuel().isEmpty()) {
            model.setPhase(GamePhase.AIMING);
        }
    }

    // ── AIMING phase ────────────────────────────────────────

    private void updateAiming(float delta) {
        Tank tank = model.getCurrentPlayer().getTank();
        if (Gdx.input.isKeyPressed(Input.Keys.UP)) {
            tank.adjustAngle(GameConfig.ANGLE_SPEED * delta);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            tank.adjustAngle(-GameConfig.ANGLE_SPEED * delta);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            tank.adjustPower(GameConfig.POWER_SPEED * delta);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            tank.adjustPower(-GameConfig.POWER_SPEED * delta);
        }
        // Weapon selection 1-4
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)) tank.selectWeapon(0);
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2)) tank.selectWeapon(1);
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3)) tank.selectWeapon(2);
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_4)) tank.selectWeapon(3);
        // Tab to cycle
        if (Gdx.input.isKeyJustPressed(Input.Keys.TAB))   tank.cycleWeapon(1);

        // Fire
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            fireWeapon();
        }
    }

    // ── FIRING phase ────────────────────────────────────────

    private void updateFiring(float delta) {
        Projectile proj = model.getActiveProjectile();
        if (proj == null) return;

        if (proj.hasLanded() || proj.isOutOfBounds()) {
            if (proj.hasLanded()) {
                resolveImpact(proj);
            }
            // Schedule body for destruction
            if (proj.getBody() != null) {
                bodiesToDestroy.add(proj.getBody());
            }
            proj.deactivate();
            proj.dispose();
            model.setActiveProjectile(null);

            model.setPhase(GamePhase.RESOLUTION);
            resolutionTimer = GameConfig.RESOLUTION_DELAY;
        }
    }

    // ── RESOLUTION phase ────────────────────────────────────

    private void updateResolution(float delta) {
        resolutionTimer -= delta;
        if (resolutionTimer <= 0) {
            model.checkWinCondition();
            if (model.isGameOver()) {
                Player winner = model.getWinner();
                if (winner != null) winner.addScore(1);
                EventBus.getInstance().post(
                    new GameEvent.GameOverEvent(winner != null ? winner.getName() : "Nobody"));
                SaveManager.deleteSave();
            } else {
                switchTurn();
            }
        }
    }

    // ── AI ──────────────────────────────────────────────────

    private void updateAI(float delta) {
        Tank aiTank    = model.getCurrentPlayer().getTank();
        Tank enemyTank = model.getOpponent().getTank();

        aiTimer += delta;

        switch (model.getPhase()) {
            case MOVEMENT:
                if (aiTimer > 0.3f && !aiMoved) {
                    aiMoveDir = aiController.decideMovement(aiTank, enemyTank);
                    aiMoved = true;
                }
                // Apply movement each frame (physics step in main loop handles it)
                if (aiMoved && aiMoveDir != 0 && aiTimer < 1.5f) {
                    aiTank.move(aiMoveDir, delta);
                }
                if (aiTimer > 1.5f) {
                    model.setPhase(GamePhase.AIMING);
                    aiTimer = 0f;
                }
                break;

            case AIMING:
                if (!aiAimed && aiTimer > 0.3f) {
                    int weapIdx = aiController.chooseWeapon(aiTank);
                    aiTank.selectWeapon(weapIdx);
                    float angle = aiController.calculateAngle(aiTank, enemyTank, model.getWind());
                    float power = aiController.calculatePower(aiTank, enemyTank, angle, model.getWind());
                    aiTank.setAimAngle(angle);
                    aiTank.setAimPower(power);
                    aiAimed = true;
                }
                if (aiTimer > 1.0f) {
                    fireWeapon();
                }
                break;

            default:
                // FIRING / RESOLUTION handled by normal update
                switch (model.getPhase()) {
                    case FIRING:     updateFiring(delta);     break;
                    case RESOLUTION: updateResolution(delta); break;
                    default: break;
                }
                break;
        }
    }

    // ────────────────────────────────────────────────────────
    //  GAME ACTIONS
    // ────────────────────────────────────────────────────────

    private void fireWeapon() {
        Tank tank = model.getCurrentPlayer().getTank();
        Projectile proj = new Projectile();
        contactHandler.setProjectile(proj);

        // Record command
        ShootCommand cmd = new ShootCommand(
            tank, tank.getAimAngle(), tank.getAimPower(),
            tank.getCurrentWeapon(),
            () -> proj.launch(world, tank.getPosition(),
                              tank.getAimAngle(), tank.getAimPower(),
                              tank.getFacingDirection(), tank.getCurrentWeapon())
        );
        model.getCommandHistory().execute(cmd);

        model.setActiveProjectile(proj);
        model.setPhase(GamePhase.FIRING);

        Gdx.app.log("GameScreen", cmd.describe());
    }

    private void resolveImpact(Projectile proj) {
        Vector2 impact = proj.getImpactPoint();

        // Damage both tanks (proximity-based falloff via Strategy pattern)
        float d1 = DamageCalculator.calculate(
            proj.getWeapon(), impact, model.getPlayer1().getTank().getPosition());
        float d2 = DamageCalculator.calculate(
            proj.getWeapon(), impact, model.getPlayer2().getTank().getPosition());

        model.getPlayer1().getTank().getHealth().takeDamage(d1);
        model.getPlayer2().getTank().getHealth().takeDamage(d2);

        // Post events
        if (d1 > 0) {
            EventBus.getInstance().post(new GameEvent.DamageEvent(
                model.getPlayer1().getName(), d1));
            hud.showNotification(model.getPlayer1().getName() + " -" + (int) d1 + " HP", 1.5f);
        }
        if (d2 > 0) {
            EventBus.getInstance().post(new GameEvent.DamageEvent(
                model.getPlayer2().getName(), d2));
            hud.showNotification(model.getPlayer2().getName() + " -" + (int) d2 + " HP", 1.5f);
        }

        // Destructible terrain
        model.getTerrain().destroyAt(impact.x, impact.y,
                                     proj.getWeapon().getBlastRadius() * 0.4f);

        // Trigger explosion effect
        explosionPos.set(impact);
        explosionRadius = proj.getWeapon().getBlastRadius();
        explosionTimer  = 0f;
        showExplosion   = true;
    }

    private void switchTurn() {
        model.switchTurn();
        aiTimer = 0f;
        aiMoved = false;
        aiAimed = false;
        aiMoveDir = 0;
        EventBus.getInstance().post(
            new GameEvent.TurnEndEvent(model.getCurrentPlayer().getName()));
    }

    // ────────────────────────────────────────────────────────
    //  RENDERING HELPERS
    // ────────────────────────────────────────────────────────

    private void renderProjectile() {
        Projectile proj = model.getActiveProjectile();
        if (proj != null) proj.draw(batch);
    }

    private void renderTrajectory() {
        Tank tank = model.getCurrentPlayer().getTank();
        Vector2[] pts = TrajectoryCalculator.calculate(
            tank.getPosition(), tank.getAimAngle(), tank.getAimPower(),
            tank.getFacingDirection(), model.getWind().getForce(), 25);

        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(Color.WHITE);
        for (Vector2 pt : pts) {
            if (pt.y < 0) break;
            shapeRenderer.circle(pt.x, pt.y, 2f);
        }
        shapeRenderer.end();
    }

    private void renderExplosion(float delta) {
        explosionTimer += delta;
        float duration = 0.6f;
        if (explosionTimer > duration) {
            showExplosion = false;
            return;
        }
        float progress = explosionTimer / duration;
        float radius   = explosionRadius * progress;
        float fade     = 1f - progress;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(1f, 0.3f, 0f, fade * 0.6f);
        shapeRenderer.circle(explosionPos.x, explosionPos.y, radius);
        shapeRenderer.setColor(1f, 0.8f, 0f, fade);
        shapeRenderer.circle(explosionPos.x, explosionPos.y, radius * 0.5f);
        shapeRenderer.setColor(1f, 1f, 1f, fade);
        shapeRenderer.circle(explosionPos.x, explosionPos.y, radius * 0.15f);
        shapeRenderer.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private void renderGameOverPrompt() {
        batch.begin();
        font.setColor(Color.RED);
        font.getData().setScale(3f);
        String text = model.getWinner() != null
                    ? model.getWinner().getName() + " WINS!"
                    : "GAME OVER";
        font.draw(batch, text, 400, 350);
        font.getData().setScale(1.5f);
        font.setColor(Color.WHITE);
        font.draw(batch, "Press ENTER to continue", 440, 280);
        batch.end();

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            game.setScreen(new GameOverScreen(game, model.getWinner(),
                model.getPlayer1().getScore(), model.getPlayer2().getScore()));
        }
    }

    // ── Pause menu ──────────────────────────────────────────

    private void renderPauseMenu() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0, 0, 0, 0.6f);
        shapeRenderer.rect(0, 0, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        if (resumeTex != null) batch.draw(resumeTex, resumeBtn.x, resumeBtn.y, resumeBtn.width, resumeBtn.height);
        if (saveTex != null)   batch.draw(saveTex,   saveBtn.x,   saveBtn.y,   saveBtn.width,   saveBtn.height);
        if (exitTex != null)   batch.draw(exitTex,   exitBtn.x,   exitBtn.y,   exitBtn.width,   exitBtn.height);

        font.setColor(Color.WHITE);
        font.getData().setScale(3f);
        font.draw(batch, "PAUSED", 500, 520);
        font.getData().setScale(1.5f);
        batch.end();

        if (Gdx.input.justTouched()) {
            float tx = Gdx.input.getX();
            float ty = GameConfig.WORLD_HEIGHT - Gdx.input.getY();
            if (resumeBtn.contains(tx, ty)) {
                paused = false;
            } else if (saveBtn.contains(tx, ty)) {
                SaveManager.save(model);
                hud.showNotification("Game Saved!", 2f);
                paused = false;
            } else if (exitBtn.contains(tx, ty)) {
                game.setScreen(new HomeScreen(game));
            }
        }
    }

    private void handleGlobalInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.P) || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            paused = !paused;
        }
        if (!paused && Gdx.input.justTouched()) {
            float tx = Gdx.input.getX();
            float ty = GameConfig.WORLD_HEIGHT - Gdx.input.getY();
            if (pauseBtn.contains(tx, ty)) {
                paused = true;
            }
        }
    }

    // ────────────────────────────────────────────────────────
    //  SCREEN LIFECYCLE
    // ────────────────────────────────────────────────────────

    @Override public void show() { }

    @Override
    public void resize(int width, int height) { }

    @Override public void pause() { paused = true; }
    @Override public void resume() { }
    @Override public void hide() { }

    @Override
    public void dispose() {
        batch.dispose();
        shapeRenderer.dispose();
        font.dispose();
        world.dispose();
        map.dispose();
        mapRenderer.dispose();
        debugRenderer.dispose();
        hud.dispose();
        model.getPlayer1().getTank().dispose();
        model.getPlayer2().getTank().dispose();
        model.getTerrain().dispose();
        Projectile proj = model.getActiveProjectile();
        if (proj != null) proj.dispose();
        Gdx.app.log("GameScreen", "Disposed.");
    }
}
