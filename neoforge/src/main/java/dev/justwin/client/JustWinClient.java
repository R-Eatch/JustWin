package dev.justwin.client;

import dev.justwin.Act;
import dev.justwin.Cue;
import dev.justwin.JustWin;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

@EventBusSubscriber(modid = JustWin.ID, value = Dist.CLIENT)
public final class JustWinClient {
    static Cue cue;
    private static double playhead;
    private static long lastNanos;
    private static int serverTickAge;
    private static int sounded;

    public static boolean playing(net.minecraft.world.entity.Entity focus) {
        return cue != null && Minecraft.getInstance().player == focus;
    }

    public static double skySkip() {
        if(cue==null || cue.act()!=Act.WOOL)return 0;
        double f=Props.step(time(),0,72);
        return Props.ease(Props.arc(f));
    }

    public static double fov(float delta) {
        if(cue==null)return 0;
        double t=time();
        return switch(cue.act()) {
            case CALL -> -6*Props.arc(Props.step(t,10,42));
            case TREE -> 11*Props.arc(Props.step(t,26,121));
            case PILLAR -> -10*(Props.ease(Props.step(t,108,14))-Props.ease(Props.step(t,174,16)));
            case SEAM -> 13*Props.arc(Props.step(t,0,128));
            case ENCHANT -> 9*Props.arc(Props.step(t,64,77));
            case FLIGHT -> 12*Props.arc(Props.step(t,26,165));
            case SERVICE -> -8*Props.arc(Props.step(t,98,46));
            case CURTAIN -> t>=480 ? 15*Props.ease(Props.step(t,480,58)) : 0;
            case REEL -> t>=430 && t<476 ? 10*Props.arc(Props.step(t,430,46))
                : t>=565 ? 16*Props.ease(Props.step(t,565,34)) : 0;
            default -> 0;
        };
    }

    public static float recoil(float partial) {
        if (cue == null) return 0;
        float t = time();
        float age = switch (cue.act()) {
            case PILLAR -> t<70?t-61:t<90?t-79:t<140?t-97:t-195;
            case SEAM -> t-95;
            case SERVICE -> t-141;
            case REEL -> {
                if (t>=60 && t<70) yield t-60;
                if (t>=158 && t<168) yield t-158;
                if (t>=182 && t<192) yield t-182;
                if (t>=234 && t<244) yield t-234;
                if (t>=294 && t<304) yield t-294;
                if (t>=326 && t<336) yield t-326;
                if (t>=492 && t<548) yield (t-492)%4;
                yield -1;
            }
            case TREE -> t<95 ? t-21 : t<178 ? t-134 : t-203;
            case ENCHANT -> t-115;
            case MINE -> t%80-61;
            case DEEP -> t<210 ? t-95 : t-254;
            case GATE -> t-157;
            case ROOM -> t-120;
            case BEDS -> t-30;
            default -> -1;
        };
        if (age < 0 || age >= 10) return 0;
        return (float)(Math.sin(age*1.74) * Math.pow(1-age*.1,2) * (cue.act()==Act.BEDS ? 2.4 : 1.05));
    }

    private static boolean isDimensionCut(Act from, Act to) {
        return to == Act.NETHER || to == Act.WOOL || to == Act.ROOM || to == Act.FLIGHT || to == Act.BARRAGE;
    }

    public static void receive(Cue packet) {
        if (packet.act() == Act.OFF) { reset(); return; }
        boolean newAct = cue == null || cue.act() != packet.act();
        boolean jump = newAct || packet.tick() < cue.tick() || Math.abs(packet.tick() - playhead) > 8.0;
        if (jump) {
            if (cue == null || packet.fast() || (newAct && isDimensionCut(cue.act(), packet.act()))) {
                ForemanRig.snapNext();
            } else if (newAct) {
                ForemanRig.beginActGlide();
            }
            playhead = packet.tick();
            sounded = packet.tick() - 1;
            lastNanos = System.nanoTime();
        }
        cue = packet;
        serverTickAge = 0;
    }

    @SubscribeEvent
    public static void disconnect(ClientPlayerNetworkEvent.LoggingOut event) {
        reset();
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (cue == null || mc.isPaused()) return;
        if (++serverTickAge > 120) { reset(); return; }
        if (mc.level == null || mc.player == null) return;
        advancePlayhead(mc);
        int limit = Math.min(cue.act().duration - 1, (int)time());
        while (sounded < limit) Effects.beat(mc, cue, ++sounded);
    }

