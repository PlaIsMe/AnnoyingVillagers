package com.pla.annoyinglib.mixin.client;

import com.mojang.authlib.GameProfile;
import com.pla.annoyinglib.util.NpcTabSkin;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerInfo.class)
public abstract class PlayerInfoMixin {
    @Shadow public abstract GameProfile getProfile();

    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    private void av$useNpcSkin(CallbackInfoReturnable<PlayerSkin> callback) {
        NpcTabSkin skin = NpcTabSkin.fromProfile(getProfile());
        if (skin != null) {
            PlayerSkin original = callback.getReturnValue();
            callback.setReturnValue(new PlayerSkin(skin.texture(), null, original.capeTexture(),
                    original.elytraTexture(), original.model(), original.secure()));
        }
    }
}
