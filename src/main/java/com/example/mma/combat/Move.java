package com.example.mma.combat;

/**
 * Phase 1 move set: four strikes, one per key.
 * Directional variants and combos come in phase 2.
 * Values are plain constants for now; phase 8 moves them to a config file.
 */
public enum Move {
    LIGHT_PUNCH(2.0f, 3.0, 10, 0.4),
    HEAVY_PUNCH(4.0f, 3.2, 16, 0.8),
    LIGHT_KICK(3.0f, 3.6, 14, 0.6),
    HEAVY_KICK(6.0f, 3.8, 24, 1.2);

    public final float damage;
    /** Max distance in blocks from the attacker's eyes. */
    public final double reach;
    /** Ticks before the same player can throw any strike again. */
    public final int cooldownTicks;
    public final double knockback;

    Move(float damage, double reach, int cooldownTicks, double knockback) {
        this.damage = damage;
        this.reach = reach;
        this.cooldownTicks = cooldownTicks;
        this.knockback = knockback;
    }

    public static Move fromId(int id) {
        Move[] all = values();
        return id >= 0 && id < all.length ? all[id] : null;
    }
}
