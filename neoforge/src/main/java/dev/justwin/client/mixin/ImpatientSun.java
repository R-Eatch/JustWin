package dev.justwin.client.mixin;

import dev.justwin.client.JustWinClient;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Local sky gag only. Never write the world's time, even in an integrated server. */
@Mixin(Level.class)
abstract class ImpatientSun {
    @Inject(method="getDayTime",at=@At("RETURN"),cancellable=true)
    private void justwin$rewind(CallbackInfoReturnable<Long> result) {
        if(!((Object)this instanceof ClientLevel))return;
        double offset=JustWinClient.skySkip();
        if(offset>0)result.setReturnValue(result.getReturnValue()+(long)(12000*offset));
    }
}
