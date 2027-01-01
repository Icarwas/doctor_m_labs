package com.doctor_m_labs.client;

import com.doctor_m_labs.client.input.ModKeyBindings;
import com.doctor_m_labs.client.input.NgiwKeyHandler;
import com.doctor_m_labs.client.network.ClientNetworkHandlers;
import com.doctor_m_labs.client.screen.ATCLModificationSystemScreen;
import com.doctor_m_labs.entities.ModEntities;
import com.doctor_m_labs.menu.ModMenus;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

public class Doctor_m_labsClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
        ModKeyBindings.register();
        NgiwKeyHandler.register();
        ClientNetworkHandlers.register();
        MenuScreens.register(
                ModMenus.ATCL_MODIFICATION_SYSTEM_MENU,
                ATCLModificationSystemScreen::new
        );

        EntityRendererRegistry.register(
                ModEntities.ATCL_POWER_CORE,
                context -> new ThrownItemRenderer<>(context, 1.0F, true));
	}
}