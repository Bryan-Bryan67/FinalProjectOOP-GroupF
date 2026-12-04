package com.GroupF.frontend.objects.enemies;

import com.GroupF.frontend.objects.Player;
import com.badlogic.gdx.graphics.Color;

public class Slasher extends Enemy{
    private float attackCooldown=1f;
    private float attackTimer=0f;

    public Slasher(float x, float y){
        super("Slasher", x, y, 16, 16, 100, 15, 100, 100, Color.RED, new ChaseMovement());
    }
    public void checkPlayerCollision(Player player, float delta){
        if(!isAlive() || !collidable || player==null){
            return;
        }

        if(attackTimer>0){
            attackTimer-=delta;
        }

        if(getCoreHitbox().overlaps(player.getCoreHitbox())&&attackTimer<=0){
            attack(player, damage);
            attackTimer=attackCooldown;
        }
    }
}
