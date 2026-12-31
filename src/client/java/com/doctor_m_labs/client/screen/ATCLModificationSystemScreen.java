package com.doctor_m_labs.client.screen;

import com.doctor_m_labs.item.ngiw.NGIW;
import com.doctor_m_labs.menu.ATCLModificationSystemMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class ATCLModificationSystemScreen extends AbstractContainerScreen<ATCLModificationSystemMenu> {

    private static final int COLOR_BORDER = 0xFF111111;

    public ATCLModificationSystemScreen(ATCLModificationSystemMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 400, 260);
        this.titleLabelX = 9999;
        this.inventoryLabelY = 9999;
    }

    @Override
    protected void init() {
        super.init();
        this.leftPos = (this.width - this.imageWidth) / 2;
        this.topPos = (this.height - this.imageHeight) / 2;
    }

    private void drawBorder(GuiGraphicsExtractor graphics, int x, int y, int w, int h, int color) {
        graphics.fill(x, y, x + w, y + 1, color);
        graphics.fill(x, y + h - 1, x + w, y + h, color);
        graphics.fill(x, y, x + 1, y + h, color);
        graphics.fill(x + w - 1, y, x + w, y + h, color);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int x = this.leftPos;
        int y = this.topPos;

        graphics.fillGradient(x, y, x + this.imageWidth, y + this.imageHeight, 0xFFEEEEEE, 0xFFA0A0A0);
        drawBorder(graphics, x, y, this.imageWidth, this.imageHeight, COLOR_BORDER);

        for (int i = 0; i < 5; i++) {
            int sx = x + 61 + i * 65;
            int sy = y + 40;

            graphics.fill(sx - 1, sy - 1, sx + 17, sy + 17, 0xFF888888);
            drawBorder(graphics, sx - 1, sy - 1, 18, 18, COLOR_BORDER);

            if (mouseX >= sx - 1 && mouseX <= sx + 17 && mouseY >= sy - 1 && mouseY <= sy + 17) {
                drawBorder(graphics, sx - 2, sy - 2, 20, 20, 0xFF00BFFF);
            }
        }

        ItemStack mainHand = ItemStack.EMPTY;
        if (this.minecraft != null && this.minecraft.player != null) {
            mainHand = this.minecraft.player.getMainHandItem();
        }

        int iconCenterX = x + 85;
        int iconCenterY = y + 140;

        if (!mainHand.isEmpty()) {
            graphics.pose().pushMatrix();
            graphics.pose().translate(iconCenterX, iconCenterY);
            graphics.pose().scale(4.0f, 4.0f);
            graphics.item(mainHand, -8, -8);
            graphics.pose().popMatrix();

            String nameStr = mainHand.getHoverName().getString();
            if (this.font.width(nameStr) > 120) {
                nameStr = this.font.plainSubstrByWidth(nameStr, 115) + "...";
            }
            int nameWidth = this.font.width(nameStr);
            graphics.text(this.font, nameStr, iconCenterX - nameWidth / 2, y + 180, 0xFF00BFFF, false);

            if (mainHand.getItem() instanceof NGIW ngiw) {
                int maxE = ngiw.getMaxEnergy(mainHand);
                double extraSpeed = ngiw.getOrCreateNGIWNbt(mainHand).getDoubleOr("atcl_extra_speed", 0.0);
                int extraRegen = ngiw.getOrCreateNGIWNbt(mainHand).getIntOr("atcl_extra_regen", 0);
                int extraDamage = ngiw.getOrCreateNGIWNbt(mainHand).getIntOr("atcl_extra_damage", 0);

                Component energyText = Component.translatable("gui.doctor_m_labs.atcl.max_energy", maxE);
                Component regenText = Component.translatable("gui.doctor_m_labs.atcl.extra_regen", extraRegen * 20);
                Component damageText = Component.translatable("gui.doctor_m_labs.atcl.extra_damage", extraDamage);
                Component speedText = Component.translatable("gui.doctor_m_labs.atcl.extra_speed", String.format("%.1f", extraSpeed));

                drawCenteredScaledText(graphics, energyText, x + 70, y + 64, 0xFF009900);
                drawCenteredScaledText(graphics, regenText, x + 70 + 65, y + 64, 0xFFAA00AA);
                drawCenteredScaledText(graphics, damageText, x + 70 + 65 * 2, y + 64, 0xFFFF0000);
                drawCenteredScaledText(graphics, speedText, x + 70 + 65 * 3, y + 64, 0xFF0055AA);
            }
        } else {
            String noWeapon = Component.translatable("gui.doctor_m_labs.atcl.no_weapon").getString();
            int nameWidth = this.font.width(noWeapon);
            graphics.text(this.font, noWeapon, iconCenterX - nameWidth / 2, y + 180, 0xFFE50000, false);
        }

        int invX = x + 205;
        int invY = y + 100;

        graphics.fillGradient(invX - 10, invY - 10, invX + 172, invY + 88, 0xFFEEEEEE, 0xFFA0A0A0);
        drawBorder(graphics, invX - 10, invY - 10, 182, 98, COLOR_BORDER);

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                int bx = invX + j * 18;
                int by = invY + i * 18;
                graphics.fill(bx, by, bx + 18, by + 18, 0xFF888888);
                drawBorder(graphics, bx, by, 18, 18, COLOR_BORDER);
            }
        }
        for (int j = 0; j < 9; j++) {
            int bx = invX + j * 18;
            int by = invY + 64;
            graphics.fill(bx, by, bx + 18, by + 18, 0xFF888888);
            drawBorder(graphics, bx, by, 18, 18, COLOR_BORDER);
        }
    }

    private void drawCenteredScaledText(GuiGraphicsExtractor graphics, Component text, int centerX, int y, int color) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(centerX, y);
        graphics.pose().scale(0.75f, 0.75f);
        int width = this.font.width(text);
        graphics.text(this.font, text, -width / 2, 0, color, false);
        graphics.pose().popMatrix();
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
    }
}