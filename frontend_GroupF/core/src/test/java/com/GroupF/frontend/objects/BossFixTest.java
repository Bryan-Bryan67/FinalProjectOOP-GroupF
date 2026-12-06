package com.GroupF.frontend.objects;

import com.GroupF.frontend.objects.player.Player;

import com.GroupF.frontend.map.Barricade;
import com.GroupF.frontend.map.GameMap;
import com.GroupF.frontend.objects.enemies.Guards;
import com.GroupF.frontend.objects.enemies.King;
import com.GroupF.frontend.waves.EnemyType;
import com.GroupF.frontend.world.PlayerActor;
import com.GroupF.frontend.world.World;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

// Guards and King used to never attack (checked the cooldown) and never summon (check was backwards)
class BossFixTest {
    @Test
    void guardsAndKingHitThePlayerWhenClose() {
        Player player = new Player(100f, 100f);
        Guards guards = new Guards(110f, 100f);
        King king = new King(90f, 100f);
        for (int i = 0; i < 120; i++) {
            guards.checkPlayerCollision(player, 1 / 60f);
            king.checkPlayerCollision(player, 1 / 60f);
        }
        assertTrue(player.getCurrentHp() < 100, "hp " + player.getCurrentHp());
    }

    @Test
    void guardsSummonSlashers() {
        List<EnemyType> summoned = new ArrayList<>();
        World world = new World() {
            @Override public PlayerActor getPlayer() { return null; }
            @Override public GameMap getMap() { return null; }
            @Override public void summon(EnemyType type, float x, float y) { summoned.add(type); }
            @Override public Barricade barricadeAhead(Rectangle hitbox, Vector2 direction) { return null; }
        };
        Guards guards = new Guards(0f, 0f);
        for (int i = 0; i < 60 * 7; i++) guards.summonSlasher(world, 1 / 60f);
        assertTrue(summoned.contains(EnemyType.SLASHER));
    }
}
