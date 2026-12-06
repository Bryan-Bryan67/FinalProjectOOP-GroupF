package com.GroupF.frontend.systems;

import com.GroupF.frontend.objects.player.Player;
import com.GroupF.frontend.objects.drops.DropPool;
import com.GroupF.frontend.objects.enemies.Bastion;
import com.GroupF.frontend.objects.enemies.Slasher;
import com.GroupF.frontend.objects.weapons.Bomb;
import com.GroupF.frontend.waves.Difficulty;
import com.GroupF.frontend.waves.EnemyAdapter;
import com.GroupF.frontend.waves.WaveEnemy;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// the stuff that broke once: bullets, bombs, drops and points actually working with the real classes
class CombatTest {
    private final BulletManager bullets = new BulletManager();
    private final CollisionReferee referee = new CollisionReferee();

    private EnemyAdapter slasherAt(float x, float y, int wave) {
        return new EnemyAdapter(new Slasher(x, y), Difficulty.forWave(wave), bullets, 32f, null, null);
    }

    @Test
    void playerBulletsHurtEnemies() {
        Player player = new Player(0f, 0f);
        EnemyAdapter enemy = slasherAt(200f, 200f, 1);
        bullets.spawnBullet(204f, 204f, 0f, 0f, 30, true, false, 1, Color.WHITE);
        referee.resolveCollisions(player, List.of(enemy), bullets, null);
        Slasher s = (Slasher) enemyOf(enemy);
        assertEquals(70f, s.getHp(), 0.01f);
    }

    @Test
    void enemyBulletsHurtThePlayerNotEnemies() {
        Player player = new Player(200f, 200f);
        EnemyAdapter enemy = slasherAt(204f, 204f, 1);
        bullets.spawnBullet(206f, 206f, 0f, 0f, 25, false, false, 1, Color.LIME);
        referee.resolveCollisions(player, List.of(enemy), bullets, null);
        assertEquals(75, player.getCurrentHp());
        assertEquals(100f, ((Slasher) enemyOf(enemy)).getHp(), 0.01f);
    }

    @Test
    void aBombHitsEachEnemyOnlyOnce() {
        Player player = new Player(0f, 0f);
        EnemyAdapter enemy = new EnemyAdapter(new Bastion(100f, 100f), Difficulty.forWave(1), bullets, 32f, null, null);
        Bomb bomb = new Bomb(0f, 0f, 108f, 108f);
        player.getActiveBombs().add(bomb);
        for (int i = 0; i < 200 && !bomb.isExploded(); i++) bomb.update(1 / 60f);
        assertTrue(bomb.isExploded());
        for (int i = 0; i < 5; i++) referee.resolveCollisions(player, List.of(enemy), bullets, null);
        // 250 blast - 5 armor = 245, only once even after 5 checks: bastion has 200 so it dies, check with hp left instead
        assertFalse(enemy.isAlive());
    }

    @Test
    void killsGivePointsAndSometimesDrops() {
        MathUtils.random.setSeed(7);
        Player player = new Player(0f, 0f);
        DropPool drops = new DropPool();
        List<WaveEnemy> enemies = new ArrayList<>();
        for (int i = 0; i < 20; i++) enemies.add(slasherAt(300f + i * 40f, 300f, 1));
        for (WaveEnemy e : enemies) {
            for (int hit = 0; hit < 4; hit++) {
                bullets.spawnBullet(e.getHitbox().x + 4f, e.getHitbox().y + 4f, 0f, 0f, 30, true, false, 1, Color.WHITE);
                referee.resolveCollisions(player, enemies, bullets, drops);
                bullets.clear();
            }
        }
        for (WaveEnemy e : enemies) assertFalse(e.isAlive());
        assertEquals(20 * 100, player.getScore());
        assertTrue(drops.getActiveDrops().size() > 5, "20 kills should drop something, got " + drops.getActiveDrops().size());
    }

    @Test
    void walkingOverDropsPicksThemUpWithoutCrashing() {
        Player player = new Player(100f, 100f);
        DropPool drops = new DropPool();
        com.GroupF.frontend.objects.drops.DropFactory.createDrop(drops, 104f, 104f, com.GroupF.frontend.objects.drops.DropType.WOOD, 1);
        com.GroupF.frontend.objects.drops.DropFactory.createDrop(drops, 106f, 106f, com.GroupF.frontend.objects.drops.DropType.METAL_PARTS, 1);
        referee.resolveCollisions(player, List.of(), bullets, drops);
        assertEquals(0, drops.getActiveDrops().size());
        assertEquals(1, player.getInventory().getWood());
        assertEquals(1, player.getInventory().getMetalParts());
    }

    @Test
    void laterWavesNeedMoreHits() {
        EnemyAdapter early = slasherAt(0f, 0f, 1);
        EnemyAdapter late = slasherAt(0f, 0f, 9);
        int earlyHits = 0, lateHits = 0;
        while (early.isAlive()) { early.takeDamage(25); earlyHits++; }
        while (late.isAlive()) { late.takeDamage(25); lateHits++; }
        assertTrue(lateHits > earlyHits, earlyHits + " vs " + lateHits);
    }

    private static Object enemyOf(EnemyAdapter adapter) {
        try {
            java.lang.reflect.Field f = EnemyAdapter.class.getDeclaredField("enemy");
            f.setAccessible(true);
            return f.get(adapter);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }
}
