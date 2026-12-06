package com.GroupF.frontend.objects.enemies;

import com.GroupF.frontend.objects.GameObject;
import com.GroupF.frontend.objects.player.Player;
import com.GroupF.frontend.objects.drops.DropType;
import com.GroupF.frontend.patterns.entityStrategy.EntityMovementPattern;
import com.GroupF.frontend.systems.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;

public abstract class Enemy extends GameObject {
    protected String name;
    protected float hp;
    protected float maxHp;
    protected int damage;
    protected DropType itemDrop = null;
    protected boolean damageable = true;
    protected boolean collidable = true;
    protected float attackRange;
    protected boolean canSummon = false;
    protected float armor;
    protected float shotHitboxWidth = 0f;
    protected float shotHitboxHeight = 0f;
    protected long scoreValue;
    protected EntityMovementPattern movementStrategy;

    public Enemy(String name, float x, float y, float width, float height, float hp, int damage, float speed, long scoreValue, Color color, EntityMovementPattern movementStrategy) {
        super(x, y, width, height, speed, color);
        this.name = name;
        this.hp = hp;
        this.maxHp= hp;
        this.scoreValue=scoreValue;
        this.damage=damage;
        this.movementStrategy=movementStrategy;
    }

    public void move(Player player, float delta){
        if (movementStrategy!=null && isAlive()){
            movementStrategy.move(this, player, delta);
        }
    }
    public boolean takeDamage(int damage) {
        boolean wasAlive = isAlive();
        if (!damageable || !isAlive() || damage<=0) {
            return false;
        }
        this.hp -= damage;
        if (this.hp < 0) {
            this.hp = 0;
        }
        System.out.println(name + " took " + damage + " damage! HP: " + this.hp + "/" + this.maxHp);
        if (wasAlive && this.hp == 0) {
            death();
            return true;
        }
        return false;
    }

    protected void death(){
        System.out.println(name + " has been defeated");
        String deathSound = switch (name) {
            case "Bastion" -> "bastion_death";
            case "Guards" -> "guard_death";
            case "King" -> "king_death";
            case "Slasher", "Mutated" -> "slasher_mutated_death";
            default -> "slasher_mutated_death";
        };
        AssetManager.getInstance().playSound(deathSound);
        destroy();
    }
    public void attack(Player player, int damage) {
        if (isAlive()) {
            System.out.println(name + " attacks Player!");
            player.takeDamage(damage);
        }
    }

    public boolean isAlive() {
        return this.hp > 0;
    }

    //GetterNSetter
    public String getName(){
        return name;
    }
    public void setName(String name){
        this.name=name;
    }
    public float getMaxHp(){
        return maxHp;
    }
    public void setHp(float hp) {
        this.hp = Math.max(0, Math.min(hp, maxHp));
    }
    public long getScoreValue(){
        return scoreValue;
    }
    public void setScoreValue(long scoreValue){
        this.scoreValue=scoreValue;
    }
    public float getHp() {
        return hp;
    }
    public DropType getItemDrop() { return itemDrop; }
    public void setItemDrop(DropType itemDrop) { this.itemDrop = itemDrop; }
    public boolean isDamageable() { return damageable; }
    public void setDamageable(boolean damageable) { this.damageable = damageable; }
    public boolean isCollidable() { return collidable; }
    public void setCollidable(boolean collidable) { this.collidable = collidable; }
    public Rectangle getShotHitbox() {
        if (shotHitboxWidth <= 0f || shotHitboxHeight <= 0f) {
            return getCoreHitbox();
        }
        return new Rectangle(x + (width - shotHitboxWidth) / 2f, y + (height - shotHitboxHeight) / 2f,
            shotHitboxWidth, shotHitboxHeight);
    }
    public void setShotHitboxSize(float width, float height) {
        this.shotHitboxWidth = width;
        this.shotHitboxHeight = height;
    }
}
