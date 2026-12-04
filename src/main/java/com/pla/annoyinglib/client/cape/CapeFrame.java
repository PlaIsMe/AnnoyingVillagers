package com.pla.annoyinglib.client.cape;

/** Affine torso attachment in world space; double origins avoid far-world float jitter. */
public record CapeFrame(double x, double y, double z,
                        double xx, double xy, double xz,
                        double yx, double yy, double yz,
                        double zx, double zy, double zz) {
    public double worldX(double a, double b, double c) { return x + xx*a + yx*b + zx*c; }
    public double worldY(double a, double b, double c) { return y + xy*a + yy*b + zy*c; }
    public double worldZ(double a, double b, double c) { return z + xz*a + yz*b + zz*c; }
    public double scale() { return Math.sqrt(xx*xx + xy*xy + xz*xz); }
    public double determinant() { return xx*(yy*zz-yz*zy)-yx*(xy*zz-xz*zy)+zx*(xy*yz-xz*yy); }
    public double orientationSimilarity(CapeFrame other) {
        return dot(xx,xy,xz,other.xx,other.xy,other.xz)
                +dot(yx,yy,yz,other.yx,other.yy,other.yz)+dot(zx,zy,zz,other.zx,other.zy,other.zz);
    }
    private static double dot(double x,double y,double z,double a,double b,double c) {
        return (x*a+y*b+z*c)/Math.sqrt((x*x+y*y+z*z)*(a*a+b*b+c*c));
    }

    public void local(double a, double b, double c, double[] out, int offset) {
        a -= x; b -= y; c -= z;
        double determinant = determinant();
        out[offset] = ((yy*zz-yz*zy)*a + (zx*yz-yx*zz)*b + (yx*zy-zx*yy)*c)/determinant;
        out[offset+1] = ((zy*xz-xy*zz)*a + (xx*zz-zx*xz)*b + (zx*xy-xx*zy)*c)/determinant;
        out[offset+2] = ((xy*yz-yy*xz)*a + (yx*xz-xx*yz)*b + (xx*yy-yx*xy)*c)/determinant;
    }

    public CapeFrame interpolate(CapeFrame to, double t) {
        return new CapeFrame(mix(x,to.x,t),mix(y,to.y,t),mix(z,to.z,t),
                mix(xx,to.xx,t),mix(xy,to.xy,t),mix(xz,to.xz,t),
                mix(yx,to.yx,t),mix(yy,to.yy,t),mix(yz,to.yz,t),
                mix(zx,to.zx,t),mix(zy,to.zy,t),mix(zz,to.zz,t));
    }
    private static double mix(double a, double b, double t) { return a+(b-a)*t; }
}
