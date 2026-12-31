package com.doctor_m_labs.menu;

import com.doctor_m_labs.Doctor_m_labs;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.MenuType;

public final class ModMenus {
    private ModMenus() {}

    public static final MenuType<ATCLModificationSystemMenu> ATCL_MODIFICATION_SYSTEM_MENU =
            new MenuType<>(ATCLModificationSystemMenu::new, FeatureFlagSet.of());

    public static void register() {
        Registry.register(
                BuiltInRegistries.MENU,
                Doctor_m_labs.id("atcl_modification_system"),
                ATCL_MODIFICATION_SYSTEM_MENU
        );
    }
}