package com.example.mma.client;

import com.example.mma.MmaMod;
import com.example.mma.combat.Move;
import com.example.mma.network.StrikePayload;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.logging.LogUtils;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;

/**
 * Fighting-game style bindings, all remappable in Controls:
 * J light punch, K heavy punch, N light kick, M heavy kick.
 */
@EventBusSubscriber(modid = MmaMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class ClientKeys {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String CATEGORY = "key.categories.mma";

    public static final KeyMapping LIGHT_PUNCH = new KeyMapping(
            "key.mma.light_punch", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, CATEGORY);
    public static final KeyMapping HEAVY_PUNCH = new KeyMapping(
            "key.mma.heavy_punch", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, CATEGORY);
    public static final KeyMapping LIGHT_KICK = new KeyMapping(
            "key.mma.light_kick", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_N, CATEGORY);
    public static final KeyMapping HEAVY_KICK = new KeyMapping(
            "key.mma.heavy_kick", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_M, CATEGORY);

    private ClientKeys() {}

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        LOGGER.info("[MMA] registering key mappings");
        event.register(LIGHT_PUNCH);
        event.register(HEAVY_PUNCH);
        event.register(LIGHT_KICK);
        event.register(HEAVY_KICK);
    }

    /** Called once from the mod constructor on the client. */
    public static void init() {
        LOGGER.info("[MMA] ClientKeys.init called");
        NeoForge.EVENT_BUS.addListener(ClientKeys::onClientTick);
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;

        sendIfPressed(LIGHT_PUNCH, Move.LIGHT_PUNCH);
        sendIfPressed(HEAVY_PUNCH, Move.HEAVY_PUNCH);
        sendIfPressed(LIGHT_KICK, Move.LIGHT_KICK);
        sendIfPressed(HEAVY_KICK, Move.HEAVY_KICK);
    }

    private static void sendIfPressed(KeyMapping key, Move move) {
        while (key.consumeClick()) {
            LOGGER.info("[MMA] client sending strike {}", move);

            // Play the arm swing immediately on this client so it feels responsive.
            Minecraft.getInstance().player.swing(InteractionHand.MAIN_HAND);

            PacketDistributor.sendToServer(new StrikePayload(move.ordinal()));
        }
    }
}
