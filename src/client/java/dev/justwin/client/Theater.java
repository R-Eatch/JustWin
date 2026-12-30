package dev.justwin.client;

import dev.justwin.*;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;

import static java.lang.Math.*;

final class Theater extends Factory {
    Theater(WorldRenderContext c, Cue q, float t) { super(c, q, t); }

    void render() {
        open();
        try {
            if (q.act().ordinal() < Act.FLIGHT.ordinal()) {
                // A low copper footrail instead of loose blocks crossing the player's sightline.
                for(int i=0;i<4;i++) {
                    double a=i*PI*.5;
                    push(1.04*cos(a),-.27,1.04*sin(a));
                    yaw(90*i);
                    box(Blocks.CUT_COPPER,0,0,0,.56,.32,1.54);
                    box(Blocks.POLISHED_BLACKSTONE,0,-.18,0,.61,.12,1.54);
                    pop();
                }
                coil(0,-.11,0,1.37,0,t*.062,TAU,CYAN,.015);
            }
            switch (q.act()) {
                case CALL -> clockIn();
                case SEAM -> seam();
                case BARRAGE -> barrage();
                case SERVICE -> service();
                case TREE -> tree();
                case VILLAGE -> village();
                case PILLAR -> tower();
                case MINE, SUIT, DEEP -> factory();
                case ENCHANT -> enchant();
                case FLIGHT -> ferry();
                case GATE -> gate();
                case NETHER -> nether();
                case WOOL -> wool();
                case EYES -> eyes();
                case ROOM -> room();
                case END -> invitation();
                case BEDS -> cannon();
                case CURTAIN -> curtain();
                default -> {}
            }
        } finally {
            pop();
        }
    }

