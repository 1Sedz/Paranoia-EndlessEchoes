package cn.blockforge.generated.paranoiaendlessechoes;

import net.minecraft.world.phys.Vec3;
import static cn.blockforge.generated.paranoiaendlessechoes.EntranceScene.phase;

/** Combat clock (20 ticks per second), shared by the server, camera and both rigs. */
final class Coda {
    static final int IMPACT=432, DROP=442, WITHDRAW=682, GLITCH=748, STAGE=802, FLASHBACK=841, RECALLED=884,
        WIDE=926, LASER=939, RETURN=1002, END=1160;
    // The fall occupies 14 real ticks. Sample the original poses at the same
    // fractional frame on both rigs and the lens; all later cues stay aligned.
    private static final int FALL_START=90, LAND=153, FALL_TICKS=14;
    static final int DURATION=END-(LAND-FALL_START-FALL_TICKS);
    static float frame(float tick){
        if(tick<=FALL_START)return tick;
        if(tick>=FALL_START+FALL_TICKS)return tick+(END-DURATION);
        return FALL_START+(tick-FALL_START)*(LAND-FALL_START)/FALL_TICKS;
    }
    static final double START=5, CLOSE=1.03;
    static float window(float t,float a,float b,float c,float d){return phase(t,a,b)*(1-phase(t,c,d));}
    static float prone(float t){return phase(t,90,153)-.81f*phase(t,511,542)-.19f*phase(t,564,595);}
    static float brace(float t){return window(t,491,515,537,564);}
    static float seated(float t){return window(t,510,542,553,593);}
    static float bend(float t){return window(t,702,745,940,955);}
    static float advance(float t){return .52f*phase(t,588,607)+.58f*phase(t,608,631)+.58f*phase(t,632,654);}
    static float twitch(float t){return window(t,397,403,404,411)+.6f*window(t,412,415,416,423);}
    static float steps(float t){return phase(t,332,348)+phase(t,351,369)+phase(t,372,389);}
    static double distance(float t){return START+(CLOSE-START)*phase(t,41,60)+.67*steps(t)-.17*phase(t,429,437);}
    static float sit(float t){return window(t,1007,1041,1120,1156);}
    static float down(float t){return window(t,682,712,1121,1156);}
    static float breath(float t){return window(t,146,159,217,246)*(float)Math.sin((t-151)*.245);}
    static float wound(float t){return window(t,429,IMPACT,665,WITHDRAW);}
    static float slump(float t){return window(t,432,450,676,693);}
    static float shake(float t){return window(t,148,153,154,166)+window(t,428,432,434,451)+window(t,702,710,713,724);}
    static float check(float t,boolean left){return left?window(t,1034,1051,1066,1081):window(t,1073,1091,1106,1121);}
    static float charge(float t){return window(t,0,26,41,57);}
    static float pin(float t){return window(t,89,153,250,286);}
    static Vec3 heart(float t){
        double a=prone(t)*Math.PI*.5;
        return new Vec3(.14,.255*prone(t)+1.22*Math.cos(a)+.13*Math.sin(a),1.30*prone(t)-1.22*Math.sin(a)+.13*Math.cos(a));
    }
    static final int BEAT_TICKS=18, FADE=196, SHATTER=214;
    static double hover(float t){return .92+.067*Math.sin(t*.079);}
    static float heartbeat(float age){
        double a=(age-1)*2*Math.PI/BEAT_TICKS;
        return (float)(Math.pow(Math.max(0,Math.cos(a)),8)+.59*Math.pow(Math.max(0,Math.cos(a-1.37)),12));
    }
    private Coda(){}
}
