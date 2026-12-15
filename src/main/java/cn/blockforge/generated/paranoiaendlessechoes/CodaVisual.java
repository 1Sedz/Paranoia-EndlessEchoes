package cn.blockforge.generated.paranoiaendlessechoes;

import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import static cn.blockforge.generated.paranoiaendlessechoes.Coda.*;
import static cn.blockforge.generated.paranoiaendlessechoes.DramaVisual.*;
import static cn.blockforge.generated.paranoiaendlessechoes.EntranceScene.phase;

final class CodaVisual {
    static final int SILHOUETTE=0xff18131e;
    static int mask(Perpetrator boss){
        if(boss.move()!=Perpetrator.Move.ENDING)return 0;
        int t=(int)boss.poseTime(0);
        if(t>=FLASHBACK&&t<RECALLED)return SILHOUETTE;
        if(t<GLITCH||t>=STAGE||Minecraft.getInstance().options.screenEffectScale().get()<.1)return 0;
        return switch(((t-GLITCH)/6)%4){case 1->0xff020205;case 2->0xffffffff;default->0;};
    }
    static boolean negative(Perpetrator b){
        int t=(int)b.poseTime(0);
        return b.move()==Perpetrator.Move.ENDING&&t>=GLITCH&&t<STAGE&&((t-GLITCH)/6)%4%3==0
            &&Minecraft.getInstance().options.screenEffectScale().get()>.1;
    }
    static void draw(DramaVisual g,float t,Vec3 target){
        if(t>58&&t<79)for(int i=0;i<21;i++){
            float f=phase(t,59+i%5,73+i%6);
            Vec3 d=radial(i*2.4,.86,f*.54-.31);
            var p=new Vec3(-.1,1.36,.46).add(d.scale(f)).add(0,-.88*f*f,0);
            g.line(p,p.add(d.scale(.21*(1-f))),.012*(1-f),GOLD);
        }
        if(t>=73&&t<692){
            float fling=phase(t,73,107),pickup=phase(t,655,692);
            var point=new Vec3(-.81,1.24,.47).lerp(new Vec3(-.93,.047,.31),fling).add(0,.52*Math.sin(fling*Math.PI),0)
                .lerp(new Vec3(-.39,1.04,advance(t)+.37),pickup);
            float turn=fling*6.28f+pickup*1.2f;
            PerpetratorRenderer.renderBlade(g.s,g.buffers,point.toVector3f(),new Vector3f(-Mth.cos(turn),Mth.sin(turn),.49f),t,0);
        }
        if(t>=421&&t<WITHDRAW)spike(g,t,target);
        if(t>=482&&t<708)for(int i=0;i<7;i++){
            float f=window(t,482+i*3,514+i*3,674+i,696+i);
            double a=i*2.4+t*.052;
            Vec3 at=radial(a,.61+.17*Math.sin(t*.072+i),.45+(1-prone(t))*.82+.32*Math.cos(t*.13+i)).add(0,0,advance(t));
            g.s.pushPose();g.s.translate(at.x,at.y,at.z);g.s.mulPose(Axis.YP.rotation((float)a+1.57f));
            float size=.36f*f+.001f;g.s.scale(size,size,size);ButterflyRenderer.goldModel(g.s,g.buffers,t+i*4);g.s.popPose();
        }
        if(t>=STAGE&&t<RECALLED)stage(g,t);
        if(t>=LASER&&t<1060)fracture(g,t);
    }
    private static void quad(DramaVisual g,Vec3 a,Vec3 b,Vec3 c,Vec3 d,int color){
        var out=g.vertices();var pose=g.s.last();
        for(Vec3 p:new Vec3[]{a,b,c,d})EchoMesh.vertex(out,pose,(float)p.x,(float)p.y,(float)p.z,.5f,.5f,color);
    }
    private static Vec3 shell(Vec3 root,double u,double angle,double length,double lift){
        double r=.138*(1-u)+lift;
        return root.add(r*Math.cos(angle),r*Math.sin(angle)+u*.16,-length*u);
    }
    private static void spike(DramaVisual g,float t,Vec3 target){
        double length=2.43*window(t,421,434,665,682);
        var root=target.add(0,.965-.084*slump(t),1.21);
        var tip=shell(root,1,0,length,0);
        for(int k=0;k<20;k++){
            double a=k*Math.PI/10;
            var a1=shell(root,0,a,length,0);var a2=shell(root,0,a+Math.PI/10,length,0);
            quad(g,a1,a2,tip,tip,k%4==0?0xff241323:BLACK);
        }
        for(int i=0;i<6;i++){
            double a=i*1.047+t*.017;
            for(int j=0;j<17;j++){
                double u=j/18.,v=(j+1)/18.,next=a+.38*Math.sin(j*8.2+i);
                var from=shell(root,u,a,length,.009+.006*Math.sin(t*.22+j));
                var to=shell(root,v,next,length,.009+.006*Math.sin(t*.22+j+1));
                g.line(from,to,.005*(1-u),GOLD);
                if(j%4==1)g.line(from,shell(root,u+.026,a-.51,length,.014),.003,GOLD);
                a=next;
            }
        }
    }
    private static void stage(DramaVisual g,float t){
        boolean flash=t>=FLASHBACK;
        int backdrop=flash?0xfffff4da:BLACK;
        g.box(0,.012,1.64,10,.012,9,flash?backdrop:0xff23111e);
        g.box(0,3,-1.3,11,5,.12,backdrop);g.box(0,6.21,1.72,11,.13,9,backdrop);
        for(int i=-1;i<=1;i+=2)g.box(i*3.4,3,1,.11,4,7,backdrop);
        if(!flash)for(int i=-18;i<=18;i++){
            g.box(i*.31,3,-1.05+.07*Math.sin(i),.154,3,.1,i%2==0?0xff511427:0xff320e22);
            g.box(i*.38,.025,1.64,.18,.005,6,i%2==0?0xff432339:0xff371c31);
        }
        g.box(0,5.87,1.66,.36,.26,.32,0xff332832);
    }
    // The translucent cone writes depth. Submit it only after the actor and her clothes.
    static void spotlight(DramaVisual g,float t){
        var lamp=new Vec3(0,5.55,1.66);var base=new Vec3(0,.041,1.66);
        boolean flash=t>=FLASHBACK;
        for(int i=0;i<48;i++){
            double a=i*Math.PI/24,b=(i+1)*Math.PI/24;
            var lo=base.add(radial(a,1.42,0));var hi=base.add(radial(b,1.42,0));
            var x=lamp.add(radial(a,.26,0));var y=lamp.add(radial(b,.26,0));
            quad(g,lo,hi,y,x,flash?0x30fff4db:0x27ffe8af);quad(g,lamp,x,y,lamp,0xfffff8da);
            quad(g,base,hi,lo,base,flash?0xfff9eccc:0xb6ffcf8e);
            g.line(x,y,.026,GOLD);
            double f=(i*.618+t*.012)%1;
            g.dot(lo.lerp(x,f).lerp(lamp.lerp(base,1-f),.5+.44*Math.sin(i)),.008,0xbfffefb7);
        }
    }
    private static Vec3 cut(int i){
        if(i==0)return new Vec3(.34,1.32,1.91);
        if(i==1)return new Vec3(.14,1.17,1.82);
        return new Vec3(.24*Math.sin(i*2.4),.16+1.51*((i*.618)%1),1.68+.09*Math.cos(i*1.7));
    }
    private static Vec3 ray(int i){return radial(i*2.4+.56,1,.79*Math.cos(i*2.15)).normalize();}
    private static void fracture(DramaVisual g,float t){
        for(int i=0;i<16;i++){
            var at=cut(i);var axis=ray(i);
            float light=window(t,LASER+i,LASER+i+2,967+i,986+i);
            if(light<=0)continue;
            var a=at.subtract(axis.scale(320));var b=at.add(axis.scale(320));
            g.line(a,b,.011*light,0xffff1732);g.line(a,b,.043*light,0x4eff0023);
            g.line(at.subtract(axis.scale(.4)),at.add(axis.scale(.4)),.019*light,0xffff0017);
        }
        if(t<954)return;
        for(int i=0;i<156;i++){
            int band=i/12,col=i%6;double x=(col-2.5)*(band<6?.082:band>=10?.085:.134);
            var pos=new Vec3(x,.08+band*.141,1.68+(i%12<6?-.079:.079));
            int nearest=0;double dist=Double.MAX_VALUE;
            for(int j=0;j<16;j++){
                double d=pos.subtract(cut(j)).cross(ray(j)).lengthSqr();
                if(d<dist){dist=d;nearest=j;}
            }
            float begin=954+nearest*1.14f+(i%5)*.91f;
            double f=phase(t,begin,begin+37),dust=phase(t,begin+39,begin+76);
            if(dust>=1)continue;
            double ground=Math.max(.069,pos.y-2.3*f*f);
            if(ground<.07)ground+=.094*(1-f)*Math.abs(Math.sin(f*17));
            Vec3 p=pos.multiply(1,0,1).add(0,ground,0).add(ray(nearest).multiply(1,0,1).scale((i%2==0?1:-1)*f*.74));
            int color=dist<.004?GOLD:i%4==0?0xff54311f:BLACK;
            g.s.pushPose();g.s.translate(p.x,p.y,p.z);g.s.mulPose(Axis.ZP.rotation((float)(f*(i%2==0?7:-6))));
            g.s.mulPose(Axis.XP.rotation((float)f*5));g.box(0,0,0,(band<6?.044:.069)*(1-dust),.073*(1-dust),.081*(1-dust),color);g.s.popPose();
            if(dust>0)for(int k=0;k<4;k++)g.dot(p.add(radial(i+k*1.57,.31*dust,.21*Math.sin(dust*Math.PI))),.031*(1-dust),k==0?GOLD:color);
        }
    }
}
