package com.example.mma.network;

import com.example.mma.combat.StrikeHandler;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class StrikeNetwork {

    private StrikeNetwork() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(StrikePayload.TYPE, StrikePayload.CODEC, StrikeHandler::onStrikeReceived);
    }
}
