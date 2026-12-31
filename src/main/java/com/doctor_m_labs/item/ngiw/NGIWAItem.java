package com.doctor_m_labs.item.ngiw;

import com.doctor_m_labs.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class NGIWAItem extends NGIW {

    public NGIWAItem(Item.Properties properties) {
        super(properties.rarity(Rarity.EPIC),
                "NGIW-08A",
                24f,
                2.0f,
                10000,
                0.85f,
                "message.doctor_m.ngiwa.description");
    }

    @Override
    public ItemStack getSwitchedItem(ServerPlayer player, ItemStack currentStack, int sector) {
        if (sector == 0) {
            return createSwitchedStack(currentStack, ModItems.NGIWHItem);
        } else if (sector == 1) {
            return currentStack;
        } else if (sector == 2) {
            return createSwitchedStack(currentStack, ModItems.NGIWLItem);
        }
        return ItemStack.EMPTY;
    }

    @Override
    public void onSkillPressed(ServerPlayer player, ItemStack stack) {
        int cd = getSkillCooldown(stack);
        if (cd > 0) return;
        if (getEnergy(stack) < NGIWA_SKILL_COST) {
            player.sendOverlayMessage(Component.translatable("message.doctor_m.ngiw.skill_low_energy")
                    .withStyle(ChatFormatting.RED));
            return;
        }

        setEnergy(stack, getEnergy(stack) - NGIWA_SKILL_COST);

        AABB box = player.getBoundingBox().inflate(NGIWA_SKILL_RADIUS);
        ServerLevel level = player.level();
        level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player)
                .forEach(entity -> {
                    entity.hurt(player.damageSources().playerAttack(player), NGIWA_SKILL_DAMAGE);
                    var dir = entity.position().subtract(player.position()).normalize();
                    entity.addDeltaMovement(new Vec3(dir.x * 2.0, 0.5, dir.z * 2.0));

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

        int finalCd = NGIWA_SKILL_COOLDOWN;
        if (isCoreActive(stack)) finalCd -= 40;
        setSkillCooldown(stack, finalCd);
    }
}