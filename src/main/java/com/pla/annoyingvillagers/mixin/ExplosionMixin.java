package com.pla.annoyingvillagers.mixin;

import com.pla.annoyingvillagers.entity.TridentLightningBolt;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

@Mixin(Explosion.class)
public abstract class ExplosionMixin {
    @Shadow @Final @Nullable
    private Entity source;

    @Inject(method = "explode", at = @At("RETURN"))
    private void annoyingVillagers$clearTridentExplosionPush(CallbackInfo callback) {
        if (this.source instanceof TridentLightningBolt) {
            ((Explosion) (Object) this).getHitPlayers().clear();
        }
    }
}
