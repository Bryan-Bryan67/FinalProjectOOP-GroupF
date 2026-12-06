package com.GroupF.frontend.systems;
//mediator
import com.GroupF.frontend.objects.Player;
import com.GroupF.frontend.objects.bullets.Bullet;
import com.GroupF.frontend.objects.drops.DropItem;
import com.GroupF.frontend.objects.drops.DropPool;
import com.GroupF.frontend.objects.weapons.Bomb;
import com.GroupF.frontend.objects.weapons.Weapon;
import com.GroupF.frontend.objects.weapons.strategies.MeleeSwingStrategy;
import com.GroupF.frontend.waves.WaveEnemy;
import com.badlogic.gdx.math.Rectangle;

import java.util.List;

public class CollisionReferee {

    public void resolveCollisions(Player player, List<WaveEnemy> enemies, BulletManager bulletManager, DropPool dropPool) {
        if (player == null) return;

        if (dropPool != null) {
            for (DropItem drop : dropPool.getActiveDrops()) {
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

                    if (dist <= range) {
                        // Hit registered within melee range
                    }
                }
            }
        }

        for (Bomb bomb : player.getActiveBombs()) {
            if (bomb.isActive() && bomb.isExploded()) {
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
                        // Hit registered within bomb blast radius
                    }
                }
            }
        }
    }
}
