package com.example.mma.client;

import com.example.mma.MmaMod;
import com.example.mma.combat.Move;
import com.example.mma.network.StrikePayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * Fighting-game style bindings, all remappable in Controls:
 * J light punch, K heavy punch, N light kick, M heavy kick.
 * Directional variants (hold a direction + button) come in phase 2.
 */
@EventBusSubscriber(modid = MmaMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class ClientKeys {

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
        event.register(LIGHT_PUNCH);
        event.register(HEAVY_PUNCH);
        event.register(LIGHT_KICK);
        event.register(HEAVY_KICK);
    }

    /** Runs once per client tick; sends one strike packet per key press. */
    public static void init() {
        NeoForge.EVENT_BUS.addListener(ClientKeys::onClientTick);
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return; // ignore keys while a GUI is open

        sendIfPressed(LIGHT_PUNCH, Move.LIGHT_PUNCH);
        sendIfPressed(HEAVY_PUNCH, Move.HEAVY_PUNCH);
        sendIfPressed(LIGHT_KICK, Move.LIGHT_KICK);
        sendIfPressed(HEAVY_KICK, Move.HEAVY_KICK);
    }

    private static void sendIfPressed(KeyMapping key, Move move) {
        while (key.consumeClick()) {
            PacketDistributor.sendToServer(new StrikePayload(move.ordinal()));
        }
    }
}
