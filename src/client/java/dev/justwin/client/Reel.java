package dev.justwin.client;

import dev.justwin.Blueprint;
import dev.justwin.Cue;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EndRodBlock;
import net.minecraft.world.level.block.ObserverBlock;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.state.properties.PistonType;

import static java.lang.Math.*;

/** 30-second (600-tick) performance. Frame numbers refer to the short edit timeline.
 * A 9:16 crop at FOV 70 sees about 0.39 times the depth on either side of the centre line.
 */
final class Reel extends Props {
    Reel(WorldRenderContext c, Cue q, float t) { super(c, q, t); }

    void render() {
        open();
        try {
            if (t < 45) hook();
            else if (t < 105) lumberAndCoal();
            else if (t < 170) villageAndGolem();
            else if (t < 245) oreStormAndEnchant();
            else if (t < 305) castAndRefineGhast();
            else if (t < 370) netherOutsource();
            else if (t < 430) sheepMachineAndIris();
            else if (t < 476) launchAndBarrage();
            else if (t < 550) dragonBedRain();
            else portalEscort();
        } finally {
            pop();
        }
    }

    private void hook() {
        double u = back(go(0, 18)), pop = arc(go(19, 12));
        bench(0, 1.92, 11.5 - 6.8 * u, 1.38, -320 * (1 - u), pop, 1);
        wave(t - 20, 0, 2, 4.7, FIRE, 7.5);
        if (t > 12) shout(Captions.tr("speech.start"), 0, 3.6, 4.7, 1.55);
    }

    private void lumberAndCoal() {
        if (t < 74) {
            double charge = go(45, 28);
            for (int i = 0; i < 13; i++) {
                double a = TAU * i / 13 + charge * 2.8;
                double f = go(45 + i * 0.65, 13);
                double x = sin(a) * 7.4, y = -8 + f * 7.4, d = 11 + cos(a) * 5.2;
                push(x, y, d);
                roll(42 * sin(a) * charge);
                for (int j = 0; j < 5; j++) chip(Blocks.OAK_LOG, 0.25 * j * charge, j, j * charge, 0.99, (j - 2) * 90 * charge);
                cube(Blocks.OAK_LEAVES, 0, 5, 0, 3.4);
                pop();
            }
            for (int i = -1; i <= 1; i += 2) {
                double x = i * 1.77 * cos(t * 0.45), y = 2.19 + i * 1.7 * sin(t * 0.45);
                arm(0, 1.62, 6.2, x, y, 5.7, 0.82);
                item(Items.IRON_AXE, x, y, 5.71, 1.84, t * 25);
            }
            bench(0, 1.62, 6.2, 1.32, -16 + charge * 32, 0.65 * arc(charge), 1);
            burst(t - 60, 0, 2.3, 7.1, Blocks.OAK_PLANKS, 38, 6.2);
        } else {
            // Wooden pickaxe -> cobble, then stone pickaxe -> COAL ore!
            double u = go(74, 31);
            boolean stonePhase = t >= 89;
            var ore = stonePhase ? Blocks.COAL_ORE : Blocks.STONE;
            var pick = stonePhase ? Items.STONE_PICKAXE : Items.WOODEN_PICKAXE;
            var drop = stonePhase ? Items.COAL : Items.COBBLESTONE;
            double swing = ease(go(stonePhase ? 91 : 76, 12));
            for (int i = 0; i < 16; i++) {
                double a = i * 2.4 + t * 0.08;
                chip(ore, 3.2 * sin(a), 2.5 + 2.2 * cos(a), 8.2 + 1.5 * sin(i), 0.92 * (1 - swing * 0.7), t * 14 + i * 40);
                if (swing > 0.55) {
                    double f = step(swing, 0.55, 0.45);
                    item(drop, 2.8 * sin(a) * (1 - f), 2.5 + 2.2 * cos(a) * (1 - f), 7.8, 1.2 * arc(f), f * 300);
                }
            }
            double px = 1.6 * cos(swing * 2.5), py = 2.6 + 1.4 * sin(swing * 2.5);
            arm(-0.7, 1.5, 6.2, px, py, 6.8, 0.95);
            item(pick, px, py, 6.7, 2.5, 220 * swing - 60);
            bench(-0.7, 1.5 + 0.3 * arc(u), 6.2, 1.26, -15 + 30 * swing, 0.4 * arc(swing), 1);
            wave(t - (stonePhase ? 98 : 83), 0.4, 2.5, 7.6, stonePhase ? CYAN : FIRE, 7.5);
        }
    }

