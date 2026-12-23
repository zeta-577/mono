package com.mono;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record BajarMono() implements CustomPacketPayload {
    public static final Type<BajarMono> TIPO = new Type<>(MonoMod.id("bajar"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BajarMono> CODEC =
            StreamCodec.unit(new BajarMono());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TIPO;
    }
}
