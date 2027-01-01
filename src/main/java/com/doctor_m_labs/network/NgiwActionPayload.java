package com.doctor_m_labs.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record NgiwActionPayload(int action, int sector) implements CustomPacketPayload {

    public static final int ACTION_SKILL = 0;
    public static final int ACTION_CORE = 1;
    public static final int ACTION_SWITCH = 2;

    public static final Type<NgiwActionPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("doctor_m_labs", "ngiw_action"));

    public static final StreamCodec<FriendlyByteBuf, NgiwActionPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, NgiwActionPayload::action,
                    ByteBufCodecs.VAR_INT, NgiwActionPayload::sector,
                    NgiwActionPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}