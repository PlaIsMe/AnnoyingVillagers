package com.pla.annoyinglib.mixin;

import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Mob.class)
public interface MobAccessor {
    @Invoker("shouldDespawnInPeaceful")
    boolean annoyingLib$shouldDespawnInPeaceful();
}
