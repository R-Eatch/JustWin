package dev.justwin.client;

import dev.justwin.Blueprint;
import dev.justwin.Cue;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EndRodBlock;
import net.minecraft.world.level.block.ObserverBlock;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.state.properties.PistonType;

import static java.lang.Math.*;

abstract class Expedition extends Props {
    Expedition(WorldRenderContext c, Cue q, float t) { super(c,q,t); }

    void gate() {
        if(t>12 && t<68)shout(Captions.tr("speech.gate"),-3.83,4.67,6.73,1.23);
        double zoom=ease(go(163,37)), retreat=ease(go(146,28));
        double wx=-3.8+retreat*3.8, wy=1.7+sin(t*.073)*1.15+retreat*.91;
        double stream=back(go(4,25))*(1-ease(go(143,11)));
        // A suspended source pours down the mould. Each new bucket solidifies at the contact front.
        if(stream>0) {
            arm(wx,wy,6.5,-1.5,5.57,8.8,1.07);
            item(Items.WATER_BUCKET,-1.5,5.7,8.64,1.61,-125);
            liquid(false,0,5.11,8.91,4.13,.53,1.35);
            liquid(false,0,5.13-2.93*stream,8.81,3.86,5.86*stream,.72);
        }
        for(int i=0;i<14;i++) {
            double x=(i<4?i:i<8?3:i<11?10-i:0)-1.5;
            double y=(i<4?0:i<8?i-3:i<11?4:14-i)+.33;
            double heat=t-38-i*8;
            if(heat < -15) continue;
            if(heat < 0) {
                double u=step(heat,-15,10);
                liquid(true,x,y-.5+.5*u,7.92,.99,u,.99);
                if(heat>=-10 && heat< -2) {
                    arm(wx,wy,6.5,x,y+1.21,7,.86);
                    item(Items.LAVA_BUCKET,x,y+1.27,6.94,1.16,122);
                    liquid(true,x,y+.62,7.48,.27,.91,.46);
                }
            } else {
                push(0,2.33,7.92-zoom*6.27);
                scale(1+zoom*.81);
                cube(Blocks.OBSIDIAN,x,y-2.33,0,.995);
                pop();
                burst(heat,x,y,7.47,Blocks.BLACKSTONE,8,.89);
            }
        }
        if(t<74) {
            double pour=arc(go(0,74));
            item(Items.BUCKET,3.02,.77,6.94,1.58*(1-go(49,14)),0);
            item(Items.LAVA_BUCKET,3.02,.77,6.94,1.58*go(49,14)*(1-go(64,10)),0);
            for(int i=0;i<7;i++) {
                double f=go(5+i*4,31);
                if(f>0&&f<1)liquid(true,5.47-2.45*f,.39+.41*f+3.55*arc(f),7.41,.52*pour,.57,.53*pour);
            }
        }
        // No Endermen needed: grab a passing Ghast and refine it straight into the ignition fireball.
        if(t>82 && t<158) {
            double arrive=back(go(82,22));
            double squeeze=ease(go(106,30));
            double launch=ease(go(138,19));
            double gx=mix(mix(8.2,3.1,arrive),0,launch);
            double gy=mix(mix(3.6,2.85,arrive),2.33,launch)+arc(launch)*0.8;
            double gd=mix(mix(10.8,8.1,arrive),7.92,launch);
            if(t<139) {
                double ghastScale=mix(1.08,0.14,squeeze);
                double spinRate=squeeze*squeeze*1450;
                actor(EntityType.GHAST).setCharging(t>=106);
                push(gx,gy,gd);
                yaw(-28+spinRate*0.6);
                roll(spinRate);
                scale(ghastScale, ghastScale*(1-0.25*sin(squeeze*PI)), ghastScale);
                mob(EntityType.GHAST,0,-1.2,0,1.0,0,0);
                pop();
                if(t>=104) {
                    // Twin mechanical arms pinch and compress the Ghast inside twin blazing rings.
                    double grip=1.55*(1-squeeze)+0.25;
                    arm(wx,wy,6.5,gx-grip,gy+0.2,gd,.92);
                    arm(wx,wy,6.5,gx+grip,gy-0.2,gd,.92);
                    coil(gx,gy,gd,2.4*(1-0.65*squeeze)+0.35,.35,t*0.35,TAU,FIRE,.045+.04*squeeze);
                    coil(gx,gy,gd,2.0*(1-0.6*squeeze)+0.3,-1.1,-t*0.42,TAU,MAGIC,.032+.02*squeeze);
                    bolt(gx-grip,gy,gd,gx+grip,gy,gd,.038,FIRE,(int)t);
                }
                if(t>86 && t<112) shout(Captions.tr("speech.fire"),gx,gy+2.85,gd,1.42);
                if(t>=112 && t<139) shout(Captions.tr("speech.refine"),gx,gy+2.45,gd,1.48);
            }
            if(t>=128 && t<157) {
                double core=back(go(128,10));
                cube(Blocks.SHROOMLIGHT,gx,gy,gd,0.72*core*(1-0.3*launch));
                item(Items.FIRE_CHARGE,gx,gy,gd,1.9*core,t*28);
                coil(gx,gy,gd,0.95,1.57,t*0.45,TAU,FIRE,.055);
                if(launch>0) ray(mix(3.1,0,max(0,launch-0.25)),mix(2.85,2.33,max(0,launch-0.25)),mix(8.1,7.92,max(0,launch-0.25)),gx,gy,gd,.19,FIRE,185);
            }
        }
        if(t>=157) {
            push(0,2.33,7.92-zoom*6.27);
            scale(1+zoom*.81);
            double ignite=back(go(157,10));
            box(Blocks.CRYING_OBSIDIAN,0,0,0,1.998,3*ignite,.19);
            for(int i=0;i<14;i++) {
                double f=(i/14.0+t*.016)%1;
                box(i%2==0 ? Blocks.PURPLE_STAINED_GLASS : Blocks.MAGENTA_STAINED_GLASS,
                    0,(f-.5)*2.86*ignite,-.31,1.99,.22*ignite,.15+.086*sin(t*.17+i));
                star(.78*sin(i*4), (f-.5)*2.91,-.54,.2*sin(PI*f));
            }
            pop();
            wave(t-157,0,2.36,7,MAGIC,13);
            for(int i=0;i<4;i++)coil(0,2.36,7-zoom*4,3.1+i*.42,1.56,2*i+t*.134,4.5,MAGIC,.044);
        }
        bench(wx,wy,6.5,1.31*(1-retreat),-16+retreat*430,.3,1);
    }

