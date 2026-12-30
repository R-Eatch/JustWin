package dev.justwin.client;

import dev.justwin.Act;
import dev.justwin.Blueprint;
import dev.justwin.Cue;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static java.lang.Math.*;

abstract class Factory extends Ritual {
    Factory(WorldRenderContext ctx, Cue q, float t) { super(ctx,q,t); }

    void clockIn() {
        double jump=back(go(0,14)), squash=arc(go(51,10)), launch=ease(go(60,12));
        double d=mix(11,4.84,jump)+launch*2.9;
        double y=mix(-1.8,1.84,jump)+2.4*arc(launch)+.35*launch;
        bench(0,y,d,1.56,-27*(1-jump),squash,launch);
        if(t>=16&&t<37)shout(Captions.tr("speech.stare"),0,3.15,4.72,1.52);
        if(t>40&&t<66)for(int side=-1;side<=1;side+=2) {
            double h=1.95+1.29*sin(PI*go(40,26));
            arm(side*.74,y,d,side*.84,h,d,.81);
        }
        wave(t-53,0,2.6,4.92,FIRE,5.6);
    }

    void tree() {
        // The first table drives itself out of the ground, then reels in the whole forest.
        double charge=go(35,83), crush=go(113,23);
        double slide=go(168,36);
        double x=3.2*sin(t*.071)*arc(charge), y=2.2+.53*arc(go(0,23))+2.35*arc(charge)-1.72*slide;
        double d=7.7+1.45*cos(t*.063)*arc(charge)+1.2*slide;
        double spin=t*.015+2.2*charge*charge;
        if(t<62) {
            double warning=ease(go(9,12)), chop=ease(go(29,8));
            double ax=mix(x,3.24,warning);
            arm(x,y,d,ax,y+1.23,7.46,.91*warning);
            item(Items.IRON_AXE,ax,y+1.27,7.45,2.62*warning,130*chop-67);
            if(t>10 && t<37)shout(Captions.tr("speech.tree"),x,y+1.78,d,1.2);
            // One reluctant trunk sheds its logs like a collapsing telescope.
            if(t>7)for(int i=0;i<6;i++) {
                double u=go(32+i*2,13);
                chip(i==5?Blocks.OAK_LEAVES:Blocks.OAK_LOG,5.42-u*(4+i*.32),
                    i-1.28+2.2*arc(u)-u*i,9+u*2.4,(1-u)*1.09,u*320);
            }
        }
        if(t<138) {
            for(int i=0;i<9;i++) {
                double a=TAU*i/9+spin;
                double f=back(go(3+(i*17)%28,32));
                double r=(i%2==0?14:19)-5*charge;
                double tx=r*cos(a), td=5+r*sin(a);
                double ty=-13+f*(9+sin(a*3)*2.1)+3.9*crush;
                push(tx,ty,td);
                roll(14*sin(a*3)+crush*91*(i%2==0?1:-1));
                yaw(i*59+t*.67);
                scale(1.15+.23*sin(i*3));
                cube(Blocks.ROOTED_DIRT,0,0,0,1.3);
                for(int j=1;j<=5;j++) cube(i%3==0?Blocks.BIRCH_LOG:Blocks.OAK_LOG,0,j,0,1);
                for(int side=-1;side<=1;side++) for(int k=-1;k<=1;k++) {
                    cube(Blocks.OAK_LEAVES,side*1.34,5.46,k*1.34,1.36);
                    if(side*k==0)cube(Blocks.OAK_LEAVES,side*1.27,6.68,k*1.27,1.32);
                }
                pop();
                if(t>18 && t<125 && i%2==0) bolt(x,y,d,tx,ty+2,td,.028,FIRE,i);
            }
            // Two counter-rotating chains of axes physically sweep through the trunks.
            for(int side=-1;side<=1;side+=2) {
                double reach=back(go(26,21))*(1-.86*crush);
                double a=t*.079+side*PI*.5+charge*charge*6;
                double px=x+cos(a)*8.2*reach, py=y-2.1*reach+sin(a*2)*2.7*reach;
                double pz=d+sin(a)*5.35*reach;
                arm(x,y,d,px,py,pz,.9*reach);
                push(px,py,pz);
                roll(side*t*19);
                for(int i=0;i<4;i++) {
                    roll(90);
                    item(Items.IRON_AXE,0,1.11*reach,0,2.21*reach,48);
                }
                pop();
                coil(px,py,pz,1.82*reach,1.26,t*.31,PI*1.84,FIRE,.065);
                burst((t+side*4)%19,px,py,pz,Blocks.OAK_PLANKS,12,2.6);
            }
        }
        if(t>122 && t<212) {
            for(int i=0;i<86;i++) {
                double u=go(122+i%21,56+(i%9));
                if(u<=0 || u>=1)continue;
                double a=i*2.4+u*u*7.6;
                double r=(16+3*sin(i*11))*(1-pow(u,3));
                double bx=r*cos(a), bz=8+r*sin(a);
                double by=mix(-4+i%10,2.96,u)+arc(u)*(2+sin(i*73)*5);
                chip(i%4==0?Blocks.OAK_LEAVES:i%3==0?Blocks.OAK_PLANKS:Blocks.OAK_LOG,
                    bx,by,bz,(.71+.49*sin(i*71))*min(1,arc(u)*2),i*29+u*460);
                if(i%6==0) ray(bx,by,bz,r*cos(a-.29),by-.26,8+r*sin(a-.29),.044,FIRE,177);
            }
            if(t>155) for(int i=0;i<4;i++) {
                double u=back(go(155+i*4,19))*(1-ease(go(193,10)));
                chip(Blocks.OAK_PLANKS,(i%2-.5)*1.94*u,3.48+(i/2-.5)*1.94*u,8,1.68*u,360*(1-u));
            }
        }
        wave(t-21,0,1.4,7,CYAN,11);
        wave(t-134,0,2.7,8,FIRE,19);
        wave(t-203,0,3.46,8,FIRE,16);
        burst(t-203,0,3.46,8,Blocks.GOLD_BLOCK,47,7.2);
        double slam=go(191,12), end=ease(go(206,54));
        double by=y+slam*(2.91-2.65*end);
        if(t>207 && t<250)shout(Captions.tr("speech.start"),0,by+2.46,6.2,1.68*arc(go(207,43)));
        if(t>=139 && t<203) for(int sign=-1;sign<=1;sign+=2)
            arm(x,by,d,sign*mix(3.5,.5,slam),3.35,8,1);
        bench(x,by,d-1.3*end,1.47+.92*arc(go(203,48)),-x*7+360*slam,
            arc(go(199,13)),1);
    }