    private void villageAndGolem() {
        if (t < 126) {
            double u = go(105, 21);
            mob(EntityType.VILLAGER, 1.2, 0.6, 7.2, 1.28, -38 + 30 * sin(t * 0.9), -18 * arc(u));
            mob(EntityType.ZOMBIE_VILLAGER, -0.1, 0.85, 6.8, 1.15 * back(go(105, 9)), 55, -14);
            for (int i = 0; i < 10; i++) {
                double f = go(108 + i * 1.1, 10);
                if (f > 0 && f < 1) fling(Items.BREAD, f, 1.2, 1.9, 7.2, 0, 1.0, 3.8, 1.8, 0.95 * arc(f), 300);
            }
            bench(-1.1, 1.65, 6.4, 1.22, -14, 0.2, 1);
            shout(Captions.tr("speech.bread"), 1.2, 3.0, 7.2, 1.15);
        } else {
            // Classic 3-block pillar, tender poppy pause, then iron pickaxe!
            double reach = go(131, 12), crush = go(156, 7);
            for (int i = 0; i < 3; i++) cube(Blocks.COBBLESTONE, -0.95, 0.2 + i * 0.72, 7.2, 0.72 * back(go(126 + i * 2, 5)));
            var golem = actor(EntityType.IRON_GOLEM);
            golem.setHealth(23);
            mob(EntityType.IRON_GOLEM, 1.0, 1.15 - 2 * crush, 7.7, 1.04, -23, 86 * crush);
            item(Items.POPPY, mix(0.64, -1.2, reach), mix(2.16, 3.74, reach) + arc(reach), 6.85, 1.21 * (1 - crush), -15);
            bench(-0.92, 2.86, 7.45, 1.28, 10 + 22 * crush, crush, 1);
            item(Items.IRON_AXE, -1.65 + 1.9 * crush, 2.5 - 1.1 * crush, 6.5, 1.72, 91 - 235 * crush);
            if (t >= 134 && t < 154) shout(Captions.tr("speech.flower"), 1.0, 3.2, 7.3, 1.15);
            if (t >= 159) item(Items.IRON_PICKAXE, 0, 2.8, 6.0, 2.4 * back(go(159, 8)), 360 * go(159, 10));
            wave(t - 158, 0.85, 2.2, 7, CYAN, 6.2);
        }
    }

    private void oreStormAndEnchant() {
        double u = go(170, 75);
        // 170..215: Clear Blast Furnace smelt (RAW_IRON / RAW_GOLD / COAL -> 5 big orbiting minerals)
        if (t < 218) {
            double fIn = back(go(172, 9)), fOut = 1.0 - ease(go(206, 10));
            push(0.7, 2.55, 8.4);
            yaw((t - 170) * 16);
            scale(2.0 * fIn * fOut);
            block(Blocks.BLAST_FURNACE.defaultBlockState().setValue(AbstractFurnaceBlock.LIT, true), 0, 0, 0, 1, 1, 1);
            pop();
            for (int i = 0; i < 9; i++) {
                double f = go(172 + i * 1.8, 16);
                if (f <= 0 || f >= 1) continue;
                double a = i * TAU / 9.0;
                var raw = switch (i % 3) {
                    case 0 -> Items.RAW_IRON;
                    case 1 -> Items.RAW_GOLD;
                    default -> Items.COAL;
                };
                fling(raw, f, 0.7 + 3.4 * cos(a), 2.55 + 2.3 * sin(a), 8.4, 0.7, 2.55, 8.4, 0.85, 1.25, 300);
            }
            if (t >= 184) {
                var outputs = new net.minecraft.world.item.Item[]{Items.IRON_INGOT, Items.GOLD_INGOT, Items.LAPIS_LAZULI, Items.REDSTONE, Items.DIAMOND};
                double gather = ease(go(207, 11));
                for (int c = 0; c < 5; c++) {
                    double a = c * TAU / 5.0 + (t - 184) * 0.055;
                    double r = 2.45 * back(go(184 + c * 2, 8)) * (1 - gather);
                    item(outputs[c], 0.7 + r * cos(a), 2.55 + r * sin(a) * 0.82, 7.9, 1.45 * (1 - 0.3 * gather), (t - 184) * 10 + c * 30);
                }
            }
            item(Items.DIAMOND_PICKAXE, 1.8, 3.0, 6.4, 1.85 * back(go(198, 9)), 360 * go(198, 12));
            wave(t - 182, 0.7, 2.55, 8.1, FIRE, 10.5);
        }
        // 214..245: Suit + Bookshelf overload kept cleanly below the top caption bar
        if (t >= 214) {
            for (int i = 0; i < 5; i++) {
                double a = i * TAU / 5 + t * 0.22;
                double f = go(215 + i * 2.5, 18);
                item(Blueprint.JOBS.get(3 + i).result(), 0.7 + 1.85 * cos(a) * (1 - f), 2.35 + sin(a) * (1 - f) * 1.55,
                    7.4 - 3.6 * f, 1.45 * arc(f), 360 * f);
            }
            for (int i = 0; i < 14; i++) {
                double a = i * TAU / 14 + t * 0.14;
                chip(Blocks.BOOKSHELF, 0.6 + cos(a) * 4.3, 2.6 + 2.6 * sin(a), 11.0, 1.15, t * 5);
            }
            if (t > 224) for (int i = -1; i <= 1; i += 2) bolt(0.6 + i * 4.0, 12, 11, 0.6, 2.2, 7.5, 0.08, MAGIC, i);
            wave(t - 234, 0.6, 2.4, 7.5, CYAN, 11);
        }
        bench(-2.15, 1.35 + 0.35 * arc(u), 6.8, 1.15, -14 + 12 * sin(t * 0.22), 0.25 * arc(u), 1);
    }

