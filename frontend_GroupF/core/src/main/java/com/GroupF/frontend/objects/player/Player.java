package com.GroupF.frontend.objects.player;

import com.GroupF.frontend.Assets;
import com.GroupF.frontend.commands.InputHandler;
import com.GroupF.frontend.hud.MaterialType;
import com.GroupF.frontend.hud.MaterialsCounter;
import com.GroupF.frontend.hud.PointsCounter;
import com.GroupF.frontend.map.GameMap;
import com.GroupF.frontend.objects.GameObject;
import com.GroupF.frontend.objects.drops.DropItem;
import com.GroupF.frontend.objects.drops.DropType;
import com.GroupF.frontend.objects.inventory.Inventory;
import com.GroupF.frontend.objects.player.PlayerStats;
import com.GroupF.frontend.objects.weapons.Bomb;
import com.GroupF.frontend.objects.weapons.Weapon;
import com.GroupF.frontend.observers.PlayerObserver;
import com.GroupF.frontend.states.NormalState;
import com.GroupF.frontend.states.PlayerState;
import com.GroupF.frontend.systems.AssetManager;
import com.GroupF.frontend.systems.BulletManager;
import com.GroupF.frontend.world.PlayerActor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.List;

public class Player extends GameObject implements PlayerActor {
    // Health & Armor Stats
    private int maxHp = 100;
    private int currentHp = 100;
    private int maxArmor = 100;
    private int currentArmor = 0;

    // Stamina System
    private float maxStamina = 100f;
    private float currentStamina = 100f;
    private float staminaDrainRate = 30f;    // per second while sprinting
    private float staminaRegenRate = 18f;    // per second while resting/walking

    // Movement & Speed
    private static final float BASE_WALK_SPEED = 180f;
    private static final float ARMOR_SPEED_PENALTY = 0.85f; // "Slows player down a little"

    // State Pattern
    private PlayerState currentState;

    public PlayerStats stats = new PlayerStats();
    // Inventory & Equipment
    private final Inventory inventory;

    // Score & Points
    private long score = 0;

    // Observers
    private final List<PlayerObserver> observers = new ArrayList<>();

    // Throwables active in the field
    private final List<Bomb> activeBombs = new ArrayList<>();

    private float facingAngle = 0f;
    private final Rectangle hitbox = new Rectangle(0, 0, 24, 24);
    private Assets assets;
    private TextureRegion[] directionalSprites;
    private TextureRegion shadowSprite;
    private PointsCounter pointsCounter;
    private MaterialsCounter materialsCounter;
    private BulletManager bulletManager;
    private InputHandler inputHandler;
    private float hurtTimer = 0f;

    public Player(float startX, float startY) {
        super(startX, startY, 24, 24, BASE_WALK_SPEED, Color.SKY);
        this.hitbox.set(startX, startY, 24, 24);
        this.inventory = new Inventory();
        this.currentState = new NormalState();
    }

    public Player(Assets assets, Vector2 spawn, PointsCounter pointsCounter,
                  MaterialsCounter materialsCounter, BulletManager bulletManager) {
        this(spawn.x - 12f, spawn.y - 12f);
        this.assets = assets;
        this.pointsCounter = pointsCounter;
        this.materialsCounter = materialsCounter;
        this.bulletManager = bulletManager;
        this.inputHandler = new InputHandler();
        if (assets != null) {
            this.directionalSprites = new TextureRegion[4];
            for (int i = 0; i < 4; i++) {
                this.directionalSprites[i] = new TextureRegion(assets.player, (4 + i) * 16, 2 * 16, 16, 16);
            }
            this.shadowSprite = assets.world.findRegion("shadow");
        }
    }

