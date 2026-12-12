package com.pla.annoyingvillagers.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.pla.annoyingvillagers.util.PersistentPlayerNpcManager;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import org.spongepowered.asm.mixin.Mixin;

import java.util.Collection;

@Mixin(ClientSuggestionProvider.class)
public abstract class ClientSuggestionProviderMixin {
    @WrapMethod(method = "getOnlinePlayerNames")
    private Collection<String> annoyingVillagers$excludeNpcTabProfiles(Operation<Collection<String>> original) {
        return original.call().stream().filter(name -> !PersistentPlayerNpcManager.isTabProfileName(name)).toList();
    }
}