    private void castAndRefineGhast() {
        double u = go(245, 32);
        // Water + lava speedrun portal cast (no Endermen!)
        for (int side = -1; side <= 1; side += 2) {
            if (t < 275) item(side < 0 ? Items.WATER_BUCKET : Items.LAVA_BUCKET, side * (1.72 - 0.8 * u), 4.3, 7, 1.65, side * 120 * u);
            for (int i = 0; i < 5; i++) {
                double h = go(245 + 3.5 * i, 6);
                cube(h < 1 ? (side < 0 ? Blocks.BLUE_STAINED_GLASS : Blocks.MAGMA_BLOCK) : Blocks.OBSIDIAN,
                    side * 1.5, 4.47 - i, 7.8, h);
            }
            for (int i = 0; i < 2; i++) cube(Blocks.OBSIDIAN, i - 0.5, 2.47 + side * 2, 7.8, 0.99);
        }
        // Grab & refine a Ghast into the blazing ignition fireball!
        if (t >= 262 && t < 294) {
            double squeeze = ease(go(268, 18));
            double launch = ease(go(286, 8));
            double gx = mix(mix(2.6, 1.4, go(262, 8)), 0, launch);
            double gy = mix(2.7, 2.4, launch);
            double gd = mix(7.2, 7.8, launch);
            if (t < 287) {
                double gs = mix(0.76, 0.14, squeeze);
                actor(EntityType.GHAST).setCharging(true);
                push(gx, gy, gd);
                roll(squeeze * squeeze * 1200);
                scale(gs);
                mob(EntityType.GHAST, 0, -1.0, 0, 1.0, -20, 0);
                pop();
                arm(-1.1, 1.35, 6.2, gx - 0.6 * (1 - squeeze), gy, gd, 0.78);
                coil(gx, gy, gd, 1.7 * (1 - 0.65 * squeeze) + 0.3, 0.4, t * 0.4, TAU, FIRE, 0.048);
                shout(Captions.tr("speech.refine"), gx + 0.3, gy + 1.9, gd, 1.15);
            }
            if (t >= 280) {
                item(Items.FIRE_CHARGE, gx, gy, gd, 1.85 * back(go(280, 6)), t * 30);
            }
        }
        double f = go(294, 11);
        box(Blocks.CRYING_OBSIDIAN, 0, 2.43, 7.8 - 5.5 * f, 2 + 3 * f, 3 * f, 0.74);
        bench(-1.05 * (1 - f), 1.2 + arc(u) * 0.6, 6.25, 1.06 * (1 - f), -14 + 10 * sin(t * 0.28), 0, 1);
        wave(t - 294, 0, 2.1, 7, MAGIC, 12);
    }

