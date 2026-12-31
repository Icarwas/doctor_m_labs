package com.doctor_m_labs.client.screen;

import com.doctor_m_labs.client.input.ModKeyBindings;
import com.doctor_m_labs.item.ModItems;
import com.doctor_m_labs.network.WeaponSwitchPayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class WeaponSwitchScreen extends Screen {

    private static final int RADIUS = 80;
    private static final int SECTORS = 3;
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

    private void closeAndSwitch(boolean executeSwitch) {
        if (hasClosed) return;
        hasClosed = true;

        if (executeSwitch) {
            double centerX = this.width / 2.0;
            double centerY = this.height / 2.0;
            double dx = lastMouseX - centerX;
            double dy = lastMouseY - centerY;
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

        // 直接用 Screen 传入的 GUI 坐标
        this.lastMouseX = mouseX;
        this.lastMouseY = mouseY;

        int centerX = this.width / 2;
        int centerY = this.height / 2;

        double dx = mouseX - centerX;
        double dy = mouseY - centerY;
        double distance = Math.sqrt(dx * dx + dy * dy);
        int hoveredSector = -1;

        if (distance <= RADIUS) {
            double angle = Math.toDegrees(Math.atan2(dy, dx)) + 90;
            if (angle < 0) angle += 360;
            hoveredSector = (int) (angle / (360.0 / SECTORS)) % SECTORS;
        }

        drawWheel(graphics, centerX, centerY, hoveredSector);

        // 图标 + 上方硬编码名称
        for (int i = 0; i < SECTORS; i++) {
            boolean isHovered = (i == hoveredSector);
            int textColor = isHovered ? 0xFFFFFFFF : 0xFFAAAAAA;

            double midAngle = (i * (360.0 / SECTORS)) + (180.0 / SECTORS);
            double rad = Math.toRadians(midAngle - 90);
            int iconX = centerX + (int) (Math.cos(rad) * (RADIUS * 0.55));
            int iconY = centerY + (int) (Math.sin(rad) * (RADIUS * 0.55));

            ItemStack stack = getWeaponStack(i);

            graphics.pose().pushMatrix();
            graphics.pose().translate(iconX, iconY + 2);
            graphics.pose().scale(1.5f, 1.5f);
            graphics.item(stack, -8, -8);
            graphics.itemDecorations(this.font, stack, -8, -8);
            graphics.pose().popMatrix();

            String text = getWeaponName(i);
            graphics.centeredText(this.font, text, iconX, iconY - 18, textColor);
        }
    }

    private void drawWheel(GuiGraphicsExtractor graphics, int cx, int cy, int hoveredSector) {
        final int color0 = (hoveredSector == 0) ? 0xFFFFFFFF : 0x80000000;
        final int color1 = (hoveredSector == 1) ? 0xFFFFFFFF : 0x80000000;
        final int color2 = (hoveredSector == 2) ? 0xFFFFFFFF : 0x80000000;

        double sqrt3 = Math.sqrt(3.0);

        for (int row = -RADIUS; row < RADIUS; row++) {
            double yOff = row + 0.5;
            double hx = Math.sqrt(RADIUS * RADIUS - yOff * yOff);
            if (hx <= 0) continue;

            int y = cy + row;
            double xL = cx - hx;
            double xR = cx + hx;

            if (yOff <= 0) {
                // 上半部：左 SAR-09(扇区2)，右 SAR-07(扇区0)
                fillSpanAA(graphics, y, xL, cx, color2, true, false);
                fillSpanAA(graphics, y, cx, xR, color0, false, true);
            } else {
                // 下半部：中间 SAR-08(扇区1)，两侧 SAR-09 / SAR-07
                double boundary = sqrt3 * yOff;

                if (boundary >= hx) {
                    fillSpanAA(graphics, y, xL, xR, color1, true, true);
                } else {
                    double xBLeft = cx - boundary;
                    double xBRight = cx + boundary;

                    // 内部分界取整避免重叠
                    int splitLeft = (int) Math.round(xBLeft);
                    int splitRight = (int) Math.round(xBRight);

                    int outerLeft = (int) Math.ceil(xL);
                    int outerRight = (int) Math.floor(xR);

                    fillSpanAA(graphics, y, xL, splitLeft, color2, true, false);
                    if (splitRight > splitLeft) {
                        graphics.fill(splitLeft, y, splitRight, y + 1, color1);
                    }
                    fillSpanAA(graphics, y, splitRight, xR, color0, false, true);
                }
            }
        }
    }

    /** 两端带 1px 覆盖率抗锯齿的水平填充；内部分界不启用 AA 防止叠色 */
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
            if (cov > 0.02) {
                int a = (int) Math.round(alpha * cov);
                graphics.fill(px, y, px + 1, y + 1, (a << 24) | rgb);
            }
        }

        if (aaRight) {
            int px = (int) Math.floor(x2);
            double cov = Math.min(1.0, Math.max(0.0, x2 - innerRight));
            if (cov > 0.02) {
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