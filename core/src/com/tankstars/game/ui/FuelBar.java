package com.tankstars.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

/**
 * Draws a fuel bar (blue fill).
 */
public class FuelBar {

    private final float x, y, width, height;

    public FuelBar(float x, float y, float width, float height) {
        this.x = x; this.y = y; this.width = width; this.height = height;
    }

    public void render(ShapeRenderer sr, BitmapFont font, SpriteBatch batch,
                       float percentage, String label) {
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(Color.DARK_GRAY);
        sr.rect(x, y, width, height);
        sr.setColor(Color.CYAN);
        sr.rect(x, y, width * Math.max(percentage, 0), height);
        sr.end();

        batch.begin();
        font.setColor(Color.WHITE);
        font.draw(batch, label, x, y + height + 16);
        batch.end();
    }
}
