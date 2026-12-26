package com.doctor_m_labs.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record WeaponSwitchPayload(int sector) implements CustomPacketPayload {

    public static final Type<WeaponSwitchPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("doctor_m_labs", "weapon_switch"));

    public static final StreamCodec<FriendlyByteBuf, WeaponSwitchPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, WeaponSwitchPayload::sector,
                    WeaponSwitchPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}