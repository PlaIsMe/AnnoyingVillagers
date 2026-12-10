package com.pla.annoyinglib.client.animation.rig_animation.living;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

/** Authored paired performance. Seconds include the two-second emergence before reference time zero. */
public final class WardenEatingAnimations {
    public static final AnimationDefinition WARDEN = warden();
    public static final AnimationDefinition VICTIM = victim();

    private static AnimationDefinition warden() {
        var b = AnimationDefinition.Builder.withLength(10.4F);
        position(b,"Root",new float[][]{{0,0,-48,0},{.35F,0,-39,0},{.9F,0,-19,0},{1.5F,0,-3,0},{2,0,0,0},{10.4F,0,0,0}});
        rotation(b,"body",new float[][]{{0,24,0,0},{.9F,17,0,0},{1.7F,0,0,0},{5.3F,0,0,0},{5.8F,10,0,0},{6.2F,12,0,0},{6.8F,-3,0,0},{7.4F,-4,0,0},{7.9F,0,0,0},{10.4F,0,0,0}});
        rotation(b,"head",new float[][]{{0,32,0,0},{1,20,0,-4},{2,0,0,-4},{3.8F,-4,-3,-6},{4.6F,-6,3,-5},{5.25F,12,0,2},{5.8F,18,0,0},{6.7F,14,0,0},{7.3F,8,0,0},{7.85F,0,0,0},{10.4F,0,0,0}});
        for (String side : new String[]{"R","L"}) {
            float sign = side.equals("R") ? 1 : -1;
            rotation(b,"arm_up_"+side,new float[][]{{0,-35,0,sign*28},{.8F,-30,0,sign*23},{1.7F,0,0,sign*3},{5.3F,0,0,sign*3},{5.7F,-22,sign*-9,sign*8},{6.15F,-32,sign*-12,sign*6},{6.65F,-25,sign*-18,sign*16},{7.2F,-30,sign*-20,sign*16},{7.65F,-30,sign*-20,sign*16},{7.92F,-10,0,sign*7},{10.4F,-10,0,sign*7}});
            rotation(b,"arm_down_"+side,new float[][]{{0,-30,0,0},{1.7F,0,0,0},{5.4F,0,0,0},{6.1F,-12,0,0},{6.8F,-65,0,sign*-70},{7.35F,-75,0,sign*-65},{7.65F,-75,0,sign*-65},{7.92F,-8,0,0},{10.4F,-8,0,0}});
            rotation(b,"leg_up_"+side,new float[][]{{0,-35,0,sign*9},{1,-24,0,sign*7},{2,0,0,0},{10.4F,0,0,0}});
            rotation(b,"leg_down_"+side,new float[][]{{0,55,0,0},{1,32,0,0},{2,0,0,0},{10.4F,0,0,0}});
        }
        rotation(b,"left_ribcage",new float[][]{{0,0,0,0},{5.4F,0,0,0},{6.2F,0,-22,-4},{6.75F,0,-102,-8},{7.2F,0,-112,-6},{7.65F,0,-38,0},{7.95F,0,0,0},{10.4F,0,0,0}});
        rotation(b,"right_ribcage",new float[][]{{0,0,0,0},{5.4F,0,0,0},{6.2F,0,22,4},{6.75F,0,102,8},{7.2F,0,112,6},{7.65F,0,38,0},{7.95F,0,0,0},{10.4F,0,0,0}});
        return b.build();
    }

    private static AnimationDefinition victim() {
        var b = AnimationDefinition.Builder.withLength(10.4F);
        // The common rig has sibling torso/head/limbs: lean the whole actor through its root.
        rotation(b,"root",new float[][]{{0,30,0,0},{5.4F,30,0,0},{6.1F,24,0,0},{6.6F,-38,0,-3},{7,-48,0,3},{7.7F,-45,0,0},{10.4F,-45,0,0}});
        position(b,"root",new float[][]{{0,0,-7,2},{5.4F,0,-7,2},{6.25F,0,-5,1},{6.65F,0,-3,0},{10.4F,0,-3,0}});
        rotation(b,"head",new float[][]{{0,20,0,0},{5.5F,20,0,0},{6,6,-8,0},{6.6F,-20,9,-3},{7.1F,-15,-5,0},{7.7F,-22,0,0},{10.4F,-22,0,0}});
        for (String side : new String[]{"right","left"}) {
            float sign = side.equals("right") ? 1 : -1;
            rotation(b,side+"_arm",new float[][]{{0,-15,0,sign*12},{5.4F,-15,0,sign*12},{6,-22,0,sign*20},{6.6F,0,0,sign*75},{7,5,0,sign*65},{7.45F,-8,0,sign*15},{10.4F,-8,0,sign*15}});
            rotation(b,side+"_hand",new float[][]{{0,-25,0,0},{5.4F,-25,0,0},{6.5F,0,0,0},{7.4F,-5,0,0},{10.4F,-5,0,0}});
            rotation(b,side+"_leg",new float[][]{{0,-65,sign*-8,sign*16},{5.7F,-65,sign*-8,sign*16},{6.5F,20,sign*-8,sign*10},{7,43,sign*-5,sign*9},{7.4F,43,0,sign*4},{10.4F,43,0,sign*4}});
            rotation(b,side+"_lower_leg",new float[][]{{0,83,0,0},{5.7F,83,0,0},{6.5F,20,0,0},{7.2F,10,0,0},{7.7F,8,0,0},{10.4F,8,0,0}});
        }
        return b.build();
    }

    private static void rotation(AnimationDefinition.Builder b,String bone,float[][] keys) { channel(b,bone,keys,false); }
    private static void position(AnimationDefinition.Builder b,String bone,float[][] keys) { channel(b,bone,keys,true); }
    private static void channel(AnimationDefinition.Builder b,String bone,float[][] keys,boolean position) {
        Keyframe[] frames = new Keyframe[keys.length];
        for (int i=0;i<keys.length;i++) {
            float[] k=keys[i];
            frames[i]=new Keyframe(k[0],position?KeyframeAnimations.posVec(k[1],k[2],k[3]):KeyframeAnimations.degreeVec(k[1],k[2],k[3]),AnimationChannel.Interpolations.LINEAR);
        }
        b.addAnimation(bone,new AnimationChannel(position?AnimationChannel.Targets.POSITION:AnimationChannel.Targets.ROTATION,frames));
    }
    private WardenEatingAnimations() {}
}
