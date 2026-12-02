package com.GroupF.frontend.objects.drops;

import com.GroupF.frontend.objects.Collidable;
import com.GroupF.frontend.objects.GameObject;
import com.GroupF.frontend.objects.Player;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class DropItem extends GameObject {
    private DropType dropType;
    private int quantity;
    private float floatTimer = 0f;
    private float baseHeightOffset = 0f;

    public DropItem() {
        super(0, 0, 16, 16, 0, Color.WHITE);
        this.active = false;
    }

    public void init(float x, float y, DropType dropType, int quantity) {
        this.x = x;
        this.y = y;
        this.width = 16f;
        this.height = 16f;
        this.speed = 0f;
        this.dropType = dropType;
        this.quantity = quantity;
        this.active = true;
        this.stateTime = 0f;
        this.floatTimer = 0f;
        this.baseHeightOffset = 0f;

        // Visual distinction per drop type
        switch (dropType) {
            case METAL_PARTS:
                this.color = Color.GRAY;
                break;
            case CLOTH:
                this.color = Color.WHITE;
                break;
            case GUNPOWDER:
                this.color = Color.DARK_GRAY;
                break;
            case WOOD:
                this.color = Color.BROWN;
                break;
            case AMMO:
                this.color = Color.YELLOW;
                break;
            case HEALTH_ITEM:
                this.color = Color.GREEN;
                break;
            case ARMOR:
                this.color = Color.CYAN;
                break;
            default:
                this.color = Color.WHITE;
                break;
        }
    }

    @Override
    public void update(float delta) {
        super.update(delta);
        floatTimer += delta * 4f;
        baseHeightOffset = (float) Math.sin(floatTimer) * 3f;
    }

    @Override
    public void render(ShapeRenderer shapeRenderer) {
        if (shapeRenderer != null && color != null && active) {
            shapeRenderer.setColor(this.color);
            shapeRenderer.rect(this.x, this.y + baseHeightOffset, this.width, this.height);
        }
    }

    @Override
    public void onCollision(Collidable other) {
        if (other instanceof Player player) {
            player.collectDrop(this);
            destroy();
        }
    }

    public DropType getDropType() {
        return dropType;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
