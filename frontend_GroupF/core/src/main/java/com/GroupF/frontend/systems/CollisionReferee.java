package com.GroupF.frontend.systems;
//mediator
import com.GroupF.frontend.objects.player.Player;
import com.GroupF.frontend.objects.bullets.Bullet;
import com.GroupF.frontend.objects.drops.DropItem;
import com.GroupF.frontend.objects.drops.DropPool;
import com.GroupF.frontend.objects.weapons.Bomb;
import com.GroupF.frontend.objects.weapons.Weapon;
import com.GroupF.frontend.objects.weapons.strategies.MeleeSwingStrategy;
import com.GroupF.frontend.waves.WaveEnemy;
import com.badlogic.gdx.math.Rectangle;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Collections;

public class CollisionReferee {
    // a melee swing or a bomb only hits each enemy once
    private final Set<WaveEnemy> hitThisSwing = Collections.newSetFromMap(new IdentityHashMap<>());
    private final Set<Bomb> bombsDone = Collections.newSetFromMap(new IdentityHashMap<>());
    private final DropRoller drops = new DropRoller();

    private void kill(Player player, WaveEnemy enemy, DropPool dropPool) {
        player.addScore(enemy.getScoreValue());
        if (dropPool != null) {
            Rectangle box = enemy.getHitbox();
            drops.roll(dropPool, box.x + box.width / 2f, box.y + box.height / 2f);
        }
    }

    public void resolveCollisions(Player player, List<WaveEnemy> enemies, BulletManager bulletManager, DropPool dropPool) {
        if (player == null) return;

        if (dropPool != null) {
            // copy first, freeing a drop removes it from the list we'd be looping over (crashed when picking stuff up)
            for (DropItem drop : new java.util.ArrayList<>(dropPool.getActiveDrops())) {
                if (drop.isActive() && player.getHitbox().overlaps(drop.getHitbox())) {
                    player.collectDrop(drop);
                    dropPool.free(drop);
                }
            }
        }

        if (enemies == null) return;

        if (bulletManager != null) {
            for (Bullet bullet : bulletManager.getActiveBullets()) {
            if (!bullet.isActive()) continue;
                if (bullet.isPlayerBullet()) {
                    for (WaveEnemy enemy : enemies) {
                        if (!enemy.isAlive()) continue;
                        if (bullet.getHitbox().overlaps(enemy.getHitbox())) {
                            if (enemy.takeDamage(bullet.getDamage())) kill(player, enemy, dropPool);
                            bullet.onHitEnemy();
                            if (bullet.isDestroyed()) break;
                        }
                    }
                }else {
                    if (bullet.getHitbox().overlaps(player.getHitbox())) {
                        player.takeDamage(bullet.getDamage());
                        bullet.destroy();
                    }
                }
            }
        }

        Weapon equipped = player.getInventory().getEquippedWeapon();
        boolean swinging = equipped != null && equipped.getType() == Weapon.WeaponType.MELEE
            && equipped.getStrategy() instanceof MeleeSwingStrategy m && m.isSwinging();
        if (!swinging) hitThisSwing.clear();
        if (equipped != null && equipped.getType() == Weapon.WeaponType.MELEE) {
            if (equipped.getStrategy() instanceof MeleeSwingStrategy melee && melee.isSwinging()) {
                float px = player.getX() + player.getWidth() / 2f;
                float py = player.getY() + player.getHeight() / 2f;
                float range = equipped.getRange();

                for (WaveEnemy enemy : enemies) {
                    if (!enemy.isAlive()) continue;
                    Rectangle eb = enemy.getHitbox();
                    float ex = eb.x + eb.width / 2f;
                    float ey = eb.y + eb.height / 2f;
                    float dist = (float) Math.hypot(ex - px, ey - py);

                    if (dist <= range && hitThisSwing.add(enemy)) {
                        if (enemy.takeDamage(equipped.getDamage())) kill(player, enemy, dropPool);
                    }
                }
            }
        }

        bombsDone.retainAll(player.getActiveBombs());
        for (Bomb bomb : player.getActiveBombs()) {
            if (bomb.isExploded() && bombsDone.add(bomb)) {
                float bx = bomb.getX();
                float by = bomb.getY();
                float radius = bomb.getBlastRadius();

                for (WaveEnemy enemy : enemies) {
                    if (!enemy.isAlive()) continue;
                    Rectangle eb = enemy.getHitbox();
                    float ex = eb.x + eb.width / 2f;
                    float ey = eb.y + eb.height / 2f;
                    float dist = (float) Math.hypot(ex - bx, ey - by);

                    if (dist <= radius) {
                        if (enemy.takeDamage(bomb.getBlastDamage())) kill(player, enemy, dropPool);
                    }
                }
            }
        }
    }
}
