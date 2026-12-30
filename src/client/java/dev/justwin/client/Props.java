package dev.justwin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.justwin.Cue;
import dev.justwin.Act;
import dev.justwin.Enchanting;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.state.BlockState;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.BlazeModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import static java.lang.Math.*;

/** Coordinates in the director's frame: right, up, depth. One unit is one block. */
abstract class Props {
    private static final Map<Item,ItemStack> STACKS = new HashMap<>();
    private static final Map<Item,ItemStack> ENCHANTED = new HashMap<>();
    private static final Map<EntityType<?>,LivingEntity> CAST = new HashMap<>();
    private static BlazeModel<Blaze> BLAZE_MODEL;
    private static ItemStack FIRE_RESIST_POTION;
    static final int LIT = LightTexture.FULL_BRIGHT;
    final Minecraft mc = Minecraft.getInstance();
    final WorldRenderContext ctx;
    final PoseStack m;
    final MultiBufferSource buffers;
    final Cue q;
    final double t;

    Props(WorldRenderContext ctx, Cue cue, double time) {
        this.ctx = ctx;
        this.q = cue;
        this.t = time;
        this.m = ctx.matrixStack();
        this.buffers = ctx.consumers();
    }

    static void clear() {
        CAST.clear();
        STACKS.clear();
        ENCHANTED.clear();
        BLAZE_MODEL = null;
        FIRE_RESIST_POTION = null;
        Ritual.clearAltar();
        ForemanRig.reset();
    }

    BlazeModel<Blaze> blazeModel() {
        if (BLAZE_MODEL == null) {
            BLAZE_MODEL = new BlazeModel<>(mc.getEntityModels().bakeLayer(ModelLayers.BLAZE));
        }
        return BLAZE_MODEL;
    }

    ItemStack enchanted(Item item) {
        return ENCHANTED.computeIfAbsent(item, it -> Enchanting.finish(it, mc.level.registryAccess()));
    }

    ItemStack fireResistPotion() {
        if (FIRE_RESIST_POTION == null) {
            FIRE_RESIST_POTION = PotionContents.createItemStack(Items.SPLASH_POTION, Potions.FIRE_RESISTANCE);
        }
        return FIRE_RESIST_POTION;
    }

    void open() {
        Vec3 p = q.anchor().subtract(ctx.camera().getPosition());
        m.pushPose();
        m.translate(p.x, p.y, p.z);
        yaw(180 - q.yaw());
    }

    void push(double x, double y, double depth) {
        m.pushPose();
        m.translate(x, y, -depth);
    }
    void pop() { m.popPose(); }
    void scale(double a) { scale(a,a,a); }
    void scale(double x, double y, double z) { m.scale((float)x, (float)y, (float)z); }
    void roll(double a) { m.mulPose(Axis.ZP.rotationDegrees((float)a)); }
    void yaw(double a) { m.mulPose(Axis.YP.rotationDegrees((float)a)); }
    void pitch(double a) { m.mulPose(Axis.XP.rotationDegrees((float)a)); }

    static double step(double age, double start, double duration) {
        return clamp((age-start) / duration, 0, 1);
    }
    static double ease(double u) { return u*u*(3 - 2*u); }
    static double arc(double u) { return 4*u*(1-u); }
    static double back(double u) { return 1 + (u-1)*(u-1)*(2.7*u-1.7); }
    static double mix(double a, double b, double u) { return a+(b-a)*u; }
    double go(double start, double duration) { return step(t, start, duration); }

    void block(BlockState state, double x, double y, double d, double w, double h, double l) {
        if (min(min(w,h),l) < .001) return;
        push(x,y,d);
        scale(w,h,l);
        m.translate(-.5,-.5,-.5);
        mc.getBlockRenderer().renderSingleBlock(state, m, buffers, LIT, OverlayTexture.NO_OVERLAY);
        pop();
    }

