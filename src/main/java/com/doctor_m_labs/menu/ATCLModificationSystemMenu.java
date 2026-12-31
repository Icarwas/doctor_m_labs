package com.doctor_m_labs.menu;

import com.doctor_m_labs.item.ngiw.NGIW;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Prediction;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ATCLModificationSystemMenu extends AbstractContainerMenu {
    private final Container inventory;
    private final Player player;

    private static final Identifier CORE_ID = Identifier.fromNamespaceAndPath("doctor_m_labs", "atcl_power_core");
    private static final Identifier RE_ID = Identifier.fromNamespaceAndPath("doctor_m_labs", "atcl_power_re");
    private static final Identifier DAMAGE_ID = Identifier.fromNamespaceAndPath("doctor_m_labs", "atcl_damage_up");
    private static final Identifier SPEED_ID = Identifier.fromNamespaceAndPath("doctor_m_labs", "atcl_construction_module");
    private static final Identifier COOLING_ID = Identifier.fromNamespaceAndPath("doctor_m_labs", "atcl_cooling_module");
    private static final Identifier HIGHLAND_ID = Identifier.fromNamespaceAndPath("doctor_m_labs", "atcl_high_land_module");

    public ATCLModificationSystemMenu(int syncId, Inventory playerInventory) {
        this(syncId, playerInventory, new SimpleContainer(5));
    }

    public ATCLModificationSystemMenu(int syncId, Inventory playerInventory, Container inventory) {
        super(ModMenus.ATCL_MODIFICATION_SYSTEM_MENU, syncId);
        checkContainerSize(inventory, 5);
        this.inventory = inventory;
        this.player = playerInventory.player;
        inventory.startOpen(this.player);

        ItemStack mainHand = this.player.getMainHandItem();
        if (mainHand.getItem() instanceof NGIW ngiw) {
            CompoundTag nbt = ngiw.getOrCreateNGIWNbt(mainHand);
            for (int i = 0; i < 5; i++) {
                String key = "atcl_module_" + i;
                if (nbt.contains(key)) {
                    CompoundTag cNbt = nbt.getCompoundOrEmpty(key);
                    Identifier itemId = Identifier.tryParse(cNbt.getStringOr("id", ""));
                    if (itemId != null) {
                        Item item = BuiltInRegistries.ITEM.getValue(itemId);
                        int count = cNbt.getIntOr("count", 1);
                        if (item != null) {
                            this.inventory.setItem(i, new ItemStack(item, count));
                        }
                    }
                }
            }
        }

        this.addSlot(new Slot(inventory, 0, 61, 40) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(CORE_ID);
            }

            @Override
            public int getMaxStackSize() {
                return 10;
            }
        });

        this.addSlot(new Slot(inventory, 1, 126, 40) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(RE_ID);
            }

            @Override
            public int getMaxStackSize() {
                return 6;
            }
        });

        this.addSlot(new Slot(inventory, 2, 191, 40) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(DAMAGE_ID);
            }

            @Override
            public int getMaxStackSize() {
                return 2;
            }
        });

        this.addSlot(new Slot(inventory, 3, 256, 40) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(SPEED_ID);
            }

            @Override
            public int getMaxStackSize() {
                return 4;
            }
        });

        this.addSlot(new Slot(inventory, 4, 321, 40) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
                return id.equals(COOLING_ID) || id.equals(HIGHLAND_ID);
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                this.addSlot(new Slot(playerInventory, j + i * 9 + 9, 205 + j * 18, 100 + i * 18));
            }
        }
        for (int i = 0; i < 9; i++) {
            this.addSlot(new Slot(playerInventory, i, 205 + i * 18, 164));
        }
    }

    @Override
    public void clicked(int slotIndex, int button, ContainerInput actionType, Player player) {
        if (slotIndex == 0) {
            ItemStack cursor = this.getCarried();
            ItemStack slotStack = this.slots.get(0).getItem();

            if (!cursor.isEmpty() && BuiltInRegistries.ITEM.getKey(cursor.getItem()).equals(CORE_ID)) {
                if (slotStack.isEmpty() || BuiltInRegistries.ITEM.getKey(slotStack.getItem()).equals(CORE_ID)) {
                    int space = 10 - slotStack.getCount();
                    if (space > 0) {
                        int moveCount = Math.min(cursor.getCount(), space);
                        if (slotStack.isEmpty()) {
                            ItemStack newStack = cursor.copy();
                            newStack.setCount(moveCount);
                            this.slots.get(0).set(newStack);
                        } else {
                            slotStack.setCount(slotStack.getCount() + moveCount);
                            this.slots.get(0).setChanged();
                        }
                        cursor.shrink(moveCount);
                        if (cursor.isEmpty()) this.setCarried(ItemStack.EMPTY);
                        updateWeaponStats();
                        this.broadcastChanges();
                        return;
                    }
                }
            }
        }

        super.clicked(slotIndex, button, actionType, player);
        updateWeaponStats();
    }

    private void updateWeaponStats() {
        ItemStack mainHand = this.player.getMainHandItem();
        if (mainHand.getItem() instanceof NGIW ngiw) {
            CompoundTag nbt = ngiw.getOrCreateNGIWNbt(mainHand);

            for (int i = 0; i < 5; i++) {
                String key = "atcl_module_" + i;
                ItemStack stack = this.inventory.getItem(i);
                if (!stack.isEmpty()) {
                    CompoundTag cNbt = new CompoundTag();
                    cNbt.putString("id", BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
                    cNbt.putInt("count", stack.getCount());
                    nbt.put(key, cNbt);
                } else {
                    nbt.remove(key);
                }
            }

            int coreCount = this.inventory.getItem(0).getCount();
            nbt.putInt(NGIW.MAX_ENERGY_BASE_KEY, 10000 + (coreCount * 5000));

            int reCount = this.inventory.getItem(1).getCount();
            nbt.putInt("atcl_extra_regen", reCount * 40);

            int damageCount = this.inventory.getItem(2).getCount();
            nbt.putInt("atcl_extra_damage", damageCount * 4);

            int speedCount = this.inventory.getItem(3).getCount();
            nbt.putDouble("atcl_extra_speed", speedCount * 0.6);

            ItemStack specialStack = this.inventory.getItem(4);
            if (specialStack.isEmpty()) {
                nbt.remove("atcl_special_module");
            } else {
                nbt.putString("atcl_special_module", BuiltInRegistries.ITEM.getKey(specialStack.getItem()).toString());
            }

            ngiw.writeNGIWNbt(mainHand, nbt);

            if (ngiw.getEnergy(mainHand) > ngiw.getMaxEnergy(mainHand)) {
                ngiw.setEnergy(mainHand, ngiw.getMaxEnergy(mainHand));
            }
            this.player.getInventory().setChanged();
        }
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (player.getMainHandItem().getItem() instanceof NGIW) {
            updateWeaponStats();
        } else {
            for (int i = 0; i < 5; i++) {
                ItemStack slotStack = inventory.getItem(i);
                if (!slotStack.isEmpty()) {
                    player.drop(slotStack, false, Prediction.PREDICTED);
                }
            }
        }
        inventory.clearContent();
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