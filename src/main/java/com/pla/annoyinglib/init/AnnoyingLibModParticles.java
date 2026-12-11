package com.pla.annoyinglib.init;

import net.neoforged.fml.common.EventBusSubscriber;

import com.pla.annoyinglib.client.particle.*;
import com.pla.annoyinglib.client.particle.smoke_wave.SmokeWaveParticle;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.bus.api.SubscribeEvent;

@EventBusSubscriber(bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class AnnoyingLibModParticles {

    @SubscribeEvent
    public static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(AnnoyingLibModParticleTypes.SPARK.get(), SparkParticle::provider);

        event.registerSpriteSet(AnnoyingLibModParticleTypes.BIG_SPLASH.get(), BigSplashParticle::provider);
        event.registerSpriteSet(AnnoyingLibModParticleTypes.HIT_BLUNT.get(), HitBluntParticle::provider);
        event.registerSpriteSet(AnnoyingLibModParticleTypes.SMOKE_WAVE.get(), SmokeWaveParticle.Provider::new);
        event.registerSpecial(AnnoyingLibModParticleTypes.GROUND_SLAM.get(), new GroundSlamParticle.Provider());
        event.registerSpecial(AnnoyingLibModParticleTypes.WHITE_AFTERIMAGE.get(), new WhiteAfterimageParticle.Provider());
    }
}
