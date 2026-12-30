package dev.justwin.client;

import dev.justwin.Blueprint;
import dev.justwin.Cue;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Rotations;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;

import static java.lang.Math.*;

abstract class Ritual extends Expedition {
    private static final EnchantingTableBlockEntity ALTAR =
        new EnchantingTableBlockEntity(BlockPos.ZERO,Blocks.ENCHANTING_TABLE.defaultBlockState());

    static void clearAltar() { ALTAR.setLevel(null); }

    Ritual(WorldRenderContext ctx, Cue q, float t) { super(ctx,q,t); }

    void enchant() {
        if(t>36 && t<93)shout(Captions.tr("speech.enchant"),-4.47,4.23,7.35,1.21);
        double appear=back(go(18,20)), power=ease(go(41,72)), crack=go(115,16), vanish=ease(go(169,37));
        double x=-4.9*ease(go(0,32))*(1-vanish);
        double y=.55+2.52*power-2.62*vanish;
        double altarY=.17+1.19*power-3*vanish;
        bench(x,y,7.5,1.53,-14+13*power,.55*arc(crack),1);

        // Clamp obsidian, diamonds and the book in the moving jaws of the workbench.
        if(t<29) {
            for(int i=0;i<7;i++) {
                double u=go(i*2,15), a=i*2.4+u*2;
                fling(i<4?Items.OBSIDIAN:i<6?Items.DIAMOND:Items.BOOK,u,13*cos(a),7*sin(a),12,
                    0,.68,8,2.5,1.85,550);
            }
        }
        if(t<155) {
            for(int side=-1;side<=1;side+=2) {
                double h=altarY+.28+.51*side;
                arm(x,y,7.5,-1.11,h,8+.64*side,.77);
                if(t>37)bolt(-1.11,h,8+.64*side,0,3.9,8,.025+power*.024,CYAN,side);
            }
        }
        if(t>18 && t<141) {
            double slap=t>=83 && t<104 ? abs(sin((t-83)*.49)):0;
            altar(altarY-.27*slap,appear*(1-ease(go(116,25))));
            if(t>=83 && t<116) {
                double swing=pow(go(103,12),3);
                arm(x,y,7.5,-1.06,3.36-.79*slap,7.82,.98);
                arm(x,y,7.5,-3.13+3.13*swing,6.61-4.22*swing,8,1.22);
                chip(Blocks.ANVIL,-3.13+3.13*swing,6.61-4.22*swing,8,2.15,28*(1-swing));
                if(t<104)shout(Captions.tr("speech.reboot"),x,4.86,7.52,1.37);
            }
        }
        burst(t-115,0,2,8,Blocks.OBSIDIAN,33,4.9);
        burst(t-119,0,2,8,Blocks.BOOKSHELF,21,3.6);
        wave(t-27,0,.61,8,MAGIC,8);
        // Three inclined orbits, two moving in opposite directions and a third one edge-on.
        for(int ring=0;ring<3;ring++) {
            int dir=ring==1?-1:1;
            double radius=(8.2+ring*2.9-2.1*power)*(1-vanish);
            double phase=dir*(t*.024+pow(power,3)*3.5+3*vanish);
            double tilt=.28+ring*.44;
            for(int i=0;i<16;i++) {
                double a=phase+i*TAU/16;
                double u=back(go(8+ring*11+i*.8,30));
                double dx=cos(a)*radius, dz=8.9+sin(a)*radius*cos(tilt), dy=3.53+sin(a)*radius*sin(tilt);
                dy+=15*(u-1);
                push(dx,dy,dz);
                yaw(toDegrees(-a)+90);
                roll(22*sin(a));
                // Keep the centre of the first-person sight line open on the near pass.
                double size=u*(1-vanish)*ease(step(max(abs(dx),dz),2.8,3.7));
                cube(i%4==0 ? Blocks.CHISELED_BOOKSHELF:Blocks.BOOKSHELF,0,0,0,1.28*size);
                box(Blocks.GOLD_BLOCK,0,-.66*size,0,1.32*size,.076*size,1.32*size);
                pop();
                if(t>54 && t<116 && (i+ring)%5==0)
                    bolt(dx,dy,dz,0,3.95,8,.013+.023*power,MAGIC,i+ring);
            }
            if(t>50)coil(0,3.53,8.9,radius,tilt,phase,dir*6.08,MAGIC,.018*(1-vanish));
        }
        for(int i=0;i<15;i++) {
            double a=t*.086+i*TAU/15;
            double r=(6-5*power)*back(go(29+i*1.7,21));
            if(t>29 && t<115) item(Items.LAPIS_LAZULI,r*cos(a),2.45+sin(a*2)*r*.53,8+r*sin(a),
                .91*arc(go(29,86)),t*6);
        }
        if(t<120) {
            for(int i=0;i<5;i++) {
                double a=TAU*i/5+t*.061;
                double r=8.61-5.13*ease(go(0,58));
                double collapse=1-ease(go(104,12));
                item(Blueprint.JOBS.get(3+i).result(),cos(a)*r*collapse,4.39+sin(a)*r*.67*collapse,
                    8.5+cos(a*2)*2.11*collapse,2.32*collapse,sin(a)*19);
            }
        }
        if(t>99 && t<137) {
            for(int i=0;i<5;i++)bolt(5*cos(i*2.4),21,9+4*sin(i*2.4),0,4,8,.083*arc(go(99,38)),i%2==0?CYAN:MAGIC,i);
        }
        wave(t-115,0,4,8,MAGIC,18);
        wave(t-120,0,4,8,CYAN,12);
        if(t>=115) {
            suit(back(go(115,17)));
            for(int i=0;i<5;i++) {
                double f=go(141+i*10,15);
                if(f>0 && f<1) {
                    double a=f*TAU+i*1.67;
                    var stack=enchanted(Blueprint.JOBS.get(3+i).result());
                    push(cos(a)*3.34*arc(f),mix(5.83-i*.71,1.13,f)+sin(a)*1.56*arc(f),8.1-7.96*f);
                    scale(1.84*(1-f*.78));
                    roll(360*f);
                    mc.getItemRenderer().renderStatic(stack,net.minecraft.world.item.ItemDisplayContext.FIXED,LIT,
                        net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,m,buffers,mc.level,0);
                    pop();
                }
                wave(t-156-i*10,0,1.16,1.57,CYAN,3.22);
            }
        }
    }