    private void room() {
        // The physical stronghold stays put. Its gate walks out of the horizon on piston stilts.
        boolean inside=q.realRoom();
        double march=ease(go(0,118)), dive=pow(go(135,40),2);
        double lift=ease(go(111,22)), walk=ease(go(126,34));
        double stride=sin(t*.27)*(1-go(103,25));
        double x=4*sin(t*.07)*(1-march),y=3.71+abs(stride)*1.13-1.99*dive;
        double d=29-20.7*march-9.3*dive;
        double size=2.63-.91*march+.84*dive;
        if(inside) {
            stride=sin((t-126)*.41)*lift*(1-dive);
            x=.23*stride;
            y=-1.48+1.12*lift+.59*walk+1.31*dive+.13*abs(stride);
            d=6-2.4*walk-4.1*dive;
            size=1-.22*lift;
        }
        if(t<147 && (!inside || t>114)) {
            for(int side=-1;side<=1;side+=2) {
                double foot=x+side*(4.9+stride);
                double h=-3.2+max(0,side*stride)*4.7;
                double z=d+4.14*cos(t*.27)*side;
                if(inside) {
                    foot=x+side*(1.78+.31*stride);
                    h=-1.27+.57*max(0,side*stride);
                    z=d+.64*cos(t*.41)*side;
                }
                arm(x+side*size*1.83,y-(inside?.26:1.57),d,foot,h,z,inside?.86:2.2);
                box(Blocks.POLISHED_BLACKSTONE_BRICKS,foot,h,z,inside?.78:2.84,inside?.33:.96,inside?.86:3.66);
                wave((t+(side>0?11.63:0))%23.27,foot,h,z,CYAN,3.84);
            }
        }
        double bx=-4.3+sin(t*.083), by=2.46+1.8*cos(t*.074);
        if(inside) {
            bx=-2.38+.37*sin(t*.073);
            by=.23+.15*sin(t*.11);
        }
        if(t<148) {
            bench(bx,by,inside?4.91:7,inside?.82:1.33,-20,arc((t%7)/7),1);
            arm(bx,by,inside?4.91:7,x-2*size,y,d,inside?.65:1.15);
            if(t<120) bolt(bx,by,inside?4.91:7,x,y,d,.033,CYAN,4);
        }
        push(x,y,d);
        roll(6*stride+360*dive);
        pitch(inside?66*lift:37+53*march);
        scale(size);
        for(int i=0;i<12;i++) {
            double a=(i/3)*PI*.5, r=i%3-1;
            double fx=2*sin(a)+r*cos(a), fd=2*cos(a)-r*sin(a);
            double u=ease(go(11+i*7,19));
            push(fx,0,fd);
            yaw(-90*(i/3));
            m.translate(-.5,-.5,-.5);
            var frame=Blocks.END_PORTAL_FRAME.defaultBlockState()
                .setValue(net.minecraft.world.level.block.EndPortalFrameBlock.HAS_EYE,u>=1);
            if(!inside || lift>0)mc.getBlockRenderer().renderSingleBlock(frame,m,buffers,LIT,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
            pop();
            if(u<1) {
                double phi=i*PI/6+t*.083;
                if(inside)fling(Items.ENDER_EYE,u,2.35*cos(phi),2.04+.37*sin(phi),1.79*sin(phi),fx,.52,fd,.39,.78,360);
                else fling(Items.ENDER_EYE,u,5.5*cos(phi),1.83,5.5*sin(phi),fx,.62,fd,2.5,1.09,360);
            }
            burst(t-30-i*7,fx,.72,fd,Blocks.EMERALD_BLOCK,10,.91);
        }
        if(t>=120) {
            var portal=buffers.getBuffer(net.minecraft.client.renderer.RenderType.endPortal());
            var matrix=m.last().pose();
            portal.addVertex(matrix,-1.51f,.16f,-1.51f);
            portal.addVertex(matrix,-1.51f,.16f,1.51f);
            portal.addVertex(matrix,1.51f,.16f,1.51f);
            portal.addVertex(matrix,1.51f,.16f,-1.51f);
            coil(0,.38,0,1.42,.03,t*.19,TAU,CYAN,.026);
        }
        pop();
        wave(t-120,x,y,d,CYAN,13);
    }

    private void ferry() {
        double lift=ease(go(16,29)), speed=arc(go(26,166));
        for(int i=-2;i<=2;i++)for(int j=-2;j<=2;j++) {
            double wing=(abs(i)+abs(j))*.027*sin(t*.24+i+j)*speed;
            cube(Blocks.OBSIDIAN,i,-.5+wing,j,1);
        }
        for(int side=-1;side<=1;side+=2) {
            for(int j=-2;j<=2;j++) {
                chip(Blocks.CRYING_OBSIDIAN,side*(2.88+.13*sin(t*.24+j)),-.41+.21*sin(t*.18+j),j,
                    .71*lift,t*2+j*48);
            }
            for(int i=0;i<19;i++) {
                double u=(t*.074+i*.0526)%1;
                double dx=side*(2.9+sin(i*29)*1.39),dy=sin(i*2.4)*1.97;
                ray(dx,dy,10-15*u,dx,dy,10-15*u-4.1*speed,.019*speed,MAGIC,191);
            }
        }
        double x=-1.87;
        if(t>17 && t<75)shout(Captions.tr("speech.flight"),-1.77,1.47,2.34,.59);
        bench(x,.61,2.34,.71,14*speed,.23,1);
        arm(x,.61,2.34,-1.07,.09,1.43,.46);
        arm(x,.61,2.34,-2.27,.15,1.65,.46);
        box(Blocks.LEVER,-1.07,.12,1.43,.62,.76,.62);
        if(t<80) wave(t-24,0,-.3,0,MAGIC,11);
        if(t>157) wave(t-176,0,-.39,0,CYAN,12);
    }

    private void barrage() {
        double salute=ease(go(0,18))*(1-ease(go(115,32)));
        for(int side=-1;side<=1;side+=2)for(int i=0;i<3;i++) {
            double x=side*(2.65+i), y=.17+.38*i-5*(1-salute), d=6+i*.72;
            double fireAt=24+(i==0?0:i==1?4:2)*9+(side==1?9:0);
            double age=t-fireAt;
            double recoil=age<0?0:sin(age*1.3)*exp(-age*.17);
            box(Blocks.OBSIDIAN,x,y-.24,d,1.15,.48,1.33);
            mob(EntityType.SKELETON,x,y,d,1.18,165*side,17*recoil);
            // The ground battery opens like a bank of missile silos.
            double hatch=back(go(14+i*3,17));
            double mx=x*2.4,mz=d+10;
            box(Blocks.OBSIDIAN,mx,-4.2,mz,2.19,10*salute,2.19);
            for(int h=-1;h<=1;h+=2) {
                push(mx+h*1.07,.77,mz);
                roll(113*h*hatch);
                box(Blocks.CRYING_OBSIDIAN,-.51*h,0,0,1.07,.22,2.19);
                pop();
            }
            if(age<20 && age>=-18) {
                double f=step(age,0,20);
                push(mx,1.1+19*f*f,mz);
                cube(Blocks.TNT,0,.51,0,.89);
                box(Blocks.IRON_BLOCK,0,1.26,0,.89,.65,.89);
                cube(Blocks.REDSTONE_BLOCK,0,1.73,0,.52);
                box(Blocks.SHROOMLIGHT,0,-2*f,0,.57,4*f,.57);
                pop();
            }
        }
        for(int i=0;i<10;i++) {
            double fire=t-24-i*9, f=step(fire,0,20);
            if(fire<0 || fire>36)continue;
            double sign=i%2==0?-1:1;
            double x=sign*(2.65+i%3), tx=sign*(2+(i*7)%10);
            double y=1.9+f*5.7+3.25*arc(f);
            double px=mix(x,tx,f), pz=6+13*f;
            if(fire<20) {
                item(Items.ARROW,px,y,pz,1.53,-45+sign*19);
                ray(px,y,pz,px,y-.49,pz-2,.052,CYAN,190);
            }
            wave(fire-20,tx,7.6,19,MAGIC,4.65);
            burst(fire-20,tx,7.6,19,Blocks.AMETHYST_BLOCK,13,4.4);
        }
        double wave=sin(t*.34);
        bench(0,1.14,5.56,1.08,7*wave,.2,1);
        arm(0,1.14,5.56,1.21,2.03+.44*wave,5.61,.66);
        item(Items.STICK,1.31,2.44+.44*wave,5.5,1.37,44*wave);
        if(t>4&&t<45)shout(Captions.tr("speech.aim"),0,2.56,5.55,1.11);
    }

    private void service() {
        double arrive=back(go(0,31)), smooth=ease(go(31,38)), tuck=ease(go(74,29));
        double reaction=arc(go(146,28)), shock=go(141,17);
        double bx=-4.6+.9*smooth-1.02*reaction;
        double by=1.95+.19*sin(t*.21)+1.06*reaction;
        bench(bx,by,7.2,1.34,-13+10*smooth+410*shock-50*reaction,arc(go(137,11)),t>108&&t<141?0:1);
        if(t<141) {
            // Giant king-size End bed sized to actually cradle the lowered Ender Dragon!
            double z=17.6, h=1.05+.22*arc(tuck)+5.5*(1-arrive);
            push(0,h,z);
            roll(340*(1-arrive));
            // Dark-oak bed frame and chunky corner posts
            box(Blocks.DARK_OAK_PLANKS,0,-.62,0,10.4,.75,8.6);
            box(Blocks.RED_WOOL,0,.18,0,10.0,1.05,8.2);
            // Oversized plush pillow under the dragon's lowered chin/neck (d ~ 14.6)
            double slap=sin(PI*go(36,11))+sin(PI*go(53,11));
            box(Blocks.WHITE_WOOL,0,.92,-2.95,7.2+.45*slap,.95-.42*slap,2.55);
            for(int i=-1;i<=1;i+=2) {
                box(Blocks.DARK_OAK_PLANKS,4.9*i,-1.25,-4.0,.78,1.5,.78);
                box(Blocks.DARK_OAK_PLANKS,4.9*i,-1.25,4.0,.78,1.5,.78);
                box(Blocks.DARK_OAK_PLANKS,4.9*i,.85,-4.0,.82,2.1,.82);
            }
            // Giant bedside poppy
            item(Items.POPPY,3.95,1.65,-2.5,2.3*back(go(60,10)),-18);
            pop();
            if(t<74) {
                double pat=2.6-1.8*slap;
                arm(bx,by,7.2,-1.2,h+pat,14.6,.98);
                cube(Blocks.WHITE_WOOL,-1.2,h+pat,14.6,.82);
            }
            if(t>=65) {
                // Oversized arched red-and-white blanket tucking smoothly over the dragon's neck & shoulders
                double blanketLen=3.2+3.8*tuck;
                for(int i=-5;i<=5;i++) {
                    double arch=1-pow(i/5.0,2);
                    double dy=h+1.05+tuck*(1.15+1.75*arch)+arc(tuck)*2.9;
                    double stripX=i*0.92;
                    box(Blocks.RED_WOOL,stripX,dy,z+0.8-0.6*tuck,.96,.48,blanketLen);
                    box(Blocks.WHITE_WOOL,stripX,dy+.12,z-blanketLen*.5+.8-0.6*tuck,.96,.52,.85*tuck);
                }
                if(t<108)for(int side=-1;side<=1;side+=2)
                    arm(bx,by,7.2,side*4.6,h+1.45+arc(tuck)*2.6,z-2.2,1.1);
            }
            if(t>86) for(int i=0;i<3;i++) {
                double f=((t-86)+i*10)%32/32;
                shout("Z",2.4+f*1.4,4.2+f*4.5,15.5,4.2*arc(f));
            }
            if(t>106)shout(Captions.tr("speech.sleep"),bx,by+1.95,7.2,1.45);
        } else {
            wave(t-141,0,1.6,15.5,FIRE,18);
            burst(t-141,0,1.6,15.5,Blocks.WHITE_WOOL,40,7.5);
            if(t>153) {
                item(Items.RED_BED,-.49,1.82,5.64,1.56,20);
                shout(Captions.tr("speech.again"),bx,by+1.55,7.2,1.35);
            }
        }
    }

    private void invitation() {
        if((q.variant()&16)!=0 && t>36 && t<83) {
            double u=go(36,47);
            mob(EntityType.PIGLIN,25-50*u,6.72+arc(u)*4,24,1.86,530*u,990*u);
            item(Items.GOLD_INGOT,25-50*u,7.64+arc(u)*4,23.53,1.47,-720*u);
        }
        double exit = go(105,44);
        bench(-2.55,1.5+sin(t*.14)*.25,5.4,1.03,-9,0,1);
        if(t>32 && t<139) {
            double f=go(32,110);
            for(int i=-1;i<=1;i+=2)bolt(-2.55,1.6,5.4,i*1.71,1.66+18*(1-f),14+16*(1-f),.049,MAGIC,i);
        }
        wave(t-138,0,1.7,14,MAGIC,12);
        for(int i=0;i<8;i++) {
            double a = i*PI/4+t*.036;
            double u = go(i*5,32);
            double x = mix(7.6*cos(a),4.6*(i%2==0?-1:1),exit);
            double y = mix(2.4+2.1*sin(a),.25+(i/2)*.64,exit);
            item(Blueprint.BEDS.get(i),x,y,11+sin(a)*1.4,1.8*back(u),360*(1-u)+sin(a)*15);
        }
        if(t>42 && t<115)shout(Captions.tr("speech.dragon"),-2.55,2.89,5.42,1.1);
    }

    private void cannon() {
        int shot = q.beds() - (q.tick() >= 31 ? 1 : 0);
        shot = max(0,shot);
        double recoil = sin(PI*go(10,11));
        double kick = arc(go(30,13));
        bench(-2.8-recoil*.45,1.1+kick,5.1,1.02,11+30*recoil,.8*recoil,1);
        double reach=go(0,9);
        double bx=-2.8-recoil*.45;
        shout(t<30?Captions.tr("speech.bed",shot+1):Captions.tr("speech.sleep"),bx,2.74+kick,5.2,1.04);
        for(int i=-1;i<=1;i+=2) {
            double endX=-2.05+.66*i, endD=5.4+2.74*recoil;
            arm(bx,1.1+kick,5.1,endX,1.83+kick,endD,.75);
            ray(endX,1.83+kick,endD,0,.6,14,.031*reach*(1-kick),FIRE,170);
        }
        wave(t-9,-2.05,1.83,5.4,FIRE,3.7);
        wave(t-30,0,1.17,14,FIRE,11);
        for(int i=1; i<=3; i++) {
            double u = ease(go(3,13));
            double x = mix(3.15, -2.1, i==1 ? u : 0);
            item(Blueprint.BEDS.get((shot+i)%8),x,1.93+(i-1)*.65+.2*sin(t*.14+i)+kick*.36,
                5.9+(i==1 ? u*2 : 0),1.26,8*sin(t*.14+i));
        }
        if (t<30) {
            double u=go(8,22);
            fling(Blueprint.BEDS.get(shot%8),u,-2.05,1.83,5.4,0,.5,14,2.58,2.3,360);
            for(int i=0;i<12;i++) {
                double f=u-.018*i;
                if(f>0) star(-2.05*(1-f),1.83-1.33*f+arc(f)*2.58,5.4+f*8.6,.29-i*.02);
            }
        }
        burst(t-30,0,1.1,14,Blocks.SHROOMLIGHT,36,4.8);
        burst(t-31,0,1.1,14,Blocks.WHITE_WOOL,22,3.2);
    }

    private void curtain() {
        if(t<210) {
            double bow=sin(PI*go(150,29)), move=ease(go(105,48));
            double x=mix(-2.94,0,move), y=1.22+.19*sin(t*.13)-bow*.33;
            bench(x,y,5.4,1+move*.36,-13+18*move,bow,1-move);
            // XP gets in line, including one late orb, then dives into the spectator.
            for(int i=0;i<42;i++) {
                double u=go(11+i*2.45,65);
                if(u<=0||u>=1)continue;
                double dx=(1-u)*(4.8*sin(i*.63+u*4.1));
                double dy=1+(1-u)*(i%5)+arc(u)*.72;
                chip(i%3==0?Blocks.LIME_CONCRETE:Blocks.OCHRE_FROGLIGHT,dx,dy,16.2-15.85*u,.155*arc(u),t*6);
            }
            for(int i=0;i<49;i++) {
                double u=(t+i*17)%77/77;
                chip(i%2==0?Blocks.GOLD_BLOCK:Blocks.DIAMOND_BLOCK,sin(i*34)*6,6-u*7,5.5+cos(i*41)*2,.09*arc(u),t*5+i*75);
            }
            if(t>145) {
                double f=back(go(145,19)), shake=.071*sin(t*2.11);
                arm(x,y,5.4,1.51,1.23+shake,4.62,.72*f);
                item(Items.CAKE,1.51,1.68+shake,4.62,1.49*f,360*(1-f)+shake*115);
                if(t>165)shout(Captions.tr("speech.done"),0,2.91,5.28,1.25*f);
            }
        } else if(t<480) {
            if(t<234)fling(Items.CAKE,go(210,24),1.51,1.68,4.62,.32,1.04,.26,1.81,1.48,381);
            rebuild(t-210,false);
            if(t>369 && t<425)shout(Captions.tr("speech.restart"),0,3.91,6.19,1.39);
            if(t>446)shout(Captions.tr("speech.next"),0,3.06,5.08,1.21);
        } else {
            // Smooth escort glide into the active End Exit Portal!
            double u=go(480,59);
            for(int i=0;i<6;i++) {
                double ringD=1.8+i*1.9;
                double phase=t*0.18+i*0.9;
                coil(0,-0.35-i*0.55+0.2*sin(phase),ringD,2.4-0.18*i+0.35*u,1.57,phase,TAU,i%2==0?CYAN:MAGIC,.048+.03*u);
            }
            for(int side=-1;side<=1;side+=2) {
                ray(side*1.35,-0.5,0.5,side*1.15,-0.7,11,.065,CYAN,210);
                for(int i=0;i<10;i++) {
                    double d=12-((t*1.1+i*1.3)%12);
                    ray(side*2.1,sin(i*19)*1.4,d,side*2.1,sin(i*19)*1.4,d-2.4,.032,MAGIC,195);
                }
            }
            double bx=-2.25+0.35*sin(t*0.14);
            double by=0.85+0.2*sin(t*0.19);
            bench(bx,by,4.2,1.02,-12+10*sin(t*0.22),0.08,1.0);
            arm(bx,by,4.2,bx+1.1,by+1.35+0.28*sin(t*0.55),3.6,0.75);
            shout(Captions.tr("speech.portal"),bx,by+1.3,4.2,0.88);
        }
    }
}
