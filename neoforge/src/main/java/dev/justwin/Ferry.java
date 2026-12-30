package dev.justwin;

import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** Fly between the eastern pillars, then bank towards the bedrock fountain. */
public record Ferry(Vec3 pos, float yaw, float pitch) {
    private static double ease(double u) {
        u=clamp(u,0,1);
        return u*u*(3-2*u);
    }

    public static Ferry at(double tick, double landingY) {
        double p=ease((tick-26)/166);
        double x=100*(1-p), z=14*p+6*sin(PI*p);
        double y=49+(landingY-49)*ease((tick-21)/55)+25*sin(PI*p);
        double angle=atan2(x,-z);
        double view=atan2(y+1-landingY,hypot(x,z));
        return new Ferry(new Vec3(x+.5,y,z+.5), (float)toDegrees(angle),
            (float)(toDegrees(view)+20*(1-ease((tick-26)/58))-10*ease((tick-145)/47)));
    }

    public static Ferry toPortal(double u, Vec3 from, Vec3 portal) {
        double p = ease(u);
        Vec3 pos = from.lerp(portal, p).add(0, 2.6 * 4 * p * (1 - p), 0);
        double dx = portal.x - from.x;
        double dz = portal.z - from.z;
        float yaw = (float)toDegrees(atan2(-dx, dz));
        float pitch = (float)(-6 + 40 * p);
        return new Ferry(pos, yaw, pitch);
    }
}
