package com.mustafa8907.crunchy.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Crunchy ayarlari. config/crunchy.json dosyasindan yuklenir.
 * Ekran uzerinden duzenleme (ModMenu) v2'de eklenecek; simdilik dosya yeterli.
 */
public class CrunchyConfig {

    /** Modun tamamini acip kapatir. */
    public static boolean enabled = true;

    /**
     * "Smart" mod: vanilla blok kirilma efekti ~64 partikul sacar.
     * Biz buradaki sayiya dusurup ayni gorunumu daha az partikulle veririz.
     */
    public static int breakParticleCount = 8;

    /** Hasar alininca ekran kenarlarinda yumusak kirmizi cerceve. */
    public static boolean hitVignette = true;

    /** Oyuncu gorus alanimiza girdiginde bulut pufu. */
    public static boolean spawnPoof = true;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("crunchy.json");

    public static void load() {
        if (!Files.exists(FILE)) {
            save(); // ilk calistirmada varsayilanlari disari yaz
            return;
        }
        try {
            String json = Files.readString(FILE);
            Loaded loaded = GSON.fromJson(json, Loaded.class);
            if (loaded != null) {
                enabled = loaded.enabled;
                breakParticleCount = Math.max(0, Math.min(64, loaded.breakParticleCount));
                hitVignette = loaded.hitVignette;
                spawnPoof = loaded.spawnPoof;
            }
        } catch (Exception e) {
            // Bozuk config dosyasi modu kilitlemesin: varsayilanlarla devam
            System.err.println("[Crunchy] Config okunamadi, varsayilanlar kullaniliyor: " + e.getMessage());
        }
    }

    public static void save() {
        Loaded loaded = new Loaded();
        loaded.enabled = enabled;
        loaded.breakParticleCount = breakParticleCount;
        try {
            Files.writeString(FILE, GSON.toJson(loaded));
        } catch (IOException e) {
            System.err.println("[Crunchy] Config yazilamadi: " + e.getMessage());
        }
    }

    /** Dosyaya yazilacak sekil (public alanlar Gson tarafindan doldurulur). */
    private static class Loaded {
        public boolean enabled = true;
        public int breakParticleCount = 8;
        public boolean hitVignette = true;
        public boolean spawnPoof = true;
    }
}
