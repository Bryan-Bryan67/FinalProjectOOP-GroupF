package com.GroupF.frontend.map;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.Arrays;
import java.util.PriorityQueue;

// shortest path from the player tile to every tile, so zombies can walk around buildings
// tiles have costs now (barricades), so its dijkstra instead of a plain BFS
// only redone when the player moves to another tile or a barricade changes
class FlowField {
    private static final int[][] NEIGHBOURS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    private static final int UNREACHABLE = Integer.MAX_VALUE;

    private final TileGrid map;
    private final int[] distance;
    private final PriorityQueue<long[]> queue = new PriorityQueue<>((a, b) -> Long.compare(a[0], b[0]));
    private final Vector2 target = new Vector2();
    private int targetX = -1;
    private int targetY = -1;
    private boolean dirty;

    FlowField(TileGrid map) {
        this.map = map;
        distance = new int[map.getColumns() * map.getRows()];
    }

    // call when a barricade breaks or gets rebuilt
    void invalidate() {
        dirty = true;
    }

    void update(Rectangle player) {
        player.getCenter(target);
        int x = map.tileAt(target.x);
        int y = map.tileAt(target.y);
        if (x == targetX && y == targetY && !dirty) return;
        targetX = x;
        targetY = y;
        dirty = false;
        rebuild();
    }

    private void rebuild() {
        Arrays.fill(distance, UNREACHABLE);
        queue.clear();
        if (targetX < 0 || targetY < 0 || targetX >= map.getColumns() || targetY >= map.getRows()) return;
        int start = index(targetX, targetY);
        distance[start] = 0;
        queue.add(new long[]{0, start});
        while (!queue.isEmpty()) {
            long[] next = queue.poll();
            int current = (int) next[1];
            if (next[0] > distance[current]) continue;
            int cx = current % map.getColumns();
            int cy = current / map.getColumns();
            for (int[] n : NEIGHBOURS) {
                int nx = cx + n[0];
                int ny = cy + n[1];
                int cost = map.pathCost(nx, ny);
                if (cost < 0) continue;
                int through = distance[current] + cost;
                if (through >= distance[index(nx, ny)]) continue;
                distance[index(nx, ny)] = through;
                queue.add(new long[]{through, index(nx, ny)});
            }
        }
    }

    Vector2 direction(Rectangle hitbox, Vector2 out) {
        hitbox.getCenter(out);
        float cx = out.x;
        float cy = out.y;
        int x = map.tileAt(cx);
        int y = map.tileAt(cy);
        // close enough, js walk straight to the player
        float goalX = target.x;
        float goalY = target.y;
        if (Math.abs(x - targetX) + Math.abs(y - targetY) > 1) {
            int best = map.pathCost(x, y) < 0 ? UNREACHABLE : distance[index(x, y)];
            for (int[] n : NEIGHBOURS) {
                int nx = x + n[0];
                int ny = y + n[1];
                if (map.pathCost(nx, ny) < 0 || distance[index(nx, ny)] >= best) continue;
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
