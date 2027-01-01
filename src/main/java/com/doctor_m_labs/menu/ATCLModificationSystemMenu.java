package com.doctor_m_labs.menu;

import com.doctor_m_labs.item.ngiw.NGIW;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ATCLModificationSystemMenu extends AbstractContainerMenu {
    private final Player player;

    public ATCLModificationSystemMenu(int syncId, Inventory playerInventory) {
        super(ModMenus.ATCL_MODIFICATION_SYSTEM_MENU, syncId);
        this.player = playerInventory.player;

        // 绑定当前主手槽位，用于同步主手 ItemStack 的 CUSTOM_DATA 变化
        int selected = playerInventory.getSelectedSlot();
        this.addSlot(new Slot(playerInventory, selected, -10000, -10000) {
            @Override
            public boolean mayPickup(Player player) {
                return false;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
    }

    @Override
    public ItemStack quickMoveStack(Player player, int invSlot) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.getMainHandItem().getItem() instanceof NGIW;
    }
}