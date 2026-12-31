package com.doctor_m_labs.client.input;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public final class ModKeyBindings {
    private ModKeyBindings() {}

    public static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(
                    Identifier.fromNamespaceAndPath("doctor_m_labs", "main")
            );

    public static final int SWITCH_WEAPON_KEY_CODE = InputConstants.KEY_G;

    public static KeyMapping SKILL_KEY;
    public static KeyMapping CORE_KEY;
    public static KeyMapping SWITCH_WEAPON_KEY;
    public static KeyMapping SWITCH_I_KEY;
    public static KeyMapping SWITCH_U_KEY;
    public static KeyMapping ATCL_KEY;

    public static void register() {
        SKILL_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.doctor_m_labs.skill",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_V,
                CATEGORY
        ));

        CORE_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.doctor_m_labs.core",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_R,
                CATEGORY
        ));

        SWITCH_WEAPON_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.doctor_m_labs.switch_weapon",
                InputConstants.Type.KEYBOARD,
                SWITCH_WEAPON_KEY_CODE,
                CATEGORY
        ));

        SWITCH_I_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.doctor_m_labs.sar_switch_i",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_I,
                CATEGORY
        ));

        SWITCH_U_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.doctor_m_labs.sar_switch_u",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_U,
                CATEGORY
        ));

        ATCL_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.doctor_m_labs.passive_m",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_M,
                CATEGORY
        ));

    }
}