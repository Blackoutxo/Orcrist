/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist;

import me.blackout.orcrist.eventBus.EventBus;
import me.blackout.orcrist.systems.Systems;
import me.blackout.orcrist.systems.modules.Modules;
import me.blackout.orcrist.utils.Utils;
import net.fabricmc.api.ModInitializer;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Orcrist implements ModInitializer {
	public static final String MOD_ID = "Orcrist";
	public static final Logger LOG = LoggerFactory.getLogger(MOD_ID);
	public static EventBus EVENT_BUS = new EventBus();

	public static Minecraft mc;

	@Override
	public void onInitialize() {
		LOG.info("Initializing Orcrist");

		// Init global client accessor
		mc = Minecraft.getInstance();

		// Subscribe
		EVENT_BUS.subscribe(this);

		// Init modules
		Modules.init();

		// Load config
		Systems.load();

		// Register necessity
		Utils.register();
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath("orcrist", path);
	}
}
