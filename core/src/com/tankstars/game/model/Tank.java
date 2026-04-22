package com.tankstars.game.model;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.utils.Disposable;
import com.tankstars.game.GameConfig;
import com.tankstars.game.weapons.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a tank entity in the game world.
 * Composed of Health, Fuel, and a list of WeaponStrategy objects.
 */
public class Tank implements Disposable {

    private final TankType type;
    private Body           body;
    private Texture        texture;
    private final Health   health;
    private final Fuel     fuel;
    private final List<WeaponStrategy> weapons = new ArrayList<>();
    private int            currentWeaponIndex;
    private float          aimAngle;
    private float          aimPower;
    private final int      facingDirection; // +1 = right, -1 = left

    /**
     * @param type      tank archetype
     * @param facing    +1 if facing right (player 1), -1 if facing left (player 2)
     */
    public Tank(TankType type, int facing) {
        this.type             = type;
        this.facingDirection  = facing;
        this.health           = new Health(type.getBaseHealth());
        this.fuel             = new Fuel(type.getBaseFuel());
        this.aimAngle         = GameConfig.DEFAULT_AIM_ANGLE;
        this.aimPower         = GameConfig.DEFAULT_AIM_POWER;
        this.currentWeaponIndex = 0;

        // Every tank gets the full weapon arsenal
        weapons.add(new MissileWeapon());
        weapons.add(new ShotgunWeapon());
        weapons.add(new ClusterBombWeapon());
        weapons.add(new LaserWeapon());
    }

    /** Create the Box2D physics body. Called by TankFactory. */
    public void createBody(World world, float x, float y) {
        texture = new Texture(type.getGameTexture());

        BodyDef bd = new BodyDef();
        bd.position.set(x, y);
        bd.type = BodyDef.BodyType.DynamicBody;
        bd.fixedRotation = true;
        body = world.createBody(bd);

        CircleShape shape = new CircleShape();
        shape.setRadius(GameConfig.TANK_BODY_RADIUS);

        FixtureDef fd = new FixtureDef();
        fd.shape      = shape;
        fd.density    = 1f;
        fd.friction   = 0.8f;
        fd.restitution = 0f;
        fd.filter.categoryBits = GameConfig.CATEGORY_TANK;
        fd.filter.maskBits     = GameConfig.CATEGORY_TERRAIN;

        body.createFixture(fd).setUserData("tank");
        shape.dispose();
    }

    // ── Movement ──────────────────────────────────────────

    /**
     * Move the tank horizontally.
     * @param direction -1 for left, +1 for right
     * @param dt        frame delta time
     * @return true if movement occurred (had fuel)
     */
    public boolean move(float direction, float dt) {
        if (fuel.isEmpty()) return false;

        float consumed = fuel.consume(GameConfig.FUEL_RATE * dt * 60f);
        if (consumed <= 0) return false;

        body.applyLinearImpulse(
            new Vector2(direction * GameConfig.TANK_MOVE_IMPULSE, 0),
            body.getWorldCenter(), true
        );

        // Clamp horizontal speed
        Vector2 vel = body.getLinearVelocity();
        float maxSpd = type.getBaseSpeed();
        if (Math.abs(vel.x) > maxSpd) {
            body.setLinearVelocity(Math.signum(vel.x) * maxSpd, vel.y);
        }
        return true;
    }

    // ── Aiming ────────────────────────────────────────────

    public void adjustAngle(float delta) {
        aimAngle = MathUtils.clamp(aimAngle + delta,
                                   GameConfig.MIN_ANGLE, GameConfig.MAX_ANGLE);
    }

    public void adjustPower(float delta) {
        aimPower = MathUtils.clamp(aimPower + delta,
                                   GameConfig.MIN_POWER, GameConfig.MAX_POWER);
    }

    // ── Weapons ───────────────────────────────────────────

    public void cycleWeapon(int direction) {
        currentWeaponIndex = (currentWeaponIndex + direction + weapons.size()) % weapons.size();
    }

    public void selectWeapon(int index) {
        if (index >= 0 && index < weapons.size()) {
            currentWeaponIndex = index;
        }
    }

    public WeaponStrategy getCurrentWeapon() {
        return weapons.get(currentWeaponIndex);
    }

    public List<WeaponStrategy> getWeapons() { return weapons; }
    public int getCurrentWeaponIndex()       { return currentWeaponIndex; }

    // ── Rendering ─────────────────────────────────────────

    public void draw(SpriteBatch batch) {
        if (body == null || texture == null) return;
        float x = body.getPosition().x - GameConfig.TANK_WIDTH / 2f;
        float y = body.getPosition().y - 5f;
        batch.draw(texture, x, y, GameConfig.TANK_WIDTH, GameConfig.TANK_HEIGHT);
    }

    // ── Getters ───────────────────────────────────────────

    public TankType getType()       { return type;           }
    public Body     getBody()       { return body;           }
    public Health   getHealth()     { return health;         }
    public Fuel     getFuel()       { return fuel;           }
    public float    getAimAngle()   { return aimAngle;       }
    public float    getAimPower()   { return aimPower;       }
    public int      getFacingDirection() { return facingDirection; }
    public Texture  getTexture()    { return texture;        }

    public Vector2 getPosition() {
        return body != null ? body.getPosition() : new Vector2();
    }

    public void setAimAngle(float a) { this.aimAngle = a; }
    public void setAimPower(float p) { this.aimPower = p; }

    // ── Lifecycle ─────────────────────────────────────────

    /** Reset fuel for a new turn. */
    public void onTurnStart() {
        fuel.refill();
    }

    @Override
    public void dispose() {
        if (texture != null) texture.dispose();
    }
}
