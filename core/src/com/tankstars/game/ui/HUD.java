package com.tankstars.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Disposable;
import com.tankstars.game.GameConfig;
import com.tankstars.game.model.*;

/**
 * Heads-Up Display – composes all UI widgets and renders them.
 */
public class HUD implements Disposable {

    private final ShapeRenderer sr;
    private final SpriteBatch   batch;
    private final BitmapFont    font;
    private final OrthographicCamera hudCam;

    private final HealthBar     p1HealthBar;
    private final HealthBar     p2HealthBar;
    private final FuelBar       fuelBar;
    private final PowerBar      powerBar;
    private final WindIndicator windIndicator;

    // Notification system
    private String notification = "";
    private float  notificationTimer = 0f;

    public HUD() {
        sr    = new ShapeRenderer();
        batch = new SpriteBatch();
        font  = new BitmapFont();
        font.getData().setScale(1.2f);

        hudCam = new OrthographicCamera();
        hudCam.setToOrtho(false, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);

        // Layout
        p1HealthBar   = new HealthBar(20, 560, 200, 14);
        p2HealthBar   = new HealthBar(980, 560, 200, 14);
        fuelBar       = new FuelBar(20, 530, 150, 10);
        powerBar      = new PowerBar(450, 15, 300, 14);
        windIndicator = new WindIndicator(580, 570);
    }

    public void render(GameModel model, float delta) {
        hudCam.update();
        sr.setProjectionMatrix(hudCam.combined);
        batch.setProjectionMatrix(hudCam.combined);

        Tank t1 = model.getPlayer1().getTank();
        Tank t2 = model.getPlayer2().getTank();
        Player current = model.getCurrentPlayer();
        Tank currentTank = current.getTank();

        // Health bars
        String p1Label = model.getPlayer1().getName()
                       + " (" + t1.getType().getDisplayName() + ") HP";
        String p2Label = model.getPlayer2().getName()
                       + " (" + t2.getType().getDisplayName() + ") HP";
        p1HealthBar.render(sr, font, batch, t1.getHealth().getPercentage(), p1Label);
        p2HealthBar.render(sr, font, batch, t2.getHealth().getPercentage(), p2Label);

        // Fuel bar (current player only)
        fuelBar.render(sr, font, batch, currentTank.getFuel().getPercentage(),
                       "Fuel");

        // Power & angle (during AIMING)
        if (model.getPhase() == GamePhase.AIMING) {
            float pPct = (currentTank.getAimPower() - GameConfig.MIN_POWER)
                       / (GameConfig.MAX_POWER - GameConfig.MIN_POWER);
            powerBar.render(sr, font, batch, pPct,
                            currentTank.getAimAngle(),
                            currentTank.getCurrentWeapon().getName());
        }

        // Wind
        windIndicator.render(sr, font, batch,
                             model.getWind().getStrength(),
                             model.getWind().getDirectionLabel());

        // Turn indicator & timer
        batch.begin();
        font.setColor(Color.GOLD);
        font.getData().setScale(1.5f);
        String turnText = current.getName() + "'s Turn";
        if (current.isAI()) turnText = "AI Thinking...";
        font.draw(batch, turnText, 500, 595);

        // Phase indicator
        font.getData().setScale(1f);
        font.setColor(Color.LIGHT_GRAY);
        String phaseText = "";
        switch (model.getPhase()) {
            case MOVEMENT:   phaseText = "[MOVE] Arrow keys | SPACE to aim"; break;
            case AIMING:     phaseText = "[AIM] Up/Down=angle | Left/Right=power | 1-4=weapon | SPACE=fire"; break;
            case FIRING:     phaseText = "Projectile in flight..."; break;
            case RESOLUTION: phaseText = "Impact!"; break;
            case GAME_OVER:  phaseText = ""; break;
        }
        font.draw(batch, phaseText, 300, 50);

        // Timer
        font.setColor(model.getTurnTimer() < 10 ? Color.RED : Color.WHITE);
        font.getData().setScale(1.3f);
        font.draw(batch, "Time: " + (int) Math.max(model.getTurnTimer(), 0), 20, 510);

        // Score
        font.setColor(Color.WHITE);
        font.getData().setScale(1f);
        font.draw(batch, "Score: " + model.getPlayer1().getScore(),  20, 490);
        font.draw(batch, "Score: " + model.getPlayer2().getScore(), 980, 490);

        // Notification
        if (notificationTimer > 0) {
            notificationTimer -= delta;
            font.setColor(Color.YELLOW);
            font.getData().setScale(1.8f);
            font.draw(batch, notification, 400, 350);
        }
        font.getData().setScale(1.2f);
        batch.end();
    }

    public void showNotification(String text, float duration) {
        this.notification      = text;
        this.notificationTimer = duration;
    }

    @Override
    public void dispose() {
        sr.dispose();
        batch.dispose();
        font.dispose();
    }
}
