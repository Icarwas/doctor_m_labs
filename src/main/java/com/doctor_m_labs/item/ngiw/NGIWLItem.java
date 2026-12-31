package com.doctor_m_labs.item.ngiw;

import com.doctor_m_labs.item.ModItems;
import com.doctor_m_labs.network.InvertScreenNetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class NGIWLItem extends NGIW {

    public NGIWLItem(Item.Properties properties) {
        super(properties.rarity(Rarity.EPIC),
                "SAR-09L",
                20f,
                2.8f,
                10000,
                0.80f,
                "message.doctor_m.NGIWL.description");
    }

    @Override
    public float getEnergyCostPerDamage() {
        return 50.0f;
    }

    @Override
    public ItemStack getSwitchedItem(ServerPlayer player, ItemStack currentStack, int sector) {
        if (sector == 0) {
            return createSwitchedStack(currentStack, ModItems.NGIWHItem);
        } else if (sector == 1) {
            return onSwitchI(player, currentStack);
        } else if (sector == 2) {
            return currentStack;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack onSwitchI(ServerPlayer player, ItemStack stack) {
        return createSwitchedStack(stack, ModItems.NGIWAItem);
    }

    @Override
    public ItemStack onSwitchU(ServerPlayer player, ItemStack stack) {
        return null;
    }

    @Override
    public void onSkillPressed(ServerPlayer player, ItemStack stack) {
        int cd = getSkillCooldown(stack);
        if (cd > 0) return;
        if (getEnergy(stack) < NGIWL_SKILL_COST) {
            player.sendOverlayMessage(Component.translatable("message.doctor_m.ngiw.skill_low_energy")
                    .withStyle(ChatFormatting.RED));
            return;
        }

        setEnergy(stack, getEnergy(stack) - NGIWL_SKILL_COST);

        Vec3 eyePos = player.position().add(0.0, player.getEyeHeight(), 0.0);
        Vec3 look = player.getViewVector(1.0f);
        Vec3 end = eyePos.add(look.scale(NGIWL_SKILL_DASH));

        HitResult result = player.level().clip(new ClipContext(
                eyePos, end,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                player
        ));

        Vec3 targetPos = (result.getType() == HitResult.Type.BLOCK)
                ? result.getLocation().subtract(look.scale(0.5))
                : end;

        spawnBurstParticles(player, player.getX(), player.getY() + 1.0, player.getZ());

        Vec3 start = player.position().add(0.0, player.getEyeHeight() - 0.5, 0.0);
        Vec3 endVec = targetPos.add(0.0, 0.5, 0.0);
        double distance = start.distanceTo(endVec);
        int steps = Math.max((int) (distance * 4), 1);

        ServerLevel level = (ServerLevel) player.level();
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            double x = start.x + (endVec.x - start.x) * t;
            double y = start.y + (endVec.y - start.y) * t;
            double z = start.z + (endVec.z - start.z) * t;

            if (i % 2 == 0) {
                level.sendParticles(ParticleTypes.PORTAL, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
            } else {
                level.sendParticles(ParticleTypes.END_ROD, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
            }

            if (i % 3 == 0) {
                level.sendParticles(
                        ParticleTypes.CLOUD, x, y, z, 1,
                        (Math.random() - 0.5) * 0.2,
                        (Math.random() - 0.5) * 0.2,
                        (Math.random() - 0.5) * 0.2, 0.0);
            }
        }

        spawnBurstParticles(player, targetPos.x, targetPos.y + 1.0, targetPos.z);

        player.teleportTo(targetPos.x, targetPos.y, targetPos.z);
        player.fallDistance = 0f;

        InvertScreenNetwork.sendInvertScreenPacket(player, 10);

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 1.0f);

        int finalCd = NGIWL_SKILL_COOLDOWN;
        if (isCoreActive(stack)) finalCd -= 20;
        finalCd = Math.max(finalCd, 0);
        setSkillCooldown(stack, finalCd);
    }

    private void spawnBurstParticles(ServerPlayer player, double x, double y, double z) {
        ServerLevel level = (ServerLevel) player.level();
        for (int i = 0; i < 20; i++) {
            double angle = Math.toRadians(i * 18);
            double radius = 0.8;
            double px = x + Math.cos(angle) * radius;
            double pz = z + Math.sin(angle) * radius;
            level.sendParticles(ParticleTypes.END_ROD, px, y, pz, 1, 0.0, 0.1, 0.0, 0.0);
        }
        level.sendParticles(
                player, ColorParticleOption.create(ParticleTypes.FLASH, 0xFFFFFF), true, true, x, y, z, 1, 0.0, 0.0, 0.0, 1.0);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y, z, 8, 0.3, 0.2, 0.3, 0.05);
    }
}