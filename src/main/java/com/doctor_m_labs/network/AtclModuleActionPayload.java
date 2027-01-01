package com.doctor_m_labs.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record AtclModuleActionPayload(int slot, String moduleId, boolean remove)
        implements CustomPacketPayload {

    public static final Type<AtclModuleActionPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("doctor_m_labs", "atcl_module_action"));

    public static final StreamCodec<FriendlyByteBuf, AtclModuleActionPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, AtclModuleActionPayload::slot,
                    ByteBufCodecs.STRING_UTF8, AtclModuleActionPayload::moduleId,
                    ByteBufCodecs.BOOL, AtclModuleActionPayload::remove,
                    AtclModuleActionPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}