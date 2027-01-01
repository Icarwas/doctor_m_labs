package com.doctor_m_labs.entities;

import com.doctor_m_labs.entities.ATCLPowerCoreEntity;
import mosslib.core.api.AutoRegister;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

import java.util.function.Function;

public final class ModEntities {
    private ModEntities() {}

    public static final EntityType<ATCLPowerCoreEntity> ATCL_POWER_CORE = AutoRegister.entity(
            "doctor_m_labs",
            "atcl_power_core",
            (Function<net.minecraft.resources.ResourceKey<EntityType<?>>, EntityType<ATCLPowerCoreEntity>>) key ->
                    EntityType.Builder.<ATCLPowerCoreEntity>of(ATCLPowerCoreEntity::new, MobCategory.MISC)
                            .sized(0.25F, 0.25F)
                            .clientTrackingRange(4)
                            .updateInterval(10)
                            .build(key)
    );

    public static void register() {
        AutoRegister.entities(ModEntities.class);
    }
}