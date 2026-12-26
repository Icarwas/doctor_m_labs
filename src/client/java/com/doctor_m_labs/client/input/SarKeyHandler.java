package com.doctor_m_labs.client.input;

import com.doctor_m_labs.client.screen.WeaponSwitchScreen;
import com.doctor_m_labs.network.SarActionPayload;
import com.doctor_m_labs.network.SarSwitchPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;

public final class SarKeyHandler {
    private SarKeyHandler() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            while (ModKeyBindings.SKILL_KEY.consumeClick()) {
                ClientPlayNetworking.send(new SarActionPayload(SarActionPayload.ACTION_SKILL, 0));
            }

            while (ModKeyBindings.CORE_KEY.consumeClick()) {
                ClientPlayNetworking.send(new SarActionPayload(SarActionPayload.ACTION_CORE, 0));
            }

            while (ModKeyBindings.SWITCH_WEAPON_KEY.consumeClick()) {
                // 26.2+ 使用 gui.setScreen 打开屏幕
                Minecraft.getInstance().gui.setScreen(new WeaponSwitchScreen());
            }

            while (ModKeyBindings.SWITCH_I_KEY.consumeClick()) {
                ClientPlayNetworking.send(new SarSwitchPayload(SarSwitchPayload.TARGET_I));
            }

            while (ModKeyBindings.SWITCH_U_KEY.consumeClick()) {
                ClientPlayNetworking.send(new SarSwitchPayload(SarSwitchPayload.TARGET_U));
            }
        });
    }
}