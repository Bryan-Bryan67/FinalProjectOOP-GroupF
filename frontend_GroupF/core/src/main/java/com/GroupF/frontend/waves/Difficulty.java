package com.GroupF.frontend.waves;

// how much stronger enemies get each wave
public final class Difficulty {
    public final float health;
    public final float damage;
    public final float speed;

    public Difficulty(float health, float damage, float speed) {
        this.health = health;
        this.damage = damage;
        this.speed = speed;
    }

    public static Difficulty forWave(int wave) {
        int step = wave - 1;
        return new Difficulty(1f + 0.12f * step, 1f + 0.08f * step, Math.min(1.4f, 1f + 0.03f * step));
    }
}
