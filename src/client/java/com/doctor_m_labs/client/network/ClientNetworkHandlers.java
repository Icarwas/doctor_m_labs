package com.doctor_m_labs.client.network;

import com.doctor_m_labs.network.InvertScreenPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class ClientNetworkHandlers {
    private ClientNetworkHandlers() {}

    private static int invertScreenTicks = 0;

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(InvertScreenPayload.TYPE, (payload, context) -> {
            context.client().execute(() ->
                    invertScreenTicks = Math.max(invertScreenTicks, payload.durationTicks())
            );
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (invertScreenTicks > 0) {
                invertScreenTicks--;
            }
        });
    }

    public static boolean isScreenInverted() {
        return invertScreenTicks > 0;
    }

    public static int getInvertScreenTicks() {
        return invertScreenTicks;
    }
}