package com.mustafa8907.crunchy.client.integration;

import com.mustafa8907.crunchy.client.config.CrunchyConfig;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Crunchy ayar ekrani. ModMenu "Ayarlar" dugmesinden acilir.
 * Widget'lar tek kolon, elle konumlandirilir; ozel cizim yapilmaz
 * (26.4 GUI pipeline'inda Screen arka planini vanilla halleder).
 *
 * Her degisiklik aninda config dosyasina yazilir.
 */
public class CrunchyConfigScreen extends Screen {

    private static final int[] PARTICLE_CHOICES = {0, 4, 8, 12, 16, 32};

    private final Screen parent;

    public CrunchyConfigScreen(Screen parent) {
        super(Component.literal("Crunchy"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int colW = 250;
        int x = cx - colW / 2;
        int y = 40;
        int rowH = 24;

        // Ana anahtar
        addRenderableWidget(CycleButton.onOffBuilder(CrunchyConfig.enabled)
                .create(x, y, colW, 20, Component.literal("Enabled"), (btn, val) -> {
                    CrunchyConfig.enabled = val;
                    CrunchyConfig.save();
                }));

        // Kirilma partikul sayisi: dongusel secici (0 = vanilla)
        addRenderableWidget(cyclerButton(x, y + rowH, colW,
                v -> Component.literal("Break particles: " + (v == 0 ? "vanilla" : v)),
                () -> CrunchyConfig.breakParticleCount,
                v -> CrunchyConfig.breakParticleCount = v));

        // Hit sesi
        addRenderableWidget(CycleButton.onOffBuilder(CrunchyConfig.hitSound)
                .create(x, y + rowH * 2, colW, 20, Component.literal("Hit sound"), (btn, val) -> {
                    CrunchyConfig.hitSound = val;
                    CrunchyConfig.save();
                }));

        // Spawn poof
        addRenderableWidget(CycleButton.onOffBuilder(CrunchyConfig.spawnPoof)
                .create(x, y + rowH * 3, colW, 20, Component.literal("Spawn poof"), (btn, val) -> {
                    CrunchyConfig.spawnPoof = val;
                    CrunchyConfig.save();
                }));

        // Patlama partikulleri (0 = vanilla)
        addRenderableWidget(cyclerButton(x, y + rowH * 4, colW,
                v -> Component.literal("Explosion particles: " + (v == 0 ? "vanilla" : v)),
                () -> CrunchyConfig.explosionParticleCount,
                v -> CrunchyConfig.explosionParticleCount = v));

        // Done dugmesi
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(x, this.height - 32, colW, 20)
                .build());
    }

    /** Sayisal degerleri tikladikca siradaki secenege ceviren dugme. */
    private Button cyclerButton(int x, int y, int w,
            java.util.function.IntFunction<Component> label,
            java.util.function.IntSupplier getter,
            java.util.function.IntConsumer setter) {
        Button button = Button.builder(label.apply(getter.getAsInt()), b -> {
            int next = nextChoice(getter.getAsInt());
            setter.accept(next);
            CrunchyConfig.save();
            b.setMessage(label.apply(next));
        }).bounds(x, y, w, 20).build();
        return button;
    }

    private static int nextChoice(int current) {
        for (int i = 0; i < PARTICLE_CHOICES.length; i++) {
            if (PARTICLE_CHOICES[i] == current) {
                return PARTICLE_CHOICES[(i + 1) % PARTICLE_CHOICES.length];
            }
        }
        return PARTICLE_CHOICES[2]; // listede yoksa varsayilan 8'e don
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            // 26.4: setScreen yerine setScreenAndShow
            this.minecraft.setScreenAndShow(parent);
        }
    }
}