    void village() {
        double arrival=back(go(0,27));
        // Bring the market to the boss. Do not load a distant village or touch the terrain.
        double rise=arrival*(1-ease(go(168,29)));
        for(int i=-2;i<=2;i++) {
            double d=14+abs(i)*1.3, h=-2.6+(rise-1)*10;
            double x=i*5.6+(i%2==0?1:-1)*13*(1-arrival);
            for(int j=-1;j<=1;j+=2) {
                double gait=sin(t*.51+i*1.73)*j;
                box(Blocks.STONE_BRICKS,x+j*1.11,h-1,d,.52,1.41,.54);
                box(Blocks.SPRUCE_PLANKS,x+j*1.11,h-1.65+.29*gait,d-.32+gait*.52,1.36,.43,1.73);
            }
            box(Blocks.COBBLESTONE,x,h,d,4.67,1.04,4.57);
            box(Blocks.OAK_PLANKS,x,h+1.71,d,4.67,2.42,4.57);
            for(int s=-1;s<=1;s+=2) {
                box(Blocks.OAK_LOG,x+s*2.16,h+1.46,d-2.12,.53,3.1,.57);
                box(Blocks.GLASS_PANE,x+s*1.22,h+1.84,d-2.31,.94,1.09,.18);
            }
            box(Blocks.DARK_OAK_PLANKS,x,h+1.15,d-2.35,1.14,2.26,.2);
            for(int k=0;k<4;k++)
                box(Blocks.SPRUCE_PLANKS,x,h+3.12+.51*k,d,5.46-1.22*k,.62,5.17);
        }
        double scare=ease(go(66,21)), duck=arc(go(81,38)), retreat=ease(go(145,35));
        double x=-2.67+1.06*scare+1.25*retreat;
        double y=1.83+sin(t*.14)*.19+1.39*arc(retreat)-retreat;
        double vy=.19+1.75*duck+.36*abs(sin(t*.34))*scare;
        double vx=1.76+1.23*scare+10*retreat;
        double shake=sin(t*1.26)*arc(go(36,27));
        double offer=ease(go(18,15))*(1-ease(go(53,11)));
        if(t<66) {
            arm(x,y,7.55,-.48,2.1,6.74,.96*offer);
            item(Items.EMERALD,-.31,2.22,6.6,1.44*offer,24*shake);
            if(t>=35 && t<61)shout(Captions.tr("speech.no"),vx,3.48,7,1.33);
        }
        double unfold=back(go(62,23))*(1-ease(go(146,17)));
        double zx=mix(x,.62,unfold),zy=mix(y,.74,unfold);
        if(unfold>0) {
            arm(x,y,7.55,zx,zy+2.02*unfold,7,.85*unfold);
            mob(EntityType.ZOMBIE_VILLAGER,zx,zy,7,1.19*unfold,61,-19+14*sin(t*.3));
        }
        mob(EntityType.VILLAGER,vx,vy,7.17,1.33*arrival,-48+38*shake,-26*duck+retreat*410);
        cube(Blocks.HAY_BLOCK,vx,-.29,7.17,1);
        wave(t-85,vx,2.4,7.12,FIRE,4.2);
        for(int i=0;i<16;i++) {
            double u=go(97+i*3,26);
            if(u==0 || u==1)continue;
            fling(i==8 && (q.variant()&2)!=0?Items.POISONOUS_POTATO:Items.BREAD,u,vx,vy+1.19,7.17,0,1.37,.2,2.4+1.31*sin(i*2),1.51*arc(u),i*75+360);
        }
        bench(x,y,7.55,1.32,-11+17*scare-360*retreat,.76*duck,1);
        if(t>62&&t<98)shout(Captions.tr("speech.village"),x,y+1.5,7.55,1.28);
        if(t>=98&&t<149)shout(Captions.tr("speech.bread"),vx,vy+2.87,7,1.22);
        if((q.variant()&1)!=0 && t>106 && t<171) {
            double u=go(106,65);
            mob(EntityType.RABBIT,5.9-11.8*u,3.2+arc(u),11,.75,31,720*u);
        }
    }

