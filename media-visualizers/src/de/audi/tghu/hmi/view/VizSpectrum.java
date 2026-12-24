package de.audi.tghu.hmi.view;

import krypka.visualizer.VizLevels;
import fi.hybrid.hwg.Composite;

/** 31 columns of 24 segments. All segments are lit in one still picture; over each column lies a dark one that a frame moves up. */
final class VizSpectrum extends VizMode {
    static final int N=VizLevels.BANDS, SEG=24, RISE=25, FALL=170, HOLD=450;
    final float[] level=new float[N], peak=new float[N];
    private final int[] held=new int[N], bar=new int[N], mark=new int[N];
    private final Composite[] dark=new Composite[N], tick=new Composite[N];

    String title() { return "Spectrum"; }
    void build(VizWidget w,Composite root) {
        w.put(root,"sp-scale",760,226,20,84,50);
        Composite area=w.box(root,N*22,SEG*8,66,90,40);      // clips the columns moved up
        w.put(area,"sp-lit",N*22,SEG*8,0,0,30);
        for(int i=0;i<N;i++) {
            dark[i]=w.put(area,"sp-dark",22,SEG*8,i*22,0,20);
            tick[i]=w.put(area,"sp-peak",17,2,i*22+2,-10,10);
            level[i]=peak[i]=0; held[i]=0; bar[i]=mark[i]=-1;
        }
        draw();
    }
    boolean step(VizLevels v,int signal,VizTrack track,int dt) {
        boolean moved=false;
        for(int i=0;i<N;i++) {
            float to=signal==VizLevels.NONE?0:v.band[i]*SEG/1000f;
            level[i]+=(to-level[i])*part(dt,to>level[i]?RISE:FALL);
            if(level[i]>=peak[i]) { peak[i]=level[i]; held[i]=0; }
            else if((held[i]+=dt)>HOLD) peak[i]=Math.max(level[i],peak[i]-dt*.014f);
            moved|=Math.round(level[i])!=bar[i] || Math.round(peak[i])!=mark[i];
        }
        return moved;
    }
    void draw() {
        for(int i=0;i<N;i++) {
            int b=Math.round(level[i]), p=Math.round(peak[i]);
            if(b!=bar[i]) dark[i].setPosition(i*22,-8*(bar[i]=b));
            if(p!=mark[i]) { mark[i]=p; tick[i].setPosition(i*22+2,p==0?-10:p>=SEG?0:SEG*8-6-p*8); }
        }
    }
}
