package com.GroupF.frontend.map;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;

import java.util.ArrayList;
import java.util.List;

/**
 * Margonda map loaded from a Tiled file. Any tile with the property solid=true blocks movement, and
 * gameplay positions come from the "objects" layer, so the map can be edited in Tiled without code.
 */
public class GameMap implements Disposable {
    /** The art is 16px; everything in the world is drawn at twice that. */
    public static final float SCALE = 2f;

    public static final class Label {
        public final String text;
        public final float x;
        public final float y;

        Label(String text, float x, float y) {
            this.text = text;
            this.x = x;
            this.y = y;
        }
    }

    private final TiledMap map;
    private final OrthogonalTiledMapRenderer renderer;
    private final boolean[][] solid;
    private final int columns;
    private final int rows;
    private final float tileSize;
    private final FlowField flowField;

    private final Vector2 playerSpawn = new Vector2();
    private final List<Vector2> zombieSpawns = new ArrayList<>();
    private final List<Label> labels = new ArrayList<>();
    private Rectangle craftingBench;
    private Rectangle extractionZone;

    public GameMap(String path, SpriteBatch batch) {
        map = new TmxMapLoader().load(path);
        renderer = new OrthogonalTiledMapRenderer(map, SCALE, batch);
        TiledMapTileLayer ground = (TiledMapTileLayer) map.getLayers().get("ground");
        columns = ground.getWidth();
        rows = ground.getHeight();
        tileSize = ground.getTileWidth() * SCALE;
        solid = new boolean[columns][rows];
        for (TiledMapTileLayer layer : map.getLayers().getByType(TiledMapTileLayer.class)) {
            readSolidTiles(layer);
        }
        for (RectangleMapObject object : map.getLayers().get("objects").getObjects().getByType(RectangleMapObject.class)) {
            readObject(object);
        }
        if (zombieSpawns.isEmpty() || craftingBench == null || extractionZone == null) {
            throw new IllegalStateException(path + " needs zombie_spawn, crafting_bench and extraction objects");
        }
        flowField = new FlowField(this);
    }

    private void readSolidTiles(TiledMapTileLayer layer) {
        for (int x = 0; x < columns; x++) {
            for (int y = 0; y < rows; y++) {
                TiledMapTileLayer.Cell cell = layer.getCell(x, y);
                if (cell != null && cell.getTile() != null
                    && cell.getTile().getProperties().get("solid", false, Boolean.class)) {
                    solid[x][y] = true;
                }
            }
        }
    }

    private void readObject(RectangleMapObject object) {
        Rectangle r = object.getRectangle();
        Rectangle area = new Rectangle(r.x * SCALE, r.y * SCALE, r.width * SCALE, r.height * SCALE);
        Vector2 center = area.getCenter(new Vector2());
        String type = ((MapObject) object).getProperties().get("type", "", String.class);
        switch (type) {
            case "player_spawn": playerSpawn.set(center); break;
            case "zombie_spawn": zombieSpawns.add(center); break;
            case "crafting_bench": craftingBench = area; break;
            case "extraction": extractionZone = area; break;
            case "label": labels.add(new Label(object.getName(), center.x, center.y)); break;
            default: break;
        }
    }

    public void render(OrthographicCamera camera) {
        renderer.setView(camera);
        renderer.render();
    }

    /** Moves a hitbox, sliding along walls. Both the player and the enemies should move through this. */
    public void move(Rectangle hitbox, float dx, float dy) {
        int steps = Math.max(1, (int) Math.ceil(Math.max(Math.abs(dx), Math.abs(dy)) / (tileSize / 4f)));
        for (int i = 0; i < steps; i++) {
            hitbox.x += dx / steps;
            if (collides(hitbox)) hitbox.x -= dx / steps;
            hitbox.y += dy / steps;
            if (collides(hitbox)) hitbox.y -= dy / steps;
        }
    }

    public boolean collides(Rectangle box) {
        int x1 = tileAt(box.x + box.width - 0.01f);
        int y1 = tileAt(box.y + box.height - 0.01f);
        for (int x = tileAt(box.x); x <= x1; x++) {
            for (int y = tileAt(box.y); y <= y1; y++) {
                if (isSolidTile(x, y)) return true;
            }
        }
        return false;
    }

    /** For bullets: true if the point is inside a wall or outside the map. */
    public boolean isSolidAt(float worldX, float worldY) {
        return isSolidTile(tileAt(worldX), tileAt(worldY));
    }

    boolean isSolidTile(int x, int y) {
        return x < 0 || y < 0 || x >= columns || y >= rows || solid[x][y];
    }

    int tileAt(float world) {
        return (int) Math.floor(world / tileSize);
    }

    /** Direction an enemy should walk to reach the player around buildings. */
    public Vector2 directionToPlayer(Rectangle hitbox, Vector2 out) {
        return flowField.direction(hitbox, out);
    }

    public void updatePlayerPosition(Rectangle player) {
        flowField.update(player);
    }

    public int getColumns() { return columns; }
    public int getRows() { return rows; }
    public float getTileSize() { return tileSize; }
    public float getWidth() { return columns * tileSize; }
    public float getHeight() { return rows * tileSize; }
    public Vector2 getPlayerSpawn() { return playerSpawn; }
    public List<Vector2> getZombieSpawns() { return zombieSpawns; }
    public List<Label> getLabels() { return labels; }
    public Rectangle getCraftingBench() { return craftingBench; }
    public Rectangle getExtractionZone() { return extractionZone; }

    @Override
    public void dispose() {
        renderer.dispose();
        map.dispose();
    }
}