    void tower() {
        double dissolve=1-ease(go(203,25));
        if(dissolve>0)for(int i=-3;i<=3;i++)for(int j=-1;j<=1;j++)
            cube(j==0?Blocks.DIRT_PATH:Blocks.GRASS_BLOCK,i,-1.075,7.5+j,dissolve);
        double h=0;
        for(int i=0;i<3;i++) {
            double u=go(i*15,15);
            h+=ease(u)+1.23*arc(u);
            double f=back(go(i*15+6,8));
            chip(Blocks.COBBLESTONE,-.66,-.03+i,7.5,.985*f*dissolve,(1-f)*270);
            wave(t-i*15-12,-.66,i,7.5,FIRE,2.41);
        }
        double nod=arc(go(128,35));
        double fall=ease(go(199,18));
        double x=-.66+.66*fall+.51*nod, y=.72+h*(1-fall)-1.04*nod;
        if(t>35 && t<91)shout(Captions.tr("speech.pillar"),-.8,5.33,7.66,1.26);
        if(t>107 && t<141)shout(Captions.tr("speech.flower"),1.82,2.89,7.36,1.14);
        if(t>151 && t<184)shout(Captions.tr("speech.thanks"),-2.35,4.82,7.4,1.13);
        if(t>201 && t<250)shout(Captions.tr("speech.pick"),-2.85,3.63,7.45,1.17);
        // Three blows. The golem offers a real poppy, then the entire action hangs.
        if(t>=42 && t<206) {
            double beat=t<108?(t-43+18)%18:t-177;
            double lift=t>=108&&t<177?0:pow(sin(PI*clamp(beat,0,18)/18),2);
            double away=ease(go(99,10))*(1-ease(go(176,10)));
            double a=.6+lift*1.83;
            double px=mix(x+2*cos(a-.9),x-1.51,away),py=mix(y-2.21+2.35*lift,y-.67,away);
            if(t>195){px+=2*go(195,11);py-=go(195,11);}
            arm(x,y,7.5,px,py,7,1.05);
            item(Items.WOODEN_AXE,px,py,6.9,2.09,-134+154*lift+away*150);
            if(t<106||t>178)sweepTrail(x,y,7.21,2.28,a-.9,FIRE);
        }
        for(int hit:new int[]{61,79,97,195})burst(t-hit,1.58,1.7,7.38,Blocks.IRON_BLOCK,16,1.45);
        if(t>127 && t<180) {
            double grab=ease(go(127,20)), pin=back(go(149,24));
            double px=mix(mix(x,.95,grab),x-.45,pin),py=mix(mix(y,1.62,grab),y+1.05,pin)+.62*arc(pin);
            arm(x,y,7.5,px,py,6.63,.75*(1-go(171,8)));
            if(t>=149 && t<173)item(Items.POPPY,px,py,6.46,1.12-.36*pin,27*pin);
        }
        if(t>195 && t<216)for(int i=0;i<3;i++)
            fling(Items.IRON_INGOT,go(195+i*2,17),1.6,1.36,7.5,i-1,4.86,8,1.71,1.31,360);
        if(t>=211) {
            blueprint(Blueprint.JOBS.get(2),t-211);
            if(t>=243)item(Items.IRON_PICKAXE,0,3.49,6,2.84*back(go(243,9)),360*go(243,15));
            wave(t-243,0,3.67,8,CYAN,7);
        }
        bench(x,y,7.5,1.37,t>106&&t<180?8+11*nod:-14,arc(go(194,12)),t>107&&t<176?.18:1);
    }

