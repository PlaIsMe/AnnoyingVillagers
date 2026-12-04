package com.pla.annoyinglib.client.cape;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.Map;
import java.util.WeakHashMap;

/** Opt-in renderer; Forge captures the model's frame without changing vanilla cape code. */
@Mod.EventBusSubscriber(modid="annoyinglib", value=Dist.CLIENT)
public final class PhysicsCapeRenderer {
    private static final Map<LivingEntity, Matrix4f> ROOTS = new WeakHashMap<>();
    private static final Map<LivingEntity, State> STATES = new WeakHashMap<>();
    private static Level level;

    private PhysicsCapeRenderer() {}

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void before(RenderLivingEvent.Pre<?, ?> event) {
        ROOTS.put(event.getEntity(),new Matrix4f(event.getPoseStack().last().pose()).invert());
    }
    @SubscribeEvent public static void after(RenderLivingEvent.Post<?, ?> event) { ROOTS.remove(event.getEntity()); }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) {
        if(event.phase!=TickEvent.Phase.END) return;
        Level current=Minecraft.getInstance().level;
        if(current!=level){STATES.clear();ROOTS.clear();level=current;}
        else if(current!=null) {
            long now=current.getGameTime();
            STATES.entrySet().removeIf(entry -> entry.getKey().isRemoved() || now-entry.getValue().seen>40);
        }
    }
    public static void forget(LivingEntity entity) { STATES.remove(entity); }

    /** Call after applying the actual torso part and cape attachment translation. */
    public static void render(PoseStack pose, MultiBufferSource buffers, int light,
                              LivingEntity entity, float partial, CapeType type, ResourceLocation texture) {
        Matrix4f root=ROOTS.get(entity);
        if(root==null) { renderRest(pose,buffers,light,false,type,texture);return; }
        Matrix4f model=new Matrix4f(root).mul(pose.last().pose());
        Vec3 offset=Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entity).getRenderOffset(entity,partial);
        CapeFrame frame=new CapeFrame(Mth.lerp(partial,entity.xo,entity.getX())+offset.x+model.m30(),
                Mth.lerp(partial,entity.yo,entity.getY())+offset.y+model.m31(),
                Mth.lerp(partial,entity.zo,entity.getZ())+offset.z+model.m32(),
                model.m00(),model.m01(),model.m02(),model.m10(),model.m11(),model.m12(),model.m20(),model.m21(),model.m22());
        // A collapsed model (e.g. a disappearance effect) has no invertible cloth frame.
        if(!Float.isFinite(model.determinant()) || Math.abs(model.determinant())<1e-6) return;
        State state=STATES.get(entity);
        if(state==null || !state.type.equals(type)) {
            state=new State(type,entity.getUUID().getLeastSignificantBits());STATES.put(entity,state);
        }
        state.seen=entity.level().getGameTime();
        state.simulation.update((state.seen+partial)/20.0,frame,entity.onGround()?0:1,entity.isInWaterOrBubble());
        state.simulation.sample(frame,state.points);
        draw(pose,buffers.getBuffer(CapeRenderType.cloth(texture)),light,type,state.points,state.normals);
    }

    public static void renderRest(PoseStack pose, MultiBufferSource buffers, int light, boolean foil,
                                  CapeType type, ResourceLocation texture) {
        double[] points=new double[(type.rows()+1)*(type.columns()+1)*3];
        for(int row=0;row<=type.rows();row++) for(int col=0;col<=type.columns();col++) {
            int i=(row*(type.columns()+1)+col)*3;
            points[i]=(col/(double)type.columns()-.5)*type.width();
            points[i+1]=row*type.length()/type.rows();points[i+2]=.035*points[i+1]*points[i+1];
        }
        draw(pose,ItemRenderer.getFoilBufferDirect(buffers,CapeRenderType.cloth(texture),true,foil),
                light,type,points,new double[points.length]);
    }

    private static void draw(PoseStack pose, VertexConsumer vertex, int light, CapeType type, double[] p, double[] normals) {
        int stride=type.columns()+1;
        for(int row=0;row<=type.rows();row++) for(int col=0;col<=type.columns();col++) {
            int i=(row*stride+col)*3;
            int left=(row*stride+Math.max(0,col-1))*3,right=(row*stride+Math.min(type.columns(),col+1))*3;
            int top=(Math.max(0,row-1)*stride+col)*3,bottom=(Math.min(type.rows(),row+1)*stride+col)*3;
            double ax=p[right]-p[left],ay=p[right+1]-p[left+1],az=p[right+2]-p[left+2];
            double bx=p[bottom]-p[top],by=p[bottom+1]-p[top+1],bz=p[bottom+2]-p[top+2];
            double nx=ay*bz-az*by,ny=az*bx-ax*bz,nz=ax*by-ay*bx;
            double length=Math.sqrt(nx*nx+ny*ny+nz*nz);
            if(length<1e-9){nx=0;ny=0;nz=1;length=1;}
            normals[i]=nx/length;normals[i+1]=ny/length;normals[i+2]=nz/length;
        }
        for(int row=0;row<type.rows();row++) for(int col=0;col<type.columns();col++) {
            int a=(row*stride+col)*3,b=a+3,d=a+stride*3,c=d+3;
            float u=col/(float)type.columns(),u1=(col+1)/(float)type.columns();
            float v=row/(float)type.rows(),v1=(row+1)/(float)type.rows();
            corner(vertex,pose,p,normals,a,u,v,1,light);corner(vertex,pose,p,normals,b,u1,v,1,light);
            corner(vertex,pose,p,normals,c,u1,v1,1,light);corner(vertex,pose,p,normals,d,u,v1,1,light);
            corner(vertex,pose,p,normals,d,u,v1,-1,light);corner(vertex,pose,p,normals,c,u1,v1,-1,light);
            corner(vertex,pose,p,normals,b,u1,v,-1,light);corner(vertex,pose,p,normals,a,u,v,-1,light);
        }
    }
    private static void corner(VertexConsumer vertex, PoseStack pose, double[] p, double[] normal,
                               int i, float u, float v, int side, int light) {
        int color=side>0?255:180;
        vertex.vertex(pose.last().pose(),(float)(p[i]+normal[i]*side*.0005),
                        (float)(p[i+1]+normal[i+1]*side*.0005),(float)(p[i+2]+normal[i+2]*side*.0005))
                .color(color,color,color,255).uv(u,v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light)
                .normal(pose.last().normal(),(float)normal[i]*side,(float)normal[i+1]*side,(float)normal[i+2]*side).endVertex();
    }
    private static final class State {
        final CapeType type;
        final CapeSimulation simulation;
        final double[] points,normals;
        long seen;
        State(CapeType type,long seed) {
            this.type=type;simulation=new CapeSimulation(type,seed);
            points=new double[simulation.vertexCount()*3];normals=new double[points.length];
        }
    }
}
