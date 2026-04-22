package com.tankstars.game.model;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.utils.Disposable;
import com.tankstars.game.GameConfig;
import com.tankstars.game.weapons.WeaponStrategy;

/**
 * A projectile fired from a tank.
 * Has its own Box2D body and tracks whether it has landed.
 */
public class Projectile implements Disposable {

    private Body           body;
    private Texture        texture;
    private WeaponStrategy weapon;
    private boolean        active;
    private boolean        landed;
    private Vector2        impactPoint;

    public Projectile() {
        this.active      = false;
        this.landed      = false;
        this.impactPoint = new Vector2();
    }

    /**
     * Launch the projectile from a given position.
     *
     * @param world     Box2D world
     * @param pos       launch origin (tank position)
     * @param angleDeg  aim angle in degrees
     * @param power     aim power (0–100)
     * @param facing    +1 or -1 for direction
     * @param weapon    the weapon being fired
     */
    public void launch(World world, Vector2 pos, float angleDeg, float power,
                       int facing, WeaponStrategy weapon) {
        this.weapon  = weapon;
        this.active  = true;
        this.landed  = false;

        texture = new Texture(weapon.getProjectileTexture());

        // Create body offset from tank
        BodyDef bd = new BodyDef();
        bd.type = BodyDef.BodyType.DynamicBody;
        bd.bullet = true;
        bd.position.set(
            pos.x + facing * GameConfig.PROJECTILE_OFFSET,
            pos.y + GameConfig.PROJECTILE_OFFSET
        );
        body = world.createBody(bd);

        CircleShape shape = new CircleShape();
        shape.setRadius(GameConfig.PROJECTILE_RADIUS);

        FixtureDef fd = new FixtureDef();
        fd.shape      = shape;
        fd.density    = 1f;
        fd.friction   = 0f;
        fd.restitution = 0f;
        fd.filter.categoryBits = GameConfig.CATEGORY_PROJECTILE;
        fd.filter.maskBits     = GameConfig.CATEGORY_TERRAIN;

        body.createFixture(fd).setUserData("projectile");
        shape.dispose();

        // Apply impulse
        float speed = power * GameConfig.POWER_MULTIPLIER * weapon.getSpeedMultiplier();
        float vx = speed * MathUtils.cosDeg(angleDeg) * facing;
        float vy = speed * MathUtils.sinDeg(angleDeg);
        body.applyLinearImpulse(new Vector2(vx, vy), body.getWorldCenter(), true);
    }

    /** Apply wind force each frame while the projectile is in flight. */
    public void applyWind(Wind wind) {
        if (!active || landed || body == null) return;
        body.applyForce(wind.getForce(), body.getWorldCenter(), true);
    }

    /** Called by the ContactHandler when the projectile hits terrain. */
    public void onLanded() {
        if (!active) return;
        landed = true;
        impactPoint.set(body.getPosition());
    }

    /** Check whether the projectile flew off-screen. */
    public boolean isOutOfBounds() {
        if (body == null) return true;
        Vector2 p = body.getPosition();
        return p.x < -200 || p.x > GameConfig.WORLD_WIDTH + 200
            || p.y < -200 || p.y > GameConfig.WORLD_HEIGHT + 500;
    }

    public void draw(SpriteBatch batch) {
        if (!active || body == null || texture == null) return;
        batch.draw(texture,
                   body.getPosition().x - 15, body.getPosition().y - 5,
                   30, 10);
    }

    // ── Getters ───────────────────────────────────────────

    public boolean        isActive()      { return active;      }
    public boolean        hasLanded()     { return landed;      }
    public Vector2        getImpactPoint(){ return impactPoint; }
    public WeaponStrategy getWeapon()     { return weapon;      }
    public Body           getBody()       { return body;        }

    public void deactivate() {
        active = false;
    }

    @Override
    public void dispose() {
        if (texture != null) texture.dispose();
    }
}
