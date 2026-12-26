package com.doctor_m_labs.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record InvertScreenPayload(int durationTicks) implements CustomPacketPayload {

    public static final Type<InvertScreenPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("doctor_m_labs", "invert_screen"));

    public static final StreamCodec<FriendlyByteBuf, InvertScreenPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, InvertScreenPayload::durationTicks,
                    InvertScreenPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}