package com.tankstars.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

/**
 * Draws the power gauge and angle indicator during aiming.
 */
public class PowerBar {

    private final float x, y, width, height;

    public PowerBar(float x, float y, float width, float height) {
        this.x = x; this.y = y; this.width = width; this.height = height;
    }

    public void render(ShapeRenderer sr, BitmapFont font, SpriteBatch batch,
                       float powerPct, float angle, String weaponName) {
        // Power bar
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(Color.DARK_GRAY);
        sr.rect(x, y, width, height);
        sr.setColor(Color.ORANGE);
        sr.rect(x, y, width * powerPct, height);
        sr.end();

        // Text
        batch.begin();
        font.setColor(Color.WHITE);
        font.draw(batch, "Power: " + (int)(powerPct * 100) + "%", x, y + height + 16);
        font.draw(batch, "Angle: " + (int) angle + "\u00B0", x + width + 10, y + height + 16);
        font.draw(batch, "Weapon: " + weaponName, x, y - 6);
        batch.end();
    }
}
