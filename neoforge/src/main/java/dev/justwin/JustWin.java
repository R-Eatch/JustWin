package dev.justwin;

import dev.justwin.client.JustWinClient;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static net.minecraft.commands.Commands.literal;

@Mod(JustWin.ID)
public final class JustWin {
    public static final String ID = "justwin";
    static final Logger LOG = LoggerFactory.getLogger("justwin");
    private static Show show;

    public JustWin(IEventBus modBus) {
        modBus.addListener(JustWin::registerPackets);
        var events = NeoForge.EVENT_BUS;
        events.addListener(JustWin::commands);
        events.addListener(JustWin::tick);
        events.addListener(JustWin::protect);
        events.addListener(JustWin::logout);
        events.addListener(JustWin::shutdown);
    }

    private static void registerPackets(RegisterPayloadHandlersEvent event) {
        // Optional for spectators. The command checks the participant's negotiated channel.
        // NeoForge dispatches this clientbound handler on the main thread by default.
        event.registrar("1").optional().playToClient(Cue.TYPE, Cue.CODEC,
            (packet, context) -> JustWinClient.receive(packet));
    }

    private static void commands(RegisterCommandsEvent event) {
        event.getDispatcher().register(literal("justwin")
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
            })));
    }

    private static void tick(ServerTickEvent.Post event) {
        if (show == null) return;
        try {
            if (show.tick()) show = null;
        } catch (RuntimeException error) {
            LOG.error("Interrupted during {}", show.act, error);
            cancel("error");
        }
    }

    private static void protect(LivingIncomingDamageEvent event) {
        if (show != null && event.getEntity() == show.player) event.setCanceled(true);
    }

    private static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (show != null && event.getEntity() == show.player) cancel(null);
    }

    private static void shutdown(ServerStoppingEvent event) {
        cancel(null);
    }

    private static int start(net.minecraft.commands.CommandSourceStack source,boolean fast,boolean vertical)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        var p = source.getPlayerOrException();
        if (show != null) return tell(p, "busy");
        if (!p.connection.hasChannel(Cue.TYPE)) return tell(p, "client");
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
