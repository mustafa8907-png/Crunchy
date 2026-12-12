package com.mustafa8907.crunchy.client.hit;

import com.mustafa8907.crunchy.client.config.CrunchyConfig;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderTickCounter;

/**
 * Vurus vinyeti: hasar alindiginda ekranin kenarlarinda yumusak kirmizi cerceve.
 * Vanila'nin ekran ortasini kaplayan sert kirmizi flaşina nazik alternatif.
 *
 * Sifir FPS maliyeti: sadece hurtTime > 0 iken (hasar sonrasi ~10 tick)
 * bir kac rect cizer, gerisi hicbir sey yapmaz.
 */
public class HitVignette {

    private static final int FRAME_LAYERS = 4;
    private static final int FRAME_STEP = 6;

    public static void register() {
        HudRenderCallback.EVENT.register(HitVignette::render);
    }

    private static void render(GuiGraphics graphics, RenderTickCounter tickCounter) {
        if (!CrunchyConfig.enabled || !CrunchyConfig.hitVignette) {
            return;
        }

        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.hurtTime <= 0) {
            return;
        }

        // hurtTime 10 -> 0 arasi; yeni hasar = daha belirgin cerceve
        float strength = player.hurtTime / 10.0f;
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();

        for (int layer = 0; layer < FRAME_LAYERS; layer++) {
            int inset = layer * FRAME_STEP;
            int alpha = (int) (90 * strength * (1.0f - layer / (float) FRAME_LAYERS));
            if (alpha <= 0) continue;
            int color = (alpha << 24) | 0xAA0000; // yariseffaf kirmizi

            // ust, alt, sol, sag seritleri
            graphics.fill(inset, inset, width - inset, inset + FRAME_STEP, color);
            graphics.fill(inset, height - inset - FRAME_STEP, width - inset, height - inset, color);
            graphics.fill(inset, inset + FRAME_STEP, inset + FRAME_STEP, height - inset - FRAME_STEP, color);
            graphics.fill(width - inset - FRAME_STEP, inset + FRAME_STEP, width - inset, height - inset - FRAME_STEP, color);
        }
    }
}
