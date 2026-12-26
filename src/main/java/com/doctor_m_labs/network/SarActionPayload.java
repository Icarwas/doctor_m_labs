package com.doctor_m_labs.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record SarActionPayload(int action, int sector) implements CustomPacketPayload {

    public static final int ACTION_SKILL = 0;
    public static final int ACTION_CORE = 1;
    public static final int ACTION_SWITCH = 2;

    public static final Type<SarActionPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("doctor_m_labs", "sar_action"));

    public static final StreamCodec<FriendlyByteBuf, SarActionPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, SarActionPayload::action,
                    ByteBufCodecs.VAR_INT, SarActionPayload::sector,
                    SarActionPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}