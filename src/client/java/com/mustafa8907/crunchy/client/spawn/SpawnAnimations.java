package com.mustafa8907.crunchy.client.spawn;

import com.mustafa8907.crunchy.client.config.CrunchyConfig;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;

/**
 * Spawn animasyonu: bir oyuncu bizim gorus alanimizda yuklendiginde
 * (yeni girdi, chunk ile geldi) kucuk ve yumusak bir bulut pufu.
 *
 * Sadece oyunculara uygulanir: chunk yuklemesinde mob'lar surekli
 * "yuklenir", onlara efekt yapmak surekli puf demek olur.
 */
public class SpawnAnimations {

    private static final int POOF_COUNT = 6;

    public static void register() {
        ClientEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (!CrunchyConfig.enabled || !CrunchyConfig.spawnPoof) {
                return;
            }
            if (!(world instanceof ClientLevel level) || !(entity instanceof Player)) {
                return;
            }
            // chunk yuklenirken tekrar tekrar tetiklenmesin diye hafiflik:
            // 6 partikul, ses yok. Gorunurluk elverissiz olursa config'den kapanir.
            for (int i = 0; i < POOF_COUNT; i++) {
                double angle = (Math.PI * 2 * i) / POOF_COUNT;
                double ox = Math.cos(angle) * 0.35;
                double oz = Math.sin(angle) * 0.35;
                level.addParticle(
                        ParticleTypes.CLOUD,
                        entity.getX() + ox, entity.getY() + 0.2, entity.getZ() + oz,
                        ox * 0.5, 0.05, oz * 0.5
                );
            }
        });
    }
}
