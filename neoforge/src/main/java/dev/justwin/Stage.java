package dev.justwin;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EndPortalFrameBlock;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.structures.StrongholdPieces;
import net.minecraft.world.phys.Vec3;

/** Find sight lines without excavating someone's base. */
record Stage(ServerLevel level, BlockPos feet, Direction facing, float pitch) {
    Vec3 origin() { return Vec3.atBottomCenterOf(feet); }
    float yaw() { return facing.toYRot(); }

    static Stage surface(ServerLevel level, BlockPos near, Direction dir) {
        int y = near.getY();
        for (int d = -3; d <= 10; d++) {
            for (int x = -6; x <= 6; x++) {
                BlockPos at = near.relative(dir, d).relative(dir.getClockWise(), x);
                y = Math.max(y, level.getHeight(Heightmap.Types.MOTION_BLOCKING, at.getX(), at.getZ()));
            }
        }
        return new Stage(level, new BlockPos(near.getX(), Math.min(y + 4, level.getMaxBuildHeight()-2), near.getZ()), dir, -9);
    }

    static Stage nether(ServerLevel level, BlockPos from) {
        int cx = Math.floorDiv(from.getX(), 8) & ~15;
        int cz = Math.floorDiv(from.getZ(), 8) & ~15;
        // Search entire chunk-sized openings from the ceiling down, then the sea of lava.
        for (int[] offset : new int[][]{{0,0},{1,0},{0,1},{-1,0},{0,-1},{2,2},{-2,-2},{2,-2},{-2,2}}) {
            int x = cx + offset[0] * 16, z = cz + offset[1] * 16;
            var chunk = level.getChunk(x >> 4,z >> 4);
            for (int y = 88; y >= 34; y -= 2) {
                for(int dx : new int[]{5,10}) for(int dz : new int[]{5,10}) {
                    BlockPos mid = new BlockPos(x+dx,y,z+dz);
                    if (!chunk.getBlockState(mid).isAir()) continue;
                    for (Direction dir : Direction.Plane.HORIZONTAL) {
                        BlockPos spot = mid.relative(dir.getOpposite(),4);
                        if (!chunk.getBlockState(spot.below()).isAir()) continue;
                        boolean clear = true;
                        for(int d=0; clear && d<=8; d++) {
                            int width=d<3 ? d+1 : 4;
                            for(int w=-width; clear && w<=width; w++) {
                                var base=spot.relative(dir,d).relative(dir.getClockWise(), w);
                                for(int h=0;h<=4;h++)
                                    if(!chunk.getBlockState(base.above(h)).isAir()) { clear=false; break; }
                            }
                        }
                        if(clear) return new Stage(level,spot,dir,-5);
                    }
                }
            }
        }
        return new Stage(level, new BlockPos(cx + 8, 129, cz + 12), Direction.NORTH, -5);
    }

    record Room(Stage stage, BlockPos center, List<BlockPos> frames) {
        void fill(int i) {
            ServerLevel level = stage.level;
            BlockPos pos = frames.get(i);
            var state = level.getBlockState(pos);
            if (state.is(Blocks.END_PORTAL_FRAME)) {
                level.setBlockAndUpdate(pos, state.setValue(EndPortalFrameBlock.HAS_EYE, true));
                level.levelEvent(1503, pos, 0);
            }
        }
        boolean activate() {
            ServerLevel level = stage.level;
            for (BlockPos p : frames)
                if (!level.getBlockState(p).is(Blocks.END_PORTAL_FRAME)
                    || !level.getBlockState(p).getValue(EndPortalFrameBlock.HAS_EYE)) return false;
            for (BlockPos p : BlockPos.betweenClosed(center.offset(-1,0,-1), center.offset(1,0,1))) {
                var state = level.getBlockState(p);
                if (!state.isAir() && !state.is(Blocks.END_PORTAL) && !state.is(Blocks.LAVA)) return false;
            }
            for (BlockPos p : BlockPos.betweenClosed(center.offset(-1,0,-1), center.offset(1,0,1)))
                level.setBlockAndUpdate(p, Blocks.END_PORTAL.defaultBlockState());
            level.levelEvent(1038, center, 0);
            return true;
        }
    }

    static Room findRoom(ServerLevel level, BlockPos from) {
        if (!level.getServer().getWorldData().worldGenOptions().generateStructures()) return null;
        BlockPos found = level.findNearestMapStructure(StructureTags.EYE_OF_ENDER_LOCATED, from, 100, false);
        if (found == null || !level.getWorldBorder().isWithinBounds(found)) return null;
        var key = level.registryAccess().registryOrThrow(Registries.STRUCTURE).getOrThrow(BuiltinStructures.STRONGHOLD);
        ChunkPos chunk = new ChunkPos(found);
        var start = level.getChunk(chunk.x, chunk.z, ChunkStatus.STRUCTURE_STARTS).getStartForStructure(key);
        if (start == null || !start.isValid()) return null;
        for (var piece : start.getPieces()) {
            if (!(piece instanceof StrongholdPieces.PortalRoom)) continue;
            var box = piece.getBoundingBox();
            List<BlockPos> frames = new ArrayList<>();
            int x = 0, z = 0;
            for (var pos : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
                if (level.getBlockState(pos).is(Blocks.END_PORTAL_FRAME)) {
                    frames.add(pos.immutable());
                    x += pos.getX();
                    z += pos.getZ();
                }
            }
            if (frames.size() != 12) continue;
            BlockPos center = new BlockPos(x / 12, frames.getFirst().getY(), z / 12);
            Direction dir = piece.getOrientation();
            if (dir == null) continue;
            BlockPos spot = center.relative(dir.getOpposite(), 6).above(2);
            if (!level.isEmptyBlock(spot) || !level.isEmptyBlock(spot.above())) continue;
            // Order follows the eye carousel starting at the far left of the ring.
            List<BlockPos> ordered = new ArrayList<>();
            for (int i = 0; i < 12; i++) {
                var pos = ring(center, dir, i);
                if (!frames.contains(pos)) return null;
                ordered.add(pos);
            }
            return new Room(new Stage(level, spot, dir, 24), center, ordered);
        }
        return null;
    }

    static BlockPos ring(BlockPos center, Direction dir, int i) {
        for (int side = 0; side < i / 3; side++) dir = dir.getClockWise();
        return center.relative(dir, 2).relative(dir.getClockWise(), i % 3 - 1);
    }
}
