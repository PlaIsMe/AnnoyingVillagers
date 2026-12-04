package com.pla.annoyinglib.client.cape;

import java.util.ArrayList;
import java.util.List;

/** Original position-based cloth solver. No Minecraft, native physics or third-party cape code. */
public final class CapeSimulation {
    public static final double STEP = 1.0 / 120.0;
    private final CapeType type;
    private final double[] position, previous, renderPrevious;
    private final double[] scratch = new double[3];
    private final Link[] links;
    private final double phase;
    private CapeFrame lastFrame;
    private CapeFrame solvedFrame, renderFramePrevious;
    private double lastTime = Double.NaN, remainder;

    public CapeSimulation(CapeType type, long seed) {
        this.type = type;
        phase = (seed & 65535) * (Math.PI * 2 / 65536);
        int size = (type.columns()+1)*(type.rows()+1)*3;
        position = new double[size]; previous = new double[size]; renderPrevious = new double[size];
        List<Link> constraints = new ArrayList<>();
        for (int row=0; row<=type.rows(); row++) for (int col=0; col<=type.columns(); col++) {
            link(constraints,col,row,col+1,row,1);
            link(constraints,col,row,col,row+1,1);
            link(constraints,col,row,col+1,row+1,.8);
            link(constraints,col,row,col-1,row+1,.8);
            link(constraints,col,row,col+2,row,type.bendStiffness());
            link(constraints,col,row,col,row+2,type.bendStiffness());
        }
        links = constraints.toArray(Link[]::new);
    }

    private void link(List<Link> result, int x, int y, int x2, int y2, double stiffness) {
        if(x2<0 || x2>type.columns() || y2>type.rows()) return;
        double dx=(x2-x)*type.width()/type.columns(), dy=(y2-y)*type.length()/type.rows();
        result.add(new Link(index(x,y),index(x2,y2),Math.hypot(dx,dy),stiffness));
    }
    private int index(int col, int row) { return (row*(type.columns()+1)+col)*3; }
    private boolean pinned(int i) { return i < (type.columns()+1)*3; }

    /** Time is the interpolated game clock, in seconds. Duplicate render passes never advance it. */
    public void update(double time, CapeFrame frame, double airborne, boolean water) {
        double elapsed = time-lastTime;
        double distance = lastFrame == null ? 0 : Math.sqrt(square(frame.x()-lastFrame.x())
                +square(frame.y()-lastFrame.y())+square(frame.z()-lastFrame.z()));
        // Never integrate a teleport, an unloaded interval or a backwards world clock.
        if(lastFrame==null || elapsed<-.001 || elapsed>1 || distance>3
                || frame.orientationSimilarity(lastFrame)<0 || frame.determinant()*lastFrame.determinant()<0) {
            reset(time,frame); return;
        }
        if(elapsed<=.000001) return;
        // Keep momentum across short frame stalls, but bound catch-up work to thirty substeps.
        elapsed=Math.min(elapsed,.25);
        double start=time-elapsed;
        double oldRemainder=remainder;
        remainder+=elapsed;
        int steps=(int)((remainder+1e-9)/STEP);
        for(int step=0;step<steps;step++) {
            double fraction=Math.min(1,Math.max(0,((step+1)*STEP-oldRemainder)/elapsed));
            CapeFrame mount=lastFrame.interpolate(frame,fraction);
            simulate(start+(step+1)*STEP-oldRemainder,mount,airborne,water);
        }
        remainder=Math.max(0,remainder-steps*STEP);
        lastTime=time;lastFrame=frame;
    }

    public void reset(double time, CapeFrame frame) {
        for(int row=0;row<=type.rows();row++) for(int col=0;col<=type.columns();col++) {
            int i=index(col,row); double x=(col/(double)type.columns()-.5)*type.width();
            double y=row*type.length()/type.rows(), z=.035*y*y;
            position[i]=frame.worldX(x,y,z);position[i+1]=frame.worldY(x,y,z);position[i+2]=frame.worldZ(x,y,z);
        }
        System.arraycopy(position,0,previous,0,position.length);
        System.arraycopy(position,0,renderPrevious,0,position.length);
        lastTime=time;lastFrame=frame;solvedFrame=frame;renderFramePrevious=frame;remainder=0;
    }

