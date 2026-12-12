package com.pla.annoyingvillagers.init;

import com.pla.annoyingvillagers.network.ThrowingEnderPearlMessage;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(value = Dist.CLIENT)
public class AnnoyingVillagersModKeyMappings {
    public static final KeyMapping THROW_ENDER_PEARL = new KeyMapping(
            "key.annoyingvillagers.throw_ender_pearl",
            GLFW.GLFW_KEY_F,
            "key.categories.annoyingvillagers") {
        private boolean isDownOld = false;

        @Override
        public void setDown(boolean flag) {
            super.setDown(flag);
            if (this.isDownOld != flag && flag && Minecraft.getInstance().player != null) {
                PacketDistributor.sendToServer(new ThrowingEnderPearlMessage(0, 0));
                ThrowingEnderPearlMessage.pressAction(Minecraft.getInstance().player, 0, 0);
            }

            this.isDownOld = flag;
        }
    };

    @SubscribeEvent
    public static void registerKeyBindings(RegisterKeyMappingsEvent event) {
        event.register(THROW_ENDER_PEARL);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (Minecraft.getInstance().screen == null) THROW_ENDER_PEARL.consumeClick();
    }
}