    @SubscribeEvent
    public static void world(RenderLevelStageEvent event) {
        if (cue == null || event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        advancePlayhead(mc);
        float t = time();
        var ctx = new StageContext(event.getPoseStack(), mc.renderBuffers().bufferSource(), event.getCamera());
        if (cue.fast()) new Reel(ctx, orientedCue(t), t).render();
        else new Theater(ctx, orientedCue(t), t).render();
    }

    @SubscribeEvent
    public static void chatAboveCaptions(RenderGuiLayerEvent.Pre event) {
        if (cue == null || cue.fast() || !VanillaGuiLayers.CHAT.equals(event.getName())) return;
        if (Minecraft.getInstance().screen instanceof net.minecraft.client.gui.screens.ChatScreen) return;

        // Vanilla chat ends 40 pixels above the bottom. Leave room for the caption and opening hint.
        int offset = cue.act() == Act.CALL ? 48 : 32;
        var graphics = event.getGuiGraphics();
        event.setCanceled(true);
        graphics.pose().pushPose();
        try {
            graphics.pose().translate(0, -offset, 0);
            event.getLayer().render(graphics, event.getPartialTick());
        } finally {
            graphics.pose().popPose();
        }
    }

    @SubscribeEvent
    public static void hud(RenderGuiEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (cue != null && !mc.options.hideGui && mc.player != null) {
            advancePlayhead(mc);
            Captions.paint(event.getGuiGraphics(), cue, time());
        }
    }

    @SubscribeEvent
    public static void lens(ViewportEvent.ComputeFov event) {
        if (!event.usedConfiguredFov() || !playing(event.getCamera().getEntity())) return;
        event.setFOV(Math.clamp(event.getFOV() + fov((float) event.getPartialTick()), 35.0, 110.0));
    }

    private static void advancePlayhead(Minecraft mc) {
        long now = System.nanoTime();
        if (lastNanos == 0L) {
            lastNanos = now;
            return;
        }
        double dt = Math.clamp((now - lastNanos) * 1e-9, 0.0, 0.05);
        lastNanos = now;
        if (cue == null || mc.isPaused() || cue.waiting()) return;
        int stride = cue.act().stride(cue.tick(), cue.beds());
        double expected = Math.min(cue.act().duration - 0.01, cue.tick() + serverTickAge * stride);
        double maxLead = cue.fast() ? 1.5 : 4.5;
        double drift = Math.clamp(expected - playhead, -maxLead, maxLead);
        double step = dt * 20.0 * stride + drift * Math.min(1.0, dt * 6.0);
        // Never move the rendered clock backward during smooth playback.
        if (step > 0) {
            playhead = Math.min(cue.act().duration - 0.01, playhead + step);
        }
        if (playhead > expected + maxLead) {
            playhead = expected + maxLead;
        }
    }

    private static Cue orientedCue(float t) {
        var flight=flightAt(t);
        return flight==null?cue:cue.at(flight.pos(),flight.yaw());
    }

    public static dev.justwin.Ferry flight(float delta) {
        if (cue == null) return null;
        return flightAt(time());
    }

    private static dev.justwin.Ferry flightAt(float t) {
        if (cue == null) return null;
        if (cue.fast()) {
            if (t >= 430 && t < 476)
                return dev.justwin.Ferry.at(dev.justwin.ReelClock.flight(t), cue.anchor().y);
            if (t >= 565 && cue.exitY() != 0)
                return dev.justwin.Ferry.toPortal(dev.justwin.ReelClock.portalExit(t),
                    cue.anchor(), new Vec3(cue.targetX() + 0.5, cue.exitY() + 0.25, cue.targetZ() + 0.5));
            return null;
        }
        if (cue.act() == Act.FLIGHT) return dev.justwin.Ferry.at(t, cue.anchor().y);
        if (cue.act() == Act.CURTAIN && t >= 480 && cue.exitY() != 0)
            return dev.justwin.Ferry.toPortal((t - 480) / 59.0,
                cue.anchor(), new Vec3(cue.targetX() + 0.5, cue.exitY() + 0.25, cue.targetZ() + 0.5));
        return null;
    }

    private static float time() {
        float t = (float)Math.clamp(playhead, 0.0, Math.max(0.0, cue.act().duration - 0.01));
        // Subtle impact dip on contact frames, recovering smoothly without a harsh freeze.
        float impact = switch (cue.act()) {
            case TREE -> 134;
            case MINE -> t > 80 ? 141 : 61;
            case PILLAR -> 195;
            case SEAM -> 95;
            case ENCHANT -> 115;
            case SERVICE -> 141;
            case BEDS -> 30;
            default -> -100;
        };
        float f = t - impact;
        return f < 0 || f >= 5 ? t : impact + Math.max(0, f - 1.5f) * (5f / 3.5f);
    }

    private static void reset() {
        cue = null;
        playhead = 0.0;
        lastNanos = 0L;
        serverTickAge = 0;
        Props.clear();
    }
}
