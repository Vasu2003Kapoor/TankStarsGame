package com.tankstars.game.model;

import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.PolylineMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import com.tankstars.game.GameConfig;

/**
 * Manages the terrain collision geometry.
 * Supports destructible terrain by modifying chain-shape vertices
 * and rebuilding bodies after explosions.
 */
public class Terrain implements Disposable {

    private World world;
    private float mapScale;
    private final Array<TerrainSegment> segments = new Array<>();

    private static class TerrainSegment {
        Body     body;
        Vector2[] vertices;
    }

    /**
     * Build terrain collision bodies from a TiledMap's polyline layer.
     */
    public void createFromMap(World world, TiledMap map, float mapScale) {
        this.world    = world;
        this.mapScale = mapScale;

        if (map.getLayers().getCount() < 2) return;

        for (MapObject object : map.getLayers().get(1).getObjects()) {
            if (object instanceof PolylineMapObject) {
                TerrainSegment seg = new TerrainSegment();
                seg.vertices = extractVertices((PolylineMapObject) object);
                seg.body     = buildBody(seg.vertices);
                segments.add(seg);
            }
        }
    }

    private Vector2[] extractVertices(PolylineMapObject polyline) {
        float[] raw = polyline.getPolyline().getTransformedVertices();
        Vector2[] verts = new Vector2[raw.length / 2];
        for (int i = 0; i < verts.length; i++) {
            verts[i] = new Vector2(raw[i * 2] * mapScale, raw[i * 2 + 1] * mapScale);
        }
        return verts;
    }

    private Body buildBody(Vector2[] vertices) {
        BodyDef bd = new BodyDef();
        bd.type = BodyDef.BodyType.StaticBody;
        Body b = world.createBody(bd);

        ChainShape cs = new ChainShape();
        cs.createChain(vertices);

        FixtureDef fd = new FixtureDef();
        fd.shape      = cs;
        fd.friction   = 0.6f;
        fd.filter.categoryBits = GameConfig.CATEGORY_TERRAIN;
        fd.filter.maskBits     = (short)(GameConfig.CATEGORY_TANK | GameConfig.CATEGORY_PROJECTILE);

        b.createFixture(fd).setUserData("terrain");
        cs.dispose();
        return b;
    }

    /**
     * Destroy terrain around an impact point.
     * Lowers nearby vertices and rebuilds the affected chain shapes.
     */
    public void destroyAt(float x, float y, float radius) {
        for (TerrainSegment seg : segments) {
            boolean modified = false;
            for (Vector2 v : seg.vertices) {
                float dist = Vector2.dst(x, y, v.x, v.y);
                if (dist < radius) {
                    float factor = 1f - (dist / radius);
                    v.y -= factor * GameConfig.TERRAIN_DESTROY_DEPTH;
                    modified = true;
                }
            }
            if (modified) {
                world.destroyBody(seg.body);
                seg.body = buildBody(seg.vertices);
            }
        }
    }

    /**
     * Approximate terrain height at a given x coordinate.
     */
    public float getHeightAt(float x) {
        for (TerrainSegment seg : segments) {
            for (int i = 0; i < seg.vertices.length - 1; i++) {
                if (x >= seg.vertices[i].x && x <= seg.vertices[i + 1].x) {
                    float t = (x - seg.vertices[i].x) /
                              (seg.vertices[i + 1].x - seg.vertices[i].x);
                    return seg.vertices[i].y + t * (seg.vertices[i + 1].y - seg.vertices[i].y);
                }
            }
        }
        return 0f;
    }

    @Override
    public void dispose() {
        for (TerrainSegment seg : segments) {
            if (seg.body != null) {
                world.destroyBody(seg.body);
            }
        }
        segments.clear();
    }
}
