package dev.justwin.client;

import dev.justwin.Act;
import dev.justwin.Cue;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;

final class Captions {
    private static final ItemStack TABLE=new ItemStack(Items.CRAFTING_TABLE);
    static String tr(String key,Object... args) { return I18n.get("justwin."+key,args); }

    static void paint(GuiGraphics g, Cue q, float t) {
        var font=Minecraft.getInstance().font;
        int w=g.guiWidth(), h=g.guiHeight();
        if(q.fast()) { reel(g,q,t,w,h); return; }
        if(q.act()==Act.CURTAIN && t>=229 && t<365) {
            receipt(g,q,t,w,h);
            return;
        }
        int total=Act.OFF.ordinal(), index=q.act().ordinal();
        int top=(w<460 && index>=Act.FLIGHT.ordinal())?26:8;
        String id=q.act().name().toLowerCase(Locale.ROOT);
        String label=(index<9?"0":"")+(index+1)+"  "+tr("act."+id);
        int length=Math.max(107,font.width(label)+36);
        int x=8;
        g.fill(x,top,x+length,top+24,0xea191623);
        g.fill(x,top,x+2,top+24,0xffffb943);
        g.renderItem(TABLE,x+5,top+3);
        g.drawString(font,label,x+25,top+5,0xfffff5d6,false);
        for(int i=0;i<total;i++) {
            int begin=x+25+i*(length-30)/total, end=x+25+(i+1)*(length-30)/total-1;
            g.fill(begin,top+18,end,top+20,i<index?0xffdda147:i==index?0xffffdf81:0xff645966);
        }
        int base=h-63;
        if(!quiet(q.act(),t)) {
            String text=tr("line."+id+"."+beat(q.act(),t));
            if(q.act()==Act.ROOM && !q.realRoom() && t<94)text=tr("mobile");
            if(q.act()==Act.BEDS && q.beds()>0)text=tr("damage",q.beds(),q.health());
            var poses=g.pose();
            poses.pushPose();
            poses.translate(w/2f,base,0);
            float fit=Math.min(1,(w-36f)/Math.max(1,font.width(text)));
            poses.scale(fit,fit,1);
            int half=font.width(text)/2;
            g.fill(-half-9,-5,half+9,13,0xe2171421);
            g.fill(-half-9,-5,-half-7,13,0xffffc343);
            g.drawString(font,text,-half,0,0xfffff4d8,false);
            poses.popPose();
            if(q.act()==Act.CALL && t<64)
                g.drawCenteredString(font,tr("help"),w/2,base-19,0xffffdf83);
        }
        if(q.act()==Act.ENCHANT && t>28 && t<123) {
            String level=t<53?"30":t<66?"64":t<80?"128":t<92?"999":tr("overload");
            int hue=t<92?0xffadff68:0xffff6558;
            label=tr("levels",level);
            int y=(int)(h*.14);
            g.fill(w/2-10-font.width(label)/2,y-4,w/2+10+font.width(label)/2,y+14,0xdd160e26);
            g.drawCenteredString(font,label,w/2,y+1,hue);
        }
        if(q.act()==Act.CURTAIN && t>=68 && t<145) {
            float f=(float)Props.back(Props.step(t,68,11));
            centered(g,tr("title"),w/2,(int)(h*.21),Math.min(2.05f,w/159f)*f,0xffffedb2);
        }
    }

    private static boolean quiet(Act act,float t) {
        return act==Act.PILLAR && t>=106 && t<189 || act==Act.NETHER && t>=326 && t<354
            || act==Act.SERVICE && t>=107 && t<147 || act==Act.CURTAIN && t>=206 && t<410;
    }

    private static void centered(GuiGraphics g,String text,int cx,int y,float scale,int color) {
        if(scale<=.01)return;
        var pose=g.pose();
        pose.pushPose();
        pose.translate(cx,y,0);
        pose.scale(scale,scale,1);
        g.drawCenteredString(Minecraft.getInstance().font,text,0,0,color);
        pose.popPose();
    }

