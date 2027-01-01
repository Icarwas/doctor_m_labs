package com.doctor_m_labs.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record OpenAtclPayload() implements CustomPacketPayload {
    public static final OpenAtclPayload INSTANCE = new OpenAtclPayload();

    public static final Type<OpenAtclPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("doctor_m_labs", "open_atcl_modification_system"));

    public static final StreamCodec<FriendlyByteBuf, OpenAtclPayload> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}