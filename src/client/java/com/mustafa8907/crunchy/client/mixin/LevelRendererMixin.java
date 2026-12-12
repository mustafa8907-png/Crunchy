package com.mustafa8907.crunchy.client.mixin;

import com.mustafa8907.crunchy.client.config.CrunchyConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * "Smart" blok kirilma partikulleri.
 *
 * Oyuncu blok karkan oyun her tick ~64 toz partikulu saciyor
 * (LevelRenderer.addDestroyBlockEffect). Biz bu cagriyi yakalayip
 * iptal ediyoruz ve ayni blogun dokusunu tasiyan cok daha az,
 * yonlu partikul saciyoruz. Gorunum benzer, partikul sayisi ~%88 az.
 */
@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {

    @Inject(method = "addDestroyBlockEffect", at = @At("HEAD"), cancellable = true)
    private void crunchy$smartDestroyParticles(BlockPos pos, BlockState state, CallbackInfo ci) {
        if (!CrunchyConfig.enabled || CrunchyConfig.breakParticleCount <= 0) {
            return; // cancel etmiyoruz: vanilla davranis aynen devam
        }

        // Vanilla isini tamamen devraliyoruz
        ci.cancel();

        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }

        // level.random protected oldugu icin kendi rastgele kaynakmiz
        RandomSource random = RandomSource.create();
        int count = CrunchyConfig.breakParticleCount;

        // Blokun merkezinden hafif daginik bir kume: 64 toz yerine 8 yonlu parca
        double cx = pos.getX() + 0.5;
        double cy = pos.getY() + 0.5;
        double cz = pos.getZ() + 0.5;
        BlockParticleOption option = new BlockParticleOption(ParticleTypes.BLOCK, state);

        for (int i = 0; i < count; i++) {
            double ox = random.nextDouble() - 0.5;
            double oy = random.nextDouble() * 0.4;
            double oz = random.nextDouble() - 0.5;
            level.addParticle(
                    option,
                    cx + ox * 0.8, cy + oy - 0.2, cz + oz * 0.8,
                    ox * 0.6, oy * 1.2 + 0.05, oz * 0.6
            );
        }
    }

    /**
     * Patlama efekti: vanilla addExplodeEffect tek bir EXPLOSION_EMITTER
     * uretir (o da onlarca alt partikul acar). Biz devralip ayni noktaya
     * daha az sayida kucuk EXPLOSION partikulu saciyoruz.
     */
    @Inject(method = "addExplodeEffect", at = @At("HEAD"), cancellable = true)
    private void crunchy$smartExplosion(Vec3 pos, ParticleOptions options, CallbackInfo ci) {
        if (!CrunchyConfig.enabled || CrunchyConfig.explosionParticleCount <= 0) {
            return; // vanilla davranis
        }

        ci.cancel();

        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }

        RandomSource random = RandomSource.create();
        int count = CrunchyConfig.explosionParticleCount;

        for (int i = 0; i < count; i++) {
            double ox = random.nextDouble() - 0.5;
            double oy = random.nextDouble() * 0.6;
            double oz = random.nextDouble() - 0.5;
            level.addParticle(
                    ParticleTypes.EXPLOSION,
                    pos.x + ox * 1.2, pos.y + oy, pos.z + oz * 1.2,
                    ox * 0.4, oy * 0.6 + 0.02, oz * 0.4
            );
        }
    }
}