    private void altar(double y,double size) {
        if(size<.01)return;
        if(ALTAR.getLevel()!=mc.level)ALTAR.setLevel(mc.level);
        push(0,y,8);
        yaw(-27);
        scale(2.36*size);
        cube(Blocks.ENCHANTING_TABLE,0,0,0,1);
        m.translate(-.5,-.5,-.5);
        ALTAR.time=(int)t;
        ALTAR.open=ALTAR.oOpen=1;
        ALTAR.flip=ALTAR.oFlip=(float)t*.23f;
        ALTAR.rot=ALTAR.oRot=(float)(t*.078);
        var renderer=mc.getBlockEntityRenderDispatcher().getRenderer(ALTAR);
        if(renderer!=null) renderer.render(ALTAR,(float)(t%1),m,buffers,LIT,0);
        pop();
    }

    private void suit(double size) {
        var stand=actor(EntityType.ARMOR_STAND);
        stand.setInvisible(true);
        stand.setNoBasePlate(true);
        stand.setShowArms(true);
        stand.setRightArmPose(new Rotations(-72,13,26));
        stand.setLeftArmPose(new Rotations(-33,-14,-44));
        for(int i=0;i<5;i++) {
            var material=Blueprint.JOBS.get(3+i).result();
            var slot=stand.getEquipmentSlotForItem(material.getDefaultInstance());
            boolean wanted=t<141+i*10;
            if(wanted==stand.getItemBySlot(slot).isEmpty())
                stand.setItemSlot(slot,wanted?enchanted(material):ItemStack.EMPTY);
        }
        mob(EntityType.ARMOR_STAND,0,2.86,8,1.89*size,360*ease(go(115,28)),0);
    }
}
