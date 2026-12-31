package com.doctor_m_labs.client.screen;

import com.doctor_m_labs.client.input.ModKeyBindings;
import com.doctor_m_labs.item.ModItems;
import com.doctor_m_labs.network.WeaponSwitchPayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class WeaponSwitchScreen extends Screen {

    private static final int RADIUS = 80;
    private static final int SECTORS = 3;
    private static final float SUB = 0.25f;          // 1 绘制单位 = 0.25 屏幕像素，4 倍超采样
    private static final int R_SCALED = (int) (RADIUS / SUB); // 320

    private int openTicks = 0;
    private boolean hasClosed = false;
    private double lastMouseX;
    private double lastMouseY;

    public WeaponSwitchScreen() {
        super(Component.literal("Weapon Switch"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        openTicks++;

        if (openTicks > 4 && !hasClosed) {
            int keyCode = InputConstants.getKey(ModKeyBindings.SWITCH_WEAPON_KEY.saveString()).getValue();
            boolean physicallyPressed = InputConstants.isKeyDown(keyCode);
            boolean escPressed = InputConstants.isKeyDown(InputConstants.KEY_ESCAPE);

            if (!physicallyPressed || escPressed) {
                closeAndSwitch(!escPressed);
            }
        }
    }

    private double[] getScaledMouse() {
        Minecraft mc = Minecraft.getInstance();
        double x = mc.mouseHandler.xpos() * (double) this.width / (double) mc.getWindow().getWidth();
        double y = mc.mouseHandler.ypos() * (double) this.height / (double) mc.getWindow().getHeight();
        return new double[]{x, y};
    }

    private void closeAndSwitch(boolean executeSwitch) {
        if (hasClosed) return;
        hasClosed = true;

        if (executeSwitch) {
            double centerX = this.width / 2.0;
            double centerY = this.height / 2.0;
            double[] m = getScaledMouse();
            double dx = m[0] - centerX;
            double dy = m[1] - centerY;
            double distance = Math.sqrt(dx * dx + dy * dy);

            if (distance <= RADIUS) {
                double angle = Math.toDegrees(Math.atan2(dy, dx)) + 90;
                if (angle < 0) angle += 360;
                int sector = (int) (angle / (360.0 / SECTORS)) % SECTORS;
                ClientPlayNetworking.send(new WeaponSwitchPayload(sector));
            }
        }
        this.onClose();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        double[] m = getScaledMouse();
        this.lastMouseX = m[0];
        this.lastMouseY = m[1];

        int centerX = this.width / 2;
        int centerY = this.height / 2;

        double dx = lastMouseX - centerX;
        double dy = lastMouseY - centerY;
        double distance = Math.sqrt(dx * dx + dy * dy);
        int hoveredSector = -1;

        if (distance <= RADIUS) {
            double angle = Math.toDegrees(Math.atan2(dy, dx)) + 90;
            if (angle < 0) angle += 360;
            hoveredSector = (int) (angle / (360.0 / SECTORS)) % SECTORS;
        }

        drawSmoothWheel(graphics, centerX, centerY, hoveredSector);

        for (int i = 0; i < SECTORS; i++) {
            boolean isHovered = (i == hoveredSector);
            int textColor = isHovered ? 0xFFFFFFFF : 0xFFAAAAAA;

            double midAngle = (i * (360.0 / SECTORS)) + (180.0 / SECTORS);
            double rad = Math.toRadians(midAngle - 90);
            int iconX = centerX + (int) Math.round(Math.cos(rad) * (RADIUS * 0.55));
            int iconY = centerY + (int) Math.round(Math.sin(rad) * (RADIUS * 0.55));

            ItemStack stack = getWeaponStack(i);

            // 用整数倍 2.0f 缩放，保证像素清晰不糊
            graphics.pose().pushMatrix();
            graphics.pose().translate(iconX, iconY + 2);
            graphics.pose().scale(2.0f, 2.0f);
            graphics.item(stack, -8, -8);
            graphics.itemDecorations(this.font, stack, -8, -8);
            graphics.pose().popMatrix();

            String text = getWeaponName(i);
            graphics.centeredText(this.font, text, iconX, iconY - 18, textColor);
        }
    }

    private void drawSmoothWheel(GuiGraphicsExtractor graphics, int cx, int cy, int hoveredSector) {
        final int color0 = (hoveredSector == 0) ? 0xFFFFFFFF : 0x80000000;
        final int color1 = (hoveredSector == 1) ? 0xFFFFFFFF : 0x80000000;
        final int color2 = (hoveredSector == 2) ? 0xFFFFFFFF : 0x80000000;

        double sqrt3 = Math.sqrt(3.0);

        graphics.pose().pushMatrix();
        graphics.pose().translate(cx, cy);
        graphics.pose().scale(SUB, SUB);

        int R = R_SCALED;

        for (int row = -R; row < R; row++) {
            double yOff = row + 0.5;
            double hx = Math.sqrt((double) R * R - yOff * yOff);
            if (hx <= 0) continue;

            double xL = -hx;
            double xR = hx;

            if (yOff <= 0) {
                // 上半圆：左扇区 2，右扇区 0
                fillSpanAA(graphics, row, xL, 0, color2, true, false);
                fillSpanAA(graphics, row, 0, xR, color0, false, true);
            } else {
                // 下半圆：中间扇区 1，两侧扇区 2 / 0
                double boundary = sqrt3 * yOff;

                if (boundary >= hx) {
                    fillSpanAA(graphics, row, xL, xR, color1, true, true);
                } else {
                    int splitLeft = (int) Math.round(-boundary);
                    int splitRight = (int) Math.round(boundary);

                    fillSpanAA(graphics, row, xL, splitLeft, color2, true, false);
                    if (splitRight > splitLeft) {
                        graphics.fill(splitLeft, row, splitRight, row + 1, color1);
                    }
                    fillSpanAA(graphics, row, splitRight, xR, color0, false, true);
                }
            }
        }

        graphics.pose().popMatrix();
    }

    private void fillSpanAA(GuiGraphicsExtractor graphics, int y, double x1, double x2,
                            int color, boolean aaLeft, boolean aaRight) {
        if (x2 <= x1) return;

        int alpha = (color >>> 24) & 0xFF;
        int rgb = color & 0xFFFFFF;

        int innerLeft = (int) Math.ceil(x1);
        int innerRight = (int) Math.floor(x2);

        if (innerLeft < innerRight) {
            graphics.fill(innerLeft, y, innerRight, y + 1, color);
        }

        if (aaLeft) {
            int px = (int) Math.floor(x1);
            double cov = Math.min(1.0, Math.max(0.0, innerLeft - x1));
            if (cov > 0.01) {
                int a = (int) Math.round(alpha * cov);
                graphics.fill(px, y, px + 1, y + 1, (a << 24) | rgb);
            }
        }

        if (aaRight) {
            int px = (int) Math.floor(x2);
            double cov = Math.min(1.0, Math.max(0.0, x2 - innerRight));
            if (cov > 0.01) {
                int a = (int) Math.round(alpha * cov);
                graphics.fill(px, y, px + 1, y + 1, (a << 24) | rgb);
            }
        }
    }

    private ItemStack getWeaponStack(int sector) {
        return switch (sector) {
            case 0 -> new ItemStack(ModItems.NGIWHItem);
            case 1 -> new ItemStack(ModItems.NGIWAItem);
            case 2 -> new ItemStack(ModItems.NGIWLItem);
            default -> ItemStack.EMPTY;
        };
    }

    private String getWeaponName(int sector) {
        return switch (sector) {
            case 0 -> "NGIW-07";
            case 1 -> "NGIW-08";
            case 2 -> "NGIW-09";
            default -> "";
        };
    }
}