package com.doctor_m_labs;

import com.doctor_m_labs.block.ModBlockEntities;
import com.doctor_m_labs.block.ModBlocks;
import com.doctor_m_labs.entities.ModEntities;
import com.doctor_m_labs.item.ModCreativeTabs;
import com.doctor_m_labs.item.ModItems;
import com.doctor_m_labs.menu.ModMenus;
import com.doctor_m_labs.network.ModNetworking;
import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Doctor_m_labs implements ModInitializer {
	public static final String MOD_ID = "doctor_m_labs";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
        ModBlocks.register();
        ModBlockEntities.register();
        ModItems.register();
        ModEntities.register();
        ModNetworking.register();
        ModMenus.register();
        ModCreativeTabs.register();
		LOGGER.info("Hello Fabric world!");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
