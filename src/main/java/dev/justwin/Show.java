package dev.justwin;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;

final class Show {
    final ServerPlayer player;
    private final ServerLevel home;
    private final Vec3 start;
    private final float yaw, pitch;
    private final Workshop workshop = new Workshop();
    private final Finale finale;
    private final boolean fast, vertical;
    private final int variant;
    private Stage landing;
    private final ShortDirector shortCut;
    private IronGolem golem;
    private Vec3 golemPos;
    private BlockPos exitPortal;
    private boolean hadNoGravity, isWaiting;
    private int elapsed;
    private Stage stage, surface;
    private Stage.Room room;
    private BlockPos support;
    private int age, waiting;
    Act act;

    Show(ServerPlayer p,boolean fast,boolean vertical) {
        this.vertical=vertical;
        this.variant=p.getRandom().nextInt(32);
        this.act=fast?Act.REEL:Act.CALL;
        shortCut=fast?new ShortDirector(this):null;
        this.fast=fast;
        player = p;
        home = p.serverLevel();
        start = p.position();
        yaw = p.getYRot();
        pitch = p.getXRot();
        finale = new Finale(p.getServer().getLevel(Level.END));
    }

    boolean tick() {
        if(fast) return shortCut.tick();
        if(age==0) begin();
        if(!valid())return true;
        if(act==Act.FLIGHT) ride(age);
        else if(act==Act.CURTAIN && age>=480 && exitPortal!=null) ridePortal((age-480)/59.0);
        else pin();
        if(act==Act.BARRAGE && age>=24 && !waitForBoss())return false;
        int stride=act.stride(age,finale.beds);
        if(age%4==0 || act==Act.CURTAIN && age==480)sync();
        int beforeAge=age;
        for(int i=0;i<stride && age<act.duration;i++,age++)step();
        if(act==Act.BEDS && beforeAge<=30 && age>30)sync();
        elapsed++;
        if(age>=act.duration) {
            if(act==Act.CURTAIN) { finish(); return true; }
            if(act==Act.SERVICE && finale.down())act=Act.CURTAIN;
            else if(act!=Act.BEDS || finale.down())act=Act.values()[act.ordinal()+1];
            age=0;
        }
        return false;
    }

    boolean valid() {
        if(stage.level()==player.serverLevel() && player.isAlive())return true;
        cancel();
        return false;
    }

    boolean waitForBoss() {
        if(finale.ready()) {
            if(isWaiting) { isWaiting=false; sync(); }
            return true;
        }
        if(!isWaiting) { isWaiting=true; sync(); }
        if(++waiting>1200)throw new IllegalStateException("Timed out waiting for the End arena");
        if(waiting%20==0)sync();
        return false;
    }

