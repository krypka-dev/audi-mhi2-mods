package de.audi.tghu.hmi.view;

import krypka.visualizer.VizLevels;
import fi.hybrid.hwg.Composite;

/** Two VU meters. The dial and the cover are still, a frame turns two needles and their shadows. */
final class VizMeter extends VizMode {
    // The marks of the dial (art/art.html draws it from the same numbers), radians from the vertical.
    static final int[] DB={-2000,-1000,-700,-500,-300,-200,-100,0,100,200,300};
    static final float[] ANGLE={-.92f,-.77f,-.54f,-.19f,.045f,.175f,.31f,.45f,.59f,.75f,.92f};
    static final float REST=-.96f, STOP=.97f;
    static final int RISE=60, FALL=320;
    private static final int[] X={27,409};
    private static final int Y=86;
    final float[] angle={REST,REST};
    private final float[] drawn=new float[2];
    private final Composite[] needle=new Composite[2], shadow=new Composite[2];

    String title() { return "VU meter"; }
    void build(VizWidget w,Composite root) {
        for(int k=0;k<2;k++) {
            w.put(root,"vu",364,213,X[k],Y,50);
            w.put(root,k==0?"vu-l":"vu-r",80,18,X[k]+142,Y+140,45);
            shadow[k]=w.put(root,"vu-shadow",13,154,X[k]+179,Y+46,40);
            needle[k]=w.put(root,"vu-needle",13,154,X[k]+176,Y+44,30);
            w.put(root,"vu-cover",122,34,X[k]+121,Y+182,20);
            angle[k]=REST;
        }
        draw();
    }
    static float angle(int db) {
        if(db<=DB[0]) return db<=-4000?REST:ANGLE[0]+(REST-ANGLE[0])*(DB[0]-db)/2000;
        for(int i=1;i<DB.length;i++) if(db<=DB[i]) return ANGLE[i-1]+(ANGLE[i]-ANGLE[i-1])*(db-DB[i-1])/(DB[i]-DB[i-1]);
        return STOP;
    }
    boolean step(VizLevels v,int signal,VizTrack track,int dt) {
        boolean moved=false;
        for(int k=0;k<2;k++) {
            float to=signal==VizLevels.NONE?REST:angle(k==0?v.left:v.right);
            angle[k]+=(to-angle[k])*part(dt,to>angle[k]?RISE:FALL);
            moved|=Math.abs(angle[k]-drawn[k])>.003f;
        }
        return moved;
    }
    void draw() {
        for(int k=0;k<2;k++) {
            float deg=angle[k]*57.29578f;
            // the pivot lies below the picture, as in the factory RotaryWidgetD4
            needle[k].setRotation(deg,6,170);
            shadow[k].setRotation(deg,6,170);
            drawn[k]=angle[k];
        }
    }
}
