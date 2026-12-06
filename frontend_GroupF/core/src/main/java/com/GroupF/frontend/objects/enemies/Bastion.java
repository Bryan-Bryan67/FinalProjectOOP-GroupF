package com.GroupF.frontend.objects.enemies;

import com.GroupF.frontend.objects.Player;
import com.GroupF.frontend.patterns.entityStrategy.ChaseMovement;
import com.badlogic.gdx.graphics.Color;

public class Bastion extends Enemy{
    private float attackCooldown=1f;
    private float attackTimer=0f;
    public Bastion(float x, float y){
        super("Bastion", x, y, 16, 16, 200, 15, 70, 150, Color.GRAY, new ChaseMovement());
        this.armor=5;
        attackRange=16f;
    }
    public void checkPlayerCollision(Player player, float delta){
        if(!isAlive() || !collidable){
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
            attackTimer=attackCooldown;
        }
    }
    @Override
    public boolean takeDamage(int damage){
        int reducedDamage=Math.max(0, damage - (int)armor);
        return super.takeDamage(reducedDamage);
    }
}
