package com.tankstars.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

/**
 * Draws a health bar with colour gradient (green → yellow → red).
 */
public class HealthBar {

    private final float x, y, width, height;

    public HealthBar(float x, float y, float width, float height) {
        this.x = x; this.y = y; this.width = width; this.height = height;
    }

    public void render(ShapeRenderer sr, BitmapFont font, SpriteBatch batch,
                       float percentage, String label) {
        // Background
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(Color.DARK_GRAY);
        sr.rect(x, y, width, height);

        // Fill with colour based on percentage
        Color fill;
        if (percentage > 0.6f)      fill = Color.GREEN;
        else if (percentage > 0.3f) fill = Color.YELLOW;
        else                        fill = Color.RED;
        sr.setColor(fill);
        sr.rect(x, y, width * Math.max(percentage, 0), height);
        sr.end();

        // Label
        batch.begin();
        font.setColor(Color.WHITE);
        font.draw(batch, label, x, y + height + 16);
        batch.end();
    }
}
