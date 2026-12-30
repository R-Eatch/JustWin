package dev.justwin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Choreograph the perch. The bed block itself resolves every explosion and all damage. */
final class Finale {
    private final ServerLevel end;
    private EnderDragon dragon;
    private BlockPos bed;
    private boolean encore;
    private Vec3 approach;
    int beds;

    Finale(ServerLevel end) {
        this.end = end;
    }

    Stage balcony() {
        // Level.getHeight returns the dimension's minimum for a chunk that hasn't loaded.
        end.getChunk(0, 0);
        var fight = end.getDragonFight();
        BlockPos center = fight == null ? null : fight.saveData().exitPortalLocation().orElse(null);
        int y = center == null ? end.getHeight(Heightmap.Types.MOTION_BLOCKING, 0, 0) - 1 : center.getY();
        bed = new BlockPos(0, y + 5, 0);
        int floor = Math.max(bed.getY(), end.getHeight(Heightmap.Types.MOTION_BLOCKING, 0, 14));
        JustWin.LOG.info("Balcony Y={}, fountain Y={}", floor, y);
        return new Stage(end, new BlockPos(0, floor, 14), Direction.NORTH, -6);
    }

    boolean ready() {
        if (dragon != null) return true;
        var fight = end.getDragonFight();
        if (fight == null) throw new IllegalStateException("No dragon fight in the End");
        var data = fight.saveData();
        if (data.needsStateScanning() || data.isRespawning()) return false;
        data.exitPortalLocation().ifPresent(p -> bed = p.above(5));
        if (data.dragonKilled()) {
            // Never reset a completed fight or close its portal on repeat performances.
            encore = true;
            dragon = EntityType.ENDER_DRAGON.create(end);
            if (dragon == null) throw new IllegalStateException("Cannot spawn encore dragon");
            dragon.moveTo(0.5, bed.getY()+22, -28.5, 180, 0);
            end.addFreshEntity(dragon);
        } else if (fight.getDragonUUID() != null && end.getEntity(fight.getDragonUUID()) instanceof EnderDragon boss) {
            dragon = boss;
        } else {
            var existing = end.getDragons().stream().findFirst();
            if (existing.isEmpty()) return false;
            dragon = existing.get();
        }
        approach = dragon.position();
        JustWin.LOG.info("Dragon ready, perch {} encore {}", bed, encore);
        return true;
    }

    int health() { return dragon == null ? 200 : (int)Math.ceil(dragon.getHealth()); }
    boolean down() { return dragon != null && (dragon.isDeadOrDying() || dragon.isRemoved()); }

    void perch(double u, int beat) {
        perch(u, beat, 0);
    }

    void perch(double u, int beat, double sleep) {
        if (down()) return;
        u = Math.clamp(u, 0, 1);
        double ease = u * u * (3 - 2 * u);
        double settle = Math.clamp(sleep, 0, 1);
        double flinch = beat < 0 ? 0 : Math.sin(beat * Math.PI / 16) * Math.max(0, 1 - beat / 16.0);
        var mark = Vec3.atCenterOf(bed).add(0, 2.1 - 1.05 * settle + flinch * 3, -6.5 + 1.1 * settle - flinch * 2);
        Vec3 at = approach.lerp(mark, ease).add(11 * Math.sin(Math.PI * ease), 5 * Math.sin(Math.PI * ease), 0);
        dragon.getPhaseManager().setPhase(EnderDragonPhase.HOVERING);
        dragon.setDeltaMovement(Vec3.ZERO);
        dragon.yRotA = 0;
        dragon.moveTo(at.x, at.y, at.z, 180 + (float)(50 * Math.sin(Math.PI * ease)), 0);
    }

    void clearCrystals() {
        if (encore) return;
        var spikes = net.minecraft.world.level.levelgen.feature.SpikeFeature.getSpikesForLevel(end);
        for (var spike : spikes) {
            Vec3 target = new Vec3(spike.getCenterX() + .5, spike.getHeight() + 1, spike.getCenterZ() + .5);
            var box = new net.minecraft.world.phys.AABB(target, target).inflate(1.65);
            for (var crystal : end.getEntitiesOfClass(net.minecraft.world.entity.boss.enderdragon.EndCrystal.class, box)) {
                if (!crystal.isInvulnerable() && crystal.getBeamTarget() == null)
                    crystal.hurt(end.damageSources().generic(), 10);
            }
        }
    }

