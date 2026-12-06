package com.GroupF.frontend.objects.enemies;

import com.GroupF.frontend.objects.player.Player;
import com.GroupF.frontend.patterns.entityStrategy.ChaseMovement;
import com.GroupF.frontend.systems.AssetManager;
import com.badlogic.gdx.graphics.Color;

public class Slasher extends Enemy{
    private float attackCooldown=1f;
    private float attackTimer=0f;

    public Slasher(float x, float y){
        super("Slasher", x, y, 16, 16, 100, 5, 75, 100, Color.RED, new ChaseMovement());
        attackRange=16f;
    }

    public void checkPlayerCollision(Player player, float delta){
        if(!isAlive() || !collidable || player==null){
            return;
        }

        if(attackTimer>0){
            attackTimer-=delta;
        }
        float originX=x+width/2f;
        float originY=y+height/2f;
        float targetX=player.getX()+player.getWidth()/2f;
        float targetY=player.getY()+player.getHeight()/2f;
        float dx=targetX-originX;
        float dy=targetY-originY;
        float distance=(float)Math.sqrt(dx*dx+dy*dy);
        if(distance<=attackRange&&attackTimer<=0){
            attack(player, damage);
            AssetManager.getInstance().playSound("slasher_hit");
            attackTimer=attackCooldown;
        }
    }
}
