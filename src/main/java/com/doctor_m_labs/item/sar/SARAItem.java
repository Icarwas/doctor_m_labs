package com.doctor_m_labs.item.sar;

import com.doctor_m_labs.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.awt.Color;
import java.util.List;

public class SARAItem extends SAR{

    public SARAItem() {
        super(new Properties().rarity(Rarity.EPIC),
                "SAR-08A",
                24f,
                2.0f,
                10000,
                0.85f,
                "message.doctor_m.sara.description");
    }

    @Override
    public void onSkillPressed(ServerPlayer player, ItemStack stack) {
        int cd = getSkillCooldown(stack);
        if (cd > 0) return;
        if (getEnergy(stack) < SARA_SKILL_COST) {
            player.sendSystemMessage(Component.translatable("message.doctor_m.sar.skill_low_energy")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }

        setEnergy(stack, getEnergy(stack) - SARA_SKILL_COST);

        AABB box = player.getBoundingBox().inflate(SARA_SKILL_RADIUS);
        ServerLevel level = player.level();
        level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player)
                .forEach(entity -> {
                    entity.hurt(player.damageSources().playerAttack(player), SARA_SKILL_DAMAGE);
                    var dir = entity.position().subtract(player.position()).normalize();
                    entity.addDeltaMovement(new Vec3(dir.x * 2.0, 0.5, dir.z * 2.0));

                    // 移除 entity.hurtMarked = true; 或 entity.hasImpulse = true;

                    // 仅当目标是玩家时，手动发送速度同步包
                    if (entity instanceof ServerPlayer sp) {
                        sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
                    }

                    level.sendParticles(
                            ParticleTypes.POOF,
                            entity.getX(), entity.getY() + 1.0, entity.getZ(),
                            1, 0.0, 0.2, 0.0, 0.0);
                });

        level.sendParticles(
                ParticleTypes.EXPLOSION,
                player.getX(), player.getY() + 1.0, player.getZ(),
                3, 0.5, 0.5, 0.5, 1.0);
        level.sendParticles(
                ParticleTypes.LARGE_SMOKE,
                player.getX(), player.getY() + 1.0, player.getZ(),
                10, 0.8, 0.5, 0.8, 0.05);

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.4f, 1.5f);

        int finalCd = SARA_SKILL_COOLDOWN;
        if (isCoreActive(stack)) finalCd -= 40;
        setSkillCooldown(stack, finalCd);
    }

    @Override
    public ItemStack getSwitchedItem(ServerPlayer player, ItemStack currentStack, int sector) {
        if (sector == 0) {
            ItemStack newStack = new ItemStack(ModItems.SARA);
            copyCustomData(currentStack, newStack);
            return newStack;
        } else if (sector == 1) {
            return currentStack;
        } else if (sector == 2) {
            ItemStack newStack = new ItemStack(ModItems.SARL);
            copyCustomData(currentStack, newStack);
            return newStack;
        }
        return ItemStack.EMPTY;
    }


    private static void copyCustomData(ItemStack from, ItemStack to) {
        CustomData data = from.get(DataComponents.CUSTOM_DATA);
        if (data != null) {
            to.set(DataComponents.CUSTOM_DATA,CustomData.of(data.copyTag()));
        }
    }
}