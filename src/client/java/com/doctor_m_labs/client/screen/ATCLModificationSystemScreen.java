package com.doctor_m_labs.client.screen;

import com.doctor_m_labs.item.ngiw.NGIW;
import com.doctor_m_labs.menu.ATCLModificationHelper;
import com.doctor_m_labs.menu.ATCLModificationSystemMenu;
import com.doctor_m_labs.network.AtclModuleActionPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public class ATCLModificationSystemScreen extends AbstractContainerScreen<ATCLModificationSystemMenu> {

    private static final int SLOT_SIZE = 24;
    private static final int ROW_HEIGHT = 36;
    private static final int POPUP_WIDTH = 236;

    private int selectedSlot = -1;

    public ATCLModificationSystemScreen(ATCLModificationSystemMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 440, 220);
        this.titleLabelX = 9999;
        this.inventoryLabelY = 9999;
    }

    @Override
    protected void init() {
        super.init();
        this.leftPos = (this.width - this.imageWidth) / 2;
        this.topPos = (this.height - this.imageHeight) / 2;
    }

    private void drawBorder(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y, x + 1, y + h, color);
        g.fill(x + w - 1, y, x + w, y + h, color);
    }

    private ItemStack getWeaponStack() {
        if (this.minecraft == null || this.minecraft.player == null) return ItemStack.EMPTY;
        return this.minecraft.player.getMainHandItem();
    }

    private CompoundTag getReadOnlyNGIWNbt(ItemStack stack) {
        if (stack.isEmpty()) return new CompoundTag();
        CustomData custom = stack.get(DataComponents.CUSTOM_DATA);
        if (custom == null) return new CompoundTag();
        CompoundTag root = custom.copyTag();
        return root.contains(NGIW.NGIW_TAG) ? root.getCompoundOrEmpty(NGIW.NGIW_TAG) : new CompoundTag();
    }

    private boolean isHover(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    /** 进度条填充色 */
    private int getBarColor(String modIdStr) {
        Identifier id = Identifier.tryParse(modIdStr);
        if (id == null) return 0xFF475569;
        if (ATCLModificationHelper.CORE_ID.equals(id)) return 0xFF16A34A;
        if (ATCLModificationHelper.RE_ID.equals(id)) return 0xFFA855F7;
        if (ATCLModificationHelper.DAMAGE_ID.equals(id)) return 0xFFDC2626;
        if (ATCLModificationHelper.SPEED_ID.equals(id)) return 0xFF2563EB;
        if (ATCLModificationHelper.HIGHLAND_ID.equals(id)
                || ATCLModificationHelper.COOLING_ID.equals(id)) return 0xFFEAB308;
        return 0xFF475569;
    }

    /** 文字颜色：和旧版一致，但在浅灰渐变上稍微压深保证可读 */
    private int getTextColor(String modIdStr) {
        Identifier id = Identifier.tryParse(modIdStr);
        if (id == null) return 0xFF555555;
        if (ATCLModificationHelper.CORE_ID.equals(id)) return 0xFF007A00;
        if (ATCLModificationHelper.RE_ID.equals(id)) return 0xFF990099;
        if (ATCLModificationHelper.DAMAGE_ID.equals(id)) return 0xFFCC0000;
        if (ATCLModificationHelper.SPEED_ID.equals(id)) return 0xFF004E9A;
        if (ATCLModificationHelper.HIGHLAND_ID.equals(id)
                || ATCLModificationHelper.COOLING_ID.equals(id)) return 0xFFAA7700;
        return 0xFF333333;
    }

    private void drawCenteredText(GuiGraphicsExtractor g, String text, int cx, int y, int color) {
        int w = this.font.width(text);
        g.text(this.font, text, cx - w / 2, y, color, false);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int x = this.leftPos;
        int y = this.topPos;

        // 旧版风格浅灰渐变面板，无红色外框
        g.fillGradient(x, y, x + this.imageWidth, y + this.imageHeight, 0xFFF2F2F2, 0xFFB2B6BD);
        drawBorder(g, x, y, this.imageWidth, this.imageHeight, 0xFF111111);
        g.fill(x + 1, y + 1, x + this.imageWidth - 1, y + 2, 0x55FFFFFF);

        ItemStack weapon = getWeaponStack();
        NGIW ngiw = null;
        CompoundTag ngiwNbt = new CompoundTag();
        if (!weapon.isEmpty() && weapon.getItem() instanceof NGIW item) {
            ngiw = item;
            ngiwNbt = getReadOnlyNGIWNbt(weapon);
        }

        int barX = x + 48;
        int barW = this.imageWidth - 62;
        int barH = 8;

        for (int i = 0; i < 5; i++) {
            int rowY = y + 14 + i * ROW_HEIGHT;
            int slotX = x + 14;
            int slotY = rowY + 4;

            // 轻微分隔线，替代厚重的行底卡
            if (i > 0) {
                g.fill(x + 10, rowY - 3, x + this.imageWidth - 10, rowY - 2, 0x33000000);
            }

            // 黑色槽位
            g.fill(slotX - 1, slotY - 1, slotX + SLOT_SIZE + 1, slotY + SLOT_SIZE + 1, 0xFF333333);
            g.fill(slotX, slotY, slotX + SLOT_SIZE, slotY + SLOT_SIZE, 0xFF111111);
            drawBorder(g, slotX, slotY, SLOT_SIZE, SLOT_SIZE, 0xFF000000);

            String modIdStr = ATCLModificationHelper.getSlotModuleId(ngiwNbt, i);
            int modCount = ATCLModificationHelper.getSlotModuleCount(ngiwNbt, i);

            if (selectedSlot == i) {
                drawBorder(g, slotX - 2, slotY - 2, SLOT_SIZE + 4, SLOT_SIZE + 4, 0xFFFFAA00);
            } else if (isHover(mouseX, mouseY, slotX, slotY, SLOT_SIZE, SLOT_SIZE)) {
                drawBorder(g, slotX - 2, slotY - 2, SLOT_SIZE + 4, SLOT_SIZE + 4, 0xFF00BFFF);
            }

            double progress = 0.0;
            String lineText = Component.translatable("gui.doctor_m_labs.atcl.empty_slot").getString();
            boolean hasModule = false;

            if (ngiw != null && !modIdStr.isEmpty() && modCount > 0) {
                hasModule = true;
                Identifier modId = Identifier.tryParse(modIdStr);
                if (modId != null) {
                    Item modItem = BuiltInRegistries.ITEM.getValue(modId);
                    if (modItem != null) {
                        g.pose().pushMatrix();
                        g.pose().translate(slotX + 4, slotY + 4);
                        g.item(new ItemStack(modItem, modCount), 0, 0);
                        g.pose().popMatrix();
                    }
                }

                if (modIdStr.equals(ATCLModificationHelper.CORE_ID.toString())) {
                    int energy = ngiwNbt.getIntOr(NGIW.ENERGY_KEY, 0);
                    int maxE = Math.max(1, ngiwNbt.getIntOr(NGIW.MAX_ENERGY_BASE_KEY, 10000));
                    progress = Math.min(1.0, energy / (double) maxE);
                    lineText = Component.translatable("gui.doctor_m_labs.atcl.core_bonus", modCount * 5000).getString();
                } else if (modIdStr.equals(ATCLModificationHelper.RE_ID.toString())) {
                    progress = Math.min(1.0, modCount / (double) ATCLModificationHelper.maxStack(ATCLModificationHelper.RE_ID));
                    lineText = Component.translatable("gui.doctor_m_labs.atcl.re_bonus", modCount * 40).getString();
                } else if (modIdStr.equals(ATCLModificationHelper.DAMAGE_ID.toString())) {
                    float base = ngiw.getBaseDamage();
                    int maxCount = ATCLModificationHelper.maxStack(ATCLModificationHelper.DAMAGE_ID);
                    float maxDmg = base + maxCount * 4f;
                    float curDmg = base + modCount * 4f;
                    progress = Math.min(1.0, curDmg / maxDmg);
                    lineText = Component.translatable("gui.doctor_m_labs.atcl.damage_bonus",
                            modCount * 4, (int) curDmg, (int) maxDmg).getString();
                } else if (modIdStr.equals(ATCLModificationHelper.SPEED_ID.toString())) {
                    progress = Math.min(1.0, modCount / (double) ATCLModificationHelper.maxStack(ATCLModificationHelper.SPEED_ID));
                    lineText = Component.translatable("gui.doctor_m_labs.atcl.speed_bonus",
                            String.format("%.1f", modCount * 0.6)).getString();
                } else if (modIdStr.equals(ATCLModificationHelper.HIGHLAND_ID.toString())) {
                    progress = 1.0;
                    lineText = Component.translatable("gui.doctor_m_labs.atcl.highland_effect").getString();
                } else if (modIdStr.equals(ATCLModificationHelper.COOLING_ID.toString())) {
                    progress = 1.0;
                    lineText = Component.translatable("gui.doctor_m_labs.atcl.cooling_effect").getString();
                }
            }

            // 进度条
            int barY = rowY + 20;
            g.fill(barX - 1, barY - 1, barX + barW + 1, barY + barH + 1, 0xFF3A3F47);
            g.fill(barX, barY, barX + barW, barY + barH, 0xFF23272E);

            int fillW = (int) Math.round(barW * progress);
            if (fillW > 0 && hasModule) {
                int barColor = getBarColor(modIdStr);
                g.fill(barX, barY, barX + fillW, barY + barH, barColor);
                g.fill(barX, barY, barX + fillW, barY + 2, 0x44FFFFFF);
            }

            // 文字直接画在进度条上方，无阴影、无胶囊底
            int textColor = hasModule ? getTextColor(modIdStr) : 0xFF555555;
            drawCenteredText(g, lineText, barX + barW / 2, rowY + 3, textColor);
        }

        if (selectedSlot >= 0) {
            drawPopup(g, mouseX, mouseY, ngiwNbt);
        }
    }

    private void drawPopup(GuiGraphicsExtractor g, int mouseX, int mouseY, CompoundTag ngiwNbt) {
        int popupW = POPUP_WIDTH;
        int popupH = 24 + ATCLModificationHelper.ALL_MODULES.length * 20;
        int popupX = this.leftPos + 42;
        int popupY = this.topPos + 12 + selectedSlot * ROW_HEIGHT;

        if (popupY + popupH > this.topPos + this.imageHeight - 4) {
            popupY = this.topPos + this.imageHeight - popupH - 4;
        }

        g.fill(popupX + 3, popupY + 3, popupX + popupW + 3, popupY + popupH + 3, 0x44000000);
        g.fill(popupX, popupY, popupX + popupW, popupY + popupH, 0xF0181C24);
        drawBorder(g, popupX, popupY, popupW, popupH, 0xFF666666);
        g.fill(popupX + 1, popupY + 1, popupX + popupW - 1, popupY + 2, 0x44FFFFFF);

        g.text(this.font,
                Component.translatable("gui.doctor_m_labs.atcl.select_module").getString(),
                popupX + 10, popupY + 7, 0xFFF0F0F0, false);
        g.fill(popupX + 8, popupY + 19, popupX + popupW - 8, popupY + 20, 0xFF444C58);

        String curId = ATCLModificationHelper.getSlotModuleId(ngiwNbt, selectedSlot);
        int curCount = ATCLModificationHelper.getSlotModuleCount(ngiwNbt, selectedSlot);

        boolean hasHighland = ATCLModificationHelper.findSlotWithModule(ngiwNbt, ATCLModificationHelper.HIGHLAND_ID.toString()) != -1;
        boolean hasCooling = ATCLModificationHelper.findSlotWithModule(ngiwNbt, ATCLModificationHelper.COOLING_ID.toString()) != -1;

        for (int i = 0; i < ATCLModificationHelper.ALL_MODULES.length; i++) {
            Identifier id = ATCLModificationHelper.ALL_MODULES[i];
            String idStr = id.toString();
            int iy = popupY + 23 + i * 20;

            boolean hover = isHover(mouseX, mouseY, popupX + 4, iy, popupW - 8, 18);
            if (hover) {
                g.fill(popupX + 4, iy, popupX + popupW - 4, iy + 18, 0x33FFFFFF);
            }

            Item modItem = BuiltInRegistries.ITEM.getValue(id);
            if (modItem != null) {
                g.pose().pushMatrix();
                g.pose().translate(popupX + 8, iy + 1);
                g.item(new ItemStack(modItem), 0, 0);
                g.pose().popMatrix();
            }

            String name = Component.translatable(ATCLModificationHelper.moduleDisplayKey(id)).getString();
            int occupiedSlot = ATCLModificationHelper.findSlotWithModule(ngiwNbt, idStr);

            boolean mutex = (id.equals(ATCLModificationHelper.HIGHLAND_ID) && hasCooling && !curId.equals(idStr))
                    || (id.equals(ATCLModificationHelper.COOLING_ID) && hasHighland && !curId.equals(idStr));

            int color;
            boolean strikethrough = false;
            String suffix;

            if (mutex) {
                color = 0xFFFFC857;
                suffix = " (互斥)";
            } else if (occupiedSlot != -1 && occupiedSlot != selectedSlot) {
                color = 0xFFFFE066;
                suffix = " (已占用)";
            } else if (occupiedSlot == selectedSlot && curId.equals(idStr)) {
                color = 0xFF66FF88;
                suffix = " x" + curCount + " (左键+/右键-)";
            } else if (!curId.isEmpty() && !curId.equals(idStr)) {
                color = 0xFFFF9E4A;
                suffix = " (槽位已占)";
            } else {
                int invCount = countInventoryClient(id);
                if (invCount <= 0) {
                    color = 0xFF7A828E;
                    strikethrough = true;
                    suffix = " (无)";
                } else {
                    color = 0xFFF5F5F5;
                    suffix = " (背包:" + invCount + ")";
                }
            }

            String line = name + suffix;
            g.text(this.font, line, popupX + 28, iy + 5, color, false);

            if (strikethrough) {
                int tw = this.font.width(line);
                g.fill(popupX + 28, iy + 11, popupX + 28 + tw, iy + 12, 0xFFEE4444);
            }
        }
    }

    private int countInventoryClient(Identifier id) {
        if (this.minecraft == null || this.minecraft.player == null) return 0;
        Item item = BuiltInRegistries.ITEM.getValue(id);
        if (item == null) return 0;
        int total = 0;
        var inv = this.minecraft.player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (!s.isEmpty() && s.getItem() == item) total += s.getCount();
        }
        return total;
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        int mx = (int) event.x();
        int my = (int) event.y();
        int button = event.button();

        if (button == 2) return true;

        if (selectedSlot >= 0) {
            int popupW = POPUP_WIDTH;
            int popupH = 24 + ATCLModificationHelper.ALL_MODULES.length * 20;
            int popupX = this.leftPos + 42;
            int popupY = this.topPos + 12 + selectedSlot * ROW_HEIGHT;
            if (popupY + popupH > this.topPos + this.imageHeight - 4) {
                popupY = this.topPos + this.imageHeight - popupH - 4;
            }

            for (int i = 0; i < ATCLModificationHelper.ALL_MODULES.length; i++) {
                int iy = popupY + 23 + i * 20;
                if (isHover(mx, my, popupX + 4, iy, popupW - 8, 18)) {
                    Identifier id = ATCLModificationHelper.ALL_MODULES[i];
                    boolean remove = (button == 3);
                    ClientPlayNetworking.send(new AtclModuleActionPayload(selectedSlot, id.toString(), remove));
                    return true;
                }
            }
            selectedSlot = -1;
            return true;
        }

        for (int i = 0; i < 5; i++) {
            int rowY = this.topPos + 14 + i * ROW_HEIGHT;
            int slotX = this.leftPos + 14;
            int slotY = rowY + 4;
            if (isHover(mx, my, slotX, slotY, SLOT_SIZE, SLOT_SIZE)) {
                selectedSlot = (selectedSlot == i) ? -1 : i;
                return true;
            }
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
    }
}