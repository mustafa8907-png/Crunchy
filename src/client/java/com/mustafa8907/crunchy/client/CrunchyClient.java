package com.mustafa8907.crunchy.client;

import com.mustafa8907.crunchy.client.command.CrunchyCommands;
import com.mustafa8907.crunchy.client.config.CrunchyConfig;
import com.mustafa8907.crunchy.client.hit.HitVignette;
import com.mustafa8907.crunchy.client.spawn.SpawnAnimations;
import net.fabricmc.api.ClientModInitializer;

public class CrunchyClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		CrunchyConfig.load();
		HitVignette.register();
		SpawnAnimations.register();
		CrunchyCommands.register();
	}
}