    public void addObserver(PlayerObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
            notifyAllObservers();
        }
    }

    public void removeObserver(PlayerObserver observer) {
        observers.remove(observer);
    }

    // --- Observer Notification Methods ---
    public void notifyHealth() {
        for (PlayerObserver o : observers) o.onHealthChanged(currentHp, maxHp);
    }

    public void notifyStamina() {
        for (PlayerObserver o : observers) o.onStaminaChanged(currentStamina, maxStamina);
    }

    public void notifyArmor() {
        for (PlayerObserver o : observers) o.onArmorChanged(currentArmor, maxArmor);
    }

    public void notifyAmmo() {
        Weapon eq = inventory.getEquippedWeapon();
        int cur = (eq != null) ? eq.getCurrentAmmo() : 0;
        int max = (eq != null) ? eq.getMaxAmmo() : 0;
        for (PlayerObserver o : observers) o.onAmmoChanged(cur, max, 0);
    }

    public void notifyWeaponEquipped() {
        for (PlayerObserver o : observers) {
            o.onWeaponEquipped(inventory.getEquippedWeapon(), inventory.getActiveSlot());
        }
        notifyAmmo();
    }

    public void notifyInventory() {
        for (PlayerObserver o : observers) o.onInventoryUpdated(inventory);
    }

    public void notifyAllObservers() {
        notifyHealth();
        notifyStamina();
        notifyArmor();
        notifyAmmo();
        notifyWeaponEquipped();
        notifyInventory();
    }

    public void move(float dx, float dy, boolean sprintRequested, float delta) {
        move(dx, dy, sprintRequested, delta, null);
    }

    public void move(float dx, float dy, boolean sprintRequested, float delta, GameMap map) {
        boolean isMoving = (dx != 0 || dy != 0);

        if (currentState != null) {
            currentState.update(this, delta, isMoving, sprintRequested);
        }

        if (isMoving) {
            float length = (float) Math.hypot(dx, dy);
            float normX = dx / length;
            float normY = dy / length;

            float speedMult = currentState.getSpeedMultiplier(this);
            if (currentArmor > 0) {
                speedMult *= ARMOR_SPEED_PENALTY;
            }

            float finalSpeed = this.speed * speedMult;
            float moveX = normX * finalSpeed * delta;
            float moveY = normY * finalSpeed * delta;

            if (map != null) {
                hitbox.set(this.x, this.y, this.width, this.height);
                map.move(hitbox, moveX, moveY);
                this.x = hitbox.x;
                this.y = hitbox.y;
            } else {
                this.x += moveX;
                this.y += moveY;
                hitbox.set(this.x, this.y, this.width, this.height);
            }

            this.facingAngle = (float) Math.toDegrees(Math.atan2(normY, normX));
        }
    }

    public void regenerateStamina(float delta) {
        if (currentStamina < maxStamina) {
            currentStamina = Math.min(maxStamina, currentStamina + staminaRegenRate * delta);
            notifyStamina();
        }
    }

    public void consumeStamina(float delta) {
        if (currentStamina > 0) {
            currentStamina = Math.max(0, currentStamina - staminaDrainRate * delta);
            notifyStamina();
        }
    }

    public void setState(PlayerState newState) {
        this.currentState = newState;
    }

    public PlayerState getState() {
        return currentState;
    }

    // --- Combat & Weapon Actions ---
    public void attack(float targetX, float targetY, BulletManager bulletManager) {
        Weapon weapon = inventory.getEquippedWeapon();
        if (weapon != null) {
            float originX = x + width / 2f;
            float originY = y + height / 2f;
            boolean fired = weapon.attack(originX, originY, targetX, targetY, bulletManager);
            if (fired) {
                playWeaponSound(weapon);
                notifyAmmo();
            }
        }
    }

    private void playWeaponSound(Weapon weapon) {
        String soundKey = switch (weapon.getName()) {
            case "Knife" -> "knife_swing";
            case "Baseball Bat" -> "bat_swing";
            case "Katana" -> "katana_swing";
            case "Pistol" -> "pistol_fire";
            case "AK-47" -> "ak_fire";
            case "Shotgun" -> "shotgun_fire";
            case "Sniper" -> "sniper_fire";
            default -> null;
        };
        if (soundKey != null) {
            AssetManager.getInstance().playSound(soundKey);
        }
    }

    public void equipSlot(int slotIndex) {
        inventory.equipSlot(slotIndex);
        notifyWeaponEquipped();
    }

    public boolean useHealItem() {
        // Q key: Useable item to instantly regenerate player's health
        if (currentHp < maxHp && inventory.useMedkit()) {
            this.currentHp = Math.min(maxHp, currentHp + 50);
            AssetManager.getInstance().playSound("medkit_use");
            notifyHealth();
            notifyInventory();
            return true;
        }
        return false;
    }

    public boolean equipArmorPlate() {
        if (currentArmor < maxArmor && inventory.useArmorPlate()) {
            this.currentArmor = Math.min(maxArmor, currentArmor + 50);
            AssetManager.getInstance().playSound("armor_recharge");
            notifyArmor();
            notifyInventory();
            return true;
        }
        return false;
    }

    public boolean throwBomb(float targetX, float targetY) {
        // G key: Throw throwables, deals explosive damage in an area
        if (inventory.useBomb()) {
            Bomb bomb = new Bomb(x + width / 2f, y + height / 2f, targetX, targetY);
            activeBombs.add(bomb);
            AssetManager.getInstance().playSound("bomb_sfx");
            notifyInventory();
            return true;
        }
        return false;
    }

    @Override
    public void takeDamage(float amount) {
        takeDamage(Math.round(amount));
    }

    public void takeDamage(int incomingDamage) {
        if (isDestroyed()) return;
        hurtTimer = 0.15f;

        int remainingDamage = incomingDamage;

        // Armor absorption
        if (currentArmor > 0) {
            if (currentArmor >= remainingDamage) {
                currentArmor -= remainingDamage;
                remainingDamage = 0;
            } else {
                remainingDamage -= currentArmor;
                currentArmor = 0;
            }
            notifyArmor();
        }

        // Remaining damage damages health
        if (remainingDamage > 0) {
            currentHp = Math.max(0, currentHp - remainingDamage);
            notifyHealth();
            if (currentHp == 0) {
                destroy();
            }
        }
    }

    // --- Drops System Collection ---
    public void collectDrop(DropItem drop) {
        if (drop == null || !drop.isActive()) return;

        DropType type = drop.getDropType();
        int amount = drop.getQuantity();

        switch (type) {
            case AMMO -> {
                // PDF: "upon an ammo drop is acquired, equipped weapon ammo count is increased"
                inventory.addAmmoToEquipped(amount);
                notifyAmmo();
            }
            case HEALTH_ITEM -> {
                inventory.addMaterial(type, amount);
                notifyInventory();
            }
            case ARMOR -> {
                // Instantly equip or store armor plate
                if (currentArmor < maxArmor) {
                    currentArmor = Math.min(maxArmor, currentArmor + 50);
                    notifyArmor();
                } else {
                    inventory.addMaterial(type, amount);
                    notifyInventory();
                }
            }
            default -> {
                inventory.addMaterial(type, amount);
                syncMaterialCounter(type, amount);
                notifyInventory();
            }
        }
    }

    private void syncMaterialCounter(DropType type, int amount) {
        if (materialsCounter == null) return;
        switch (type) {
            case METAL_PARTS -> materialsCounter.add(MaterialType.METAL, amount);
            case CLOTH -> materialsCounter.add(MaterialType.CLOTH, amount);
            case GUNPOWDER -> materialsCounter.add(MaterialType.GUNPOWDER, amount);
            case WOOD -> materialsCounter.add(MaterialType.WOOD, amount);
            default -> {}
        }
    }

    @Override
    public void update(float delta, GameMap map, Vector2 aim) {
        if (inputHandler == null) inputHandler = new InputHandler();
        if (aim != null) {
            float cx = x + width / 2f;
            float cy = y + height / 2f;
            this.facingAngle = (float) Math.toDegrees(Math.atan2(aim.y - cy, aim.x - cx));
            inputHandler.executeCommands(this, bulletManager, delta, aim.x, aim.y, map);
        }
        update(delta);
    }

    @Override
    public void update(float delta) {
        super.update(delta);
        if (hurtTimer > 0f) {
            hurtTimer = Math.max(0f, hurtTimer - delta);
        }

        Weapon equipped = inventory.getEquippedWeapon();
        if (equipped != null) {
            equipped.update(delta);
        }

        activeBombs.removeIf(b -> {
            b.update(delta);
            return b.isDestroyed();
        });
    }

    @Override
    public void draw(SpriteBatch batch) {
        if (batch == null || !active) return;
        if (assets != null && directionalSprites != null) {
            float cx = x + width / 2f;
            float cy = y + height / 2f;
            if (shadowSprite != null) {
                batch.draw(shadowSprite, cx - 14f, cy - 18f, 28f, 14f);
            }
            if (hurtTimer > 0f) {
                batch.setColor(1f, 0.1f, 0.1f, 0.8f);
                batch.draw(assets.light, cx - 30f, cy - 30f, 60f, 60f);
            }
            batch.setColor(Color.WHITE);
            TextureRegion sprite = weaponSprite();
            if (sprite == null) {
                sprite = directionalSprites[facingIndex()];
            }
            batch.draw(sprite, cx - 16f, cy - 16f, 32f, 32f);
        } else {
            super.render(batch);
        }
    }

    private TextureRegion weaponSprite() {
        Weapon equipped = inventory.getEquippedWeapon();
        String prefix;
        if (equipped == null) {
            prefix = "PlayerUnarmed";
        } else {
            prefix = switch (equipped.getName()) {
                case "Knife" -> "PlayerKnife";
                case "Baseball Bat" -> "PlayerBat";
                case "Katana" -> "PlayerKatana";
                case "Pistol" -> "PlayerPistol";
                case "AK-47" -> "PlayerAK47";
                case "Shotgun" -> "PlayerShotgun";
                case "Sniper" -> "PlayerSniper";
                default -> "PlayerUnarmed";
            };
        }
        String dir = switch (facingIndex()) {
            case 0 -> "F";
            case 1 -> "R";
            case 2 -> "B";
            default -> "L";
        };
        return AssetManager.getInstance().getRegion(prefix + dir);
    }

    private int facingIndex() {
        float rad = (float) Math.toRadians(facingAngle);
        float fx = (float) Math.cos(rad);
        float fy = (float) Math.sin(rad);
        if (Math.abs(fx) > Math.abs(fy)) return fx > 0f ? 1 : 3;
        return fy > 0f ? 0 : 2;
    }

    @Override
    public Rectangle getHitbox() {
        hitbox.set(x, y, width, height);
        return hitbox;
    }

    @Override
    public boolean isAlive() {
        return !isDestroyed() && currentHp > 0;
    }

    @Override
    public void render(ShapeRenderer shapeRenderer) {
        if (shapeRenderer != null && active) {
            // Draw player body
            shapeRenderer.setColor(this.color);
            shapeRenderer.rect(x, y, width, height);

            // Draw armor aura if active
            if (currentArmor > 0) {
                shapeRenderer.setColor(Color.CYAN);
                shapeRenderer.circle(x + width / 2f, y + height / 2f, width / 2f + 4f);
            }

            // Draw active bombs
            for (Bomb b : activeBombs) {
                b.render(shapeRenderer);
            }
        }
    }

    // Getters and Setters
    public int getCurrentHp() { return currentHp; }
    public void setCurrentHp(int currentHp) { this.currentHp = currentHp; notifyHealth(); }
    public int getMaxHp() { return maxHp; }

    public int getCurrentArmor() { return currentArmor; }
    public void setCurrentArmor(int currentArmor) { this.currentArmor = currentArmor; notifyArmor(); }
    public int getMaxArmor() { return maxArmor; }

    public float getStamina() { return currentStamina; }
    public void setStamina(float stamina) { this.currentStamina = stamina; notifyStamina(); }
    public float getMaxStamina() { return maxStamina; }

    public Inventory getInventory() { return inventory; }
    public List<Bomb> getActiveBombs() { return activeBombs; }

    public long getScore() { return score; }
    public void addScore(long points) {
        this.score += points;
        if (pointsCounter != null) {
            pointsCounter.add((int) points);
        }
    }

    public void setPointsCounter(PointsCounter pointsCounter) { this.pointsCounter = pointsCounter; }
    public void setMaterialsCounter(MaterialsCounter materialsCounter) { this.materialsCounter = materialsCounter; }
    public void setBulletManager(BulletManager bulletManager) { this.bulletManager = bulletManager; }

    public float getFacingAngle() { return facingAngle; }
    public void setFacingAngle(float facingAngle) { this.facingAngle = facingAngle; }
}
