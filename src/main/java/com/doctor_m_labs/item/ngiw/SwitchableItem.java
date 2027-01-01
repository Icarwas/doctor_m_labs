package com.doctor_m_labs.item.ngiw;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public interface SwitchableItem {
    ItemStack onSwitchI(ServerPlayer player, ItemStack stack);
    ItemStack onSwitchU(ServerPlayer player, ItemStack stack);
}