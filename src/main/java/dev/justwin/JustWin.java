package dev.justwin;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static net.minecraft.commands.Commands.literal;

public final class JustWin implements ModInitializer {
    static final Logger LOG = LoggerFactory.getLogger("justwin");
    private static Show show;

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playS2C().register(Cue.TYPE, Cue.CODEC);
        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) ->
            dispatcher.register(literal("justwin")
            .executes(ctx -> start(ctx.getSource(),false,false))
            .then(literal("short").executes(ctx -> start(ctx.getSource(),true,false))
                .then(literal("vertical").executes(ctx -> start(ctx.getSource(),true,true))))
            .then(literal("stop").executes(ctx -> {
                var source = ctx.getSource();
                var p = source.getPlayer();
                if (show == null || (p != null && show.player != p && !source.hasPermission(2))) {
                    if (p != null) return tell(p, "idle");
                    return 0;
                }
                cancel("stop");
                return 1;
            }))));
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) ->
            show == null || show.player != entity);
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (show == null) return;
            try {
                if (show.tick()) show = null;
            } catch (RuntimeException error) {
                LOG.error("Interrupted during {}", show.act, error);
                cancel("error");
            }
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            if (show != null && show.player == handler.player) cancel(null);
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> cancel(null));
    }

    private static int start(net.minecraft.commands.CommandSourceStack source,boolean fast,boolean vertical)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        var p = source.getPlayerOrException();
        if (show != null) return tell(p, "busy");
        if (!ServerPlayNetworking.canSend(p, Cue.TYPE)) return tell(p, "client");
        if (!p.getServer().isSingleplayerOwner(p.getGameProfile()) && !source.hasPermission(2))
            return tell(p, "host");
        if (p.level().dimension() != Level.OVERWORLD || !p.isAlive() || p.isSpectator() || p.isSleeping())
            return tell(p, "world");
        if (p.getServer().getLevel(Level.NETHER) == null || p.getServer().getLevel(Level.END) == null)
            return tell(p, "dimension");
        show = new Show(p,fast,vertical);
        return 1;
    }

    private static int tell(ServerPlayer p, String message) {
        p.sendSystemMessage(Component.translatable("justwin.chat.tag").withStyle(net.minecraft.ChatFormatting.GOLD)
            .append(" ").append(Component.translatable("justwin.chat."+message).withStyle(net.minecraft.ChatFormatting.WHITE)));
        return 0;
    }

    private static void cancel(String message) {
        var current = show;
        show = null;
        if (current != null) {
            current.cancel();
            if (message != null) tell(current.player, message);
        }
    }
}
