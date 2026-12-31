package com.doctor_m_labs.item.ngiw;

import com.doctor_m_labs.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.AABB;

public class NGIWHItem extends NGIW {

    public NGIWHItem(Item.Properties properties) {
        super(properties.rarity(Rarity.EPIC),
                "NGIW-07",
                30f,
                1.2f,
                10000,
                0.90f,
                "message.doctor_m.ngiwh.description");
    }

    @Override
    public ItemStack getSwitchedItem(ServerPlayer player, ItemStack currentStack, int sector) {
        if (sector == 0) {
            return currentStack;
        } else if (sector == 1) {
            return onSwitchU(player, currentStack);
        } else if (sector == 2) {
            return createSwitchedStack(currentStack, ModItems.NGIWLItem);
        }
        return ItemStack.EMPTY;
    }

    public ItemStack onSwitchU(ServerPlayer player, ItemStack stack) {
        return createSwitchedStack(stack, ModItems.NGIWAItem);
    }

    @Override
    public float getEnergyCostPerDamage() {
        return 10.0f;
    }

    @Override
    public void onSkillPressed(ServerPlayer player, ItemStack stack) {
        int cd = getSkillCooldown(stack);
        if (cd > 0) return;
        if (getEnergy(stack) < NGIWH_SKILL_COST) {
            player.sendSystemMessage(Component.translatable("message.doctor_m.sar.skill_low_energy")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }

        setEnergy(stack, getEnergy(stack) - NGIWH_SKILL_COST);

        AABB box = player.getBoundingBox().inflate(NGIWH_SKILL_RADIUS);
        ServerLevel level = (ServerLevel)player.level();
        level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player)
                .forEach(entity -> {
                    entity.hurtTime = 0;
                    entity.setInvulnerableTime(0);
                    entity.hurt(player.damageSources().playerAttack(player), NGIWH_SKILL_DAMAGE);

                    level.sendParticles(
                            ParticleTypes.SWEEP_ATTACK,
                            entity.getX(), entity.getY() + entity.getBbHeight() / 2, entity.getZ(),
                            1, 0.0, 0.0, 0.0, 0.0);
                    level.sendParticles(
                            ParticleTypes.CRIT,
                            entity.getX(), entity.getY() + entity.getBbHeight(), entity.getZ(),
                            1, 0.0, 0.5, 0.0, 0.0);
                });

        for (int i = 0; i < 36; i++) {
            double angle = Math.toRadians(i * 10);
            double x = player.getX() + Math.cos(angle) * NGIWH_SKILL_RADIUS;
            double z = player.getZ() + Math.sin(angle) * NGIWH_SKILL_RADIUS;
            level.sendParticles(
                    ParticleTypes.SWEEP_ATTACK,
                    x, player.getY() + 0.5, z,
                    1, 0.0, 0.0, 0.0, 0.1);
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0f, 1.0f);

        int finalCd = NGIWH_SKILL_COOLDOWN;
        if (isCoreActive(stack)) finalCd -= 40;
        setSkillCooldown(stack, finalCd);
    }



    private static void copyCustomData(ItemStack from, ItemStack to) {
        CustomData data = from.get(DataComponents.CUSTOM_DATA);
        if (data != null) {
            to.set(DataComponents.CUSTOM_DATA, CustomData.of(data.copyTag()));
        }
    }
}