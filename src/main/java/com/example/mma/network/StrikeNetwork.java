package com.example.mma.network;

import com.example.mma.combat.StrikeHandler;
import com.mojang.logging.LogUtils;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.slf4j.Logger;

public final class StrikeNetwork {

    private static final Logger LOGGER = LogUtils.getLogger();

    private StrikeNetwork() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        LOGGER.info("[MMA] registering payload handlers");
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(StrikePayload.TYPE, StrikePayload.CODEC, StrikeHandler::onStrikeReceived);
    }
}