    void craft(Act job,int tick) {
        var delivery = workshop.run(job,tick);
        if (delivery != null) {
            var stack = Enchanting.finish(delivery,player.registryAccess());
            var slot = player.getEquipmentSlotForItem(stack);
            if (player.getItemBySlot(slot).isEmpty()) {
                player.setItemSlot(slot, stack);
                net.minecraft.advancements.CriteriaTriggers.INVENTORY_CHANGED.trigger(player, player.getInventory(), stack);
            } else {
                player.getInventory().placeItemBackInInventory(stack);
                net.minecraft.advancements.CriteriaTriggers.INVENTORY_CHANGED.trigger(player, player.getInventory(), stack);
            }
        }

        switch (job) {
            case TREE -> { if (tick == 203) stash(new ItemStack(Items.CRAFTING_TABLE, 1)); }
            case MINE -> {
                if (tick == 74) stash(new ItemStack(Items.COBBLESTONE, 6));
                if (tick == 112) stash(new ItemStack(Items.STONE_PICKAXE, 1));
                if (tick == 154) stash(new ItemStack(Items.COAL, 4));
            }
            case VILLAGE -> {
                if (tick == 150) {
                    workshop.take(Items.BREAD, 16);
                    pack(new ItemStack(Items.BREAD, 16));
                }
            }
            case PILLAR -> {
                if (tick == 201) stash(new ItemStack(Items.IRON_INGOT, 3));
                if (tick == 243) stash(new ItemStack(Items.IRON_PICKAXE, 1));
            }
            case DEEP -> {
                if (tick == 145) {
                    stash(new ItemStack(Items.DIAMOND, 3));
                    stash(new ItemStack(Items.GOLD_INGOT, 4));
                    stash(new ItemStack(Items.LAPIS_LAZULI, 6));
                    stash(new ItemStack(Items.REDSTONE, 8));
                }
                if (tick == 268) stash(new ItemStack(Items.OBSIDIAN, 4));
                if (tick == 272) {
                    workshop.take(Items.DIAMOND_PICKAXE, 1);
                    pack(new ItemStack(Items.DIAMOND_PICKAXE));
                }
            }
            case GATE -> { if (tick == 49) stash(new ItemStack(Items.LAVA_BUCKET, 1)); }
            case NETHER -> {
                if (tick == 117) player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 3600, 0, false, false, true));
                if (tick == 205) stash(new ItemStack(Items.BLAZE_ROD, 6));
                if (tick == 391) stash(new ItemStack(Items.ENDER_EYE, 2));
            }
            default -> {}
        }
    }

    private void step() {
        craft(act,age);
        switch(act) {
            case PILLAR -> tower();
            case EYES -> {
                if (age == 42) {
                    room = Stage.findRoom(home, surface.feet());
                    JustWin.LOG.info("Stronghold portal {}", room == null ? "mobile" : room.center());
                }
            }
            case ROOM -> {
                if (room != null) {
                    if (age >= 30 && age < 114 && (age - 30) % 7 == 0) room.fill((age - 30) / 7);
                    if (age == 120) JustWin.LOG.info("Portal active: {}", room.activate());
                }
            }
            case BARRAGE -> finale.volley(age,stage);
            case END -> {
                if (age >= 32) finale.perch((age - 32) / 115.0, -1);
            }
            case SERVICE -> {
                double sleep = age < 141 ? Math.clamp((age - 25) / 80.0, 0, 1) : 0;
                finale.perch(1, age < 141 ? -1 : age - 141, sleep);
                if(age==141 && !finale.down())fire();
            }
            case BEDS -> {
                finale.perch(1,age<30?age+14:age-30);
                if (age == 30 && !finale.down()) fire();
            }
            case CURTAIN -> {
                if (age == 465) sendEndSummary();
                if (age == 480) startPortalGlide();
            }
            default -> {}
        }
    }

    void sendEndSummary() {
        player.sendSystemMessage(
            Component.translatable("justwin.chat.tag").withStyle(net.minecraft.ChatFormatting.GOLD)
                .append(" ")
                .append(Component.translatable("justwin.chat.end",
                    Component.literal(Integer.toString(finale.beds)).withStyle(net.minecraft.ChatFormatting.YELLOW))
                    .withStyle(net.minecraft.ChatFormatting.WHITE)));
    }

    private void stash(ItemStack stack) {
        var inventory = player.getInventory();
        for (int i = 9; i < 36; i++) {
            if (inventory.getItem(i).isEmpty()) {
                inventory.setItem(i, stack);
                net.minecraft.advancements.CriteriaTriggers.INVENTORY_CHANGED.trigger(player, inventory, stack);
                return;
            }
        }
        pack(stack);
    }

    private void pack(ItemStack stack) {
        var inventory=player.getInventory();
        for(int i=8;i>=0;i--) {
            if(i!=inventory.selected && inventory.getItem(i).isEmpty()) {
                inventory.setItem(i,stack);
                net.minecraft.advancements.CriteriaTriggers.INVENTORY_CHANGED.trigger(player, inventory, stack);
                return;
            }
        }
        inventory.placeItemBackInInventory(stack);
        net.minecraft.advancements.CriteriaTriggers.INVENTORY_CHANGED.trigger(player, inventory, stack);
    }

    private void tower() {
        if (age == 0) {
            golemPos=stage.origin().add(new Vec3(1.62,-.54,-7.5).yRot((float)Math.toRadians(180-stage.yaw())));
            golem=new IronGolem(EntityType.IRON_GOLEM,home) {
                @Override public net.minecraft.world.entity.item.ItemEntity spawnAtLocation(ItemStack item,float offset) {
                    // This actor's entire iron drop is swept straight into the flying crafting grid; drop no stray poppy.
                    if(item.is(Items.IRON_INGOT)) { ironLoot+=item.getCount(); return null; }
                    if(item.is(Items.POPPY)) return null;
                    return super.spawnAtLocation(item,offset);
                }
            };
            golem.setPlayerCreated(true);
            golem.setNoGravity(true);
            golem.setNoAi(true);
            golem.moveTo(golemPos.x,golemPos.y,golemPos.z,stage.yaw()+128,0);
            golem.yBodyRot=golem.yHeadRot=stage.yaw()+128;
            home.addFreshEntity(golem);
        }
        if(age==107 && golem.isAlive())golem.offerFlower(true);
        if(age==149 && golem.isAlive())golem.offerFlower(false);
        if ((age==61 || age==79 || age==97 || age==195) && golem.isAlive()) {
            golem.invulnerableTime=0;
            golem.hurt(player.damageSources().playerAttack(player),26);
        }
        if(age==201) {
            if(golem.isAlive()) {
                golem.invulnerableTime=0;
                golem.kill();
            }
            JustWin.LOG.info("Tower complete, collected {} iron",ironLoot);
            int extra=workshop.collectIron(ironLoot);
            if(extra>0)pack(new ItemStack(Items.IRON_INGOT,extra));
        }
        if(golem.isAlive() && golemPos!=null) {
            golem.setDeltaMovement(Vec3.ZERO);
            golem.setPos(golemPos.x,golemPos.y,golemPos.z);
        }
        if(age==257 && !golem.isRemoved()) golem.discard();
    }

    private int ironLoot;

    private void begin() {
        JustWin.LOG.info("Act {}", act);
        switch (act) {
            case CALL -> launch();
            case NETHER -> move(Stage.nether(player.getServer().getLevel(Level.NETHER),surface.feet()));
            case WOOL -> move(surface);
            case ROOM -> {
                if(room!=null) move(room.stage());
            }
            case FLIGHT -> depart();
            case BARRAGE -> move(stage);
            default -> {}
        }
    }

    void launch() {
        player.stopRiding();
        player.stopFallFlying();
        hadNoGravity = player.isNoGravity();
        player.setNoGravity(true);
        surface=Stage.surface(home,player.blockPosition(),player.getDirection());
        if(fast) {
            landing=finale.balcony();
            landing.level().getChunk(6,0);
        }
        move(surface);
    }

    void depart() {
        clearSupport();
        stage=fast?landing:finale.balcony();
        var entry=Ferry.at(0,stage.feet().getY());
        stage.level().getChunkAt(BlockPos.containing(entry.pos()));
        teleport(stage.level(),entry.pos(),entry.yaw(),entry.pitch());
    }

    void ride(double tick) {
        Ferry ride=Ferry.at(tick,stage.feet().getY());
        Vec3 p=ride.pos();
        player.setDeltaMovement(Vec3.ZERO);
        player.fallDistance=0;
        player.connection.teleport(p.x,p.y,p.z,ride.yaw(),ride.pitch());
    }

    void startPortalGlide() {
        exitPortal = finale.exit();
        clearSupport();
        sync();
    }

    void ridePortal(double u) {
        if (exitPortal == null) { pin(); return; }
        Ferry ride = Ferry.toPortal(u, stage.origin(), Vec3.atBottomCenterOf(exitPortal).add(0, 0.25, 0));
        Vec3 p = ride.pos();
        player.setDeltaMovement(Vec3.ZERO);
        player.fallDistance = 0;
        player.connection.teleport(p.x, p.y, p.z, ride.yaw(), ride.pitch());
    }

    void land() { move(stage); }
    void fire() { finale.blast(player,workshop.loadBed(finale.beds),fast); }
    void reelIron() { workshop.collectIron(3); }
    Finale fight() { return finale; }
    void publish(int tick) { age=elapsed=tick; sync(); }
    void pin() {
        Vec3 pos = stage.origin();
        player.fallDistance = 0;
        player.clearFire();
        player.setAirSupply(player.getMaxAirSupply());
        if (player.getDeltaMovement().lengthSqr() > 0.01) {
            player.setDeltaMovement(Vec3.ZERO);
            player.hurtMarked = true;
        }
        if (player.position().distanceToSqr(pos) > 0.09)
            player.connection.teleport(pos.x, pos.y, pos.z, player.getYRot(), player.getXRot());
    }

    private void move(Stage next) {
        clearSupport();
        stage = next;
        var p = stage.origin();
        var floor = stage.feet().below();
        if (stage.level().isEmptyBlock(floor) && stage.level().isInWorldBounds(floor)) {
            support = floor;
            stage.level().setBlockAndUpdate(floor, Blocks.TINTED_GLASS.defaultBlockState());
        }
        teleport(stage.level(), p, stage.yaw(), stage.pitch());
    }

    private void teleport(ServerLevel level, Vec3 pos, float yaw, float pitch) {
        player.setDeltaMovement(Vec3.ZERO);
        player.fallDistance = 0;
        player.teleportTo(level, pos.x, pos.y, pos.z, yaw, pitch);
    }

    private void clearSupport() {
        if (support != null && stage.level().getBlockState(support).is(Blocks.TINTED_GLASS))
            stage.level().removeBlock(support, false);
        support = null;
    }

    private void sync() {
        var target = exitPortal != null ? exitPortal : (room == null ? BlockPos.ZERO : room.center());
        ServerPlayNetworking.send(player, new Cue(act, age, stage.origin(), stage.yaw(),
            target.getX(), target.getZ(), room != null, finale.beds, finale.health(), vertical, elapsed, variant,
            isWaiting, exitPortal == null ? 0 : exitPortal.getY()));
    }

    void finish() {
        if(fast)elapsed=Act.REEL.duration;
        var portal = exitPortal != null ? exitPortal : finale.exit();
        if (portal == null) throw new IllegalStateException("No active exit fountain");
        act = Act.OFF;
        isWaiting = false;
        sync();
        clearSupport();
        player.setNoGravity(hadNoGravity);
        player.setPortalCooldown(0);
        teleport(stage.level(), Vec3.atBottomCenterOf(portal).add(0, 0.1, 0), 180, 0);
        JustWin.LOG.info("Finished with {} beds in {} ticks (+{} waiting), entered exit {}", finale.beds,elapsed,waiting,portal);
    }

    void cancel() {
        if(golem!=null && !golem.isRemoved()) golem.discard();
        finale.release();
        clearSupport();
        player.setNoGravity(hadNoGravity);
        isWaiting = false;
        act = Act.OFF;
        if (stage != null && !player.isRemoved()) {
            if (!player.hasDisconnected()) sync();
            if (player.isAlive()) teleport(home, start, yaw, pitch);
        }
    }
}
