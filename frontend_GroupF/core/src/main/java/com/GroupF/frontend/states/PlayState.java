package com.GroupF.frontend.states;

import com.GroupF.frontend.Assets;
import com.GroupF.frontend.hud.GameHud;
import com.GroupF.frontend.hud.MaterialsCounter;
import com.GroupF.frontend.hud.PointsCounter;
import com.GroupF.frontend.input.Action;
import com.GroupF.frontend.input.InputHandler;
import com.GroupF.frontend.input.Keybinds;
import com.GroupF.frontend.map.Barricade;
import com.GroupF.frontend.map.BarricadeListener;
import com.GroupF.frontend.map.Chips;
import com.GroupF.frontend.map.GameMap;
import com.GroupF.frontend.objects.player.Player;
import com.GroupF.frontend.objects.bullets.Bullet;
import com.GroupF.frontend.objects.drops.DropItem;
import com.GroupF.frontend.objects.drops.DropPool;
import com.GroupF.frontend.objects.drops.DropType;
import com.GroupF.frontend.objects.weapons.Bomb;
import com.GroupF.frontend.systems.AssetManager;
import com.GroupF.frontend.systems.BulletManager;
import com.GroupF.frontend.systems.CollisionReferee;
import com.GroupF.frontend.ui.GameHUD;
import com.GroupF.frontend.waves.GameEnemyFactory;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.GroupF.frontend.waves.EnemyType;
import com.GroupF.frontend.waves.Wave;
import com.GroupF.frontend.waves.WaveEnemy;
import com.GroupF.frontend.waves.WaveFactory;
import com.GroupF.frontend.waves.WaveListener;
import com.GroupF.frontend.waves.WaveManager;
import com.GroupF.frontend.world.Drawable;
import com.GroupF.frontend.world.EscapeBus;
import com.GroupF.frontend.world.GameClock;
import com.GroupF.frontend.world.Lighting;
import com.GroupF.frontend.world.PlayerActor;
import com.GroupF.frontend.world.World;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

// the actual game
public class PlayState extends GameState implements World, WaveListener, BarricadeListener {
    private static final int WAVE_BONUS = 250;
    private static final int PLANK_POINTS = 10;
    private static final float PLANK_SECONDS = 0.8f;
    private static final float REPAIR_RANGE = 56f;
    // cant rebuild with a zombie right on the other side
    private static final float ZOMBIE_TOO_CLOSE = 26f;
    private static final float LEAVE_SECONDS = 2.8f;
    private static final float AIM_PULSE = 0.18f;

    private final OrthographicCamera camera = new OrthographicCamera();
    private final Viewport view = new ExtendViewport(640, 480, camera);
    private final Vector2 aim = new Vector2();
    private final Vector2 center = new Vector2();
    private final Vector2 point = new Vector2();
    private final Rectangle visible = new Rectangle();
    private final List<Drawable> drawables = new ArrayList<>();
    private final Vector2 toExit = new Vector2();
    private final Lighting lighting;
    private final GameClock clock = new GameClock();

    private final GameMap map;
    private final WaveManager waves;
    private final PointsCounter points = new PointsCounter();
    private final MaterialsCounter materials = new MaterialsCounter();
    private final GameHud hud;
    private final Player player;
    private final BulletManager bullets = new BulletManager();
    private final DropPool drops = new DropPool();
    private final CollisionReferee referee = new CollisionReferee();
    private final GameHUD bars = new GameHUD();
    private final Keybinds keys;
    private final InputHandler input;
    private final EscapeBus bus;
    private final Chips chips;
    private Barricade repairing;
    private float repairTimer;
    private float leaveTimer = -1f;
    private boolean leavingState;
    private float aimPulse;
    private final java.util.Map<Bomb, Float> explodedAt = new java.util.IdentityHashMap<>();

