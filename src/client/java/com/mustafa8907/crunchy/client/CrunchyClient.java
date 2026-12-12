package com.mustafa8907.crunchy.client;

import com.mustafa8907.crunchy.client.config.CrunchyConfig;
import net.fabricmc.api.ClientModInitializer;

public class CrunchyClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		CrunchyConfig.load();
	}
}
