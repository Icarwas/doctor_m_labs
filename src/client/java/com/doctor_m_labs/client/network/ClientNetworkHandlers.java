package com.doctor_m_labs.client.network;

import com.doctor_m_labs.network.InvertScreenPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

public final class ClientNetworkHandlers {
    private ClientNetworkHandlers() {}

    private static final Identifier PHASE_EFFECT_ID =
            Identifier.fromNamespaceAndPath("doctor_m_labs", "phase_bw");

    private static int phaseTicks = 0;
    private static boolean phaseActive = false;

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(InvertScreenPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                phaseTicks = Math.max(phaseTicks, payload.durationTicks());
                startPhaseEffect();
            });
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (phaseTicks > 0) {
                phaseTicks--;
                if (phaseTicks <= 0) {
                    stopPhaseEffect();
                }
            }
        });
    }

    private static void startPhaseEffect() {
        if (phaseActive) return;
        phaseActive = true;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;          // 还没进世界
        List<Identifier> list = new ArrayList<>(mc.player.getActivePostEffects());
        if (list.add(PHASE_EFFECT_ID)) {         // List.add 返回 false 表示已存在
            mc.player.setActivePostEffects(list);
        }
    }

    private static void stopPhaseEffect() {
        if (!phaseActive) return;
        phaseActive = false;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        List<Identifier> list = new ArrayList<>(mc.player.getActivePostEffects());
        if (list.remove(PHASE_EFFECT_ID)) {
            mc.player.setActivePostEffects(list);
        }
    }


    public static boolean isScreenInverted() {
        return phaseTicks > 0;
    }

    public static int getInvertScreenTicks() {
        return phaseTicks;
    }
}