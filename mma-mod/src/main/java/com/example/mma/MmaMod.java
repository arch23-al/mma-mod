package com.example.mma;

import com.example.mma.client.ClientKeys;
import com.example.mma.combat.StrikeHandler;
import com.example.mma.network.StrikeNetwork;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod(MmaMod.MOD_ID)
public class MmaMod {
    public static final String MOD_ID = "mma";

    public MmaMod(IEventBus modBus) {
        modBus.addListener(StrikeNetwork::register);
        StrikeHandler.init();

        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientKeys.init();
        }
    }
}