    private void netherOutsource() {
        if (t < 338) {
            double u = go(325, 13), x = 0.9 + u * 7.5, y = 0.55 + u * 6.2;
            mob(EntityType.PIGLIN, x, y, 7.4 + u * 11, 1.33, -11 + u * 740, -920 * u);
            bench(-0.97, 1.68, 6.44, 1.14, 15 - 45 * arc(u), arc(u), 1);
            item(Items.GOLD_INGOT, 0.33, 1.84, 6.73, 1.05, 0);
            arm(-0.97, 1.68, 6.44, x, y + 1, 7.4 + u * 11, 0.8 * (1 - u));
            for (int i = 0; i < 8; i++) fling(Items.ENDER_PEARL, go(308 + i * 2, 8), 0.97, 2.3, 7, -0.92, 1.39, 6, 0.63, 0.79, 320);
            wave(t - 326, 1, 2, 7, FIRE, 5.5);
        } else {
            var e = actor(EntityType.BLAZE);
            var captured = blazeModel();
            captured.setupAnim(e, 0, 0, (float)t, -18, (float)(sin(t * 0.55) * 14));
            for (int i = 0; i < 12; i++) {
                var part = captured.root().getChild("part" + i);
                double f = ease(go(339 + i * 1.9, 10));
                part.visible = f < 1;
                part.x = (float)mix(part.x, -9.35, f);
                part.y = (float)mix(part.y, 17.5, f);
                part.z = (float)mix(part.z, -4.8, f);
                if (f > 0 && f < 1) ray(-0.75, 1.65, 6.22, 0.42 + part.x / 8.0, 3.24 - part.y / 8.0, 7.33 + part.z / 8.0, 0.025, FIRE, 173);
            }
            push(0.42, 0.52, 7.33);
            scale(2, -2, -2);
            m.translate(0, -1.5, 0);
            var texture = mc.getEntityRenderDispatcher().getRenderer(e).getTextureLocation(e);
            captured.renderToBuffer(m, buffers.getBuffer(captured.renderType(texture)), LIT,
                net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
            pop();
            bench(-0.75, 1.64, 6.22, 1.21, -12 + go(338, 32) * 22, 0.33, 1);
            wave(t - 362, 0, 2.44, 7, FIRE, 6.5);
        }
    }

    private void sheepMachineAndIris() {
        if (t < 406) {
            // Slower, rigid zero-gap Sticky Piston + Piston Head + End Rod + Dual Face-to-Face Observers!
            double cycle = ((t - 370) % 10.0) / 10.0;
            double ext = ease(sin(PI * cycle));
            boolean clockOn = cycle < 0.5;
            var sheep = actor(EntityType.SHEEP);
            sheep.setSheared(cycle < 0.45);
            sheep.setColor(Blueprint.COLORS.get((int)clamp((t - 372) / 4, 0, 7)));
            push(0.3, 0.75, 7.6);
            yaw(-16);
            pitch(6);
            scale(0.82);
            cube(cycle < 0.45 ? Blocks.DIRT : Blocks.GRASS_BLOCK, 0, -0.5, 0, 1.45);
            mob(EntityType.SHEEP, -0.08 - 0.14 * ext, 0.24, 0, 1.18, -75, 3 * ext);
            boolean extended = ext > 0.04;
            block(Blocks.STICKY_PISTON.defaultBlockState().setValue(PistonBaseBlock.FACING, Direction.WEST).setValue(PistonBaseBlock.EXTENDED, extended),
                2.4, 1.13, 0, 1.0, 1.0, 1.0);
            if (extended) {
                block(Blocks.PISTON_HEAD.defaultBlockState().setValue(PistonHeadBlock.FACING, Direction.WEST).setValue(PistonHeadBlock.TYPE, PistonType.STICKY),
                    2.4 - ext, 1.13, 0, 1.0, 1.0, 1.0);
            }
            block(Blocks.END_ROD.defaultBlockState().setValue(EndRodBlock.FACING, Direction.WEST),
                1.4 - ext, 1.13, 0, 1.0, 1.0, 1.0);
            block(Blocks.OBSERVER.defaultBlockState().setValue(ObserverBlock.FACING, Direction.EAST).setValue(ObserverBlock.POWERED, clockOn),
                3.4, 1.13, 0, 1.0, 1.0, 1.0);
            block(Blocks.OBSERVER.defaultBlockState().setValue(ObserverBlock.FACING, Direction.WEST).setValue(ObserverBlock.POWERED, !clockOn),
                4.4, 1.13, 0, 1.0, 1.0, 1.0);
            burst((t - 372) % 10, 0, 1.45, 0, Blocks.WHITE_WOOL, 14, 2.8);
            pop();
            for (int i = 0; i < 8; i++) {
                double f = go(373 + i * 2.5, 14), a = i * PI / 4 + f * 2.8;
                item(Blueprint.BEDS.get(i), 0.3 + 2.1 * cos(a), 3.1 + sin(a) * 1.9, 7.1, 1.45 * f, 360 * f);
            }
            bench(-2.35, 1.15, 6.7, 0.96, -15, 0.18 * ext, 1);
        } else {
            double u = go(406, 24);
            push(0, 2.52, 10 - 9.2 * u);
            roll(360 * ease(u));
            for (int i = 0; i < 12; i++) {
                double a = i * PI / 6;
                cube(Blocks.END_PORTAL_FRAME, 2.16 * cos(a), 2.16 * sin(a), 0, 1.03);
                item(Items.ENDER_EYE, 2.16 * cos(a), 2.16 * sin(a), -0.54, 0.85, 0);
            }
            box(Blocks.BLACK_CONCRETE, 0, 0, 0, 3.86, 3.86, 0.33);
            coil(0, 0, -0.64, 1.84, PI / 2, t * 0.24, TAU, CYAN, 0.118);
            pop();
        }
    }

    private void launchAndBarrage() {
        for (int i = -2; i <= 2; i++) for (int j = -2; j <= 2; j++) cube(Blocks.OBSIDIAN, i, -0.5, j, 1);
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < 11; i++) {
                double d = 14 - (t * 1.33 + 1.5 * i) % 16;
                ray(side * 2.43, 1.13 + sin(i * 32) * 1.52, d, side * 2.43, 1.13 + sin(i * 32) * 1.52, d - 4, 0.039, MAGIC, 213);
            }
            mob(EntityType.SKELETON, side * 2.6, 0.3, 6.2, 1.05, 165 * side, 0);
            ray(side * 2.6, 1.8, 6.2, side * 6, 10, 18, 0.06, CYAN, 180);
        }
        bench(-0.85, 0.91, 3.54, 0.72, -16, 0, 1);
    }

    private void dragonBedRain() {
        // Quick giant dragon bed tease, then rapid bed explosion volley!
        if (t < 508) {
            double popBed = back(go(476, 10));
            push(0, 1.1, 15.8);
            scale(popBed);
            box(Blocks.DARK_OAK_PLANKS, 0, -0.5, 0, 9.2, 0.65, 7.2);
            box(Blocks.RED_WOOL, 0, 0.15, 0, 8.8, 0.9, 6.8);
            box(Blocks.WHITE_WOOL, 0, 0.75, -2.2, 6.2, 0.75, 2.1);
            pop();
        }
        for (int i = 0; i < 12; i++) {
            double u = go(488 + i * 4.5, 12);
            if (u <= 0 || u >= 1) continue;
            double x = (i % 2 == 0 ? 1 : -1) * 2.14;
            fling(Blueprint.BEDS.get(i % 8), u, x, 1, 4, 0, 0.7, 14, 3.54, 2.38, 360);
            ray(x * (1 - u), 1 - 0.3 * u + 3.54 * arc(u), 4 + u * 10, x * (1 - u), 0.7 - 0.3 * u + 3.54 * arc(u), 3 + u * 10, 0.078, FIRE, 173);
        }
        if (t >= 492) wave((t - 492) % 8, 0, 1.2, 14, FIRE, 8.0);
        bench(-1.1, 1.27, 5.31, 1.04, 18 * sin(t), 0.52 * abs(sin(t)), 1);
    }

    private void portalEscort() {
        if (t < 565) {
            rebuild(t - 550, true);
        } else {
            // Smooth dive into the active End Portal!
            for (int i = 0; i < 5; i++) {
                double ringD = 1.8 + i * 1.7;
                coil(0, -0.35 - i * 0.62, ringD, 2.1 - 0.16 * i, 1.57, t * 0.22 + i, TAU, i % 2 == 0 ? CYAN : MAGIC, 0.055);
            }
            bench(-1.65, 0.9, 4.4, 0.95, -14, 0, 1);
            shout(Captions.tr("speech.portal"), -1.65, 1.95, 4.4, 0.82);
        }
    }
}