    /** Animated vanilla liquid atlas frames on a free-standing column. */
    private void liquid(boolean lava,double x,double y,double d,double w,double h,double l) {
        if(h<=0)return;
        var atlas=net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS;
        var sprite=mc.getTextureAtlas(atlas).apply(net.minecraft.resources.ResourceLocation.withDefaultNamespace(
            lava?"block/lava_still":"block/water_flow"));
        var v=buffers.getBuffer(net.minecraft.client.renderer.RenderType.entityTranslucent(atlas));
        int color=lava?0xfffff9d4:0xa2399aff;
        push(x,y,d);
        scale(w,h,l);
        for(int side=0;side<6;side++) {
            m.pushPose();
            if(side<4)yaw(side*90); else pitch(side==4?90:-90);
            var p=m.last();
            for(int i=0;i<4;i++) {
                boolean right=i==1||i==2, top=i>=2;
                v.addVertex(p.pose(),right?.5f:-.5f,top?.5f:-.5f,.5f).setColor(color)
                    .setUv(right?sprite.getU1():sprite.getU0(),top?sprite.getV0():sprite.getV1())
                    .setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
                    .setLight(LIT).setNormal(p,0,0,1);
            }
            pop();
        }
        pop();
    }

    void nether() {
        double enter=back(go(0,20)), reach=ease(go(153,32));
        double x=-2.59+4*(enter-1)+reach*.61, y=1.63+.33*sin(t*.13);
        double finish=ease(go(347,35));
        boolean pause=t>=326 && t<343;
        if(pause)y=1.91;
        bench(x*(1-finish),y-finish,5.74,1.21,pause?0:-15+16*sin(t*.16),pause?0:.18,pause?.08:1);
        if(t<125) {
            double loves=back(go(14,9))*(1-ease(go(72,9)));
            double wind=ease(go(79,12)), toss=go(91,31);
            // The piglin breaks the sound barrier just past the camera's field of view.
            double travel=25*toss+(q.distance()-25)*pow(toss,9);
            double px=2.55-.63*loves-2.89*wind+.76*travel;
            double py=.08+.33*abs(sin(t*.23))+.64*wind+3.25*arc(toss);
            double pd=6.3+2.61*wind+.65*travel;
            push(px,py+1.38,pd);
            roll(wind*48+1290*toss);
            yaw(-23*(1-loves)-wind*86+1140*toss);
            mob(EntityType.PIGLIN,0,-1.38,0,1.56,0,0);
            if(loves>.01) {
                for(int side=-1;side<=1;side+=2)
                    heart(side*.235,.96+.072*sin(t*.31),-.65,loves*(.86+.16*sin(t*.49)));
                item(Items.GOLD_INGOT,0,.05,-.69,.91*loves,-11);
            }
            pop();
            if(t>=16 && t<69)shout(Captions.tr("speech.gold"),px,py+3.48,pd,1.14);
            if(t>=82 && t<126)shout(Captions.tr("speech.bye"),x,3.19,5.73,1.13);
            if(t>=71 && t<95)arm(x,y,5.74,px,py+1.43,pd,1.02*back(go(71,8)));
            if(t>=91 && t<116) {
                wave(t-91,-.34,2.15,8.9,FIRE,6.81);
                for(int i=0;i<14;i++)
                    ray(px,py+1.38+sin(i),pd+cos(i),px-4,py+1.21+sin(i),pd-3+cos(i),.042,FIRE,133);
            }
            if(t>47 && t<77) {
                double grip=arc(go(47,30));
                arm(x,y,5.74,mix(x,px-.45,grip),py+1.23+.13*sin(t*1.24),5.74,.7);
            }
            if(t<63)arm(x,y,5.74,-1.58,2.37,5.61,.71);
            for(int i=0;i<12;i++) {
                double u=go(12+i*2,22), v=go(38+i*2,17);
                if(u>0 && u<1) fling(Items.GOLD_INGOT,u,-1.58,2.37,5.61,2.55,1.65,6.18,1.31,.9,360);
                if(v>0 && v<1) fling(Items.ENDER_PEARL,v,2.55,1.65,5.93,x,y,5.74,.56,.79,-360);
            }
        }
        for(int i=0;i<2;i++) {
            int splash=i==0?117:149;
            double catchIt=go(70+i*8,22), f=go(splash-19,19);
            if(catchIt>0 && t<splash) {
                double px=mix(2.54,x+.97,catchIt), py=mix(1.6,y+1.24,catchIt)+arc(catchIt)*1.5;
                double dx=mix(px,i==0?0:x,f),dy=mix(py,i==0?.72:y,f)+arc(f)*1.55,dz=mix(5.62,i==0?.29:5.74,f);
                if(f<.24)arm(x,y,5.74,dx,dy,dz,.68);
                push(dx,dy,dz);
                scale((1-.71*f)*1.46);
                roll(450*f+catchIt*371);
                mc.getItemRenderer().renderStatic(fireResistPotion(),net.minecraft.world.item.ItemDisplayContext.FIXED,LIT,
                    net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,m,buffers,mc.level,0);
                pop();
            }
            wave(t-splash,i==0?0:x,i==0?.72:y,i==0?1.8:5.74,FIRE,3.9);
        }
        if(t>=149 && t<326) {
            coil(x,y,5.74,1.17,1.28,t*.12,TAU,FIRE,.046);
            coil(x,y,5.74,1.32,.71,-t*.14,TAU,FIRE,.029);
        }
        if(t>=155 && t<389) stripBlaze(x,y);
        if(t>370) {
            double fuse=ease(go(374,17)), exit=ease(go(402,28));
            for(int i=0;i<12;i++) {
                double a=i*PI/6+t*.097;
                double u=back(go(369+i*.62,12));
                double px=3.55*cos(a)*u,py=2.4+1.96*sin(a)*u;
                if(t<391) {
                    item(Items.ENDER_PEARL,px-.89*(1-fuse),py,6.25,.74*u,t*4);
                    item(Items.BLAZE_POWDER,px+.89*(1-fuse),py,6.25,.76*u,-t*4);
                } else {
                    item(Items.ENDER_EYE,px*(1-exit),py,6-4.7*exit,.94*back(go(390,10)),20*sin(a));
                }
            }
            wave(t-391,0,2.4,6,CYAN,12);
        }
    }