    private void deep() {
        // 0..95: iron pickaxe rips out the 5-ore corkscrew and slams at t=95.
        if (t < 175) {
            double reach = arc(go(20, 120));
            double bx = -3.8 * reach, by = 0.72 + 1.8 * reach;
            bench(bx, by, 8.0, 1.62, 22 * reach, 0.28 * arc(go(88, 14)), 1);
            if (t < 96) {
                double sweep = ease(step(t, 68, 27));
                for (int i = 0; i < 45; i++) {
                    double f = back(step(t, i % 12, 22));
                    double a = t * 0.052 + i * 0.48, r = 12 + (i % 5) * 0.83;
                    double u = pow(sweep, 2 + (i % 6) * 0.37);
                    double dx = mix(r * sin(a), sin(i * 2.4) * 1.9 + 1.0, u);
                    double dz = mix(3 + r * cos(a), 8.8 + cos(i * 2.4) * 1.4, u);
                    double h = mix(-9, f * (2.8 + sin(a * 0.87) * 4.8 + i % 5), f);
                    Block vein = switch (i % 5) {
                        case 0 -> Blocks.IRON_ORE;
                        case 1 -> Blocks.GOLD_ORE;
                        case 2 -> Blocks.LAPIS_ORE;
                        case 3 -> Blocks.REDSTONE_ORE;
                        default -> Blocks.DEEPSLATE_DIAMOND_ORE;
                    };
                    chip(vein, dx, mix(h, 1.4 + i % 6 * 0.85, u), dz, 0.9 + 0.42 * sin(i * 16), a * 90 + u * 237);
                }
                if (t > 28) {
                    double u = step(t, 28, 67);
                    double swing = pow(u, 3);
                    double a = (1 - swing) * 2.34 + 1.56 * step(t, 95, 10);
                    double px = bx + 4.16 * cos(a), py = by + 3.38 * sin(a);
                    double size = back(step(t, 28, 13));
                    arm(bx, by, 8.0, px, py, 7.6, 1.37 * size);
                    item(Items.IRON_PICKAXE, px, py, 7.52, 4.4 * size, toDegrees(a) - 55);
                    coil(bx, by, 8.0, 4.1, 1.51, a, 2.3, FIRE, 0.055);
                }
            }
            wave(t - 95, 0, 3.1, 8.2, FIRE, 16);
            burst(t - 95, 0, 3.1, 8.2, Blocks.RAW_GOLD_BLOCK, 56, 7.8);

            // 95..140: unhurried spinning lit Blast Furnace consumes raw iron, raw gold, and coal!
            if (t >= 95 && t < 146) {
                double furnaceIn = back(go(95, 10));
                double furnaceOut = 1.0 - ease(go(136, 10));
                double fScale = 2.35 * furnaceIn * furnaceOut;
                push(0, 3.1, 8.2);
                yaw((t - 95) * 14);
                scale(fScale);
                var furnace = Blocks.BLAST_FURNACE.defaultBlockState()
                    .setValue(net.minecraft.world.level.block.AbstractFurnaceBlock.LIT, true);
                block(furnace, 0, 0, 0, 1, 1, 1);
                pop();
                coil(0, 3.1, 8.2, 2.6 * fScale / 2.35, 1.15, t * 0.25, TAU, FIRE, 0.052 * furnaceOut);
                coil(0, 3.1, 8.2, 2.2 * fScale / 2.35, -0.9, -t * 0.3, TAU, CYAN, 0.032 * furnaceOut);
                for (int i = 0; i < 12; i++) {
                    double u = go(96 + i * 2.0, 28);
                    if (u <= 0 || u >= 1) continue;
                    double a = i * TAU / 12.0 + 0.3;
                    Item raw = switch (i % 3) {
                        case 0 -> Items.RAW_IRON;
                        case 1 -> Items.RAW_GOLD;
                        default -> Items.COAL;
                    };
                    fling(raw, u, 5.2 * cos(a), 3.1 + 3.4 * sin(a), 8.2, 0, 3.1, 8.2, 1.2, 1.38 * (1 - 0.35 * u), 360);
                }
            }

            // 118..175: all 5 refined minerals fan out into clear slow-orbiting clusters, then funnel into the bench!
            if (t >= 118) {
                Item[] outputs = {Items.IRON_INGOT, Items.GOLD_INGOT, Items.LAPIS_LAZULI, Items.REDSTONE, Items.DIAMOND};
                double gather = ease(go(158, 17));
                for (int c = 0; c < 5; c++) {
                    double baseAngle = c * TAU / 5.0 + (t - 118) * 0.032;
                    for (int k = 0; k < 3; k++) {
                        double u = back(go(118 + c * 4 + k * 2, 14));
                        double r = (3.85 + 0.55 * (k - 1)) * u * (1 - gather);
                        double ox = mix(r * cos(baseAngle + (k - 1) * 0.14), bx, gather);
                        double oy = mix(3.2 + r * sin(baseAngle + (k - 1) * 0.14) * 0.72, by, gather);
                        double oz = mix(7.6 + 0.9 * sin(baseAngle + k), 8.0, gather);
                        item(outputs[c], ox, oy, oz, 1.48 * u * (1 - 0.3 * gather), (t - 118) * 4 + c * 35);
                    }
                    if (gather < 0.8 && t >= 122 + c * 4) {
                        double rx = 3.85 * cos(baseAngle), ry = 3.2 + 3.85 * sin(baseAngle) * 0.72;
                        ray(0, 3.1, 8.2, rx, ry, 7.6, 0.028 * (1 - gather), c == 4 ? CYAN : FIRE, 150);
                    }
                }
            }
            return;
        }
        // 175..215: craft Diamond Pickaxe (finishes at 207)
        double u = ease(go(207, 40));
        double x = -2.65 * u, y = 0.65 + 2.8 * arc(u);
        bench(x, y, 7.6, 1.6, -20 * arc(u), 0, 1);
        if (t < 214) blueprint(Blueprint.JOBS.get(8), t - 175);
        wave(t - 207, 0, 3.6, 8, CYAN, 8.5);
        // 207..280: Diamond Pickaxe harvests 4 obsidian
        if (t >= 207) {
            double a = go(212, 46);
            double px = 2.1 * sin(PI * a), py = 3.6 + sin(PI * a) * 1.97 - 1.95 * a;
            arm(x, y, 7.6, px, py, 7, 0.98);
            item(Items.DIAMOND_PICKAXE, px, py, 6.92, 3.29, 360 * a - 100);
            for (int i = 0; i < 4; i++) {
                double f = go(248 + i * 5, 16);
                chip(Blocks.OBSIDIAN, mix(1.1 + i % 2 * 1.51, x, f), mix(0.7 + i / 2 * 1.51, y, f) + 3 * arc(f),
                    8.1, 1.45 * (1 - f), f * 340);
            }
            wave(t - 254, 1.7, 1.53, 7.72, MAGIC, 9.5);
        }
    }

