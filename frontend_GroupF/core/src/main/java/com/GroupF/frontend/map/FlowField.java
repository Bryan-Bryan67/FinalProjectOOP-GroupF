package com.GroupF.frontend.map;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.Arrays;

/**
 * Breadth-first distances from the player's tile to every walkable tile. It is rebuilt only when the
 * player enters a new tile, so any number of zombies can share one search.
 */
class FlowField {
    private static final int[][] NEIGHBOURS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    private static final int UNREACHABLE = Integer.MAX_VALUE;

    private final GameMap map;
    private final int[] distance;
    private final int[] queue;
    private final Vector2 target = new Vector2();
    private int targetX = -1;
    private int targetY = -1;

    FlowField(GameMap map) {
        this.map = map;
        distance = new int[map.getColumns() * map.getRows()];
        queue = new int[distance.length];
    }

    void update(Rectangle player) {
        player.getCenter(target);
        int x = map.tileAt(target.x);
        int y = map.tileAt(target.y);
        if (x == targetX && y == targetY) return;
        targetX = x;
        targetY = y;
        rebuild();
    }

    private void rebuild() {
        Arrays.fill(distance, UNREACHABLE);
        int head = 0;
        int tail = 0;
        int start = index(targetX, targetY);
        distance[start] = 0;
        queue[tail++] = start;
        while (head < tail) {
            int current = queue[head++];
            int cx = current % map.getColumns();
            int cy = current / map.getColumns();
            for (int[] n : NEIGHBOURS) {
                int nx = cx + n[0];
                int ny = cy + n[1];
                if (map.isSolidTile(nx, ny) || distance[index(nx, ny)] != UNREACHABLE) continue;
                distance[index(nx, ny)] = distance[current] + 1;
                queue[tail++] = index(nx, ny);
            }
        }
    }

    Vector2 direction(Rectangle hitbox, Vector2 out) {
        hitbox.getCenter(out);
        float cx = out.x;
        float cy = out.y;
        int x = map.tileAt(cx);
        int y = map.tileAt(cy);
        // Touching tiles walk straight at the player; further away follow the field.
        float goalX = target.x;
        float goalY = target.y;
        if (Math.abs(x - targetX) + Math.abs(y - targetY) > 1) {
            int best = map.isSolidTile(x, y) ? UNREACHABLE : distance[index(x, y)];
            for (int[] n : NEIGHBOURS) {
                int nx = x + n[0];
                int ny = y + n[1];
                if (map.isSolidTile(nx, ny) || distance[index(nx, ny)] >= best) continue;
                best = distance[index(nx, ny)];
                goalX = (nx + 0.5f) * map.getTileSize();
                goalY = (ny + 0.5f) * map.getTileSize();
            }
        }
        return out.set(goalX - cx, goalY - cy).nor();
    }

    private int index(int x, int y) {
        return y * map.getColumns() + x;
    }
}
