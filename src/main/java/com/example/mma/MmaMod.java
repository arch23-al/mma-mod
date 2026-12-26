package com.example.mma;

import com.example.mma.client.ClientKeys;
import com.example.mma.combat.StrikeHandler;
import com.example.mma.network.StrikeNetwork;
import com.mojang.logging.LogUtils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

@Mod(MmaMod.MOD_ID)
public class MmaMod {
    public static final String MOD_ID = "mma";
    private static final Logger LOGGER = LogUtils.getLogger();

    public MmaMod(IEventBus modBus) {
        LOGGER.info("[MMA] mod constructor running, dist={}", FMLEnvironment.dist);

        modBus.addListener(StrikeNetwork::register);
        StrikeHandler.init();

        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientKeys.init();
        }
    }
}