    void box(Block b, double x, double y, double d, double w, double h, double l) {
        block(b.defaultBlockState(), x, y, d, w, h, l);
    }

    void cube(Block b, double x, double y, double d, double size) {
        box(b,x,y,d,size,size,size);
    }

    void chip(Block b, double x, double y, double d, double size, double angle) {
        push(x,y,d);
        roll(angle);
        yaw(angle * .6);
        cube(b,0,0,0,size);
        pop();
    }

    void item(Item it, double x, double y, double d, double size, double angle) {
        if (size < .002) return;
        push(x,y,d);
        roll(angle);
        if (it instanceof net.minecraft.world.item.BedItem) {
            // FIXED presents the flat oak underside. Tilt the covers towards the audience.
            roll(67);
            yaw(144);
            pitch(15);
        }
        scale(size);
        mc.getItemRenderer().renderStatic(STACKS.computeIfAbsent(it, ItemStack::new),
            ItemDisplayContext.FIXED, LIT, OverlayTexture.NO_OVERLAY, m, buffers, mc.level, 0);
        pop();
    }

    void fling(Item it, double u, double x, double y, double z, double tx, double ty, double tz,
               double height, double size, double spin) {
        if(u>.03 && u<.99 && (it==Items.BREAD || it==Items.GOLD_INGOT || it==Items.ENDER_EYE || it instanceof net.minecraft.world.item.BedItem)) {
            double v=max(0,u-.14);
            ray(mix(x,tx,v),mix(y,ty,v)+height*arc(v),mix(z,tz,v),
                mix(x,tx,u),mix(y,ty,u)+height*arc(u),mix(z,tz,u),.026,it==Items.ENDER_EYE?CYAN:FIRE,147);
        }
        item(it, mix(x,tx,u),mix(y,ty,u)+height*arc(u),mix(z,tz,u),size,spin*(1-u));
    }

    @SuppressWarnings("unchecked")
    <T extends LivingEntity> T actor(EntityType<T> type) {
        LivingEntity actor = CAST.get(type);
        if (actor == null || actor.level() != mc.level) {
            actor = type.create(mc.level);
            CAST.put(type, actor);
        }
        return (T)actor;
    }

