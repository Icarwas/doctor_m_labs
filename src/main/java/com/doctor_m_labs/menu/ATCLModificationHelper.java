package com.doctor_m_labs.menu;

import com.doctor_m_labs.item.ngiw.NGIW;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class ATCLModificationHelper {
    private ATCLModificationHelper() {}

    public static final Identifier CORE_ID = Identifier.fromNamespaceAndPath("doctor_m_labs", "atcl_power_core");
    public static final Identifier RE_ID = Identifier.fromNamespaceAndPath("doctor_m_labs", "atcl_power_re");
    public static final Identifier DAMAGE_ID = Identifier.fromNamespaceAndPath("doctor_m_labs", "atcl_damage_up");
    public static final Identifier SPEED_ID = Identifier.fromNamespaceAndPath("doctor_m_labs", "atcl_construction_module");
    public static final Identifier COOLING_ID = Identifier.fromNamespaceAndPath("doctor_m_labs", "atcl_cooling_module");
    public static final Identifier HIGHLAND_ID = Identifier.fromNamespaceAndPath("doctor_m_labs", "atcl_high_land_module");

    public static final Identifier[] ALL_MODULES = new Identifier[]{
            CORE_ID, RE_ID, DAMAGE_ID, SPEED_ID, HIGHLAND_ID, COOLING_ID
    };

    public static int maxStack(Identifier id) {
        if (id.equals(CORE_ID)) return 10;
        if (id.equals(RE_ID)) return 6;
        if (id.equals(DAMAGE_ID)) return 2;
        if (id.equals(SPEED_ID)) return 4;
        if (id.equals(COOLING_ID) || id.equals(HIGHLAND_ID)) return 1;
        return 0;
    }

    public static String moduleDisplayKey(Identifier id) {
        return "item.doctor_m_labs." + id.getPath();
    }

    /** 按模块返回进度条颜色（参考旧界面文字颜色：核心绿、回能紫、伤害红、攻速蓝、高地/冷却黄） */
    public static int getModuleColor(Identifier id) {
        if (CORE_ID.equals(id)) return 0xFF00AA00;
        if (RE_ID.equals(id)) return 0xFFAA00AA;
        if (DAMAGE_ID.equals(id)) return 0xFFFF0000;
        if (SPEED_ID.equals(id)) return 0xFF0055AA;
        if (HIGHLAND_ID.equals(id) || COOLING_ID.equals(id)) return 0xFFFFCC00;
        return 0xFF0033FF;
    }

    public static int getModuleColor(String idStr) {
        Identifier id = Identifier.tryParse(idStr);
        return id == null ? 0xFF0033FF : getModuleColor(id);
    }

    public static String getSlotModuleId(CompoundTag ngiw, int slot) {
        if (!ngiw.contains("atcl_module_" + slot)) return "";
        CompoundTag c = ngiw.getCompoundOrEmpty("atcl_module_" + slot);
        return c.getStringOr("id", "");
    }

    public static int getSlotModuleCount(CompoundTag ngiw, int slot) {
        if (!ngiw.contains("atcl_module_" + slot)) return 0;
        CompoundTag c = ngiw.getCompoundOrEmpty("atcl_module_" + slot);
        return c.getIntOr("count", 0);
    }

    public static int findSlotWithModule(CompoundTag ngiw, String moduleId) {
        if (moduleId == null || moduleId.isEmpty()) return -1;
        for (int i = 0; i < 5; i++) {
            if (moduleId.equals(getSlotModuleId(ngiw, i))) return i;
        }
        return -1;
    }

    public static int countInInventory(ServerPlayer player, Identifier id) {
        Item item = BuiltInRegistries.ITEM.getValue(id);
        if (item == null) return 0;
        int total = 0;
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (!s.isEmpty() && s.getItem() == item) total += s.getCount();
        }
        return total;
    }

    public static boolean consumeFromInventory(ServerPlayer player, Identifier id, int amount) {
        Item item = BuiltInRegistries.ITEM.getValue(id);
        if (item == null) return false;
        var inv = player.getInventory();
        int need = amount;
        for (int i = 0; i < inv.getContainerSize() && need > 0; i++) {
            ItemStack s = inv.getItem(i);
            if (!s.isEmpty() && s.getItem() == item) {
                int take = Math.min(need, s.getCount());
                s.shrink(take);
                need -= take;
                if (s.isEmpty()) inv.setItem(i, ItemStack.EMPTY);
            }
        }
        return need == 0;
    }

    public static void giveBack(ServerPlayer player, Identifier id, int amount) {
        Item item = BuiltInRegistries.ITEM.getValue(id);
        if (item == null || amount <= 0) return;
        ItemStack stack = new ItemStack(item, amount);
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false, Prediction.PREDICTED);
        }
    }

    public static void setSlotModule(CompoundTag ngiw, int slot, Identifier id, int count) {
        String key = "atcl_module_" + slot;
        if (id == null || count <= 0) {
            ngiw.remove(key);
            return;
        }
        CompoundTag c = new CompoundTag();
        c.putString("id", id.toString());
        c.putInt("count", count);
        ngiw.put(key, c);
    }

    public static void recalcDerived(NGIW ngiwItem, ItemStack stack, CompoundTag ngiw) {
        int coreCount = 0, reCount = 0, dmgCount = 0, spdCount = 0;
        String special = "";

        for (int i = 0; i < 5; i++) {
            String idStr = getSlotModuleId(ngiw, i);
            int cnt = getSlotModuleCount(ngiw, i);
            if (idStr.isEmpty() || cnt <= 0) continue;

            Identifier id = Identifier.tryParse(idStr);
            if (id == null) continue;

            if (id.equals(CORE_ID)) coreCount += cnt;
            else if (id.equals(RE_ID)) reCount += cnt;
            else if (id.equals(DAMAGE_ID)) dmgCount += cnt;
            else if (id.equals(SPEED_ID)) spdCount += cnt;
            else if (id.equals(HIGHLAND_ID) || id.equals(COOLING_ID)) special = id.toString();
        }

        ngiw.putInt(NGIW.MAX_ENERGY_BASE_KEY, 10000 + coreCount * 5000);
        ngiw.putInt("atcl_extra_regen", reCount * 40);
        ngiw.putInt("atcl_extra_damage", dmgCount * 4);
        ngiw.putDouble("atcl_extra_speed", spdCount * 0.6);
        if (special.isEmpty()) ngiw.remove("atcl_special_module");
        else ngiw.putString("atcl_special_module", special);

        ngiwItem.writeNGIWNbt(stack, ngiw);

        if (ngiwItem.getEnergy(stack) > ngiwItem.getMaxEnergy(stack)) {
            ngiwItem.setEnergy(stack, ngiwItem.getMaxEnergy(stack));
        }
    }

    public static void handleAction(ServerPlayer player, int slot, String moduleIdStr, boolean remove) {
        if (slot < 0 || slot >= 5) return;

        ItemStack mainHand = player.getMainHandItem();
        if (!(mainHand.getItem() instanceof NGIW ngiwItem)) return;

        Identifier moduleId = Identifier.tryParse(moduleIdStr);
        if (moduleId == null) return;

        CompoundTag ngiw = ngiwItem.getOrCreateNGIWNbt(mainHand);
        String currentId = getSlotModuleId(ngiw, slot);
        int currentCount = getSlotModuleCount(ngiw, slot);

        if (remove) {
            if (!moduleIdStr.equals(currentId) || currentCount <= 0) {
                player.sendOverlayMessage(Component.literal("该槽位没有可拆除的对应模块"));
                return;
            }
            int newCount = currentCount - 1;
            if (newCount <= 0) {
                setSlotModule(ngiw, slot, null, 0);
            } else {
                setSlotModule(ngiw, slot, moduleId, newCount);
            }
            giveBack(player, moduleId, 1);
        } else {
            // 高地与冷却互斥
            if (moduleId.equals(HIGHLAND_ID) && findSlotWithModule(ngiw, COOLING_ID.toString()) != -1) {
                player.sendOverlayMessage(
                        Component.translatable("message.doctor_m_labs.atcl.module_mutex"));
                return;
            }
            if (moduleId.equals(COOLING_ID) && findSlotWithModule(ngiw, HIGHLAND_ID.toString()) != -1) {
                player.sendOverlayMessage(
                        Component.translatable("message.doctor_m_labs.atcl.module_mutex"));
                return;
            }

            int occupiedSlot = findSlotWithModule(ngiw, moduleIdStr);
            if (occupiedSlot != -1 && occupiedSlot != slot) {
                player.sendOverlayMessage(
                        Component.translatable("message.doctor_m_labs.atcl.module_occupied"));
                return;
            }
            if (!currentId.isEmpty() && !currentId.equals(moduleIdStr)) {
                player.sendOverlayMessage(
                        Component.translatable("message.doctor_m_labs.atcl.slot_has_other"));
                return;
            }

            int limit = maxStack(moduleId);
            if (currentCount >= limit) {
                player.sendOverlayMessage(Component.literal("该模块已达当前槽位上限"));
                return;
            }

            if (countInInventory(player, moduleId) <= 0) {
                player.sendOverlayMessage(Component.literal("背包中没有该模块"));
                return;
            }
            if (!consumeFromInventory(player, moduleId, 1)) return;

            setSlotModule(ngiw, slot, moduleId, currentCount + 1);
        }

        recalcDerived(ngiwItem, mainHand, ngiw);

        // 写回主手并同步客户端
        player.setItemSlot(EquipmentSlot.MAINHAND, mainHand);
        player.getInventory().setChanged();
        if (player.containerMenu != null) {
            player.containerMenu.broadcastChanges();
        }
        if (player.connection != null) {
            player.connection.send(new ClientboundContainerSetSlotPacket(
                    player.inventoryMenu.containerId,
                    player.inventoryMenu.getStateId(),
                    36 + player.getInventory().getSelectedSlot(),
                    mainHand
            ));
        }
    }
}