package com.mustafa8907.crunchy.client.hit;

import com.mustafa8907.crunchy.client.config.CrunchyConfig;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvents;

/**
 * Hit sound: hasar aldigin an kisa "tık" sesi (Lunar client tarzi).
 *
 * Render hic kullanmaz, ses olayi only -> sifir FPS maliyeti.
 * Vanilla kirmizi flaşi DEGISTIRMEZ; onun uzerine ince bir geribildirim.
 */
public class HitSound {

    /** hasar yendigi anlari yakalamak icin hurtTime takibi */
    private static int prevHurtTime = 0;

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!CrunchyConfig.enabled || !CrunchyConfig.hitSound) {
                prevHurtTime = 0;
                return;
            }
            LocalPlayer player = client.player;
            if (player == null) {
                prevHurtTime = 0;
                return;
            }

            // hurtTime: hasar aninda 10'a atlar, sonra 0'a duser.
            // 0 -> pozitif gecis = yeni hasar.
            if (prevHurtTime == 0 && player.hurtTime > 0) {
                client.getSoundManager().play(
                        SimpleSoundInstance.forUI(Holder.direct(SoundEvents.EXPERIENCE_ORB_PICKUP), 1.7f, 1.0f)
                );
            }
            prevHurtTime = player.hurtTime;
        });
    }
}