    void mob(EntityType<? extends LivingEntity> type, double x, double y, double d, double size,
             double turn, double tilt) {
        if (size < .01) return;
        var e = actor(type);
        e.tickCount = (int)t + 10;
        e.yBodyRot = e.yBodyRotO = 0;
        e.yHeadRot = e.yHeadRotO = type==EntityType.PIGLIN?0:(float)(sin(t*.14)*18);
        if(type==EntityType.VILLAGER && t>46) e.yHeadRot=e.yHeadRotO=(float)(sin(t*1.06)*46);
        if(type==EntityType.CHICKEN) {
            var chicken=actor(EntityType.CHICKEN);
            chicken.flap=chicken.oFlap=(float)t*.91f;
            chicken.flapSpeed=chicken.oFlapSpeed=1;
        }
        if(type==EntityType.SKELETON) {
            var archer=actor(EntityType.SKELETON);
            if(archer.getMainHandItem().isEmpty())
                archer.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,new ItemStack(Items.BOW));
            archer.setAggressive(true);
        }
        e.setXRot(type==EntityType.SKELETON?-38:(float)(sin(t*.23)*9));
        e.xRotO = e.getXRot();
        push(x,y,d);
        scale(size);
        yaw(turn);
        roll(tilt);
        mc.getEntityRenderDispatcher().getRenderer(e).render(e, 0, (float)(t%1), m, buffers, LIT);
        pop();
    }

    void burst(double age, double x, double y, double d, Block material, int n, double radius) {
        double u = age/22;
        if (u <= 0 || u >= 1) return;
        for (int i=0; i<n; i++) {
            double a = i*2.4, r = radius * (1-pow(1-u,3))*(.55+.45*abs(sin(i*7)));
            chip(material,x+cos(a)*r,y+sin(a)*r+u*(1-2*u),d+.4*cos(i*5)*r,.17*(1-u),i*43+u*410);
        }
    }

    void star(double x, double y, double d, double s) {
        if (s <= .01) return;
        box(Blocks.OCHRE_FROGLIGHT,x,y,d,s,.16*s,.14*s);
        box(Blocks.OCHRE_FROGLIGHT,x,y,d,.16*s,1.35*s,.17*s);
    }

    static final int CYAN=0x50f4ff, FIRE=0xff902c, MAGIC=0xc471ff;
    static final double TAU = PI * 2;

    /** A pair of crossed strips keeps a bolt legible as it sweeps past the camera. */
    void ray(double x, double y, double d, double tx, double ty, double td, double r, int rgb, int alpha) {
        if (r<.001 || alpha<1) return;
        var v=buffers.getBuffer(net.minecraft.client.renderer.RenderType.lightning());
        var pose=m.last().pose();
        int color = (min(255,alpha)<<24) | rgb;
        float w=(float)r;
        float a=(float)x,b=(float)y,c=(float)-d,l=(float)tx,h=(float)ty,z=(float)-td;
        v.addVertex(pose,a-w,b,c).setColor(color);
        v.addVertex(pose,l-w,h,z).setColor(color);
        v.addVertex(pose,l+w,h,z).setColor(color);
        v.addVertex(pose,a+w,b,c).setColor(color);
        v.addVertex(pose,a,b-w,c).setColor(color);
        v.addVertex(pose,l,h-w,z).setColor(color);
        v.addVertex(pose,l,h+w,z).setColor(color);
        v.addVertex(pose,a,b+w,c).setColor(color);
    }

    void coil(double x,double y,double d,double r,double tilt,double phase,double span,int rgb,double width) {
        int n=max(4,(int)(abs(span)*11));
        for (int i=0;i<n;i++) {
            double a=phase+span*i/n, b=phase+span*(i+1)/n;
            double u=sin(a)*r,v=sin(b)*r;
            double w=width*(.14+.86*(i+1)/n);
            ray(x+r*cos(a),y+u*sin(tilt),d+u*cos(tilt),x+r*cos(b),y+v*sin(tilt),d+v*cos(tilt),w*3,rgb,43);
            ray(x+r*cos(a),y+u*sin(tilt),d+u*cos(tilt),x+r*cos(b),y+v*sin(tilt),d+v*cos(tilt),w,rgb,236);
        }
    }

    void wave(double age,double x,double y,double d,int color,double radius) {
        double u=age/20;
        if(u<0||u>=1)return;
        double r=radius*(1-pow(1-u,3));
        coil(x,y,d,r,.16,t*.12,TAU,color,.094*(1-u));
        coil(x,y,d,r*.78,1.47,-t*.16,TAU,color,.052*(1-u));
        for(int i=0;i<19;i++) {
            double a=i*2.4, k=.85+sin(i*35)*.27, dx=r*k*sin(a), dy=r*k*cos(a), dz=r*sin(i*43)*.48;
            ray(x+dx*.76,y+dy*.76,d+dz*.76,x+dx,y+dy,d+dz,.044*(1-u),color,198);
        }
    }

    void bolt(double x,double y,double d,double tx,double ty,double td,double width,int color,int seed) {
        double px=x, py=y, pd=d;
        for(int i=1;i<=10;i++) {
            double u=i*.1, a=(int)(t*.46)*56+i*17.1+seed*33;
            double b=mix(x,tx,u)+sin(a*1.6)*.32*arc(u), h=mix(y,ty,u)+sin(a*5)*.48*arc(u);
            double f=mix(d,td,u)+cos(a)*.29*arc(u);
            ray(px,py,pd,b,h,f,width*3,color,62);
            ray(px,py,pd,b,h,f,width,color,255);
            px=b; py=h; pd=f;
        }
    }

    // A piston ram and articulated metal jaws. All three coordinates point to the actual payload.
    void arm(double x,double y,double d,double tx,double ty,double td,double size) {
        double dx=tx-x, dy=ty-y, dz=td-d;
        double len=sqrt(dx*dx+dy*dy+dz*dz);
        if(len<.12 || size<.01)return;
        push(x,y,d);
        yaw(toDegrees(atan2(-dx,dz)));
        pitch(toDegrees(asin(dy/len)));
        box(Blocks.DEEPSLATE_TILES,0,0,len*.25,.28*size,.28*size,len*.5);
        box(Blocks.IRON_BLOCK,0,0,len*.68,.16*size,.16*size,len*.62);
        for(int j=0;j<=3;j++) box(j==3 ? Blocks.GOLD_BLOCK : Blocks.CUT_COPPER,0,0,len*j/6,
            .37*size,.37*size,.095*size);
        push(0,0,len);
        scale(size);
        cube(Blocks.POLISHED_BLACKSTONE,0,0,0,.38);
        for(int i=-1;i<=1;i+=2) {
            box(Blocks.IRON_BLOCK,i*.25,0,.09,.12,.23,.51);
            box(Blocks.GOLD_BLOCK,i*.21,0,.33,.2,.2,.12);
        }
        pop();
        pop();
    }

    void shout(String line,double x,double y,double d,double size) {
        if(mc.options.hideGui || size<.06)return;
        var text=" "+line+" ";
        size=Math.min(size,1.12*max(2.0,d)*16/Math.max(1,mc.font.width(text)));
        push(x,y,d);
        // Undo stage yaw and face the active camera so bubbles stay crisp in F5 and free-look.
        yaw(-(180 - q.yaw()));
        m.mulPose(ctx.camera().rotation());
        scale(0.024*size, -0.024*size, 0.024*size);
        mc.font.drawInBatch(text,-mc.font.width(text)*.5f,-4,0xffffecab,false,m.last().pose(),
            buffers,Font.DisplayMode.SEE_THROUGH,0xaa191523,LIT);
        mc.font.drawInBatch(text,-mc.font.width(text)*.5f,-4,0xffffecab,false,m.last().pose(),
            buffers,Font.DisplayMode.NORMAL,0,LIT);
        pop();
    }

    enum Mood { DUTY, GLARE, SHOCK, SOFT, PROUD, PANIC, TIRED, BLANK }

    Mood expression() {
        return switch(q.act()) {
            case CALL -> t<33?Mood.BLANK:t<54?Mood.SOFT:Mood.GLARE;
            case TREE -> t<37?Mood.GLARE:t>202?Mood.PROUD:Mood.DUTY;
            case VILLAGE -> t<58?Mood.SOFT:t<138?Mood.GLARE:Mood.PROUD;
            case PILLAR -> t<107?Mood.GLARE:t<132?Mood.SHOCK:t<180?Mood.SOFT:t<204?Mood.GLARE:Mood.BLANK;
            case SEAM -> t<63?Mood.PROUD:t<119?Mood.PANIC:Mood.SHOCK;
            case ENCHANT -> t<77?Mood.DUTY:t<100?Mood.PANIC:t<118?Mood.GLARE:t<143?Mood.SHOCK:Mood.PROUD;
            case NETHER -> t<72?Mood.PROUD:t<116?Mood.GLARE:t>314&&t<353?Mood.BLANK:Mood.DUTY;
            case WOOL -> t>75&&t<152?Mood.PANIC:Mood.TIRED;
            case ROOM, FLIGHT -> Mood.PANIC;
            case SERVICE -> t<127?Mood.SOFT:t<142?Mood.BLANK:t<159?Mood.SHOCK:Mood.GLARE;
            case BEDS -> t<15?Mood.GLARE:Mood.PANIC;
            case CURTAIN -> t<202?Mood.TIRED:t<432?Mood.BLANK:Mood.PROUD;
            case REEL -> t<36?Mood.GLARE:t>=128&&t<155?Mood.SOFT:t>=550&&t<582?Mood.TIRED:t>=582?Mood.PROUD:Mood.DUTY;
            default -> Mood.DUTY;
        };
    }

    boolean flower() {
        if(q.fast())return t>=145;
        if(q.act()==Act.CURTAIN && t>=210)return t>=450;
        return q.act()==Act.PILLAR?t>=173:q.act().ordinal()>Act.PILLAR.ordinal();
    }

    double wear() {
        if(q.fast())return t<225?0:t<480?.48:t<582?1:0;
        if(q.act()==Act.CURTAIN)return t<432?1:0;
        if(q.act()==Act.BEDS)return min(1,.65+q.beds()*.087);
        if(q.act().ordinal()>=Act.NETHER.ordinal())return .57;
        if(q.act().ordinal()>Act.MINE.ordinal())return .24;
        return 0;
    }

    void helmet(boolean poppy,double wear) {
        box(Blocks.YELLOW_CONCRETE,0,.538,-.025,1.14,.084,1.17);
        box(Blocks.YELLOW_TERRACOTTA,0,.65,0,.86,.18,.82);
        box(Blocks.YELLOW_CONCRETE,0,.728,0,.15,.123,.884);
        box(Blocks.CUT_COPPER,0,.65,-.427,.218,.174,.087);
        box(wear>.65 && sin(t*1.21)<-.24 ? Blocks.GRAY_CONCRETE:Blocks.SEA_LANTERN,0,.654,-.481,.16,.132,.047);
        if(wear>.45) {
            box(Blocks.POLISHED_BLACKSTONE,.33,.644,-.421,.156,.127,.043);
            box(Blocks.GRAY_TERRACOTTA,.411,.598,-.484,.074,.055,.18);
        }
        if(poppy) {
            push(-.31,.806,-.54);
            roll(14+5*sin(t*.26));
            item(Items.POPPY,0,0,0,.55,0);
            pop();
        }
    }

    /** Hat, eyebrows and feet have different follow-through times after a hit, smoothed via ForemanRig. */
    void bench(double x,double y,double d,double size,double lean,double pump,double power) {
        if(size<.01)return;
        Mood mood=expression();
        boolean winkRight = (q.act()==Act.CURTAIN && t>453 && t<470) || (q.fast() && t>582 && t<596);
        ForemanRig rig = ForemanRig.sample(x, y, d, size, lean, pump, power, mood, t, winkRight);
        double dirt=wear(), tremor=mood==Mood.TIRED?.024*sin(t*2):0;
        double since=switch(q.act()) {
            case PILLAR -> t<160?(t<61?-1:t<113?(t-61)%18:-1):t-195;
            case MINE -> t%80-61;
            case ENCHANT -> t-115;
            case BEDS -> t-30;
            case SERVICE -> t-141;
            case REEL -> t<492?t-20:(t-492)%4;
            default -> -1;
        };
        double inertia=since>=0?sin(since*.89)*exp(-since*.18):0;
        push(rig.x+tremor,rig.y,rig.d);
        roll(rig.lean+5*inertia);
        yaw(rig.headYaw);
        pitch(rig.bodyPitch);
        scale(rig.size*(1+rig.pump*.15),rig.size*(1-rig.pump*.26),rig.size);
        cube(Blocks.CRAFTING_TABLE,0,0,0,1);
        if(dirt>.1) {
            for(int i=0;i<ceil(8*dirt);i++) {
                double dx=(i%2==0?1:-1)*(.28+.057*(i%4));
                box(i<2?Blocks.BROWN_TERRACOTTA:Blocks.BLACKSTONE,dx,-.44+.063*i,-.509,.082,.079,.028);
            }
        }
        double drop=q.act()==Act.CALL?1-ease(go(32,21)):q.fast()?1-ease(go(6,14)):0;
        double slip=q.act()==Act.SEAM?arc(go(93,22)):q.act()==Act.SERVICE?arc(go(141,24)):0;
        push(.09*inertia+.53*slip+rig.hatX,.245*abs(inertia)+drop*2.8+.69*slip+rig.hatY,.012-1.21*slip);
        roll(-rig.lean*.21-11*dirt+inertia*23+drop*398-54*slip+rig.hatRoll);
        helmet(flower(),dirt);
        pop();
        box(Blocks.BLACK_CONCRETE,0,.095,-.52,.94,.35,.05);
        if(dirt>.55 && (q.variant()&8)!=0) {
            push(.425,-.28,-.545);
            roll(31);
            box(Blocks.WHITE_TERRACOTTA,0,0,0,.24,.088,.03);
            cube(Blocks.RED_TERRACOTTA,0,0,-.021,.06);
            pop();
        }
        double blink=t%69<2.15?.16:1;
        for(int side=-1;side<=1;side+=2) {
            double eye = side==-1 ? rig.eyeL : rig.eyeR;
            box(Blocks.WHITE_CONCRETE,.218*side,.10,-.56,rig.eyeWidth,eye*blink,.04);
            if(mood==Mood.PANIC||mood==Mood.SHOCK)
                box(Blocks.BLACK_CONCRETE,side*.216+.017*sin(t*.61),.095,-.59,.05,.092,.029);
            push(.222*side,.263+inertia*.062+(mood==Mood.SHOCK?.072:0),-.58);
            roll(rig.browAngle*side);
            box(Blocks.ORANGE_CONCRETE,0,0,0,.255,.064,.038);
            pop();
            double a=sin(t*.26)*side;
            push(side*.5,.018,0);
            double waveAnim=switch(mood) {
                case PROUD -> a*19;
                case PANIC -> 46*sin(t*1.05+side);
                case SHOCK, BLANK, TIRED -> 0;
                default -> a*11;
            };
            roll(side*(rig.armLift+waveAnim-19*inertia));
            box(Blocks.DEEPSLATE_TILES,side*.19,0,0,.43,.127,.132);
            for(int i=0;i<3;i++)box(Blocks.IRON_BLOCK,side*(.09+.104*i),0,0,.057,.18,.18);
            cube(Blocks.YELLOW_CONCRETE,side*.458,.015,0,.274);
            cube(Blocks.ORANGE_CONCRETE,side*.39,.123,-.095,.126);
            pop();
            push(side*.271,-.49,0);
            pitch(18*a-rig.lean*.27+25*inertia);
            box(Blocks.STONE,0,-.081,0,.127,.205,.148);
            box(Blocks.POLISHED_BLACKSTONE,0,-.195,-.059,.317,.161,.474);
            double flame=rig.power*(.31+.115*sin(t*1.58+side))*(dirt>.7 && side==1 && t%7<4?.05:1);
            box(Blocks.SHROOMLIGHT,0,-.267-.5*flame,0,.139,flame,.138);
            box(Blocks.OCHRE_FROGLIGHT,0,-.256-.29*flame,-.02,.074,.63*flame,.143);
            pop();
        }
        box(Blocks.BLACK_CONCRETE,0,-.209,-.523,rig.mouthWidth,rig.mouthHeight,.045);
        if(rig.mouthHeight>.084)box(Blocks.PINK_CONCRETE,0,-.206-rig.mouthHeight*.26,-.554,.134,.05,.023);
        if(mood==Mood.PROUD || mood==Mood.SOFT)for(int i=-1;i<=1;i+=2)
            cube(Blocks.BLACK_CONCRETE,i*.147,-.148,-.525,.067);
        pop();
        if(rig.power>.22 && mood!=Mood.BLANK) {
            coil(rig.x,rig.y-.68*rig.size,rig.d,1.05*rig.size,.22,-t*.14,PI*1.72,FIRE,.022*rig.size);
            coil(rig.x,rig.y-.74*rig.size,rig.d,.92*rig.size,-.22,t*.15,PI*1.58,CYAN,.014*rig.size);
        }
    }

    // Analytic bounce keeps the landing legible at both 20 TPS and high frame rates.
    static double bounce(double u) {
        if(u<.42)return 1-pow(u/.42,2);
        if(u<.73)return .32*arc((u-.42)/.31);
        if(u<.91)return .104*arc((u-.73)/.18);
        return .033*arc((u-.91)/.09);
    }

    void sweepTrail(double x,double y,double d,double radius,double angle,int color) {
        for(int i=0;i<3;i++)coil(x,y,d+.045*i,radius-.105*i,1.47,angle-1.55-i*.18,1.58,color,.053/(i+1));
    }

    /** Four loose boards, one last twitch. Their scattered positions become a 2x2 recipe. */
    void rebuild(double age,boolean quick) {
        double a=quick ? age*222/12:age;
        double radius=quick?1.14:2.97;
        if(a<222) {
            double collapse=step(a,0,38);
            double crawl=ease(step(a,124,51));
            double fuse=ease(step(a,205,17));
            for(int i=0;i<4;i++) {
                double scattered=radius*new double[]{-.89,.81,-.38,.43}[i];
                double march=back(step(a,154+i*9,24));
                double dx=mix(i==0?scattered*(1-.69*crawl):scattered,(i%2-.5)*1.28,march);
                double rise=i==0?.53*abs(sin(PI*5*crawl)):0;
                double dy=mix(.25+rise,2.09+(.5-i/2)*1.29,march);
                dx=mix(0,dx,ease(collapse));
                dy+=bounce(collapse)*1.14+1.27*arc(collapse);
                push(dx*(1-fuse),mix(dy,1.59,fuse),5.63+.22*(i%2)*(1-march));
                roll((i%2==0?1:-1)*(collapse*364+rise*23)*(1-march));
                yaw(33*(1-march));
                cube(Blocks.OAK_PLANKS,0,0,0,(.63+.49*march)*(1-.25*fuse));
                if(i==0 && a>121 && a<187) {
                    for(int side=-1;side<=1;side+=2)
                        box(Blocks.POLISHED_BLACKSTONE,side*.19,-.4,.07*sin(crawl*31)*side,.17,.24,.26);
                }
                pop();
                if(i>0 && a>139 && a<200)bolt(-.91,.57,5.4,dx,dy,5.63,.022,CYAN,i);
            }
            double fall=step(a,0,43), cap=ease(step(a,183,39));
            push(radius*.68*(1-cap),.23+1.98*bounce(fall)+1.69*arc(fall)+cap*2.16+2.19*arc(cap),5.14);
            roll(-68*fall+428*cap);
            scale(1.21);
            push(0,-.63,0);
            helmet(false,.9*(1-cap));
            pop(); pop();
            burst(a,0,1.21,5.33,Blocks.OAK_PLANKS,28,3.28);
            for(int i=0;i<6;i++) {
                double f=step(a,0,34+i);
                chip(i%2==0?Blocks.IRON_BLOCK:Blocks.YELLOW_CONCRETE,cos(i*9)*3.16*f,
                    .14+1.63*bounce(f)+2.2*arc(f),5.68+sin(i*9)*f,.28*(1-step(a,145,40)),i*47+f*495);
            }
        } else {
            double grow=back(step(a,222,10));
            bench(0,1.64,5.47,1.49,-11*(1-grow),1-grow,.85);
            wave(a-222,0,1.62,5.44,CYAN,5.64);
        }
        if(a<240 && (!quick || a<222)) {
            double f=step(a,0,37), pickup=ease(step(a,221,19));
            double x=mix(-radius*.66*f,-.55,pickup), y=mix(.34+2*bounce(f)+1.3*arc(f),2.84,pickup);
            item(Items.POPPY,x,y,4.72,1.02,332*f+54*pickup);
            if(pickup>0)arm(0,1.61,5.47,x,y,4.73,.58);
        }
    }
}