    /** Every segment samples the same route a little later than the one ahead of it. */
    void seam() {
        for(int i=0;i<11;i++) {
            double u=go(i*1.7,27), wobble=sin(i*3.1+t*.57);
            double height=3.5+4.36*abs(sin(i*5.2));
            box(i%2==0?Blocks.STONE:Blocks.DEEPSLATE,(i-5)*3.51+u*wobble,
                -4.6+.5*height-8.4*u,25+sin(i)*2,3.9,height,4.2);
        }
        // Unzip the vein from the tail. Leave one stubborn diamond behind.
        for(int i=32;i>=0;i--) {
            double a=(t-i*1.51)*.062-1.72;
            double x=sin(a)*9,y=2.45+2.72*cos(a*2.0),d=5.75+7.36*cos(a);
            double emerge=back(go(i*1.44,25));
            x=mix(0,x,emerge); y=mix(-6.5,y,emerge); d=mix(24,d,emerge);
            double breakAt=90+(32-i)*.91;
            double size=(i==0?2.15:1.48+.19*cos(a*4))*(1-go(breakAt,5));
            if(size>.01) {
                push(x,y,d);
                yaw(toDegrees(a));
                roll(26*sin(a*2));
                cube(i%4==0?Blocks.DIAMOND_BLOCK:Blocks.DEEPSLATE_DIAMOND_ORE,0,0,0,size);
                chip(Blocks.AMETHYST_BLOCK,0,size*.57,0,size*.38,45);
                if(i==0) {
                    for(int side=-1;side<=1;side+=2) {
                        push(side*.82,1,0);
                        roll(-32*side);
                        box(Blocks.DIAMOND_BLOCK,0,.28,0,.43,1.21,.39);
                        pop();
                    }
                }
                pop();
            }
            if(t>=breakAt && i%3==0)burst(t-breakAt,x,y,d,Blocks.DIAMOND_BLOCK,9,2.72);
        }
        double a=t*.062-1.72, rise=back(go(0,25)), leap=ease(go(64,33));
        double x=mix(9*sin(a)*rise,-.87,leap);
        double y=mix(-3+rise*(7.37+2.72*cos(a*2)),2.22,leap)+arc(leap)*3.34;
        double d=mix(mix(24,5.75+7.36*cos(a),rise),5.46,leap);
        double swing=ease(go(80,15));
        double px=x+1.85*cos(2.73*swing),py=y+2.18*sin(2.73*swing);
        if(t<109) {
            arm(x,y,d,px,py,d-.32,1.12);
            item(Items.DIAMOND_PICKAXE,px,py,d-.41,3.18,320*swing-57);
            sweepTrail(x,y,d-.41,2.12,swing*2.73,CYAN);
        }
        for(int i=0;i<56;i++) {
            double u=go(94+i%25,32);
            if(u<=0 || u>=1)continue;
            double dx=sin(i*2.4)*10;
            double v=ease(step(u,.59,.41));
            item(Items.DIAMOND,mix(dx,x,v),mix(10-10*u*u,y,v),mix(8+4*cos(i*71),d,v),1.04*arc(u),i*55+u*234);
        }
        wave(t-95,0,3.6,9,CYAN,17);
        if(t>=111) {
            double catchIt=ease(go(114,13)), notice=ease(go(136,9)), snatch=back(go(146,11));
            double gemX=x+.08+(2.45-.08)*notice*(1-snatch);
            double gemY=y-.14+notice*1.32*(1-snatch);
            for(int sign=-1;sign<=1;sign+=2)
                arm(x,y,d,gemX+sign*(1.6-.91*catchIt),gemY,d-1,.8);
            item(Items.DIAMOND,x,y-.22,d-1.03,1.57*catchIt,-12);
            if(t>=136)item(Items.DIAMOND,gemX,gemY,d-.92,.91*(1-go(154,7)),t*7);
            if(t>131)shout(Captions.tr("speech.missing"),1.67,4.22,6,1.42);
        }
        bench(x,y,d,1.36,18*sin(a)*(1-leap)+18*arc(go(135,15)),arc(go(99,11)),1);
    }

