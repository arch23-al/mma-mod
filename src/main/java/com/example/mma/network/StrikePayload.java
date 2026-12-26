package com.example.mma.network;

import com.example.mma.MmaMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client -> server "attack intent". The client only says which move was pressed;
 * the server decides whether it hits, how much damage it does and what it knocks back.
 */
public record StrikePayload(int moveId) implements CustomPacketPayload {

    public static final Type<StrikePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(MmaMod.MOD_ID, "strike"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StrikePayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, StrikePayload::moveId, StrikePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
