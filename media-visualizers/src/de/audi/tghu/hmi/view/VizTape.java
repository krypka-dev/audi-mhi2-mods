package de.audi.tghu.hmi.view;

import krypka.visualizer.VizLevels;
import fi.hybrid.hwg.Composite;

/** A cassette. The tape goes over from the left reel to the right one with the track, the reels turn while the player plays. Needs no sound levels. */
final class VizTape extends VizMode {
    private static final int[] CX={289,511};
    private static final int CY=219, WX=333, WY=190;
    float shown=-1;
    final float[] turn=new float[2];
    private float drawn=-2;
    private boolean turned;
    private final Composite[] pack=new Composite[2], hub=new Composite[2];

    String title() { return "Cassette"; }
    void build(VizWidget w,Composite root) {
        w.put(root,"tape",492,260,154,85,50);
        Composite window=w.put(root,"tape-window",134,56,WX,WY,40);    // clips the tape
        for(int k=0;k<2;k++) {
            pack[k]=w.put(window,"tape-pack",190,190,0,0,-10);
            hub[k]=w.put(root,"tape-hub",92,92,CX[k]-46,CY-46,20);
        }
        w.put(root,"tape-glass",134,56,WX,WY,30);
        // the first picture already stands where the track is; without a track time the tape stays where it was
        if(w.track.position>=0) shown=w.track.position;
        drawn=-2; turned=true;
        draw();
    }
    String missing(int signal,VizTrack track) { return track.position<0?"No track time":""; }
    /** Radius of the wound tape in pixels, k = 0 left. The area of tape is what the track moves, not the radius. */
    static float radius(int k,float p) { return (float)Math.sqrt(43*43+6900*(k==0?1-p:p)); }

    boolean step(VizLevels v,int signal,VizTrack track,int dt) {
        float to=track.position>=0?track.position:shown<0?0:shown;
        shown=shown<0?to:shown+(to-shown)*part(dt,400);
        turned=track.speed!=0;
        // side A up: both reels turn against the clock, the smaller one faster
        if(turned) for(int k=0;k<2;k++) turn[k]=(turn[k]-track.speed*dt*4.3f/radius(k,shown))%360;
        return turned || Math.abs(shown-drawn)>.0005f;
    }
    void draw() {
        float p=shown<0?0:shown;
        if(Math.abs(p-drawn)>.0005f) {
            drawn=p;
            for(int k=0;k<2;k++) {
                float s=radius(k,p)/94.5f;
                pack[k].setScale(s,s);
                pack[k].setPosition(Math.round(CX[k]-WX-95*s),Math.round(CY-WY-95*s));
            }
        }
        for(int k=0;k<2;k++) hub[k].setRotation(turn[k],46,46);
    }
}
