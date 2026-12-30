package dev.justwin.client;

import dev.justwin.Act;
import dev.justwin.Cue;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

import static net.minecraft.sounds.SoundEvents.*;
import static net.minecraft.core.particles.ParticleTypes.*;

final class Effects {
    private static Vec3 position(Cue q, double x, double y, double depth) {
        return q.anchor().add(new Vec3(x,y,-depth).yRot((float)Math.toRadians(180-q.yaw())));
    }

    private static void hit(Cue q, SoundEvent sound, double x, double pitch) {
        var mc = Minecraft.getInstance();
        Vec3 p=q.fast()?mc.player.position().add(0,1,0):position(q,x,2,4);
        mc.level.playLocalSound(p.x,p.y,p.z,sound,SoundSource.BLOCKS,q.fast()?.38f:.68f,(float)pitch,false);
    }

    /** In-tune vanilla note-block sting. semitone 0 = F#3, 12 = F#4, 24 = F#5. */
    private static void note(Cue q, Holder<SoundEvent> instrument, int semitone, float vol) {
        var mc = Minecraft.getInstance();
        Vec3 p = mc.player.position().add(0, 1.2, 0);
        float pitch = (float)Math.pow(2.0, (semitone - 12) / 12.0);
        mc.level.playLocalSound(p.x, p.y, p.z, instrument.value(), SoundSource.BLOCKS,
            q.fast() ? vol * 0.55f : vol, pitch, false);
    }

    private static void spray(Cue q,net.minecraft.core.particles.ParticleOptions kind,double x,double y,double d,int n,double speed) {
        var level=Minecraft.getInstance().level;
        Vec3 p=position(q,x,y,d);
        if(q.fast())n=Math.max(1,n/3);
        for(int i=0;i<n;i++) {
            double a=i*2.39996+level.random.nextFloat(), k=speed*(.32+.68*level.random.nextFloat());
            double h=2.0*i/n-1,r=Math.sqrt(1-h*h);
            level.addParticle(kind,p.x,p.y,p.z,k*Math.cos(a)*r,k*h,k*Math.sin(a)*r);
        }
    }

    private static void debris(Cue q, net.minecraft.world.level.block.Block b,double x,double y,double d) {
        spray(q,new net.minecraft.core.particles.BlockParticleOption(BLOCK,b.defaultBlockState()),x,y,d,45,.82);
        spray(q,CRIT,x,y,d,32,1.62);
        spray(q,POOF,x,y,d,16,.46);
    }