    public PlayState(GameStateManager states, Assets assets) {
        super(states, assets);
        Random random = new Random();
        map = new GameMap("maps/margonda.tmx", assets);
        waves = new WaveManager(new WaveFactory(random), new GameEnemyFactory(assets, bullets), map.getZombieSpawns(),
            map.getExtractionZone(), random);
        player = new Player(assets, map.getPlayerSpawn(), points, materials, bullets);
        player.addObserver(bars);
        hud = new GameHud(assets);
        lighting = new Lighting(assets);
        bus = new EscapeBus(assets, map.getBusArea());
        chips = new Chips(assets.world.findRegion("chip"));
        keys = assets.keybinds;
        // Command Pattern, keys that do one thing when pressed
        input = new InputHandler(keys);
        input.bind(Action.PAUSE, this::pause);
        input.bind(Action.CRAFT, () -> {
            if (atBench()) openCrafting();
        });
        updateLight(0f);

        points.addListener(hud);
        materials.addListener(hud);
        waves.addListener(hud);
        waves.addListener(this);
        map.setBarricadeListener(this);
        waves.start();
    }

    private void pause() {
        if (leavingState) return;
        leavingState = true;
        states.push(new PauseState(states, assets));
    }

    private void openInventory() {
        if (leavingState) return;
        leavingState = true;
        states.push(new InventoryState(states, assets, player));
    }

    @Override
    public void update(float delta) {
        leavingState = false;
        assets.useCrosshair(true);
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) pause();
        if (Gdx.input.isKeyJustPressed(Input.Keys.I)) openInventory();
        input.update();
        if (leavingState) return;
        bus.update(delta);
        chips.update(delta);
        clock.update(delta);
        hud.update(delta);
        if (leaveTimer >= 0f) {
            updateLeaving(delta);
            return;
        }

