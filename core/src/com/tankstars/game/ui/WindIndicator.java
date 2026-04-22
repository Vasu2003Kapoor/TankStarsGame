package com.tankstars.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

/**
 * Shows wind strength and direction on the HUD.
 */
public class WindIndicator {

    private final float x, y;

    public WindIndicator(float x, float y) {
        this.x = x; this.y = y;
    }

    public void render(ShapeRenderer sr, BitmapFont font, SpriteBatch batch,
                       float windStrength, String label) {
        // Arrow line representing wind
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(Color.SKY);
        float arrowLen = windStrength * 20f;
        sr.rectLine(x, y, x + arrowLen, y, 3f);
        // Arrowhead
        if (Math.abs(arrowLen) > 2) {
            float dir = Math.signum(arrowLen);
            sr.triangle(
                x + arrowLen, y - 6,
                x + arrowLen, y + 6,
                x + arrowLen + dir * 8, y
            );
        }
        sr.end();

        batch.begin();
        font.setColor(Color.WHITE);
        font.draw(batch, label, x - 10, y + 20);
        batch.end();
    }
}
