package com.example.mma.combat;

import com.example.mma.network.StrikePayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.bus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class StrikeHandler {

    /** Cosine of the half-angle of the hit cone (~40 degrees). */
    private static final double CONE_COS = Math.cos(Math.toRadians(40));

    /** Last game tick each player threw a strike, used for cooldowns. */
    private static final Map<UUID, Long> LAST_STRIKE_TICK = new HashMap<>();

    private StrikeHandler() {}

    public static void init() {
        NeoForge.EVENT_BUS.register(StrikeHandler.class);
    }

    public static void onStrikeReceived(StrikePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            Move move = Move.fromId(payload.moveId());
            if (move == null) return; // unknown move id: ignore, never trust the client
            resolveStrike(player, move);
        });
    }

    private static void resolveStrike(ServerPlayer player, Move move) {
        ServerLevel level = player.serverLevel();
        long now = level.getGameTime();

        // Cooldown is enforced on the server, so spamming the key does nothing extra.
        Long last = LAST_STRIKE_TICK.get(player.getUUID());
        if (last != null && now - last < move.cooldownTicks) return;
        LAST_STRIKE_TICK.put(player.getUUID(), now);

        player.swing(InteractionHand.MAIN_HAND);

        LivingEntity target = findTarget(player, move.reach);
        if (target == null) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.PLAYER_ATTACK_NODAMAGE, SoundSource.PLAYERS, 0.6f, 1.2f);
            return;
        }

        target.hurt(player.damageSources().playerAttack(player), move.damage);

        Vec3 push = target.position().subtract(player.position()).multiply(1, 0, 1);
        if (push.lengthSqr() > 1.0E-6) {
            push = push.normalize().scale(move.knockback);
            target.push(push.x, 0.3 * move.knockback, push.z);
        }
        // Players do not get velocity updates from push() by themselves; flag the change so it syncs.
        target.hurtMarked = true;

        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 1.0f, 1.0f);
    }

    /**
     * Finds the closest living entity inside the attacker's forward cone and within reach.
     * Players and mobs are treated the same. PvP rules are added in phase 6.
     */
    private static LivingEntity findTarget(ServerPlayer player, double reach) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0f);
        AABB search = player.getBoundingBox().expandTowards(look.scale(reach)).inflate(1.0);

        List<LivingEntity> candidates = player.serverLevel().getEntitiesOfClass(
                LivingEntity.class, search,
                e -> e != player && e.isAlive() && e.isPickable());

        LivingEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (LivingEntity candidate : candidates) {
            Vec3 toTarget = candidate.getBoundingBox().getCenter().subtract(eye);
            double dist = toTarget.length();
            if (dist > reach || dist < 1.0E-6) continue;
            double facing = toTarget.normalize().dot(look);
            if (facing < CONE_COS) continue;
            if (dist < bestDist) {
                bestDist = dist;
                best = candidate;
            }
        }
        return best;
    }

    /** Drop cooldown entries for players who left so the map does not grow forever. */
    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % 1200 != 0) return;
        LAST_STRIKE_TICK.keySet().removeIf(uuid -> event.getServer().getPlayerList().getPlayer(uuid) == null);
    }
}
