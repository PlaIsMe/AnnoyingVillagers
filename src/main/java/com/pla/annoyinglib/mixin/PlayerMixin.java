package com.pla.annoyinglib.mixin;
import com.pla.annoyinglib.compat.PlayerNpcFactions;
import com.pla.annoyinglib.compat.CreatureEvolution;
import net.minecraftforge.fml.ModList;
import com.pla.annoyinglib.compat.HerobrineVessels;
import com.pla.annoyinglib.init.AnnoyingLibModDamageTypes;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerMixin {
    @Inject(method = "getAttackStrengthScale", at = @At("HEAD"), cancellable = true)
    private void av$fullStrengthHackerCombo(float partialTicks,
            org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Float> cir) {
        if ((ModList.get().isLoaded("player_npc_factions") ? PlayerNpcFactions.hackerSwordItem_isComboAttack((Player)(Object)this) : false)) {
            cir.setReturnValue(1.0F);
        }
    }
    @Redirect(
            method = "hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/damagesource/DamageSource;is(Lnet/minecraft/tags/TagKey;)Z",
                    ordinal = 0
            )
    )
    private boolean customBypassInvulnerability(DamageSource source, TagKey<DamageType> tag) {
        Player self = (Player) (Object) this;
        boolean original = source.is(tag);

        if (DamageTypeTags.BYPASSES_INVULNERABILITY.equals(tag)
                && self.getAbilities().invulnerable
                && source.is(AnnoyingLibModDamageTypes.IMPACT_EXPLOSION)
                && (ModList.get().isLoaded("creature_evolution") && CreatureEvolution.isTridentLightningBolt(source.getDirectEntity()))) {
            return false;
        }

        return original;
    }

    @Inject(method = "disableShield", at = @At("HEAD"), cancellable = true)
    private void annoyingLib$keepEnderAegisUsable(boolean guaranteedDisable, CallbackInfo ci) {
        if (ModList.get().isLoaded("herobrine_vessels") && HerobrineVessels.keepAegisUsable((Player)(Object)this)) ci.cancel();
    }

}