    // Arrows run from the projected skeletons to the actual vanilla spike tops, even behind the viewer.
    void volley(int tick, Stage stage) {
        if(tick<24 || tick>=134 || encore)return;
        var spikes=net.minecraft.world.level.levelgen.feature.SpikeFeature.getSpikesForLevel(end);
        for(int i=0;i<spikes.size();i++) {
            int age=tick-24-i*9;
            if(age<0 || age>20)continue;
            var spike=spikes.get(i);
            Vec3 target=new Vec3(spike.getCenterX()+.5,spike.getHeight()+1,spike.getCenterZ()+.5);
            Vec3 from=stage.origin().add((i%2==0?-1:1)*(2.65+i%3),1.9,-6);
            for(int j=0;j<4;j++) {
                double u=(age+j*.25)/20;
                Vec3 p=from.lerp(target,u).add(0,13*u*(1-u),0);
                end.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,p.x,p.y,p.z,1,.01,.01,.01,0);
            }
            if(age==20) {
                var box=new net.minecraft.world.phys.AABB(target,target).inflate(1.45);
                for(var crystal:end.getEntitiesOfClass(net.minecraft.world.entity.boss.enderdragon.EndCrystal.class,box)) {
                    if(!crystal.isInvulnerable() && crystal.getBeamTarget()==null)
                        crystal.hurt(end.damageSources().generic(),10);
                }
            }
        }
    }

    void speedDeath() {
        if(down() && !dragon.isRemoved()) dragon.dragonDeathTime=Math.max(180,dragon.dragonDeathTime);
    }

    void blast(ServerPlayer player, Item item, boolean fast) {
        // Keep the temporary bed above the fountain, clear of the egg and torches.
        BlockPos head = bed;
        BlockPos foot = head.south();
        clearClutter(head);
        clearClutter(foot);
        if (!replaceable(head) || !replaceable(foot)) {
            head = bed.above();
            foot = head.south();
            clearClutter(head);
            clearClutter(foot);
        }
        if (!replaceable(head) || !replaceable(foot)) throw new IllegalStateException("Occupied dragon perch");
        var state = Block.byItem(item).defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH);
        end.setBlock(foot, state.setValue(BedBlock.PART, BedPart.FOOT), Block.UPDATE_CLIENTS);
        end.setBlock(head, state.setValue(BedBlock.PART, BedPart.HEAD), Block.UPDATE_CLIENTS);
        int before = health();
        if (fast) dragon.invulnerableTime=0;
        dragon.setLastHurtByPlayer(player);
        try {
            end.getBlockState(head).useWithoutItem(end, player,
                new BlockHitResult(Vec3.atCenterOf(head), Direction.UP, head, false));
        } finally {
            if (end.getBlockState(foot).is(state.getBlock())) end.removeBlock(foot, false);
            if (end.getBlockState(head).is(state.getBlock())) end.removeBlock(head, false);
        }
        JustWin.LOG.info("Bed {} | {} -> {} HP | head {}", ++beds, before, health(), dragon.head.position());
        if (beds >= 16 && !down()) throw new IllegalStateException("Dragon resisted the bed explosions");
    }

    private void clearClutter(BlockPos p) {
        var s = end.getBlockState(p);
        if (s.is(Blocks.FIRE) || s.is(Blocks.SNOW) || s.is(Blocks.TORCH) || s.is(Blocks.WALL_TORCH) || s.is(net.minecraft.tags.BlockTags.WOOL_CARPETS)) {
            end.removeBlock(p, false);
        }
    }

    private boolean replaceable(BlockPos p) {
        return end.isEmptyBlock(p) || end.getBlockState(p).is(Blocks.FIRE);
    }

    BlockPos exit() {
        var fight = end.getDragonFight();
        BlockPos center = (fight == null ? java.util.Optional.<BlockPos>empty() : fight.saveData().exitPortalLocation()).orElse(bed.below(5));
        for (var p : BlockPos.betweenClosed(center.offset(-3,-1,-3), center.offset(3,1,3)))
            if (end.getBlockState(p).is(Blocks.END_PORTAL)) return p.immutable();
        return null;
    }

    void release() {
        if (dragon == null || down()) return;
        if (encore) dragon.discard();
        else dragon.getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
    }
}
