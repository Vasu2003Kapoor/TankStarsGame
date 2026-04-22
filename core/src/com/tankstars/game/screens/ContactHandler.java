package com.tankstars.game.screens;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import com.tankstars.game.model.Projectile;

/**
 * Box2D ContactListener – detects when a projectile hits terrain.
 * Separated from game logic for single-responsibility.
 */
public class ContactHandler implements ContactListener {

    private Projectile projectile;

    public void setProjectile(Projectile p) {
        this.projectile = p;
    }

    @Override
    public void beginContact(Contact contact) {
        if (projectile == null || !projectile.isActive()) return;

        Fixture a = contact.getFixtureA();
        Fixture b = contact.getFixtureB();

        boolean aIsProjectile = "projectile".equals(a.getUserData());
        boolean bIsProjectile = "projectile".equals(b.getUserData());

        if (aIsProjectile || bIsProjectile) {
            projectile.onLanded();
        }
    }

    @Override public void endContact(Contact contact) { }
    @Override public void preSolve(Contact contact, Manifold oldManifold) { }
    @Override public void postSolve(Contact contact, ContactImpulse impulse) { }
}