    private void simulate(double time, CapeFrame frame, double airborne, boolean water) {
        System.arraycopy(position,0,renderPrevious,0,position.length);
        renderFramePrevious=solvedFrame;solvedFrame=frame;
        double scale=frame.scale(), gravity=type.gravity()*(water?.22:1);
        double wind=type.wind()*(1+airborne*1.8)*(water?.15:1);
        for(int row=1;row<=type.rows();row++) for(int col=0;col<=type.columns();col++) {
            int i=index(col,row);
            double u=col/(double)type.columns(), v=row/(double)type.rows();
            // Spatially coherent gusts supply forces; vertices are never assigned a wave pose.
            double gust=.8+.35*Math.sin(time*2.1+phase-v*2+u*1.7)
                    +.18*Math.sin(time*5.3+phase+v*4-u*2)
                    +(.3+.7*airborne)*v*Math.sin(time*6.1+phase-v*7.5+u*10);
            double side=.55*Math.sin(time*1.4+phase)+.2*Math.sin(time*3.7-v*3+u*4);
            double windX=wind*(frame.zx()*gust+frame.xx()*side);
            double windY=wind*(frame.zy()*gust+frame.xy()*side);
            double windZ=wind*(frame.zz()*gust+frame.xz()*side);
            for(int axis=0;axis<3;axis++) {
                double p=position[i+axis], velocity=(p-previous[i+axis])/STEP;
                double air=axis==0?windX:axis==1?windY:windZ;
                double acceleration=(air-velocity)*(water?5:1.8)-(axis==1?gravity:0);
                previous[i+axis]=p;
                position[i+axis]=p+clamp(velocity,-24,24)*.996*STEP+acceleration*STEP*STEP;
            }
        }
        pin(frame);
        for(int iteration=0;iteration<10;iteration++) {
            // Alternate traversal to avoid a permanent left/right bias.
            for(int n=0;n<links.length;n++) {
                Link link=links[(iteration&1)==0?n:links.length-1-n];
                int a=link.a,b=link.b;
                double dx=position[b]-position[a],dy=position[b+1]-position[a+1],dz=position[b+2]-position[a+2];
                double length=Math.sqrt(dx*dx+dy*dy+dz*dz);
                int weight=(pinned(a)?0:1)+(pinned(b)?0:1);
                if(length<1e-9 || weight==0) continue;
                double correction=(length-link.length*scale)/length*link.stiffness/weight;
                if(!pinned(a)){position[a]+=dx*correction;position[a+1]+=dy*correction;position[a+2]+=dz*correction;}
                if(!pinned(b)){position[b]-=dx*correction;position[b+1]-=dy*correction;position[b+2]-=dz*correction;}
            }
            tether(scale);
            collide(frame);
        }
    }

    /** Long-range attachment constraints stop tension from accumulating down the whole sheet. */
    private void tether(double scale) {
        for(int row=1;row<=type.rows();row++) for(int col=0;col<=type.columns();col++) {
            int i=index(col,row),anchor=index(col,0);
            double dx=position[i]-position[anchor],dy=position[i+1]-position[anchor+1],dz=position[i+2]-position[anchor+2];
            double distance=Math.sqrt(dx*dx+dy*dy+dz*dz);
            double limit=row*type.length()/type.rows()*scale*1.025;
            if(distance>limit) {
                double ratio=limit/distance;
                position[i]=position[anchor]+dx*ratio;position[i+1]=position[anchor+1]+dy*ratio;position[i+2]=position[anchor+2]+dz*ratio;
            }
        }
    }

    private void pin(CapeFrame frame) {
        for(int col=0;col<=type.columns();col++) {
            int i=index(col,0);double x=(col/(double)type.columns()-.5)*type.width();
            position[i]=frame.worldX(x,0,0);position[i+1]=frame.worldY(x,0,0);position[i+2]=frame.worldZ(x,0,0);
        }
    }

    private void collide(CapeFrame frame) {
        for(int i=(type.columns()+1)*3;i<position.length;i+=3) {
            frame.local(position[i],position[i+1],position[i+2],scratch,0);
            double x=scratch[0],y=scratch[1],z=scratch[2];
            // Rounded back/hip envelope. Beyond the body the hem remains free to curl and twist.
            double back=-.012-Math.max(0,Math.abs(x)-.24)*.7;
            if(y>-.12 && y<1.35 && Math.abs(x)<.38 && z<back) {
                position[i]=frame.worldX(x,y,back);position[i+1]=frame.worldY(x,y,back);position[i+2]=frame.worldZ(x,y,back);
            }
        }
    }

    /** Interpolate cloth and mount together, avoiding a one-step stretch at the pinned shoulders. */
    public void sample(CapeFrame frame, double[] output) {
        if(output.length!=position.length) throw new IllegalArgumentException("Cape mesh size");
        double alpha=remainder/STEP;
        CapeFrame renderFrame=renderFramePrevious.interpolate(solvedFrame,alpha);
        for(int i=0;i<position.length;i+=3) {
            if(pinned(i)) {
                output[i]=(i/3/(double)type.columns()-.5)*type.width();output[i+1]=0;output[i+2]=0;
            } else {
                renderFrame.local(mix(renderPrevious[i],position[i],alpha),mix(renderPrevious[i+1],position[i+1],alpha),
                        mix(renderPrevious[i+2],position[i+2],alpha),output,i);
            }
        }
    }
    public int vertexCount() { return position.length/3; }
    private static double square(double x) { return x*x; }
    private static double mix(double a,double b,double t) { return a+(b-a)*t; }
    private static double clamp(double x,double a,double b) { return Math.max(a,Math.min(b,x)); }
    private record Link(int a,int b,double length,double stiffness) {}
}
