package com.GroupF.frontend.objects.enemies;


import com.GroupF.frontend.objects.GameObject;
import com.GroupF.frontend.objects.Player;
import com.GroupF.frontend.objects.drops.DropType;
import com.GroupF.frontend.systems.AssetManager;
import com.badlogic.gdx.math.Rectangle;

public class Enemy extends GameObject {
    public String name;
    public int hp;
    public int maxHp;
    protected DropType itemDrop = null;
    protected boolean damageable = true;
    protected boolean collidable = true;
    protected boolean rangedAttack = false;
    protected boolean canSummon = false;
    protected float shotHitboxWidth = 0f;
    protected float shotHitboxHeight = 0f;
    protected long scoreValue;

    public Enemy(String name, int hp) {
        super();
        this.name = name;
        this.hp = hp;
        this.maxHp= hp;
        this.scoreValue=100;
    }

    public Enemy(float x, float y, float width, float height, String name, int hp, long scoreValue, EntityMovementPattern movementPattern) {
        super(x, y, width, height,);
        this.name = name;
        this.hp = hp;
        this.maxHp= hp;
        this.scoreValue=0;
    }

    public Enemy(float x, float y, float width, float height, String name, int hp, long scoreValue, ShootingPattern shootingPattern, EntityMovementPattern movementPattern) {
        super(x, y, width, height, 0, shootingPattern, movementPattern);
        this.name = name;
        this.hp = hp;
        this.maxHp = hp;
        this.scoreValue = scoreValue;
    }

    public boolean takeDamage(int damage) {
        boolean wasAlive = isAlive();
        this.hp -= damage;
        if (!damageable) {
            return false;
        }
        if (this.hp < 0) {
            this.hp = 0;
        }
        System.out.println(name + " took " + damage + " damage! HP: " + this.hp + "/" + this.maxHp);
        if (wasAlive && this.hp == 0) {
            System.out.println(name + " was defeated!");
            AssetManager.getInstance().playSound("enemy_death");
            destroy();
            return true;
        }
        return false;
    }

    public void attack(Player player, int damage) {
        // 1. Display information that the Enemy is attacking the Player, in the format: [EnemyName] unleashes bullet barrage on [PlayerName]!
        System.out.println(name + " unleashes bullet barrage on " + player.name + "!");
        // 2. Call the Player's takeDamage() method using the given damage.
        player.takeDamage(damage);
    }

    public boolean isAlive() {
        return this.hp > 0;
    }

    //GetterNSetter
    public String getName(){
        return name;
    }
    public void setName(){
        this.name=name;
    }
    public int getMaxHp(){
        return maxHp;
    }
    public void setHp(int hp) {
        this.hp = Math.max(0, hp);
    }
    public long getScoreValue(){
        return scoreValue;
    }
    public void setScoreValue(){
        this.scoreValue=scoreValue;
    }
    public int getHp() {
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
