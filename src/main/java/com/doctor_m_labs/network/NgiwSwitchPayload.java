package com.doctor_m_labs.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record NgiwSwitchPayload(byte target) implements CustomPacketPayload {

    public static final byte TARGET_I = 1;
    public static final byte TARGET_U = 2;

    public static final Type<NgiwSwitchPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("doctor_m_labs", "sar_switch"));

    public static final StreamCodec<FriendlyByteBuf, NgiwSwitchPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BYTE, NgiwSwitchPayload::target,
                    NgiwSwitchPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}