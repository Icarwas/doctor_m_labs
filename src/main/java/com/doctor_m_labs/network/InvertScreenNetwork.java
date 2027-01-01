package com.doctor_m_labs.network;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public final class InvertScreenNetwork {
    private InvertScreenNetwork() {}

    public static void sendInvertScreenPacket(ServerPlayer player, int durationTicks) {
        ServerPlayNetworking.send(player, new InvertScreenPayload(durationTicks));
    }
}