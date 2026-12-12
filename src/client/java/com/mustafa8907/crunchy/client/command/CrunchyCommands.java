package com.mustafa8907.crunchy.client.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mustafa8907.crunchy.client.config.CrunchyConfig;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.network.chat.Component;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;

/**
 * Oyun ici ayar komutu (tek oyunculu ve izin veren sunucularda):
 * /crunchy toggle         -> modu ac/kapa
 * /crunchy count <0-64>   -> kirilma partikul sayisi
 * /crunchy poof           -> spawn animasyonunu ac/kapa
 * /crunchy vignette       -> vurus vinyetini ac/kapa
 * Ayarlar aninda config dosyasina yazilir.
 */
public class CrunchyCommands {

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            var root = ClientCommandManager.literal("crunchy");

            root.then(ClientCommandManager.literal("toggle").executes(ctx -> {
                CrunchyConfig.enabled = !CrunchyConfig.enabled;
                CrunchyConfig.save();
                feedback(ctx.getSource(), "Crunchy: " + (CrunchyConfig.enabled ? "ON" : "OFF"));
                return 1;
            }));

            root.then(ClientCommandManager.literal("count")
                    .then(argument("particles", IntegerArgumentType.integer(0, 64)).executes(ctx -> {
                        CrunchyConfig.breakParticleCount = IntegerArgumentType.getInteger(ctx, "particles");
                        CrunchyConfig.save();
                        feedback(ctx.getSource(), "Break particles: " + CrunchyConfig.breakParticleCount);
                        return 1;
                    })));

            root.then(ClientCommandManager.literal("poof").executes(ctx -> {
                CrunchyConfig.spawnPoof = !CrunchyConfig.spawnPoof;
                CrunchyConfig.save();
                feedback(ctx.getSource(), "Spawn poof: " + (CrunchyConfig.spawnPoof ? "ON" : "OFF"));
                return 1;
            }));

            root.then(ClientCommandManager.literal("vignette").executes(ctx -> {
                CrunchyConfig.hitVignette = !CrunchyConfig.hitVignette;
                CrunchyConfig.save();
                feedback(ctx.getSource(), "Hit vignette: " + (CrunchyConfig.hitVignette ? "ON" : "OFF"));
                return 1;
            }));

            dispatcher.register(root);
        });
    }

    private static void feedback(net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source, String message) {
        source.sendFeedback(Component.literal("[Crunchy] " + message));
    }
}
