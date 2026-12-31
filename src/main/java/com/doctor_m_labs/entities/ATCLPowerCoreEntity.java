package com.doctor_m_labs.entities;

import com.doctor_m_labs.entities.ModEntities;
import com.doctor_m_labs.item.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

import java.util.List;

public class ATCLPowerCoreEntity extends ThrowableItemProjectile {

    public ATCLPowerCoreEntity(EntityType<? extends ATCLPowerCoreEntity> type, Level level) {
        super(type, level);
    }

    public ATCLPowerCoreEntity(Level level, LivingEntity owner, ItemStack stack) {
        super(ModEntities.ATCL_POWER_CORE, owner, level, stack);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.ATCL_POWER_CORE;
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        explode();
    }

    private void explode() {
        Level level = this.level();
        if (level.isClientSide()) return;

        level.explode(this, this.getX(), this.getY(), this.getZ(), 6.0F, Level.ExplosionInteraction.BLOCK);

        List<LivingEntity> entities = level.getEntitiesOfClass(
                LivingEntity.class, this.getBoundingBox().inflate(6.0), e -> true);

        for (LivingEntity entity : entities) {
            if (entity.distanceToSqr(this) <= 36.0) {
                if (entity instanceof Player player && player.isCreative()) continue;

                entity.setInvulnerableTime(0);
                entity.hurt(level.damageSources().explosion(this, this.getOwner()), 140.0F);
            }
        }

        this.discard();
    }
}