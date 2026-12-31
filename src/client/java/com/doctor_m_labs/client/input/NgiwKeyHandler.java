package com.doctor_m_labs.client.input;

import com.doctor_m_labs.client.screen.WeaponSwitchScreen;
import com.doctor_m_labs.network.NgiwActionPayload;
import com.doctor_m_labs.network.NgiwSwitchPayload;
import com.doctor_m_labs.network.OpenAtclPayload;
import com.terraformersmc.modmenu.util.mod.Mod;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;

public final class NgiwKeyHandler {
    private NgiwKeyHandler() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            while (ModKeyBindings.SKILL_KEY.consumeClick()) {
                ClientPlayNetworking.send(new NgiwActionPayload(NgiwActionPayload.ACTION_SKILL, 0));
            }

            while (ModKeyBindings.CORE_KEY.consumeClick()) {
                ClientPlayNetworking.send(new NgiwActionPayload(NgiwActionPayload.ACTION_CORE, 0));
            }
            while (ModKeyBindings.ATCL_KEY.consumeClick()) {
                ClientPlayNetworking.send(OpenAtclPayload.INSTANCE);
            }
            while (ModKeyBindings.SWITCH_WEAPON_KEY.consumeClick()) {
                // 26.2+ 使用 gui.setScreen 打开屏幕
                Minecraft.getInstance().gui.setScreen(new WeaponSwitchScreen());
            }

            while (ModKeyBindings.SWITCH_I_KEY.consumeClick()) {
                ClientPlayNetworking.send(new NgiwSwitchPayload(NgiwSwitchPayload.TARGET_I));
            }

            while (ModKeyBindings.SWITCH_U_KEY.consumeClick()) {
                ClientPlayNetworking.send(new NgiwSwitchPayload(NgiwSwitchPayload.TARGET_U));
            }
        });
    }
}