        view.unproject(aim.set(Gdx.input.getX(), Gdx.input.getY()));
        aimPulse = Gdx.input.isButtonJustPressed(Input.Buttons.LEFT) ? AIM_PULSE : Math.max(0f, aimPulse - delta);
        player.update(delta, map, aim);
        player.getHitbox().getCenter(center);
        map.updatePlayerPosition(player.getHitbox());
        map.updateBarricades(delta);
        for (WaveEnemy enemy : waves.getEnemies()) {
            if (enemy.isAlive()) enemy.update(delta, this);
        }
        bullets.update(delta, map);
        drops.update(delta);
        referee.resolveCollisions(player, waves.getEnemies(), bullets, drops);
        updateLight(delta);
        map.updateProps(delta, player.getHitbox());
        if (!player.isAlive()) {
            AssetManager.getInstance().stopMusic();
            AssetManager.getInstance().playSound("player_death");
            states.push(new GameOverState(states, assets, points.getPoints(), waves.getWave().getNumber()));
            return;
        }
        boolean repairingNow = updateRepair(delta);
        waves.setInteractHeld(keys.isDown(Action.INTERACT) && !repairingNow);
        waves.update(delta, player.getHitbox());
        updatePrompts();
        follow(center.x, center.y);
    }

    // bus drives off, the zombies stop mattering
    private void updateLeaving(float delta) {
        leaveTimer -= delta;
        updateLight(delta);
        follow(bus.getCenterX(), bus.getCenterY());
        if (leaveTimer <= 0f) {
            leaveTimer = -1f;
            states.push(new WinState(states, assets, points.getPoints()));
        }
    }

    // hold interact next to a damaged barricade to put planks back, returns true while doing it
    private boolean updateRepair(float delta) {
        Barricade near = map.damagedBarricadeNear(center, REPAIR_RANGE);
        boolean blocked = near != null && zombieNear(near);
        if (near == null || blocked || !keys.isDown(Action.INTERACT)) {
            repairing = null;
            repairTimer = 0f;
            return false;
        }
        if (near != repairing) repairTimer = 0f;
        repairing = near;
        repairTimer += delta;
        if (repairTimer >= PLANK_SECONDS) {
            repairTimer = 0f;
            // only planks that zombies broke give points, else boarding up is free points
            int fromSide = center.x < near.getArea().x + near.getArea().width / 2f ? -1 : 1;
            if (near.addPlank(fromSide) == Barricade.Added.REPAIRED) points.add(PLANK_POINTS);
        }
        return true;
    }

    private boolean zombieNear(Barricade barricade) {
        barricade.getCenter(point);
        for (WaveEnemy enemy : waves.getEnemies()) {
            Rectangle box = enemy.getHitbox();
            if (enemy.isAlive() && point.dst(box.x + box.width / 2f, box.y + box.height / 2f) < ZOMBIE_TOO_CLOSE + 16f) return true;
        }
        return false;
    }

    private void updatePrompts() {
        String interact = keys.keyName(Action.INTERACT);
        hud.setPrompt(null, null);
        hud.setProgress(null, 0f);
        Barricade near = map.damagedBarricadeNear(center, REPAIR_RANGE);
        boolean atDoor = map.getExtractionZone().contains(center);
        WaveManager.Phase phase = waves.getPhase();
        if (phase == WaveManager.Phase.EXTRACTION && atDoor) {
            hud.setPrompt(interact, "Start the bus");
            if (waves.getExtractionProgress() > 0f) hud.setProgress("Starting...", waves.getExtractionProgress());
        } else if (phase == WaveManager.Phase.STARTING_BUS) {
            if (waves.isBusReady()) {
                hud.setProgress(atDoor ? "Get in!" : "Bus is ready, get back to it!", 1f);
            } else {
                hud.setProgress("Engine " + (int) Math.ceil(waves.getBusTimeLeft()) + "s", waves.getExtractionProgress());
            }
        }
        if (near != null && !(atDoor && phase == WaveManager.Phase.EXTRACTION)) {
            String verb = near.wasBroken() ? "Rebuild " : "Board up ";
            hud.setPrompt(interact, zombieNear(near) ? "Too close" : verb + near.getPlanks() + "/" + Barricade.MAX_PLANKS);
        } else if (atBench()) {
            hud.setPrompt(keys.keyName(Action.CRAFT), "Craft");
        }
    }

    private boolean atBench() {
        return player.getHitbox().overlaps(map.getCraftingBench());
    }

    private void openCrafting() {
        if (leavingState) return;
        leavingState = true;
        states.push(new CraftingState(states, assets, player, materials));
    }

    private void follow(float x, float y) {
        float halfW = camera.viewportWidth / 2f;
        float halfH = camera.viewportHeight / 2f;
        // js center the map if the window is wider than it
        camera.position.x = map.getWidth() <= halfW * 2f ? map.getWidth() / 2f : MathUtils.clamp(x, halfW, map.getWidth() - halfW);
        camera.position.y = map.getHeight() <= halfH * 2f ? map.getHeight() / 2f : MathUtils.clamp(y, halfH, map.getHeight() - halfH);
        camera.update();
    }

    private void updateLight(float delta) {
        lighting.update(delta, clock, map.isIndoors(player.getHitbox()));
    }

    private boolean busPhase() {
        WaveManager.Phase phase = waves.getPhase();
        return phase == WaveManager.Phase.EXTRACTION || phase == WaveManager.Phase.STARTING_BUS;
    }

    // null if the arrow isnt needed
    private Vector2 directionToExit(Rectangle exit) {
        if (exit == null || exit.contains(center) || leaveTimer >= 0f) return null;
        return exit.getCenter(toExit).sub(center).nor();
    }

    private void drawExit(Rectangle exit) {
        float pulse = 0.55f + 0.45f * MathUtils.sin(lighting.getTime() * 4f);
        TextureRegion mark = assets.world.findRegion("exit_mark");
        assets.batch.setColor(1f, 1f, 1f, pulse);
        for (float x = exit.x; x < exit.x + exit.width; x += 32f) {
            for (float y = exit.y; y < exit.y + exit.height; y += 32f) assets.batch.draw(mark, x, y, 32f, 32f);
        }
        assets.batch.setColor(Color.WHITE);
    }

    @Override
    public void render() {
        Rectangle exit = busPhase() ? map.getExtractionZone() : null;
        bus.addLights(lighting);
        // lights go first bc the buffer changes the viewport
        lighting.drawLights(camera, map.getLights(), center, aim, exit);
        view.apply();
        map.renderGround(camera);

        visible.set(camera.position.x - camera.viewportWidth / 2f, camera.position.y - camera.viewportHeight / 2f,
            camera.viewportWidth, camera.viewportHeight);
        drawables.clear();
        map.addVisibleProps(visible, drawables);
        drawables.addAll(waves.getEnemies());
        drawables.add(bus);
        // player is on the bus once it leaves
        if (leaveTimer < 0f) drawables.add(player);
        // things higher up the map are drawn first
        drawables.sort(Comparator.comparingDouble(Drawable::getDepth).reversed());

        assets.batch.setProjectionMatrix(camera.combined);
        assets.batch.begin();
        if (exit != null) drawExit(exit);
        map.drawShadows(assets.batch, visible);
        for (Drawable drawable : drawables) drawable.draw(assets.batch);
        chips.draw(assets.batch);
        drawDrops();
        drawBullets();
        drawBombs();
        if (repairing != null) drawRing(repairing, repairTimer / PLANK_SECONDS);
        if (aimPulse > 0f) drawAimPulse();
        assets.batch.end();
        lighting.apply(camera);

        applyUi();
        hud.render(ui.getWorldWidth(), ui.getWorldHeight(), waves, clock, directionToExit(exit));
        // health, stamina and armor bars, top left
        bars.render(assets.shapes, assets.batch, ui.getWorldWidth(), ui.getWorldHeight());
    }

    @Override
    public void onWaveStarted(Wave wave) {
        AssetManager audio = AssetManager.getInstance();
        audio.playSound("wave_countdown");
        int n = wave.getNumber();
        if (n >= 5) {
            audio.playMusic("final_wave_music", true);
        } else if (n >= 3) {
            audio.playMusic("mid_late_music", true);
        } else {
            audio.playMusic("early_music", true);
        }
    }
    @Override public void onWaveCleared(Wave wave) { points.add(WAVE_BONUS * wave.getNumber()); }
    @Override public void onExtractionOpened() { }
    @Override public void onBusStarted() { bus.start(); }

    @Override
    public void onExtracted() {
        bus.leave();
        leaveTimer = LEAVE_SECONDS;
    }

    @Override
    public void onPlankBroken(Barricade barricade) {
        barricade.getCenter(point);
        chips.burst(point.x, point.y, 7);
    }

    @Override
    public void onBarricadeDown(Barricade barricade) {
        hud.showToast(barricade.getName() + " is down");
        barricade.getCenter(point);
        chips.burst(point.x, point.y, 12);
    }

    @Override
    public void onHammer(Barricade barricade) {
        barricade.getCenter(point);
        chips.burst(point.x, point.y, 3);
    }

    // drops use the item sprites, they bob a bit so u notice them
    private void drawDrops() {
        AssetManager art = AssetManager.getInstance();
        TextureRegion shadow = assets.world.findRegion("shadow");
        for (DropItem drop : drops.getActiveDrops()) {
            if (!drop.isActive()) continue;
            TextureRegion icon = art.getRegion(dropSprite(drop.getDropType()));
            float cx = drop.getX() + drop.getWidth() / 2f;
            float cy = drop.getY() + drop.getHeight() / 2f;
            float bob = MathUtils.sin(lighting.getTime() * 4f + cx) * 3f;
            assets.batch.draw(shadow, cx - 10f, cy - 12f, 20f, 8f);
            if (icon != null) assets.batch.draw(icon, cx - 12f, cy - 10f + bob, 24f, 24f);
        }
    }

    private static String dropSprite(DropType type) {
        switch (type) {
            case METAL_PARTS: return "Metal";
            case CLOTH: return "Cloth";
            case GUNPOWDER: return "Gunpowder";
            case WOOD: return "Wood";
            case HEALTH_ITEM: return "Medkit";
            case ARMOR: return "BodyArmor";
            default: return "PlayerBullet";
        }
    }

    // bullets point the way they fly
    private void drawBullets() {
        AssetManager art = AssetManager.getInstance();
        TextureRegion mine = art.getRegion("PlayerBullet");
        TextureRegion theirs = art.getRegion("EnemyBullet");
        for (Bullet bullet : bullets.getActiveBullets()) {
            if (!bullet.isActive()) continue;
            TextureRegion sprite = bullet.isPlayerBullet() ? mine : theirs;
            if (sprite == null) continue;
            float angle = MathUtils.atan2(bullet.getVy(), bullet.getVx()) * MathUtils.radiansToDegrees;
            float cx = bullet.getX() + bullet.getWidth() / 2f;
            float cy = bullet.getY() + bullet.getHeight() / 2f;
            if (bullet.isPlayerBullet()) {
                assets.batch.draw(sprite, cx - 8f, cy - 4f, 8f, 4f, 16f, 8f, 1f, 1f, angle);
            } else {
                assets.batch.setColor(0.45f, 1f, 0.25f, 0.85f);
                assets.batch.draw(assets.light, cx - 16f, cy - 16f, 32f, 32f);
                assets.batch.setColor(0.65f, 1f, 0.45f, 1f);
                assets.batch.draw(sprite, cx - 17f, cy - 9f, 17f, 9f, 34f, 18f, 1f, 1f, angle);
                assets.batch.setColor(Color.WHITE);
            }
        }
    }

    // grenade while its flying, then the explosion animation
    private void drawBombs() {
        AssetManager art = AssetManager.getInstance();
        TextureRegion grenade = art.getRegion("Grenade");
        com.badlogic.gdx.graphics.g2d.Animation<TextureRegion> boom = art.getAnimation("Explosion");
        for (Bomb bomb : player.getActiveBombs()) {
            if (!bomb.isExploded()) {
                if (grenade != null) assets.batch.draw(grenade, bomb.getX() + bomb.getWidth() / 2f - 10f, bomb.getY() + bomb.getHeight() / 2f - 10f, 20f, 20f);
                continue;
            }
            float since = explodedAt.computeIfAbsent(bomb, b -> lighting.getTime());
            if (boom == null || boom.isAnimationFinished(lighting.getTime() - since)) continue;
            float size = bomb.getBlastRadius() * 2f;
            assets.batch.draw(boom.getKeyFrame(lighting.getTime() - since), bomb.getX() - size / 2f, bomb.getY() - size * 0.4f, size, size * 0.8f);
        }
        explodedAt.keySet().retainAll(player.getActiveBombs());
    }

    // small ring of dots around the spot, fills up until the next plank goes on
    private void drawRing(Barricade barricade, float progress) {
        barricade.getCenter(point);
        TextureRegion dot = assets.world.findRegion("white");
        int dots = 16;
        for (int i = 0; i < dots; i++) {
            float angle = 90f - i * 360f / dots;
            boolean done = i < progress * dots;
            assets.batch.setColor(done ? 0.95f : 0.15f, done ? 0.82f : 0.13f, done ? 0.4f : 0.12f, done ? 1f : 0.6f);
            assets.batch.draw(dot, point.x + MathUtils.cosDeg(angle) * 26f - 2f, point.y + 10f + MathUtils.sinDeg(angle) * 26f - 2f, 4f, 4f);
        }
        assets.batch.setColor(Color.WHITE);
    }

    // the cursor cant animate, so attacking shows a quick ring where u aim
    private void drawAimPulse() {
        TextureRegion dot = assets.world.findRegion("white");
        float radius = 6f + (1f - aimPulse / AIM_PULSE) * 10f;
        assets.batch.setColor(1f, 1f, 1f, aimPulse / AIM_PULSE * 0.7f);
        for (int i = 0; i < 8; i++) {
            float angle = i * 45f;
            assets.batch.draw(dot, aim.x + MathUtils.cosDeg(angle) * radius - 1f, aim.y + MathUtils.sinDeg(angle) * radius - 1f, 2f, 2f);
        }
        assets.batch.setColor(Color.WHITE);
    }

    @Override
    public void onPlankAdded(Barricade barricade) {
        barricade.getCenter(point);
        chips.burst(point.x, point.y, 2);
    }

    @Override public PlayerActor getPlayer() { return player; }
    @Override public GameMap getMap() { return map; }
    @Override public void summon(EnemyType type, float x, float y) { waves.summon(type, x, y); }
    @Override public Barricade barricadeAhead(Rectangle hitbox, Vector2 direction) { return map.barricadeAhead(hitbox, direction); }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        view.update(width, height);
        lighting.resize(view.getWorldWidth(), view.getWorldHeight());
        player.getHitbox().getCenter(center);
        follow(center.x, center.y);
    }

    @Override
    public void dispose() {
        map.dispose();
        lighting.dispose();
    }
}