    private static void receipt(GuiGraphics g,Cue q,float t,int w,int h) {
        var font=Minecraft.getInstance().font;
        float reveal=(float)(Props.back(Props.step(t,229,11))*(1-Props.ease(Props.step(t,352,13))));
        if(reveal<=.01)return;
        var p=g.pose();
        p.pushPose();
        p.translate(w/2f,h*.46f,0);
        float scale=Math.min(1.52f,Math.min((w-26f)/232f,(h-65f)/151f))*reveal;
        p.scale(scale,scale,1);
        g.fill(-110,-70,114,74,0x65000000);
        g.fill(-112,-72,112,72,0xf316141e);
        g.fill(-112,-72,112,-69,0xffffbd39);
        g.fill(-112,-69,112,-46,0xff302736);
        g.renderItem(TABLE,-105,-66);
        g.drawString(font,tr("bill.title"),-83,-62,0xffffdb8c,false);
        g.drawString(font,"JUST WIN",100-font.width("JUST WIN"),-62,0xffcfb996,false);
        int seconds=Math.max(0,(q.elapsed()-q.tick())/20);
        String[] values={String.format(Locale.ROOT,"%02d:%02d",seconds/60,seconds%60),
            Integer.toString(q.beds()),"1","~ "+q.distance()+" m","0 m"};
        for(int i=0;i<5;i++) {
            if(t<238+i*6)continue;
            int y=-39+14*i;
            g.drawString(font,tr("bill.row"+i),-99,y,0xffebdfd1,false);
            g.drawString(font,values[i],99-font.width(values[i]),y,i==4?0xff5bf29f:0xff8bf4e5,false);
        }
        g.fill(-99,31,99,32,0xff786450);
        if(t>=270)g.drawCenteredString(font,tr("bill.you"),0,38,0xffbba690);
        if(t>=285) {
            String punch=tr("bill.letters");
            centered(g,punch,0,51,Math.min(1.46f,194f/Math.max(1,font.width(punch)))*(float)Props.back(Props.step(t,285,6)),0xffffcd51);
        }
        p.popPose();
    }

    private static void reel(GuiGraphics g,Cue q,float t,int w,int h) {
        int crop=Math.min(w,Math.round(h*9/16f)), x=(w-crop)/2;
        if(q.vertical()) {
            g.fill(0,0,x,h,0xff050409);
            g.fill(x+crop,0,w,h,0xff050409);
        }
        int top=Math.max(22,h/10);
        int i=t<45?0:t<105?1:t<170?2:t<245?3:t<305?4:t<370?5:t<430?6:t<480?7:t<550?8:9;
        String text=tr("cut."+i);
        var font=Minecraft.getInstance().font;
        float scale=Math.min(1.42f,(crop-20f)/Math.max(1,font.width(text)));
        int pad=(int)(font.width(text)*scale*.5)+6;
        g.fill(w/2-pad,top-3,w/2+pad,top+(int)(scale*10)+3,0xc9141019);
        centered(g,text,w/2,top,scale,0xffffd268);
        g.fill(x+8,top-7,x+crop-8,top-6,0x99524957);
        g.fill(x+8,top-7,x+8+(int)((crop-16)*Math.clamp(t/600f,0f,1f)),top-6,0xffffb745);
        if(i==9) {
            String score=tr("cut.score",q.beds());
            centered(g,score,w/2,top+(int)(scale*10)+8,Math.min(1.2f,(crop-20f)/Math.max(1,font.width(score))),0xffffffff);
        }
    }

    private static int beat(Act act,float t) {
        return switch(act) {
            case TREE -> t<65?0:t<136?1:t<203?2:3;
            case MINE -> t<80?0:1;
            case VILLAGE -> t<67?0:t<124?1:2;
            case SEAM -> t<68?0:t<123?1:2;
            case SERVICE -> t<57?0:t<142?1:2;
            case BARRAGE -> t<70?0:1;
            case PILLAR -> t<51?0:t<190?1:2;
            case DEEP -> t<95?0:t<180?1:2;
            case SUIT -> t<90?0:t<187?1:2;
            case ENCHANT -> t<76?0:t<143?1:2;
            case GATE -> t<70?0:t<146?1:2;
            case NETHER -> t<84?0:t<147?1:t<217?2:t<291?3:t<356?4:5;
            case WOOL -> t<67?0:t<137?1:2;
            case EYES -> t<63?0:1;
            case ROOM -> t<94?0:1;
            case FLIGHT -> t<94?0:1;
            case END -> t<69?0:1;
            case BEDS -> 0;
            case CURTAIN -> t<70?0:t<145?1:t<310?2:t<480?3:4;
            default -> 0;
        };
    }
}
