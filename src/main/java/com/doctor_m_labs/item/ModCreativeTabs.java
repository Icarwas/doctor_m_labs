package com.doctor_m_labs.item;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class ModCreativeTabs {
    private ModCreativeTabs() {}

    public static final CreativeModeTab DOCTORM_LABS_TAB = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            Identifier.fromNamespaceAndPath("doctor_m_labs", "doctorm_labs"),
            CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                    .title(Component.translatable("itemGroup.doctor_m_labs.doctorm_labs"))
                    .icon(() -> new ItemStack(ModItems.NGIWLItem))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.NGIWLItem);
                        output.accept(ModItems.NGIWAItem);
                        output.accept(ModItems.NGIWHItem);

                        output.accept(ModItems.ATCL_POWER_CORE);
                        output.accept(ModItems.ATCL_POWER_RE);
                        output.accept(ModItems.ATCL_DAMAGE_UP);
                        output.accept(ModItems.ATCL_CONSTRUCTION);
                        output.accept(ModItems.ATCL_COOLING);
                        output.accept(ModItems.ATCL_HIGHLAND);
                    })
                    .build()
    );

    public static void register() {
        // 触发类加载，静态字段完成注册
    }
}