package com.GroupF.frontend.map;

import com.GroupF.frontend.objects.player.Player;
import com.GroupF.frontend.objects.enemies.Slasher;
import com.GroupF.frontend.systems.BulletManager;
import com.GroupF.frontend.systems.CollisionReferee;
import com.GroupF.frontend.waves.Difficulty;
import com.GroupF.frontend.waves.EnemyAdapter;
import com.GroupF.frontend.waves.WaveEnemy;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertTrue;

// rough timings for the per frame logic on a map the size of the real one (56x150) with a full wave.
// budgets are loose, a frame at 60fps is 16.6ms, these should be a tiny part of it
class BenchmarkTest {
    private static class BigGrid implements TileGrid {
        final boolean[][] wall = new boolean[56][150];
        BigGrid() {
            Random r = new Random(3);
            // blocks of buildings like the real map, with a road down the middle
            for (int x = 0; x < 56; x++) for (int y = 0; y < 150; y++) {
                boolean road = x >= 22 && x <= 37;
                wall[x][y] = !road && (x % 12 < 9) && (y % 8 < 6) && r.nextFloat() < 0.9f;
            }
        }
        @Override public int getColumns() { return 56; }
        @Override public int getRows() { return 150; }
        @Override public float getTileSize() { return 32f; }
        @Override public boolean isSolidTile(int x, int y) { return x < 0 || y < 0 || x >= 56 || y >= 150 || wall[x][y]; }
        @Override public int pathCost(int x, int y) { return isSolidTile(x, y) ? -1 : 1; }
        @Override public int tileAt(float world) { return (int) Math.floor(world / 32f); }
    }

    private static double ms(long nanos, int runs) {
        return nanos / 1e6 / runs;
    }

    @Test
    void perFrameLogicIsCheap() {
        BigGrid grid = new BigGrid();
        FlowField field = new FlowField(grid);
        Rectangle player = new Rectangle(30 * 32f, 75 * 32f, 24f, 24f);
        // warm up the jit
        for (int i = 0; i < 50; i++) { player.x = (30 + i % 4) * 32f; field.update(player); }

        int runs = 300;
        long t = System.nanoTime();
        for (int i = 0; i < runs; i++) { player.x = (24 + i % 10) * 32f; player.y = (20 + i % 100) * 32f; field.update(player); }
        double rebuild = ms(System.nanoTime() - t, runs);

        List<Rectangle> zombies = new ArrayList<>();
        Random r = new Random(1);
        for (int i = 0; i < 25; i++) zombies.add(new Rectangle((22 + r.nextInt(15)) * 32f, (10 + r.nextInt(130)) * 32f, 16f, 16f));
        Vector2 dir = new Vector2();
        t = System.nanoTime();
        for (int i = 0; i < runs; i++) for (Rectangle z : zombies) field.direction(z, dir);
        double steer = ms(System.nanoTime() - t, runs);

        BulletManager bullets = new BulletManager();
        CollisionReferee referee = new CollisionReferee();
        Player p = new Player(500f, 500f);
        List<WaveEnemy> enemies = new ArrayList<>();
        for (Rectangle z : zombies) enemies.add(new EnemyAdapter(new Slasher(z.x, z.y), Difficulty.forWave(9), bullets, 32f, null, null));
        for (int i = 0; i < 300; i++) bullets.spawnBullet(r.nextFloat() * 1800f, r.nextFloat() * 4800f, 1f, 0f, 1, true, false, 1, Color.WHITE);
        for (int i = 0; i < 30; i++) referee.resolveCollisions(p, enemies, bullets, null);
        t = System.nanoTime();
        for (int i = 0; i < runs; i++) referee.resolveCollisions(p, enemies, bullets, null);
        double collide = ms(System.nanoTime() - t, runs);

        System.out.printf("BENCH flowfield rebuild (56x150): %.3f ms%n", rebuild);
        System.out.printf("BENCH steering 25 zombies: %.4f ms%n", steer);
        System.out.printf("BENCH collisions 25 zombies x %d bullets: %.3f ms%n", bullets.getActiveBullets().size(), collide);
        assertTrue(rebuild < 4.0, "pathfinding rebuild too slow: " + rebuild + " ms");
        assertTrue(steer < 1.0, "steering too slow: " + steer + " ms");
        assertTrue(collide < 4.0, "collisions too slow: " + collide + " ms");
    }
}
