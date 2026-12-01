package com.pla.annoyinglib.mixin.compat.punchy;
import net.minecraftforge.fml.ModList;
import com.pla.annoyinglib.compat.CreatureEvolution;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = punchy.client.state.TridentStateMachine.class, remap = false)
public abstract class TridentStateMachineMixin {
    // Punchy 3.1b's first boolean local is its vanilla TridentItem type check.
    // Reuse its charge/hold/release state machine, which follows getUsedItemHand().
    @ModifyVariable(method = "tick", at = @At("STORE"), ordinal = 0, require = 1, allow = 1)
    private boolean av$recognizeBlueDemonTrident(boolean isTrident, Minecraft client) {
        return isTrident || (client.player != null
                && (ModList.get().isLoaded("creature_evolution") ? CreatureEvolution.blueDemonTridentItem_isBlueDemonTrident(client.player.getUseItem()) : false));
    }
}
