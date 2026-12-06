package com.GroupF.frontend.objects.player;

import com.GroupF.frontend.observers.PlayerObserver;
import com.GroupF.frontend.objects.inventory.Inventory;
import java.util.ArrayList;
import java.util.List;

public class PlayerStats {
    private int maxHealth = 100;
    private int health = 100;

    private float maxStamina = 100f;
    private float stamina = 100f;

    private int maxArmor = 100;
    private int armor = 0;


    private final List<PlayerObserver> observers = new ArrayList<>();

    public void addObserver(PlayerObserver o) { observers.add(o); }
    public void removeObserver(PlayerObserver o) { observers.remove(o); }

    private void notifyObservers() {
        for (PlayerObserver o : observers) {
            o.onHealthChanged(health, maxHealth);
            o.onStaminaChanged(stamina, maxStamina);
            o.onArmorChanged(armor, maxArmor);

        }
    }

    // Terima Damage
    public void takeDamage(int amount) {
        int remainingDamage = amount;

        if (armor > 0) {
            int absorbed = Math.min(armor, (int)(remainingDamage * 0.7f)); // Armor nyerap 70%
            armor -= absorbed;
            remainingDamage -= absorbed;
        }

        health = Math.max(0, health - remainingDamage);
        notifyObservers(); // Panggil UI buat update
    }

    public void heal(int amount) {
        health = Math.min(maxHealth, health + amount);
        notifyObservers();
    }

    public void addArmor(int amount) {
        armor = Math.min(maxArmor, armor + amount);
        notifyObservers();
    }

    // Terpakai saat sprint
    public void drainStamina(float amount) {
        stamina = Math.max(0, stamina - amount);
        notifyObservers();
    }

    // Regen otomatis
    public void regenStamina(float amount) {
        stamina = Math.min(maxStamina, stamina + amount);
        notifyObservers();
    }

    public boolean isDead() {
        return health <= 0;
    }

    // --- GETTER ---
    public int getHealth() { return health; }
    public int getMaxHealth() { return maxHealth; }
    public float getStamina() { return stamina; }
    public float getMaxStamina() { return maxStamina; }
    public int getArmor() { return armor; }
    public int getMaxArmor() { return maxArmor; }
}
