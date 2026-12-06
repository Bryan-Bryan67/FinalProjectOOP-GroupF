package com.GroupF.frontend.systems;

import com.GroupF.frontend.objects.player.Player;
import com.GroupF.frontend.objects.enemies.Slasher;
import com.GroupF.frontend.waves.Difficulty;
import com.GroupF.frontend.waves.EnemyAdapter;
import com.GroupF.frontend.waves.WaveEnemy;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;

// the knife has to keep hurting a zombie swing after swing, not just once
class MeleeDamageTest {
    @Test
    void knifeKillsASlasherAfterEnoughSwings() {
        Player player = new Player(100f, 100f);
        BulletManager bullets = new BulletManager();
        Slasher slasher = new Slasher(130f, 100f);
        EnemyAdapter enemy = new EnemyAdapter(slasher, Difficulty.forWave(1), bullets, 32f, null, null);
        CollisionReferee referee = new CollisionReferee();
        List<WaveEnemy> enemies = List.of(enemy);
        for (int swing = 0; swing < 10 && enemy.isAlive(); swing++) {
            player.attack(140f, 108f, bullets);
            for (int frame = 0; frame < 30; frame++) {
                referee.resolveCollisions(player, enemies, bullets, null);
                player.update(1 / 60f);
            }
        }
        assertFalse(enemy.isAlive(), "slasher still has " + slasher.getHp() + " hp after 10 knife swings");
    }
}
