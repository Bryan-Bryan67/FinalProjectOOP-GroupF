package com.GroupF.frontend.map;

import com.GroupF.frontend.Assets;
import com.GroupF.frontend.world.Drawable;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.MapProperties;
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

// the Margonda map, loaded from the Tiled file
// floor is tiles, anything standing up is a prop in the "objects" layer
public class GameMap implements TileGrid, Disposable {
    // sprites are 16px but drawn 2x bigger
    public static final float SCALE = 2f;

    private final TiledMap map;
    private final OrthogonalTiledMapRenderer renderer;
    private final TextureRegion flatShadow;
    private final TextureRegion roundShadow;
    private final boolean[][] solid;
    private final int columns;
    private final int rows;
    private final float tileSize;
    private final FlowField flowField;

    private final Vector2 playerSpawn = new Vector2();
    private final List<Vector2> zombieSpawns = new ArrayList<>();
    private final List<Prop> props = new ArrayList<>();
    private final List<Building> buildings = new ArrayList<>();
    private final List<Light> lights = new ArrayList<>();
    private Rectangle craftingBench;
    private Rectangle extractionZone;

    public GameMap(String path, Assets assets) {
        TextureAtlas atlas = assets.world;
        map = new TmxMapLoader().load(path);
        renderer = new OrthogonalTiledMapRenderer(map, SCALE, assets.batch);
        flatShadow = atlas.findRegion("shade_flat");
        roundShadow = atlas.findRegion("shadow");
        TiledMapTileLayer ground = (TiledMapTileLayer) map.getLayers().get("ground");
        columns = ground.getWidth();
        rows = ground.getHeight();
        tileSize = ground.getTileWidth() * SCALE;
        solid = new boolean[columns][rows];
        for (RectangleMapObject object : map.getLayers().get("objects").getObjects().getByType(RectangleMapObject.class)) {
            readObject(object, assets);
        }
        if (zombieSpawns.isEmpty() || craftingBench == null || extractionZone == null) {
            throw new IllegalStateException(path + " needs zombie_spawn, crafting_bench and extraction objects");
        }
        for (Light light : lights) {
            for (Building building : buildings) {
                if (building.getFootprint().contains(light.x, light.y)) light.setRoom(building);
            }
        }
        flowField = new FlowField(this);
    }

    private void readObject(RectangleMapObject object, Assets assets) {
        Rectangle r = object.getRectangle();
        Rectangle area = new Rectangle(r.x * SCALE, r.y * SCALE, r.width * SCALE, r.height * SCALE);
        Vector2 center = area.getCenter(new Vector2());
        MapProperties properties = object.getProperties();
        switch (properties.get("type", "", String.class)) {
            case "player_spawn": playerSpawn.set(center); break;
            case "zombie_spawn": zombieSpawns.add(center); break;
            case "crafting_bench": craftingBench = area; break;
            case "extraction": extractionZone = area; break;
            case "light": lights.add(new Light(center.x, center.y, area.width / 2f)); break;
            case "prop":
                TextureRegion sprite = assets.world.findRegion(object.getName());
                if (sprite == null) throw new IllegalStateException("No sprite called " + object.getName());
                // anything with a sign property is a building, even if the sign is empty
                if (properties.containsKey("sign")) {
                    Building building = new Building(sprite, area, properties, assets);
                    props.add(building);
                    buildings.add(building);
                } else {
                    props.add(new Prop(sprite, area, properties.get("overhead", false, Boolean.class)));
                }
                if (properties.get("solid", true, Boolean.class)) blockTiles(area);
                break;
            default: break;
        }
    }

    private void blockTiles(Rectangle area) {
        for (int x = tileAt(area.x); x <= tileAt(area.x + area.width - 1f); x++) {
            for (int y = tileAt(area.y); y <= tileAt(area.y + area.height - 1f); y++) {
                if (x >= 0 && y >= 0 && x < columns && y < rows) solid[x][y] = true;
            }
        }
    }

    public void renderGround(OrthographicCamera camera) {
        renderer.setView(camera);
        renderer.render();
    }

    public void drawShadows(SpriteBatch batch, Rectangle visible) {
        for (Prop prop : props) {
            if (prop.getFootprint().overlaps(visible)) prop.drawShadow(batch, flatShadow, roundShadow);
        }
    }

    public void addVisibleProps(Rectangle visible, List<Drawable> out) {
        for (Prop prop : props) {
            if (prop.getBounds().overlaps(visible)) out.add(prop);
        }
    }

    public void updateProps(float delta, Rectangle player) {
        for (Prop prop : props) prop.update(delta, player);
    }

    public boolean isIndoors(Rectangle player) {
        for (Building building : buildings) {
            if (building.contains(player)) return true;
        }
        return false;
    }

    // moves a hitbox and slides it along walls
    public void move(Rectangle hitbox, float dx, float dy) {
        int steps = Math.max(1, (int) Math.ceil(Math.max(Math.abs(dx), Math.abs(dy)) / (tileSize / 4f)));
        for (int i = 0; i < steps; i++) {
            float oldX = hitbox.x;
            hitbox.x += dx / steps;
            if (collides(hitbox)) hitbox.x = oldX;
            float oldY = hitbox.y;
            hitbox.y += dy / steps;
            if (collides(hitbox)) hitbox.y = oldY;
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

    // use this to stop bullets at walls
    public boolean isSolidAt(float worldX, float worldY) {
        return isSolidTile(tileAt(worldX), tileAt(worldY));
    }

    @Override
    public boolean isSolidTile(int x, int y) {
        return x < 0 || y < 0 || x >= columns || y >= rows || solid[x][y];
    }

    @Override
    public int tileAt(float world) {
        return (int) Math.floor(world / tileSize);
    }

    // which way a zombie should go to reach the player
    public Vector2 directionToPlayer(Rectangle hitbox, Vector2 out) {
        return flowField.direction(hitbox, out);
    }

    public void updatePlayerPosition(Rectangle player) {
        flowField.update(player);
    }

    @Override public int getColumns() { return columns; }
    @Override public int getRows() { return rows; }
    @Override public float getTileSize() { return tileSize; }
    public float getWidth() { return columns * tileSize; }
    public float getHeight() { return rows * tileSize; }
    public Vector2 getPlayerSpawn() { return playerSpawn; }
    public List<Vector2> getZombieSpawns() { return zombieSpawns; }
    public List<Light> getLights() { return lights; }
    public Rectangle getCraftingBench() { return craftingBench; }
    public Rectangle getExtractionZone() { return extractionZone; }

    @Override
    public void dispose() {
        renderer.dispose();
        map.dispose();
    }
}
