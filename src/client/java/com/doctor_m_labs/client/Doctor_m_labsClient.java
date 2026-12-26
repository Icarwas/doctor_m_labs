package com.doctor_m_labs.client;

import com.doctor_m_labs.client.input.ModKeyBindings;
import com.doctor_m_labs.client.input.SarKeyHandler;
import net.fabricmc.api.ClientModInitializer;

public class Doctor_m_labsClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
        ModKeyBindings.register();
        SarKeyHandler.register();
	}
}