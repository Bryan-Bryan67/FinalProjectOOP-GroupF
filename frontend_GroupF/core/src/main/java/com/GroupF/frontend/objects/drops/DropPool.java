package com.GroupF.frontend.objects.drops;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

//Object Pool Pattern:

public class DropPool {
    private final Queue<DropItem> freePool = new LinkedList<>();
    private final List<DropItem> activeDrops = new ArrayList<>();

    public DropItem obtain(float x, float y, DropType type, int quantity) {
        DropItem drop;
        if (!freePool.isEmpty()) {
            drop = freePool.poll();
        } else {
            drop = new DropItem();
        }
        drop.init(x, y, type, quantity);
        activeDrops.add(drop);
        return drop;
    }

    public void free(DropItem drop) {
        if (drop == null) return;
        drop.destroy();
        activeDrops.remove(drop);
        freePool.offer(drop);
    }

    public void update(float delta) {
        Iterator<DropItem> it = activeDrops.iterator();
        while (it.hasNext()) {
            DropItem drop = it.next();
            if (drop.isDestroyed()) {
                it.remove();
                freePool.offer(drop);
            } else {
                drop.update(delta);
            }
        }
    }

    public void render(ShapeRenderer shapeRenderer) {
        for (DropItem drop : activeDrops) {
            if (drop.isActive()) {
                drop.render(shapeRenderer);
            }
        }
    }

    public List<DropItem> getActiveDrops() {
        return activeDrops;
    }

    public int getFreePoolSize() {
        return freePool.size();
    }

    public void clear() {
        for (DropItem drop : activeDrops) {
            drop.destroy();
            freePool.offer(drop);
        }
        activeDrops.clear();
    }
}
