package com.pla.annoyingvillagers.client.engine;

import com.pla.annoyingvillagers.init.AnnoyingVillagersModParticleTypes;
import com.pla.annoyingvillagers.init.AnnoyingVillagersModSounds;
import com.pla.annoyingvillagers.item.BlackFireSwordItem;
import com.pla.annoyingvillagers.network.*;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class ClientPacketHandlers {

    private ClientPacketHandlers() {}

    private static Vec3 randomUnit(RandomSource rand) {
        double z = rand.nextDouble() * 2.0 - 1.0;
        double a = rand.nextDouble() * Math.PI * 2.0;
        double r = Math.sqrt(Math.max(0.0, 1.0 - z * z));
        return new Vec3(r * Math.cos(a), z, r * Math.sin(a));
    }

    private static void spawnParticle(Level level, ParticleOptions particle, Vec3 pos, Vec3 velocity) {
        level.addParticle(particle, true, pos.x, pos.y, pos.z, velocity.x, velocity.y, velocity.z);
    }

    private static void spawnSpreadParticle(Level level, ParticleOptions particle, Vec3 center, RandomSource rand,
                                            double xOffset, double yOffset, double zOffset, double speed) {
        Vec3 pos = center.add(
                (rand.nextDouble() * 2.0D - 1.0D) * xOffset,
                (rand.nextDouble() * 2.0D - 1.0D) * yOffset,
                (rand.nextDouble() * 2.0D - 1.0D) * zOffset);
        Vec3 velocity = speed == 0.0D ? Vec3.ZERO : randomUnit(rand).scale(speed);
        spawnParticle(level, particle, pos, velocity);
    }

    public static void handleBlueDemonEffectFx(ClientboundBlueDemonEffectFx msg) {
        Level level = Minecraft.getInstance().level;
        if (level == null) return;

        RandomSource rand = level.getRandom();
        int count = Math.max(1, msg.count());
        for (int i = 0; i < count; i++) {
            spawnSpreadParticle(level, AnnoyingVillagersModParticleTypes.ELECTRIC_SPARK.get(), msg.pos(), rand,
                    msg.xOffset(), msg.yOffset(), msg.zOffset(), msg.speed());
        }
    }

    public static void handleWoopieSwordWind(ClientboundWoopieSwordWindFx msg) {
        Level level = Minecraft.getInstance().level;
        if (level == null) return;

        RandomSource rand = level.getRandom();

        int rings = 3;
        int pointsPerRing = 36;
        double baseRadius = 0.9;
        double radiusStep = 0.35;
        double baseY = 0.15;
        double yStep = 0.18;

        double tangentialSpeed = 0.14;
        double outwardSpeed = 0.03;

        for (int r = 0; r < rings; r++) {
            double radius = baseRadius + r * radiusStep;
            double yOff = baseY + r * yStep;

            for (int i = 0; i < pointsPerRing; i++) {
                double a = (i / (double) pointsPerRing) * Math.PI * 2.0 + rand.nextDouble() * 0.12;
                double cos = Math.cos(a);
                double sin = Math.sin(a);

                double px = msg.from().x + cos * radius;
                double py = msg.from().y + yOff + (rand.nextDouble() - 0.5) * 0.06;
                double pz = msg.from().z + sin * radius;
                double vx = (-sin) * tangentialSpeed + cos * outwardSpeed;
                double vy = 0.01 + rand.nextDouble() * 0.02;
                double vz = ( cos) * tangentialSpeed + sin * outwardSpeed;

                level.addParticle(ParticleTypes.CLOUD, true, px, py, pz, vx, vy, vz);
                if ((i & 3) == 0) {
                    level.addParticle(ParticleTypes.SMOKE, true, px, py, pz, vx * 0.35, vy * 0.2, vz * 0.35);
                }
            }
        }

        for (int i = 0; i < 14; i++) {
            double vx = (rand.nextDouble() - 0.5) * 0.25;
            double vy = 0.03 + rand.nextDouble() * 0.18;
            double vz = (rand.nextDouble() - 0.5) * 0.25;
            level.addParticle(ParticleTypes.POOF, true, msg.from().x, msg.from().y + 0.25, msg.from().z, vx, vy, vz);
        }

        level.addParticle(ParticleTypes.EXPLOSION, true, msg.from().x, msg.from().y + 0.35, msg.from().z, 0.0, 0.0, 0.0);

        level.playLocalSound(msg.from().x, msg.from().y, msg.from().z, AnnoyingVillagersModSounds.WOOPIE_WIND.get(),
                SoundSource.NEUTRAL, 1.0F, 1.0F, false);
    }

    public static void handleBlackFire(ClientboundBlackFireFx msg) {
        Level level = Minecraft.getInstance().level;

        if (level == null) {
            return;
        }
        BlackFireSwordItem.startBlackFireFallback(level, msg.entityId());
    }

}
