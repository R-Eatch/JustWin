package dev.justwin.client.mixin;

import dev.justwin.client.JustWinClient;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Dolly over the shoulder in F5 back view only. Preserve free look and vanilla wall collision. */
@Mixin(Camera.class)
abstract class AudienceCamera {
    @Shadow protected abstract void setPosition(Vec3 pos);
    @Shadow protected abstract void setRotation(float yaw, float pitch, float roll);

    @Inject(method="setup", at=@At("RETURN"))
    private void justwin$frame(BlockGetter level, Entity focus, boolean detached, boolean reverse, float delta, CallbackInfo ci) {
        if (!JustWinClient.playing(focus)) return;
        Camera self = (Camera)(Object)this;
        float yaw = self.getYRot(), pitch = self.getXRot();
        var flight=JustWinClient.flight(delta);
        if(flight!=null) {
            setPosition(self.getPosition().add(flight.pos().subtract(focus.getPosition(delta))));
            yaw=flight.yaw();
            pitch=flight.pitch();
        }
        if (reverse) {
            if (flight != null) setRotation(yaw + 180f, -pitch, self.getRoll());
            return;
        }
        if (detached) {
            Vec3 camera = self.getPosition();
            Vec3 slide = new Vec3(2.75,1.85,0).yRot((float)Math.toRadians(180-yaw));
            var hit = level.clip(new ClipContext(camera,camera.add(slide),ClipContext.Block.VISUAL,ClipContext.Fluid.NONE,focus));
            double fraction = hit.getType()==HitResult.Type.MISS ? 1 :
                Math.clamp((camera.distanceTo(hit.getLocation())-.32)/slide.length(),0,1);
            setPosition(camera.add(slide.scale(fraction)));
            yaw -= 14*fraction;
            pitch += 11*fraction;
        }
        float bump=JustWinClient.recoil(delta);
        setRotation(yaw+.4f*bump, Math.clamp(pitch-bump,-90,90), self.getRoll());
    }
}
