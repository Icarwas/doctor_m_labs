package com.doctor_m_labs.network;

import com.doctor_m_labs.item.ModItems;
import com.doctor_m_labs.item.sar.SAR;
import com.doctor_m_labs.item.sar.SARAItem;
import com.doctor_m_labs.item.sar.SARHItem;
import com.doctor_m_labs.item.sar.SARLItem;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class ModNetworking {
    private ModNetworking() {}

    public static void register() {
        PayloadTypeRegistry.serverboundPlay().register(SarActionPayload.TYPE, SarActionPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SarSwitchPayload.TYPE, SarSwitchPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(WeaponSwitchPayload.TYPE, WeaponSwitchPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(InvertScreenPayload.TYPE, InvertScreenPayload.STREAM_CODEC);

        ServerPlayNetworking.registerGlobalReceiver(SarActionPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                ItemStack stack = player.getMainHandItem();
                if (!(stack.getItem() instanceof SAR sar)) return;

                if (payload.action() == SarActionPayload.ACTION_SKILL) {
                    sar.onSkillPressed(player, stack);
                } else if (payload.action() == SarActionPayload.ACTION_CORE) {
                    sar.onCorePressed(player, stack);
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(SarSwitchPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> handleSarSwitch(player, payload.target()));
        });

        ServerPlayNetworking.registerGlobalReceiver(WeaponSwitchPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> handleWeaponSwitch(player, payload.sector()));
        });
    }

    private static void handleSarSwitch(ServerPlayer player, byte target) {
        ItemStack mainHand = player.getMainHandItem();
        ItemStack offHand = player.getOffhandItem();

        if (isSar(mainHand)) {
            ItemStack next = switchByTarget(mainHand, target);
            if (next != null && !next.isEmpty()) {
                player.setItemSlot(EquipmentSlot.MAINHAND, next);
            }
        } else if (isSar(offHand)) {
            ItemStack next = switchByTarget(offHand, target);
            if (next != null && !next.isEmpty()) {
                player.setItemSlot(EquipmentSlot.OFFHAND, next);
            }
        }
    }

    private static boolean isSar(ItemStack stack) {
        return stack.getItem() instanceof SARAItem
                || stack.getItem() instanceof SARLItem
                || stack.getItem() instanceof SARHItem;
    }

    private static ItemStack switchByTarget(ItemStack oldStack, byte target) {
        Item targetItem = null;

        if (oldStack.getItem() instanceof SARAItem) {
            targetItem = target == SarSwitchPayload.TARGET_I ? ModItems.SARL : ModItems.SARH;
        } else if (oldStack.getItem() instanceof SARLItem && target == SarSwitchPayload.TARGET_I) {
            targetItem = ModItems.SARA;
        } else if (oldStack.getItem() instanceof SARHItem && target == SarSwitchPayload.TARGET_U) {
            targetItem = ModItems.SARA;
        }

        return createSwitchedStack(oldStack, targetItem);
    }

    private static void handleWeaponSwitch(ServerPlayer player, int sector) {
        Item targetItem = switch (sector) {
            case 0 -> ModItems.SARH;
            case 1 -> ModItems.SARA;
            case 2 -> ModItems.SARL;
            default -> null;
        };
        if (targetItem == null) return;

        ItemStack mainHand = player.getMainHandItem();
        ItemStack offHand = player.getOffhandItem();

        if (mainHand.getItem() instanceof SAR) {
            ItemStack next = createSwitchedStack(mainHand, targetItem);
            if (next != null && !next.isEmpty()) {
                player.setItemSlot(EquipmentSlot.MAINHAND, next);
            }
        } else if (offHand.getItem() instanceof SAR) {
            ItemStack next = createSwitchedStack(offHand, targetItem);
            if (next != null && !next.isEmpty()) {
                player.setItemSlot(EquipmentSlot.OFFHAND, next);
            }
        }
    }

    private static ItemStack createSwitchedStack(ItemStack oldStack, Item targetItem) {
        if (targetItem == null) return null;

        // 同物品直接保留原栈，避免不必要替换
        if (oldStack.getItem() == targetItem) {
            return oldStack;
        }

        ItemStack newStack = new ItemStack(targetItem);
        CustomData data = oldStack.get(DataComponents.CUSTOM_DATA);
        if (data != null) {
            newStack.set(DataComponents.CUSTOM_DATA, CustomData.of(data.copyTag()));
        }
        return newStack;
    }
}