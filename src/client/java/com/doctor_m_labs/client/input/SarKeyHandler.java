package com.doctor_m_labs.client.input;

import com.doctor_m_labs.network.SarActionPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class SarKeyHandler {
    private SarKeyHandler() {}

    private static int switchSector = 0;

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            while (ModKeyBindings.SKILL_KEY.consumeClick()) {
                ClientPlayNetworking.send(new SarActionPayload(SarActionPayload.ACTION_SKILL, 0));
            }

            while (ModKeyBindings.CORE_KEY.consumeClick()) {
                ClientPlayNetworking.send(new SarActionPayload(SarActionPayload.ACTION_CORE, 0));
            }

            while (ModKeyBindings.SWITCH_KEY.consumeClick()) {
                ClientPlayNetworking.send(
                        new SarActionPayload(SarActionPayload.ACTION_SWITCH, switchSector)
                );
                switchSector = (switchSector + 1) % 3;
            }
        });
    }
}