    void factory() {
        if(q.act()==Act.SUIT && t>12 && t<77)shout(Captions.tr("speech.suit"),-3.61,2.1,7,1.16);
        if(q.act()==Act.DEEP) { deep(); return; }
        boolean mine=q.act()==Act.MINE;
        int index=mine ? min(1,(int)t/80) : 3+min(4,(int)t/50);
        Blueprint job=Blueprint.JOBS.get(index);
        double age=t-job.at();
        double smash=mine ? 61 : 31;
        double hit=arc(step(age,smash-6,14));
        double after=step(age,31,17);
        double lunge=mine ? arc(step(age,31,2*(smash-31))) : 0;
        double sign=index%2==0?1:-1;
        double bx=sign*(-4.14*lunge+sin(age*.11)*.4), by=.34+2.14*lunge+hit;
        double bz=7.25+1.2*lunge;
        if(age<37) {
            double close=ease(step(age,26,6));
            for(int side=-1;side<=1;side+=2) {
                double px=side*(3.1-2.65*close), py=3.66+.52*side*sin(age*.15);
                arm(bx,by,bz,px,py,7.83,1);
                chip(Blocks.ANVIL,px,py,7.83,1.21,side*90);
            }
            blueprint(job,age);
        }
        wave(age-31,0,3.65,8,CYAN,8.3);
        if(mine) {
            mine(index,age,smash,sign,bx,by,bz);
            if(index==0) {
                double run=back(step(age,0,32)), fuse=step(age,33,28);
                if(age<61) {
                    push(4.3-2.58*run,.15+abs(sin(age*.42))*.31,6.58);
                    scale(1+.32*fuse,1+.21*sin(age*1.11)*fuse,1+.32*fuse);
                    mob(EntityType.CREEPER,0,0,0,1.35*run,-24,9*sin(age*.34));
                    pop();
                    if(age>9)shout(Captions.tr("speech.volunteer"),2.38,3.26,6.38,1.27);
                }
                wave(age-61,1.72,1.21,6.58,FIRE,7);
            }
        }
        else {
            if(age>=31 && age<50) {
                double a=after*PI*1.35;
                item(job.result(),4.33*sin(a)*after,3.65+arc(after)*2,8+after*3*cos(a),
                    2.73*back(step(age,31,8)),360*(1-after));
            }
            for(int i=0;i<5;i++) {
                double a=t*.041+i*TAU/5, r=9.5;
                if(q.act()==Act.SUIT && t>i*50+49) item(Blueprint.JOBS.get(3+i).result(),r*cos(a),
                    3.31+sin(a*2)*3.74,4+r*sin(a),2.72,16*sin(a*3));
            }
            // Two streams of diamond ore shear past opposite shoulders.
            for(int i=0;i<27;i++) {
                double a=i*TAU/27+t*.043, r=10.6+cos(i*3)*1.44;
                chip(i%5==0?Blocks.DIAMOND_BLOCK:Blocks.DEEPSLATE_DIAMOND_ORE,r*cos(a),
                    2.82+5.32*cos(a)*sin(i*.7+t*.025),4+r*sin(a),.41+.3*cos(i*43),a*74);
            }
        }
        bench(bx,by,bz,1.66,sign*34*lunge+hit*12,hit,1);
    }