    static void beat(Minecraft mc, Cue q, int t) {
        switch (q.act()) {
            case REEL -> { shortBeat(q,t); return; }
            case CALL -> {
                if(t==2) { hit(q,PISTON_EXTEND,0,.67); note(q,NOTE_BLOCK_BIT,12,.5f); }
                if(t==10) note(q,NOTE_BLOCK_BIT,16,.5f);
                if(t==18) note(q,NOTE_BLOCK_BIT,19,.5f);
                if(t==26) note(q,NOTE_BLOCK_PLING,24,.6f);
                if(t==33) hit(q,BREEZE_SLIDE,0,1.14);
                if(t==53) hit(q,IRON_TRAPDOOR_CLOSE,0,1.26);
                if(t==57) { hit(q,COPPER_BULB_TURN_ON,0,1.44); note(q,NOTE_BLOCK_CHIME,24,.65f); }
            }
            case TREE -> {
                if(t==3)hit(q,WARDEN_SONIC_CHARGE,0,1.62);
                if(t==21 || t==134 || t==203) {
                    hit(q,t==134?LIGHTNING_BOLT_IMPACT:WARDEN_SONIC_BOOM,0,1.12);
                    note(q,NOTE_BLOCK_BASEDRUM,12,.7f);
                    if(t==203) { note(q,NOTE_BLOCK_PLING,19,.6f); note(q,NOTE_BLOCK_PLING,24,.6f); }
                    spray(q,GUST,0,2,7,4,.8);
                    debris(q,net.minecraft.world.level.block.Blocks.OAK_LOG,0,2,7);
                }
                if(t>28 && t<134 && t%6==0) {
                    double a=t*.15;
                    hit(q,t%12==0?WOOD_BREAK:PLAYER_ATTACK_SWEEP,Math.cos(a)*4,1.21);
                    if(t%12==0) note(q,NOTE_BLOCK_HAT,18,.35f);
                    debris(q,net.minecraft.world.level.block.Blocks.OAK_LEAVES,Math.cos(a)*6,2.72,7+Math.sin(a)*4);
                }
                if(t>140 && t<203) spray(q,ELECTRIC_SPARK,0,3,8,7,1.2);
            }
            case VILLAGE -> {
                if(t==14) { hit(q,BELL_BLOCK,0,.88); note(q,NOTE_BLOCK_BELL,14,.45f); }
                if(t==69)hit(q,ZOMBIE_VILLAGER_AMBIENT,-2,.78);
                if(t==37)hit(q,VILLAGER_NO,2,1.52);
                if(t==85)spray(q,ANGRY_VILLAGER,2.6,3.19,7,7,.41);
                if(t>=97 && t<159 && t%6==0) { hit(q,ITEM_PICKUP,0,1.34); note(q,NOTE_BLOCK_HARP,12+((t-97)/6)%8,.35f); }
            }
            case PILLAR -> {
                if(t<=45 && t%15==12) {
                    hit(q,STONE_PLACE,0,.88+t*.02);
                    note(q,NOTE_BLOCK_BASS,6+(t/15)*2,.5f);
                    spray(q,CLOUD,-.66,t/15,7.4,12,.27);
                }
                if(t==61 || t==79 || t==97 || t==195) {
                    hit(q,PLAYER_ATTACK_CRIT,1,.91);
                    if(t==195) note(q,NOTE_BLOCK_BASS,2,.85f);
                    spray(q,CRIT,1.61,1.32,7.42,35,1.36);
                }
                // Tender lullaby during the flower pause before the abrupt iron slam
                if(t==112) note(q,NOTE_BLOCK_CHIME,16,.55f);
                if(t==124) note(q,NOTE_BLOCK_HARP,19,.55f);
                if(t==136) note(q,NOTE_BLOCK_HARP,21,.55f);
                if(t==149) hit(q,ITEM_FRAME_ADD_ITEM,.85,1.19);
                if(t==152) note(q,NOTE_BLOCK_CHIME,24,.6f);
                if(t==173) {
                    hit(q,AMETHYST_BLOCK_CHIME,-.9,1.38);
                    spray(q,HEART,-1,4.9,6.58,1,.03);
                }
                if(t==185)hit(q,PISTON_EXTEND,0,.65);
                if(t==243) { hit(q,ANVIL_USE,0,1.52); note(q,NOTE_BLOCK_PLING,19,.65f); }
            }
            case DEEP -> {
                if(t==95) {
                    hit(q,GENERIC_EXPLODE.value(),0,1.27);
                    debris(q,net.minecraft.world.level.block.Blocks.RAW_GOLD_BLOCK,1.4,2,8);
                }
                if(t==104 || t==118 || t==132) {
                    hit(q,BLASTFURNACE_FIRE_CRACKLE,0,1.0);
                    spray(q,FLAME,0,3.1,8.2,14,.22);
                }
                // Jackpot ascending arpeggio as the 5 refined minerals fan out!
                if(t==124) note(q,NOTE_BLOCK_BELL,12,.6f);
                if(t==130) note(q,NOTE_BLOCK_BELL,16,.6f);
                if(t==136) note(q,NOTE_BLOCK_BELL,19,.6f);
                if(t==142) note(q,NOTE_BLOCK_BELL,21,.6f);
                if(t==148) note(q,NOTE_BLOCK_PLING,24,.7f);
                if(t==207) hit(q,ANVIL_USE,0,1.33);
                if(t==254) {
                    hit(q,GENERIC_EXPLODE.value(),0,1.27);
                    debris(q,net.minecraft.world.level.block.Blocks.OBSIDIAN,1.4,2,8);
                }
            }
            case SEAM -> {
                if(t==6)hit(q,GENERIC_EXPLODE.value(),0,.53);
                if(t==79)hit(q,TRIDENT_RIPTIDE_2.value(),0,.66);
                if(t>=91 && t<=120 && t%5==0) {
                    hit(q,GLASS_BREAK,Math.sin(t)*4,.81);
                    note(q,NOTE_BLOCK_CHIME,14+((t-91)/5)%10,.45f);
                    spray(q,ELECTRIC_SPARK,Math.sin(t)*4,3.75,9,33,.95);
                }
                if(t==148)hit(q,FISHING_BOBBER_RETRIEVE,2,1.7);
            }
            case MINE,SUIT -> {
                int age=t%(q.act()==Act.MINE ? 80 : 50);
                if(t<240 || q.act()==Act.SUIT) {
                    if(age>3 && age<=20 && age%4==0) hit(q,ITEM_PICKUP,0,.75+age*.046);
                    if(age==31) {
                        hit(q,ANVIL_USE,0,1.61-t*.0018);
                        note(q,NOTE_BLOCK_PLING,q.act()==Act.SUIT?16+((t/50)*2):14,.55f);
                    }
                }
                if(age==31) {
                    spray(q,ELECTRIC_SPARK,0,3.65,8,42,1);
                    spray(q,ENCHANTED_HIT,0,3.65,8,22,1.5);
                }
                if(q.act()==Act.MINE) {
                    if(age==55 || age==62) hit(q,STONE_BREAK,3,.92);
                    if(t==27)hit(q,CREEPER_PRIMED,2.17,1.01);
                    if(t%16==0) note(q,NOTE_BLOCK_BASEDRUM,10,.45f);
                    if(t%16==8) note(q,NOTE_BLOCK_HAT,20,.3f);
                    if(t==61 || t==141) {
                        debris(q,t==141?net.minecraft.world.level.block.Blocks.COAL_ORE:net.minecraft.world.level.block.Blocks.STONE,0,3.2,8);
                        spray(q,EXPLOSION,0,3.22,8,1,0);
                        hit(q,GENERIC_EXPLODE.value(),0,t==141?1.15:1.63);
                    }
                }
            }
            case ENCHANT -> {
                if(t==25) hit(q,BEACON_ACTIVATE,0,.84);
                if(t==59) hit(q,RESPAWN_ANCHOR_CHARGE,0,.62);
                if(t>=32 && t<96 && t%8==0) note(q,NOTE_BLOCK_BIT,10+(t-32)/8,.5f);
                if(t==90 || t==96) { hit(q,COPPER_BULB_TURN_OFF,0,.63); note(q,NOTE_BLOCK_COW_BELL,6,.6f); }
                if(t==101)hit(q,GRINDSTONE_USE,0,1.37);
                if(t==115)hit(q,ANVIL_LAND,0,.52);
                if(t>=121 && t<145)spray(q,LARGE_SMOKE,0,1.85,8,3,.08);
                if(t>28 && t<115) {
                    spray(q,ENCHANT,0,3.8,8,16,7.8);
                    spray(q,REVERSE_PORTAL,0,3.8,8,8,.28);
                }
                if(t==115) {
                    hit(q,LIGHTNING_BOLT_IMPACT,0,.87);
                    spray(q,TOTEM_OF_UNDYING,0,4,8,110,1.11);
                    spray(q,END_ROD,0,4,8,46,.8);
                }
                if(t>=156 && t<=196 && (t-156)%10==0) {
                    hit(q,ARMOR_EQUIP_DIAMOND.value(),0,1.1);
                    note(q,NOTE_BLOCK_CHIME,12+((t-156)/10)*3,.65f);
                    spray(q,ENCHANTED_HIT,0,1.2,1.3,19,.76);
                }
            }
            case FLIGHT -> {
                var ride=dev.justwin.Ferry.at(t,q.anchor().y);
                var p=ride.pos();
                if(t==22 || t==170)mc.level.playLocalSound(p.x,p.y,p.z,TRIDENT_RIPTIDE_3.value(),SoundSource.BLOCKS,.84f,.73f,false);
                if(t>=24 && t<180 && t%6==0) {
                    note(q,t%12==0?NOTE_BLOCK_BASS:NOTE_BLOCK_SNARE,t%12==0?6:12,.4f);
                    if(t%12==6) note(q,NOTE_BLOCK_BIT,16+(t/12)%7,.38f);
                }
                for(int i=-1;i<=1;i+=2) {
                    var jet=p.add(new Vec3(i*2.32,-.36,-2.16).yRot((float)Math.toRadians(180-ride.yaw())));
                    mc.level.addParticle(SOUL_FIRE_FLAME,jet.x,jet.y,jet.z,.26,-.13,0);
                    mc.level.addParticle(END_ROD,jet.x,jet.y,jet.z,.31,.03,0);
                }
            }
            case GATE -> {
                if(t==7) hit(q,BUCKET_EMPTY,-1.5,.89);
                if(t>=23 && t<149 && t%3==0) spray(q,SPLASH,0,2,8,13,1.64);
                if(t>=38 && t<=142 && (t-38)%8==0) {
                    int i=(t-38)/8;
                    double x=(i<4?i:i<8?3:i<11?10-i:0)-1.5;
                    double y=(i<4?0:i<8?i-3:i<11?4:14-i)+.33;
                    spray(q,LARGE_SMOKE,x,y,7.32,11,.26);
                    spray(q,LAVA,x,y,7.49,4,.11);
                    hit(q,FIRE_EXTINGUISH,x,1.66);
                }
                // Ghast refining SFX: drift in -> grab -> escalating pitch squeeze -> core ignite!
                if(t==88) hit(q,GHAST_AMBIENT,3.5,1.05);
                if(t==106) { hit(q,PISTON_EXTEND,2.8,0.8); note(q,NOTE_BLOCK_BASS,8,.55f); }
                if(t==112) { hit(q,GHAST_HURT,2.8,1.15); spray(q,FLAME,3.1,2.8,8.1,16,.24); }
                if(t==122) { hit(q,GHAST_HURT,2.8,1.48); spray(q,FLAME,3.1,2.8,8.1,22,.32); note(q,NOTE_BLOCK_BIT,16,.45f); }
                if(t==130) { hit(q,GHAST_HURT,2.8,1.85); hit(q,FIRE_EXTINGUISH,2.8,1.35); spray(q,LAVA,3.1,2.8,8.1,18,.28); note(q,NOTE_BLOCK_BIT,21,.55f); }
                if(t==138) hit(q,GHAST_SHOOT,1.8,1.32);
                if(t==157) {
                    hit(q,FIRECHARGE_USE,0,1.1);
                    hit(q,GENERIC_EXPLODE.value(),0,1.45);
                    note(q,NOTE_BLOCK_PLING,12,.65f);
                    note(q,NOTE_BLOCK_PLING,19,.65f);
                }
                if(t==172) hit(q,PORTAL_TRAVEL,0,1.52);
            }
            case NETHER -> {
                if(t==23)hit(q,PIGLIN_ADMIRING_ITEM,2.5,1.23);
                if(t>=17 && t<73 && t%4==0) {
                    for(int i=-1;i<=1;i+=2) {
                        var eyes=position(q,1.94+i*.23,2.48+.33*Math.abs(Math.sin(t*.23)),5.64);
                        mc.level.addParticle(HEART,eyes.x,eyes.y,eyes.z,0,.12,0);
                    }
                }
                if(t==79)hit(q,PISTON_EXTEND,1,.68);
                if(t==91) {
                    hit(q,TRIDENT_RIPTIDE_2.value(),1,1.26);
                    hit(q,PIGLIN_HURT,3,1.71);
                    note(q,NOTE_BLOCK_COW_BELL,18,.65f);
                    spray(q,CLOUD,0,2.17,8.9,42,.87);
                }
                if(t==65)hit(q,PIGLIN_CELEBRATE,2.5,1.06);
                if(t==98||t==130)hit(q,SPLASH_POTION_THROW,-2,.92);
                if(t==117||t==149) {
                    hit(q,SPLASH_POTION_BREAK,t==117?0:-2,1.21);
                    var p=position(q,t==117?0:-2.41,t==117?.91:1.58,t==117?1.39:5.74);
                    mc.level.levelEvent(2002,net.minecraft.core.BlockPos.containing(p),0xe49a3a);
                }
                if(t==161)hit(q,BLAZE_SHOOT,1.43,.82);
                if(t>=179 && t<337) {
                    if((t-181)%12==0) {
                        hit(q,PISTON_EXTEND,-1.47,1.27);
                        hit(q,ITEM_PICKUP,0,1.34);
                        note(q,NOTE_BLOCK_BIT,12+((t-181)/12)%12,.4f);
                        spray(q,ELECTRIC_SPARK,0,1.67,6.2,12,.71);
                    }
                    if(t%3==0)spray(q,FLAME,1.51,1.46,6.8,4,.17);
                }
                if(t==366)hit(q,ITEM_PICKUP,1.55,.71);
                if(t==391) { hit(q,END_PORTAL_FRAME_FILL,0,.81); note(q,NOTE_BLOCK_CHIME,22,.65f); }
            }
            case WOOL -> {
                if(t==28) { hit(q,SHEEP_SHEAR,2.4,.89);debris(q,net.minecraft.world.level.block.Blocks.WHITE_WOOL,2,1,7); }
                if(t>=40 && t<=69 && t%4==0)hit(q,STONE_PLACE,2,1.14);
                // Dual-observer redstone clock groove matched to the 14-tick cycle!
                if(t>=72 && t<162 && (t-72)%7==0) hit(q,LEVER_CLICK,4.2,((t-72)/7)%2==0?1.55:1.2);
                if(t>=78 && t<162 && (t-78)%14==0) {
                    hit(q,PISTON_EXTEND,3.0,.91);
                    note(q,NOTE_BLOCK_BASEDRUM,10,.6f);
                    note(q,NOTE_BLOCK_COW_BELL,16,.38f);
                    spray(q,HAPPY_VILLAGER,1.65,.46,7.4,7,.16);
                }
                if(t>=85 && t<162 && (t-85)%14==0) {
                    hit(q,PISTON_CONTRACT,3.0,.96);
                    note(q,NOTE_BLOCK_HAT,20,.35f);
                }
                if(t>=80 && t<162 && (t-80)%14==0) hit(q,SHEEP_SHEAR,2.2,.94);
                if(t==166) hit(q,SHEEP_AMBIENT,2.4,.53);
            }
            case EYES -> {
                if(t==22)hit(q,CHICKEN_EGG,1,.86);
                if(t==37)hit(q,ENDER_EYE_LAUNCH,0,1.05);
                if(t==53) { hit(q,BELL_BLOCK,0,1.57); note(q,NOTE_BLOCK_CHIME,19,.6f); }
            }
            case ROOM -> {
                if(t>=30 && t<114 && (t-30)%7==0) {
                    hit(q,END_PORTAL_FRAME_FILL,0,.74+t*.009);
                    note(q,NOTE_BLOCK_BELL,8+(t-30)/7,.45f);
                }
                if(t==120) { hit(q,END_PORTAL_SPAWN,0,1.24); note(q,NOTE_BLOCK_PLING,24,.7f); }
            }
            case BARRAGE -> {
                if(t==14)hit(q,PISTON_EXTEND,0,.74);
                if(t>=24 && t<=105 && (t-24)%9==0) {
                    hit(q,SKELETON_SHOOT,((t-24)/9)%2==0?-3:3,1.32);
                    note(q,NOTE_BLOCK_SNARE,12,.45f);
                }
                if(t>=44 && t<=125 && (t-44)%9==0)
                    spray(q,END_ROD,Math.sin(t)*5,6,17,26,1.1);
            }
            case SERVICE -> {
                // Gentle music-box lullaby before the bed explosion ruins it
                if(t==28 || t==41 || t==58) {
                    hit(q,WOOL_PLACE,0,t==41?1.35:.78);
                    spray(q,POOF,0,1.27,11,11,.23);
                }
                if(t==32) note(q,NOTE_BLOCK_BELL,12,.5f);
                if(t==42) note(q,NOTE_BLOCK_BELL,12,.5f);
                if(t==52) note(q,NOTE_BLOCK_BELL,15,.5f);
                if(t==72) note(q,NOTE_BLOCK_BELL,12,.5f);
                if(t==86) note(q,NOTE_BLOCK_BELL,17,.5f);
                if(t==90) hit(q,WOOL_HIT,0,.78);
                if(t==98) note(q,NOTE_BLOCK_BELL,16,.5f);
                if(t==141) { spray(q,DRAGON_BREATH,0,1,14,55,1.22); note(q,NOTE_BLOCK_BASS,0,.9f); }
                if(t==172) hit(q,LEVER_CLICK,-2,1.77);
            }
            case END -> {
                if(t==40) hit(q,CHAIN_PLACE,0,.56);
                if(t==95) hit(q,GOAT_RAM_IMPACT,0,1.28);
            }
            case BEDS -> {
                if(t==30) spray(q,DRAGON_BREATH,0,1,14,58,.72);
                if(t==2) hit(q,PISTON_EXTEND,-2.3,.85);
                if(t==9) hit(q,FIREWORK_ROCKET_LAUNCH,-2.1,1.65);
            }
            case CURTAIN -> {
                if(t<124 && t%28==0)hit(q,FIREWORK_ROCKET_TWINKLE,t%56==0?-3:3,1.22);
                if(t<139 && t%11==0)hit(q,EXPERIENCE_ORB_PICKUP,0,1.36);
                if(t>=83 && t<210 && t%2==0)spray(q,SMOKE,t<118?-2.73:0,1.56,5.37,3,.11);
                if(t==176)hit(q,VILLAGER_YES,0,.82);
                if(t==205)hit(q,COPPER_BULB_TURN_OFF,0,.52);
                if(t==210)hit(q,WOOD_BREAK,0,.57);
                if(t==219)hit(q,CHAIN_BREAK,-1,.67);
                if(t==225)hit(q,ITEM_BREAK,1,.55);
                if(t>=238 && t<274 && (t-238)%6==0) {
                    hit(q,LEVER_CLICK,0,1.44);
                    note(q,NOTE_BLOCK_BIT,12+(t-238)/6,.45f);
                }
                // Rimshot on the timesheet punchline
                if(t==285) {
                    note(q,NOTE_BLOCK_SNARE,12,.7f);
                    note(q,NOTE_BLOCK_COW_BELL,18,.65f);
                    note(q,NOTE_BLOCK_PLING,24,.75f);
                }
                if(t>=346 && t<396 && t%9==0)hit(q,WOOD_STEP,-1,1.36);
                if(t>=384 && t<423 && (t-384)%9==0)hit(q,WOOD_PLACE,0,1.12);
                if(t==432) {
                    hit(q,PISTON_EXTEND,0,1.61);
                    spray(q,TOTEM_OF_UNDYING,0,1.72,5.37,26,.44);
                }
                if(t==450)hit(q,AMETHYST_BLOCK_CHIME,0,1.38);
                // Soaring portal glide fanfare!
                if(t==480) {
                    hit(q,TRIDENT_RIPTIDE_3.value(),0,.82);
                    hit(q,PORTAL_TRAVEL,0,1.1);
                    note(q,NOTE_BLOCK_CHIME,12,.7f);
                }
                if(t==490) note(q,NOTE_BLOCK_CHIME,16,.7f);
                if(t==500) note(q,NOTE_BLOCK_CHIME,19,.7f);
                if(t==510) note(q,NOTE_BLOCK_CHIME,23,.7f);
                if(t==520) { note(q,NOTE_BLOCK_PLING,24,.8f); note(q,NOTE_BLOCK_CHIME,24,.8f); }
                if(t>=480 && t%2==0) {
                    spray(q,PORTAL,0,1.2,4.5,8,.65);
                    spray(q,END_ROD,0,1.2,6.0,4,.35);
                }
            }
            default -> {}
        }
        boolean gate = q.act()==Act.GATE && t>157 || q.act()==Act.ROOM && t>116;
        if(gate || q.act()==Act.CURTAIN && t<134 && t%2==0) {
            for(int i=0;i<6;i++) {
                double a=t*.14+i*1.05;
                var p=position(q, Math.cos(a)*(gate?1.45:3.75),2+Math.sin(a)*1.73,6);
                mc.level.addParticle(gate?ParticleTypes.PORTAL:ParticleTypes.END_ROD,p.x,p.y,p.z,
                    .19*Math.cos(a),.09,.14*Math.sin(a));
            }
        }
    }

