package com.GroupF.frontend.objects.enemies;

import com.GroupF.frontend.objects.player.Player;
import com.GroupF.frontend.patterns.entityStrategy.ChaseMovement;
import com.GroupF.frontend.systems.AssetManager;
import com.GroupF.frontend.systems.BulletManager;
import com.badlogic.gdx.graphics.Color;

public class Mutated extends Enemy{
    private float attackCooldown=2.2f;
    private float attackTimer=0f;
    private float bulletSpeed=145f;

    public Mutated(float x, float y){
        super("Mutated", x, y, 16, 16, 100, 6, 55, 150, Color.LIME, new ChaseMovement());
    }

    public void shoot(Player player, BulletManager bulletManager, float delta){
        if (!isAlive()||player==null||bulletManager==null){
            return;
        }
        float originX=x+width/2f;
        float originY=y+height/2f;
        float targetX=player.getX()+player.getWidth()/2f;
        float targetY=player.getY()+player.getHeight()/2f;
        float dx=targetX-originX;
        float dy=targetY-originY;
        float distance=(float)Math.sqrt(dx*dx+dy*dy);
        if (distance==0){
            return;
        }
        float vx=(dx/distance)*bulletSpeed;
        float vy=(dy/distance)*bulletSpeed;
        if(attackTimer>0){
            attackTimer-=delta;
        }
        if(attackTimer<=0){
            bulletManager.spawnBullet(originX, originY, vx, vy, 6, false, false, 1, Color.LIME);
            AssetManager.getInstance().playSound("mutated_spit");
            attackTimer=attackCooldown;
        }
    }
}
