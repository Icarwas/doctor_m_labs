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

    public static KeyMapping SKILL_KEY;
    public static KeyMapping CORE_KEY;
    public static KeyMapping SWITCH_KEY;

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

        SWITCH_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.doctor_m_labs.switch",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_G,
                CATEGORY
        ));
    }
}