package com.GroupF.frontend.objects.enemies;

import com.GroupF.frontend.objects.player.Player;
import com.GroupF.frontend.patterns.entityStrategy.ChaseMovement;
import com.GroupF.frontend.systems.AssetManager;
import com.GroupF.frontend.waves.EnemyType;
import com.GroupF.frontend.world.World;
import com.badlogic.gdx.graphics.Color;

public class Guards extends Enemy{
    float summonCooldown=6f;
    float summonTimer=6f;
    float attackTimer=0f;
    float attackCooldown=1f;
    public Guards(float x, float y){
        super("Guards", x, y, 16, 16, 600, 15, 55, 500, Color.BLACK, new ChaseMovement());
        this.armor=5;
        canSummon=true;
        attackRange=20f;
    }

    public void checkPlayerCollision(Player player, float delta){
        if(!isAlive()|| !collidable || player==null){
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
            AssetManager.getInstance().playSound("guard_attack");
            attackTimer=attackCooldown;
        }
    }
    public void summonSlasher(World world, float delta){
        if(!isAlive() || world==null || !canSummon){
            return;
        }
        summonTimer-=delta;
        if(summonTimer<=0){
            world.summon(EnemyType.SLASHER, x+width/2f, y+height/2f);
            summonTimer=summonCooldown;
        }
    }
    @Override
    public boolean takeDamage(int damage){
        int reducedDamage=Math.max(0, damage - (int)armor);
        return super.takeDamage(reducedDamage);
    }

}