    private static void shortBeat(Cue q,int t) {
        SoundEvent sound=switch(t) {
            case 0,180,378 -> PISTON_EXTEND;
            case 19,158 -> IRON_TRAPDOOR_CLOSE;
            case 60,554 -> WOOD_BREAK;
            case 83,98 -> STONE_BREAK;
            case 110 -> ITEM_PICKUP;
            case 132 -> AMETHYST_BLOCK_CHIME;
            case 160 -> ANVIL_USE;
            case 182 -> GENERIC_EXPLODE.value();
            case 184 -> BLASTFURNACE_FIRE_CRACKLE;
            case 234 -> ANVIL_LAND;
            case 248 -> BUCKET_EMPTY;
            case 262 -> GHAST_AMBIENT;
            case 270,278,284 -> GHAST_HURT;
            case 294 -> FIRECHARGE_USE;
            case 308 -> PIGLIN_ADMIRING_ITEM;
            case 326 -> TRIDENT_RIPTIDE_2.value();
            case 340 -> BLAZE_SHOOT;
            case 372,384,396 -> SHEEP_SHEAR;
            case 412 -> END_PORTAL_FRAME_FILL;
            case 432 -> TRIDENT_RIPTIDE_3.value();
            case 452 -> SKELETON_SHOOT;
            case 492,504,516,528 -> MACE_SMASH_GROUND;
            case 560 -> WOOD_PLACE;
            case 565 -> PORTAL_TRAVEL;
            case 585 -> VILLAGER_YES;
            default -> null;
        };
        if(sound!=null)hit(q,sound,0,t==270?1.15:t==278?1.45:t==284?1.85:t==554?.56:1.2);
        // Driving 30-second note-block groove across the 10 chapters
        if(t%12==0 && t<550) note(q,NOTE_BLOCK_BASEDRUM,10,.55f);
        if(t%12==6 && t<550) note(q,NOTE_BLOCK_HAT,20,.32f);
        switch(t) {
            case 12 -> note(q,NOTE_BLOCK_BIT,12,.55f);
            case 20 -> note(q,NOTE_BLOCK_BIT,19,.55f);
            case 28 -> note(q,NOTE_BLOCK_PLING,24,.65f);
            case 136 -> note(q,NOTE_BLOCK_CHIME,19,.55f);
            case 186 -> note(q,NOTE_BLOCK_BELL,16,.6f);
            case 192 -> note(q,NOTE_BLOCK_BELL,21,.6f);
            case 234 -> note(q,NOTE_BLOCK_PLING,24,.65f);
            case 294 -> note(q,NOTE_BLOCK_PLING,19,.65f);
            case 376,388,400 -> note(q,NOTE_BLOCK_COW_BELL,16,.4f);
            case 492 -> note(q,NOTE_BLOCK_BASS,2,.85f);
            case 565 -> note(q,NOTE_BLOCK_CHIME,12,.7f);
            case 574 -> note(q,NOTE_BLOCK_CHIME,16,.7f);
            case 582 -> note(q,NOTE_BLOCK_CHIME,19,.7f);
            case 590 -> note(q,NOTE_BLOCK_PLING,24,.8f);
        }
        if(t==234 || t==560)spray(q,END_ROD,0,2.35,6,60,.7);
        if(t==315)spray(q,HEART,.81,3.38,7,4,.1);
        if(t==326)spray(q,CLOUD,0,1.65,7,41,.65);
        if(t==374)debris(q,net.minecraft.world.level.block.Blocks.WHITE_WOOL,0,2.3,7);
        if(t>=565 && t%2==0) spray(q,PORTAL,0,1.2,4.8,6,.55);
    }
}
