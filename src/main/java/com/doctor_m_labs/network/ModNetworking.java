package com.doctor_m_labs.network;

import com.doctor_m_labs.item.sar.SAR;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public final class ModNetworking {
    private ModNetworking() {}

    public static void register() {
        PayloadTypeRegistry.serverboundPlay().register(SarActionPayload.TYPE, SarActionPayload.STREAM_CODEC);

        ServerPlayNetworking.registerGlobalReceiver(SarActionPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                ItemStack stack = player.getMainHandItem();
                if (!(stack.getItem() instanceof SAR sar)) return;

                switch (payload.action()) {
                    case SarActionPayload.ACTION_SKILL ->
                            sar.onSkillPressed(player, stack);

                    case SarActionPayload.ACTION_CORE ->
                            sar.onCorePressed(player, stack);

                    case SarActionPayload.ACTION_SWITCH -> {
                        ItemStack next = sar.getSwitchedItem(player, stack, payload.sector());
                        if (next != null && !next.isEmpty()) {
                            player.setItemSlot(EquipmentSlot.MAINHAND, next);
                        }
                    }
                }
            });
        });
    }
}