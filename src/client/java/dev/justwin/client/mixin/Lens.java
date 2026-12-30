package dev.justwin.client.mixin;

import dev.justwin.client.JustWinClient;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
abstract class Lens {
    @Inject(method="getFov",at=@At("RETURN"),cancellable=true)
    private void justwin$frame(Camera camera,float delta,boolean world,CallbackInfoReturnable<Double> result) {
        if(!world || !JustWinClient.playing(camera.getEntity()))return;
        result.setReturnValue(Math.clamp(result.getReturnValue()+JustWinClient.fov(delta),35.0,110.0));
    }
}