    private void blueprint(Blueprint job,double age) {
        double size=back(step(age,0,10))*(1-ease(step(age,26,6)));
        if(size<.01)return;
        push(0,3.65,8);
        roll(25*(1-size));
        yaw(92*(1-size));
        for(int i=0;i<9;i++) {
            double x=1.35*(i%3-1), y=1.35*(1-i/3);
            Item ingredient=job.slot(i);
            if(ingredient==Items.AIR)continue;
            double u=back(step(age,i*.9,11));
            double a=i*2.4+age*.134;
            double px=mix(14*cos(a),x,u)*size, py=mix(9*sin(a),y,u)*size;
            double d=(1-u)*(i%2==0?-10:12);
            item(ingredient,px,py,d,1.39*size,330*(1-u));
            if(u<1)ray(px,py,d,x,y,0,.033,CYAN,194);
        }
        coil(0,0,.2,2.86*size,1.48,age*.15,4.8,CYAN,.035);
        coil(0,0,.2,2.68*size,1.44,-age*.18,3.21,FIRE,.028);
        pop();
    }

    private void mine(int tier,double age,double smash,double sign,double x,double y,double d) {
        var ore=tier==0?Blocks.STONE:tier==1?Blocks.COAL_ORE:Blocks.DEEPSLATE_DIAMOND_ORE;
        var drop=tier==0?Items.COBBLESTONE:tier==1?Items.COAL:Items.DIAMOND;
        double sweep=ease(step(age,smash-27,27));
        // Tear a corkscrew of ore out of the terrain, then cut across it at full extension.
        if(age<smash)for(int i=0;i<43;i++) {
            double f=back(step(age,i%12,22));
            double a=sign*(age*.054+i*.48), r=12+(i%5)*.83;
            double u=pow(sweep,2+(i%6)*.37);
            double dx=mix(r*sin(a),sin(i*2.4)*1.72+sign*1.23,u);
            double dz=mix(3+r*cos(a),8.91+cos(i*2.4)*1.41,u);
            double h=mix(-9,f*(2.83+sin(a*.87)*5+i%5),f);
            Block vein = tier==2 ? switch(i%5) {
                case 0 -> Blocks.IRON_ORE;
                case 1 -> Blocks.GOLD_ORE;
                case 2 -> Blocks.LAPIS_ORE;
                case 3 -> Blocks.REDSTONE_ORE;
                default -> Blocks.DEEPSLATE_DIAMOND_ORE;
            } : (i%4==0 ? Blocks.DEEPSLATE : ore);
            chip(vein,dx,mix(h,1.32+i%6*.87,u),dz,
                .85+.46*sin(i*16),a*90+u*237);
        }
        if(age>31 && age<smash+16) {
            double u=step(age,31,smash-31);
            double swing=pow(u,3);
            double a=(1-swing)*2.34+1.56*step(age,smash,12);
            double px=x+sign*4.16*cos(a), py=y+3.38*sin(a);
            double size=back(step(age,31,13))*(1-step(age,smash+4,11));
            arm(x,y,d,px,py,7.61,1.37*size);
            item(Blueprint.JOBS.get(tier).result(),px,py,7.52,4.51*size,
                sign*(toDegrees(a)-55)+(sign<0?93:0));
            coil(x,y,d,4.13,1.51,(sign>0?a:PI-a),sign*2.3,FIRE,.057);
        }
        wave(age-smash,1.14*sign,3.4,8.71,tier==1?CYAN:FIRE,15);
        burst(age-smash,1.14*sign,3.4,8.71,tier==2?Blocks.RAW_GOLD_BLOCK:ore,56,7.5);
        // Coal from Act MINE cloud-smelts the mixed ores into ingots on contact.
        if(tier==2 && age>=smash-2 && age<smash+20) {
            double f=arc(step(age,smash-2,22));
            push(1.14*sign,3.4,8.4);
            yaw(age*28);
            scale(2.1*back(step(age,smash-2,7))*(0.55+0.45*f));
            var furnace=Blocks.BLAST_FURNACE.defaultBlockState()
                .setValue(net.minecraft.world.level.block.AbstractFurnaceBlock.LIT, true);
            block(furnace,0,0,0,1,1,1);
            pop();
            coil(1.14*sign,3.4,8.4,2.4*f,1.2,age*.35,TAU,FIRE,.045*f);
        }
        if(age>=smash)for(int i=0;i<(tier<2?16:55);i++) {
            double u=step(age,smash+i*.21,tier<2?15:30);
            if(u==0 || u==1)continue;
            double a=i*2.4+u*4.8, r=arc(u)*7;
            Item loot = tier<2 ? drop : switch(i%5) {
                case 0 -> Items.IRON_INGOT;
                case 1 -> Items.GOLD_INGOT;
                case 2 -> Items.LAPIS_LAZULI;
                case 3 -> Items.REDSTONE;
                default -> Items.DIAMOND;
            };
            item(loot,mix(1.14*sign,x,u)+cos(a)*r,mix(3.4,y,u)+sin(a)*r*.71,8+sin(a*2)*r*.72,.98*arc(u),i*21+u*317);
        }
    }
}
