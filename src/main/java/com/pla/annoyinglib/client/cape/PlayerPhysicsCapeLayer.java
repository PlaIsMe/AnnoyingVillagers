package com.pla.annoyinglib.client.cape;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/** Shared player adapter. Register profiles during Forge AddLayers for both player skin renderers. */
public final class PlayerPhysicsCapeLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private final CapeLayer cosmetic;
    private final List<Entry> entries=new ArrayList<>();

    private PlayerPhysicsCapeLayer(PlayerRenderer renderer, CapeLayer cosmetic) {
        super(renderer);this.cosmetic=cosmetic;
    }

    /** First matching profile wins; unmatched players retain the original account cape layer. */
    public static void install(PlayerRenderer renderer, CapeType type, ResourceLocation texture,
                               Predicate<AbstractClientPlayer> equipped, Vec3 attachment) {
        PlayerPhysicsCapeLayer adapter=null;
        for(var layer:renderer.layers) if(layer instanceof PlayerPhysicsCapeLayer existing) {adapter=existing;break;}
        if(adapter==null) {
            CapeLayer cosmetic=null;
            var iterator=renderer.layers.iterator();
            while(iterator.hasNext()) {
                var layer=iterator.next();
                // Preserve third-party subclasses; only take ownership of the vanilla slot.
                if(layer.getClass()==CapeLayer.class){cosmetic=(CapeLayer)layer;iterator.remove();break;}
            }
            adapter=new PlayerPhysicsCapeLayer(renderer,cosmetic);renderer.addLayer(adapter);
        }
        for(Entry entry:adapter.entries) if(entry.texture.equals(texture)&&entry.type.equals(type)) return;
        adapter.entries.add(new Entry(type,texture,equipped,new PhysicsCapeLayer<>(renderer,type,texture,equipped,attachment)));
    }

    @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                                  float swing, float amount, float partial, float age, float yaw, float pitch) {
        if(player.isInvisible() || player.isSpectator()){PhysicsCapeRenderer.forget(player);return;}
        for(Entry entry:entries) if(entry.equipped.test(player)) {
            entry.layer.render(pose,buffers,light,player,swing,amount,partial,age,yaw,pitch);return;
        }
        PhysicsCapeRenderer.forget(player);
        if(cosmetic!=null)cosmetic.render(pose,buffers,light,player,swing,amount,partial,age,yaw,pitch);
    }
    private record Entry(CapeType type, ResourceLocation texture, Predicate<AbstractClientPlayer> equipped,
                         PhysicsCapeLayer<AbstractClientPlayer,PlayerModel<AbstractClientPlayer>> layer) {}
}
