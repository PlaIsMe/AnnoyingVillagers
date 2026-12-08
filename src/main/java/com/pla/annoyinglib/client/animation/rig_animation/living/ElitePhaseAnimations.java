package com.pla.annoyinglib.client.animation.rig_animation.living;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

/** Separate physical and inner-realm performances, authored on the supplied 13.793-second voice. */
public final class ElitePhaseAnimations {
    private ElitePhaseAnimations() {}
    public static final AnimationDefinition WORLD = world();
    public static final AnimationDefinition SPIRIT = spirit();
    // Retain the appended network ID as an alias; the scene directly uses HEROBRINE_ASSISTANCE.
    public static final AnimationDefinition SUPPORT = HerobrineLivingAnimations.HEROBRINE_ASSISTANCE;

    private static AnimationDefinition.Builder base() {
        var b = AnimationDefinition.Builder.withLength(17.3F);
        for (String bone : new String[]{"body"})
            rotation(b,bone,new float[][]{{0,0,0,0},{17.3F,0,0,0}});
        return b;
    }
    private static AnimationDefinition world() {
        var b=AnimationDefinition.Builder.withLength(17.3F);
        rotation(b,"root",new float[][]{{0,0,0,0},{1,-3,0,0},{5,-4,0,-1},{9,-2,0,1},{14,-3,0,0},{17.3F,-3,0,0}});
        rotation(b,"head",new float[][]{{0,8,0,0},{1,18,0,0},{4,18,-4,1},{7,23,3,-1},{12,20,-3,0},{15.5F,16,0,0},{15.85F,-8,0,0},{16.2F,-5,0,0},{17.3F,-5,0,0}});
        rotation(b,"right_arm",new float[][]{{0,-6,0,12},{1.2F,-10,-8,69},{5,-12,-6,73},{9,-8,-8,70},{14,-14,-8,73},{17.3F,-10,-8,70}});
        rotation(b,"left_arm",new float[][]{{0,-6,0,-12},{1.2F,-12,8,-71},{5,-10,6,-75},{9,-14,8,-72},{14,-12,8,-75},{17.3F,-12,8,-72}});
        rotation(b,"right_hand",new float[][]{{0,0,0,0},{1.2F,-12,0,0},{17.3F,-12,0,0}});
        rotation(b,"left_hand",new float[][]{{0,0,0,0},{1.2F,-10,0,0},{17.3F,-10,0,0}});
        rotation(b,"right_leg",new float[][]{{0,0,0,0},{1.5F,8,-9,19},{4,11,-12,22},{7,6,-8,19},{10,12,-10,23},{13,8,-9,20},{16,10,-10,22},{17.3F,10,-10,22}});
        rotation(b,"left_leg",new float[][]{{0,0,0,0},{1.5F,-8,10,-19},{4,-5,13,-23},{7,-10,8,-20},{10,-6,11,-22},{13,-10,9,-19},{16,-7,10,-21},{17.3F,-7,10,-21}});
        rotation(b,"right_lower_leg",new float[][]{{0,0,0,0},{1.5F,16,0,0},{5,22,0,0},{9,14,0,0},{13,19,0,0},{17.3F,17,0,0}});
        rotation(b,"left_lower_leg",new float[][]{{0,0,0,0},{1.5F,12,0,0},{5,17,0,0},{9,20,0,0},{13,13,0,0},{17.3F,16,0,0}});
        return b.build();
    }
    private static AnimationDefinition spirit() {
        var b=base();
        // The suspended inner-realm stance is authored too; never inherit straight default legs.
        rotation(b,"right_leg",new float[][]{{0,7,-6,13},{.8F,10,-8,16},{4,7,-7,14},{7,11,-9,16},{10,8,-7,14},{13,10,-8,15},{17.3F,10,-8,15}});
        rotation(b,"left_leg",new float[][]{{0,-6,7,-13},{.8F,-9,9,-16},{4,-6,8,-15},{7,-10,7,-14},{10,-7,9,-16},{13,-8,8,-15},{17.3F,-8,8,-15}});
        rotation(b,"right_lower_leg",new float[][]{{0,10,0,0},{1,16,0,0},{5,12,0,0},{9,17,0,0},{13,14,0,0},{17.3F,14,0,0}});
        rotation(b,"left_lower_leg",new float[][]{{0,12,0,0},{1,14,0,0},{5,17,0,0},{9,12,0,0},{13,15,0,0},{17.3F,15,0,0}});
        rotation(b,"root",new float[][]{{0,0,0,0},{.45F,4,0,-2},{2.5F,3,0,-2},{6.8F,2,0,-1},{8,1,-8,0},{9.9F,1,6,0},{12.6F,-4,0,0},{13.2F,1,0,0},{13.8F,1,0,0},{17.3F,1,0,0}});
        rotation(b,"head",new float[][]{{0,4,0,0},{.45F,13,-5,0},{1.6F,10,2,0},{2.5F,15,0,0},{4.6F,10,9,-2},{6.7F,12,-7,0},{7.3F,4,-32,0},{8.5F,3,30,0},{9.9F,6,8,0},{11.6F,8,-8,0},{12.55F,8,0,0},{12.85F,-8,0,0},{13.25F,-5,0,0},{13.8F,-5,0,0},{17.3F,-5,0,0}});
        rotation(b,"left_arm",new float[][]{{0,-5,0,-12},{.45F,-8,5,-82},{2.5F,-8,4,-84},{5,-10,4,-81},{7,-7,3,-78},{9.9F,-10,4,-80},{12.7F,-12,0,-72},{13.8F,-8,0,-65},{17.3F,-8,0,-65}});
        rotation(b,"right_arm",new float[][]{{0,-5,0,12},{.45F,-28,-8,43},{1.6F,-32,-7,45},{2.5F,-40,-5,35},{4.5F,-34,-5,39},{6.8F,-26,-8,44},{7.3F,-24,-12,43},{9.9F,-28,-8,46},{12.7F,-32,0,55},{13.8F,-20,0,50},{17.3F,-20,0,50}});
        rotation(b,"left_hand",new float[][]{{0,0,0,0},{17.3F,0,0,0}});
        rotation(b,"right_hand",new float[][]{{0,0,0,0},{.45F,-5,0,0},{2.5F,-12,0,0},{6.8F,-5,0,0},{13.8F,-4,0,0},{17.3F,-4,0,0}});
        return b.build();
    }
    private static void rotation(AnimationDefinition.Builder b,String bone,float[][] keys) { channel(b,bone,keys,false); }
    private static void position(AnimationDefinition.Builder b,String bone,float[][] keys) { channel(b,bone,keys,true); }
    private static void channel(AnimationDefinition.Builder b,String bone,float[][] keys,boolean position) {
        Keyframe[] frames=new Keyframe[keys.length];
        for(int i=0;i<keys.length;i++) {
            float[] k=keys[i];
            frames[i]=new Keyframe(k[0],position?KeyframeAnimations.posVec(k[1],k[2],k[3]):KeyframeAnimations.degreeVec(k[1],k[2],k[3]),AnimationChannel.Interpolations.CATMULLROM);
        }
        b.addAnimation(bone,new AnimationChannel(position?AnimationChannel.Targets.POSITION:AnimationChannel.Targets.ROTATION,frames));
    }
}