    private void heart(double x,double y,double d,double size) {
        push(x,y,d);
        scale(size*.057);
        box(Blocks.RED_CONCRETE,0,1,0,7,2,.32);
        box(Blocks.RED_CONCRETE,0,-.5,0,5,1,.32);
        box(Blocks.RED_CONCRETE,0,-1.5,0,3,1,.32);
        cube(Blocks.RED_CONCRETE,0,-2.5,0,1);
        for(int i=-1;i<=1;i+=2) box(Blocks.RED_CONCRETE,1.5*i,2.5,0,2,1,.32);
        box(Blocks.PINK_CONCRETE,-1.5,1.54,-.22,1,1,.15);
        pop();
    }

    private void stripBlaze(double x,double y) {
        var e=actor(EntityType.BLAZE);
        var blaze=blazeModel();
        double panic=go(183,145);
        blaze.setupAnim(e,0,0,(float)t,(float)(-22+37*panic*sin(t*.48)),(float)sin(t*.13)*16);
        double size=2.14, bx=1.51+6*(1-back(go(155,28))), by=.21+arc(go(367,23))*2.3;
        double away=go(368,21);
        bx+=away*11+(t<326?.15*panic*sin(t*1.47):0);
        if(t>=269 && t<331)shout(Captions.tr("speech.blaze"),bx,4.34,6.85,1.19);
        for(int i=0;i<12;i++) {
            var part=blaze.root().getChild("part"+i);
            double age=t-(i==11?369:205+i*12);
            part.visible=age<0;
            if(i==11 && t>=321 && t<357) {
                // The last rod ducks behind the head. A long look, then it slides out voluntarily.
                double give=ease(go(342,15));
                part.x=(float)(-9.4*give);
                part.y=3;
                part.z=(float)(6.7-7.5*give);
                if(t>339 && t<357)shout(Captions.tr("speech.fine"),bx,4.22,6.85,1.26);
            }
            if(age>=-12 && age<0) {
                if(i==11) {part.x=-9.4f;part.y=3;part.z=-.8f;}
                double pull=ease(step(age,-8,8));
                double px=mix(bx+part.x*size/16,x+.62,pull);
                double py=mix(by+(1.5-part.y/16)*size,y+.18,pull);
                double pd=mix(6.72+part.z*size/16,5.74,pull);
                part.x=(float)((px-bx)*16/size);
                part.y=(float)((1.5-(py-by)/size)*16);
                part.z=(float)((pd-6.72)*16/size);
                arm(x,y,5.74,px,py-.41,pd,.86);
            }
            if(age>=0) {
                double a=i*TAU/12+t*.087, f=step(age,0,15);
                fling(Items.BLAZE_ROD,f,x,y,5.74,x+1.86*cos(a),y+1.68*sin(a),
                    5.74+.42*sin(a),.59,.93*(1-go(370,16)),340);
            }
        }
        push(bx,by,6.72);
        scale(size,-size,-size);
        m.translate(0,-1.5,0);
        var texture=mc.getEntityRenderDispatcher().getRenderer(e).getTextureLocation(e);
        blaze.renderToBuffer(m,buffers.getBuffer(blaze.renderType(texture)),LIT,
            net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
        pop();
    }

    /** The first shear starts a slower, rigid dual-observer + sticky-piston + end-rod sheep machine. */
    void wool() {
        double intro=back(go(0,19)), assemble=ease(go(31,45)), pack=ease(go(172,32));
        double x=-2.35+1.2*assemble, y=1.43+.71*arc(assemble)+.42*pack;
        double sheepX=1.65, d=7.4;
        double cycle=t>=78 ? ((t-78)%14.0)/14.0 : 0.0;
        double ext=t>=78 && t<162 ? ease(sin(PI*cycle)) : 0.0;
        boolean clockOn=t>=72 && t<162 && cycle<0.5;
        bench(x,y,6.48,1.28,-13+9*ext,ext*.42,1);
        if(t<172) {
            arm(x,y,6.48,.95+0.9*go(17,10)-0.85*go(29,13),1.63,6.56,.86);
            item(Items.SHEARS,.95+0.9*go(17,10)-0.85*go(29,13),1.63,6.31,1.17,60*sin(t*.48));
        }
        push(0,-11*pack,0);
        if(t<75) {
            double f=go(0,72);
            double arcX=6.45-9.6*arc(f);
            item(Items.CLOCK,arcX,4.51-.83*arc(f),9.14,1.62,750*arc(f));
            if(t>22 && t<60)shout(Captions.tr("speech.rewind"),arcX,5.07,9.2,1.12);
        }
        // Clean angled sub-frame so the rigid sticky-piston -> piston-head -> end-rod -> dual-observer clock is unmistakable.
        push(sheepX, 0, d);
        yaw(-16);
        pitch(6);
        cube(t>78 && t<162 && cycle<.45 ? Blocks.DIRT:Blocks.GRASS_BLOCK,0,-.5,0,1.51);
        var sheep=actor(EntityType.SHEEP);
        sheep.setSheared(t>=28 && (t<78 || cycle<.45 || t>160));
        sheep.setColor(Blueprint.COLORS.get((int)clamp((t-78)/10,0,7)));
        mob(EntityType.SHEEP,-0.08-0.14*ext,.26,0,1.24*intro,-75,3*ext);
        if(t>28) {
            double fObs1=back(go(28,16)), fObs2=back(go(34,16)), fPis=back(go(42,16)), fRod=back(go(50,14));
            double fFence=back(go(36,14));
            // Two simple oak fence posts framing the left side (no grey blocks near the sheep).
            box(Blocks.OAK_FENCE,-1.05,0.45,-0.55,0.28*fFence,1.3*fFence,0.28*fFence);
            box(Blocks.OAK_FENCE,-1.05,0.45,0.55,0.28*fFence,1.3*fFence,0.28*fFence);
            // Sticky piston base at localX = 2.4; piston head + end rod stay flush with zero gap!
            boolean extended = ext > 0.04;
            double pisS = fPis;
            block(Blocks.STICKY_PISTON.defaultBlockState()
                .setValue(PistonBaseBlock.FACING, Direction.WEST)
                .setValue(PistonBaseBlock.EXTENDED, extended),
                2.4+5*(1-pisS), 1.13, 0, 1.0*pisS, 1.0*pisS, 1.0*pisS);
            if(extended && fPis>=0.95) {
                block(Blocks.PISTON_HEAD.defaultBlockState()
                    .setValue(PistonHeadBlock.FACING, Direction.WEST)
                    .setValue(PistonHeadBlock.TYPE, PistonType.STICKY),
                    2.4-ext, 1.13, 0, 1.0, 1.0, 1.0);
            }
            block(Blocks.END_ROD.defaultBlockState()
                .setValue(EndRodBlock.FACING, Direction.WEST),
                1.4-ext+2.5*(1-fRod), 1.13, 0, 1.0*fRod, 1.0*fRod, 1.0*fRod);
            // Exactly TWO observers facing each other right behind the piston (3.4 EAST <-> 4.4 WEST).
            block(Blocks.OBSERVER.defaultBlockState()
                .setValue(ObserverBlock.FACING, Direction.EAST)
                .setValue(ObserverBlock.POWERED, clockOn),
                3.4+7*(1-fObs1), 1.13+2.5*(1-fObs1), 0, 1.0*fObs1, 1.0*fObs1, 1.0*fObs1);
            block(Blocks.OBSERVER.defaultBlockState()
                .setValue(ObserverBlock.FACING, Direction.WEST)
                .setValue(ObserverBlock.POWERED, t>=72 && t<162 && !clockOn),
                4.4+8*(1-fObs2), 1.13-2*(1-fObs2), 0, 1.0*fObs2, 1.0*fObs2, 1.0*fObs2);
            if(fObs1<1) bolt(-3.2,y,0,3.4,1.13,0,.03,FIRE,1);
            if(fObs2<1) bolt(-3.2,y,0,4.4,1.13,0,.03,FIRE,2);
            if(t>=78 && t<162)burst(cycle*22,0.0,1.48,0,Blocks.WHITE_WOOL,10,1.07);
        }
        pop();
        pop();
        if(t>36 && t<82)shout(Captions.tr("speech.wool"),x,3.61,6.42,1.16);
        for(int i=0;i<8;i++) {
            double u=go(78+i*10,12);
            if(u>0 && u<1)for(int j=-1;j<=1;j++) {
                fling(Blueprint.WOOL.get(i),u,1.85,1.42,6.9,x+j*.53,3.52,6.63,1.07,.77,360);
                fling(Items.OAK_PLANKS,u,x,1.72,6.63,x+j*.53,2.94,6.63,.57,.79,-360);
            }
            if(u==1) {
                double age=t-90-i*10,v=back(step(age,0,19));
                double a=i*PI/4+t*.043;
                double px=mix(x,5.74*cos(a),v);
                item(Blueprint.BEDS.get(i),mix(px,x,pack),mix(3.25+sin(a)*2.41*v,y,pack),
                    7.9+2.1*cos(a*2),1.91*(1-pack),360*(1-v)+sin(a)*14+pack*293);
                burst(age,x,3.18,6.57,Blocks.WHITE_WOOL,8,.72);
            }
        }
    }

    void eyes() {
        double lift=back(go(0,22)), launch=go(34,43), rush=ease(go(92,32));
        double x=-2.16+1.15*launch, y=1.55+arc(launch)*1.25;
        bench(x,y,6.3,1.34,-16+22*launch,arc(go(25,13)),1);
        double cx=.63+1.28*sin(PI*launch),cy=.73+3.46*arc(launch)+9*rush;
        mob(EntityType.CHICKEN,cx,cy,6.45,1.98*lift,0,360*launch);
        arm(x,y,6.3,cx-.26,cy+.54,6.45,.78*(1-launch));
        item(Items.ENDER_EYE,cx,cy+.93,5.85,1.04*lift,360*launch);
        for(int i=0;i<12;i++) {
            double a=t*.098+i*TAU/12, r=2+5*launch;
            item(Items.ENDER_EYE,r*cos(a)*(1-rush),2.96+sin(a)*1.87,
                7+r*.46*sin(a*2)+rush*15,1.11*lift,16*cos(a));
        }
        wave(t-37,cx,cy,6.4,CYAN,9);
        if((q.variant()&4)!=0 && t>65 && t<98) {
            double f=go(65,33);
            fling(Items.EGG,f,cx,cy,6.4,-2.5,-.3,6.17,2.91,1.21,690);
        }
        if(t>57 && t<110)shout(q.realRoom()?Captions.tr("speech.eyes",q.targetX(),q.targetZ()):Captions.tr("speech.alt"),
            0,5.16,8,1.67*back(go(57,14)));
    }
}
