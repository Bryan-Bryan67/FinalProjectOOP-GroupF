package com.GroupF.frontend.patterns.entityStrategy;

import com.GroupF.frontend.objects.GameObject;
import com.GroupF.frontend.objects.player.Player;

public class ChaseMovement implements EntityMovementPattern{
    @Override
    public void move(GameObject entity, Player player, float delta) {
        if(entity==null||player==null){
            return;
        }
        float originX=entity.getX()+entity.getWidth()/2f;
        float originY=entity.getY()+entity.getHeight()/2f;
        float targetX=player.getX()+player.getWidth()/2f;
        float targetY=player.getY()+player.getHeight()/2f;
        float dx=targetX-originX;
        float dy=targetY-originY;
        float distance=(float)Math.sqrt(dx*dx+dy*dy);
        if(distance==0){
            return;
        }
        float directionX=dx/distance;
        float directionY=dy/distance;
        entity.setX(entity.getX()+directionX* entity.getSpeed()*delta);
        entity.setY(entity.getY()+directionY* entity.getSpeed()*delta);
    }
}
