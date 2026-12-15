package cn.blockforge.generated.paranoiaendlessechoes;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Mth;
import java.util.ArrayList;
import java.util.List;

final class MemoryTooltip implements ClientTooltipComponent {
    private static final int DARK=0x555555,GRAY=0xaaaaaa,RED=0xff3642,GOLD=0xffaa00;
    private static final int ITALIC=1,BOLD=2,SHAKE=4,FLOW=8,GLINT=16,FLASH=32;
    private static final int[] FLASHES={0xffffff,GRAY,RED,GOLD};
    private record Glyph(Component text,int x,int y,int color,int fx){}
    private final List<Glyph> glyphs=new ArrayList<>();
    private final Font font=Minecraft.getInstance().font;
    private int x,y,width;
    private final int wrap=Math.max(90,Minecraft.getInstance().getWindow().getGuiScaledWidth()/2-24);
    private static int memory(){return Sanity.memory(Minecraft.getInstance().player);}
    static int tint(){
        if((memory()&2)==0)return 0xffdddddd;
        double wave=.5+.5*Math.cos(Util.getMillis()*.009);
        return 0xff000000|((int)(184+71*wave)<<16)|((int)(10+33*wave)<<8)|26;
    }
    MemoryTooltip(MemoryText type){
        int state=memory();
        switch(type){
            case SCORE->{
                y=4;add("一旦佩戴，你将获赠一份未知的记忆和经历；",GOLD,FLOW);
                line();y+=6;add("不可摧毁",GOLD,0);line();add("使用《第一首歌》以获得。",0xaa0000,0);
            }
            case PAGE->{
                add("长按使用可回到出生点",DARK,0);line();add("空无一物。",GRAY,ITALIC);line();
                add((state&4)==0?"谎言。":"真实。",RED,BOLD|FLASH|SHAKE);
            }
            case PENDANT->{
                if((state&1)==0){add("它会保护你。",DARK,0);line();add("这让你想起了什么......",DARK,ITALIC);}
                else{
                    boolean won=(state&2)!=0;
                    if(won)add("它一直都在。",DARK,BOLD);
                    else{add("它",DARK,0);add("在",GOLD,BOLD);add("保护你。",DARK,0);}
                    line();add("受到负面效果时，使其无效并短暂免疫所有负面效果，冷却10秒",GOLD,GLINT);line();
                    if(won)add("为什么......",RED,ITALIC|SHAKE);
                    else{add("这让",GRAY,ITALIC);add("你",RED,ITALIC|SHAKE);add("想起了什么......",GRAY,ITALIC);}
                }
            }
        }
    }
    private void line(){x=0;y+=12;}
    private void add(String text,int color,int fx){
        Style style=Style.EMPTY.withItalic((fx&ITALIC)!=0).withBold((fx&BOLD)!=0);
        for(int i=0;i<text.length();i++){
            var part=Component.literal(text.substring(i,i+1)).setStyle(style);
            int w=font.width(part);if(x+w>wrap)line();
            glyphs.add(new Glyph(part,x,y,color,fx));x+=w;width=Math.max(width,x);
        }
    }
    @Override public int getWidth(Font f){return width+5;}
    @Override public int getHeight(){return y+12;}
    @Override public void renderImage(Font f,int left,int top,GuiGraphics gui){
        long ms=Util.getMillis();double time=ms*.001;
        for(var g:glyphs){
            int fx=g.fx,color=g.color;
            float dx=0,dy=0;
            if((fx&FLOW)!=0){
                double wave=.5+.5*Math.cos((g.x+.63*g.y)*.053-time*3.4);
                color=mix(0xff2328,0xffda46,wave);
                dx=(float)Math.sin(time*2.4+g.x*.05);dy=1.46f*(float)Math.cos(time*3.1+g.x*.053);
            }
            if((fx&GLINT)!=0)color=mix(GOLD,0xfffee4,Math.pow(.5+.5*Math.cos(.055*g.x-time*4.3),6));
            if((fx&SHAKE)!=0){dx=.87f*Mth.sin((ms/39+g.x)*43f);dy=.84f*Mth.cos((ms/42-g.x)*17f);}
            if((fx&FLASH)!=0)color=FLASHES[(int)((ms/124)%4)];
            gui.pose().pushPose();gui.pose().translate(left+2+g.x+dx,top+g.y+dy,0);
            gui.drawString(f,g.text,0,0,0xff000000|color,true);gui.pose().popPose();
        }
        if(!glyphs.isEmpty()&&(glyphs.getFirst().fx&FLOW)!=0)for(int i=0;i<4;i++){
            long clock=ms+i*372;float u=clock%1560/480f;if(u>=1)continue;
            int a=(int)((1-u)*255);if(a<8)continue;
            int px=left+3+(int)((clock/1560*47+i*31)%Math.max(width-5,1)+u*6*Math.sin(i*2.4));
            int py=top+7-(int)(u*12);int spread=1+(int)(1.35*Math.abs(Math.sin(u*14)));
            int color=a<<24|(i%2==0?0xffcf42:0xff2328);
            gui.fill(px,py,px+1,py+2,color);gui.fill(px-spread,py-1,px,py+1,color);gui.fill(px+1,py-1,px+spread+1,py+1,color);
        }
    }
    private static int mix(int a,int b,double t){
        int c=0;for(int s=0;s<24;s+=8)c|=(int)Mth.lerp(t,(a>>s)&255,(b>>s)&255)<<s;
        return c;
    }
}
