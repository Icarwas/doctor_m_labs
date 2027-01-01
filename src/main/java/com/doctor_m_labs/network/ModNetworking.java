package com.doctor_m_labs.network;

import com.doctor_m_labs.item.ModItems;
import com.doctor_m_labs.item.ngiw.NGIW;
import com.doctor_m_labs.item.ngiw.NGIWAItem;
import com.doctor_m_labs.item.ngiw.NGIWHItem;
import com.doctor_m_labs.item.ngiw.NGIWLItem;
import com.doctor_m_labs.menu.ATCLModificationHelper;
import com.doctor_m_labs.menu.ATCLModificationSystemMenu;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class ModNetworking {
    private ModNetworking() {}

    public static void register() {
        PayloadTypeRegistry.serverboundPlay().register(NgiwActionPayload.TYPE, NgiwActionPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(NgiwSwitchPayload.TYPE, NgiwSwitchPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(WeaponSwitchPayload.TYPE, WeaponSwitchPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(InvertScreenPayload.TYPE, InvertScreenPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(OpenAtclPayload.TYPE, OpenAtclPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(AtclModuleActionPayload.TYPE, AtclModuleActionPayload.STREAM_CODEC);

        ServerPlayNetworking.registerGlobalReceiver(NgiwActionPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                ItemStack stack = player.getMainHandItem();
                if (!(stack.getItem() instanceof NGIW ngiw)) return;

                if (payload.action() == NgiwActionPayload.ACTION_SKILL) {
                    ngiw.onSkillPressed(player, stack);
                } else if (payload.action() == NgiwActionPayload.ACTION_CORE) {
                    ngiw.onCorePressed(player, stack);
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(AtclModuleActionPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() ->
                    ATCLModificationHelper.handleAction(player, payload.slot(), payload.moduleId(), payload.remove())
            );
        });

        ServerPlayNetworking.registerGlobalReceiver(NgiwSwitchPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> handleSarSwitch(player, payload.target()));
        });

        ServerPlayNetworking.registerGlobalReceiver(WeaponSwitchPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> handleWeaponSwitch(player, payload.sector()));
        });

        ServerPlayNetworking.registerGlobalReceiver(OpenAtclPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                if (!(player.getMainHandItem().getItem() instanceof NGIW)) {
                    player.sendOverlayMessage(
                            Component.translatable("message.doctor_m_labs.atcl.require_ngiw")
                                    .withStyle(ChatFormatting.RED));
                    return;
                }
                player.openMenu(new SimpleMenuProvider(
                        (syncId, inv, p) -> new ATCLModificationSystemMenu(syncId, inv),
                        Component.translatable("gui.doctor_m_labs.atcl_modification_system")
                ));
            });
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
        return stack.getItem() instanceof NGIWAItem
                || stack.getItem() instanceof NGIWLItem
                || stack.getItem() instanceof NGIWHItem;
    }

    private static ItemStack switchByTarget(ItemStack oldStack, byte target) {
        Item targetItem = null;

        if (oldStack.getItem() instanceof NGIWAItem) {
            targetItem = target == NgiwSwitchPayload.TARGET_I ? ModItems.NGIWLItem : ModItems.NGIWHItem;
        } else if (oldStack.getItem() instanceof NGIWLItem && target == NgiwSwitchPayload.TARGET_I) {
            targetItem = ModItems.NGIWAItem;
        } else if (oldStack.getItem() instanceof NGIWHItem && target == NgiwSwitchPayload.TARGET_U) {
            targetItem = ModItems.NGIWAItem;
        }

        return createSwitchedStack(oldStack, targetItem);
    }

    private static void handleWeaponSwitch(ServerPlayer player, int sector) {
        Item targetItem = switch (sector) {
            case 0 -> ModItems.NGIWHItem;
            case 1 -> ModItems.NGIWAItem;
            case 2 -> ModItems.NGIWLItem;
            default -> null;
        };
        if (targetItem == null) return;

        ItemStack mainHand = player.getMainHandItem();
        ItemStack offHand = player.getOffhandItem();

        if (mainHand.getItem() instanceof NGIW) {
            ItemStack next = createSwitchedStack(mainHand, targetItem);
            if (next != null && !next.isEmpty()) {
                player.setItemSlot(EquipmentSlot.MAINHAND, next);
            }
        } else if (offHand.getItem() instanceof NGIW) {
            ItemStack next = createSwitchedStack(offHand, targetItem);
            if (next != null && !next.isEmpty()) {
                player.setItemSlot(EquipmentSlot.OFFHAND, next);
            }
        }
    }

    private static ItemStack createSwitchedStack(ItemStack oldStack, Item targetItem) {
        if (targetItem == null) return null;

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