package krypka.visualizer;

/** Sound levels for the Media visualizer. The screen only reads; whoever has the sound calls put().
 *  Without put() the sound of the factory player is measured by VizTdm. Nothing is ever invented: the test signal needs the file FLAG and says DEMO. */
public final class VizLevels {
    public static final int NONE=0, DEMO=1, LIVE=2, BANDS=31, STALE=500;
    /** 1/100 dB, 0 = 0 VU. */
    public int left, right;
    /** 0..1000 per band, 20 Hz .. 20 kHz in thirds of an octave. */
    public final int[] band=new int[BANDS];

    static String FLAG="/eso/hmi/lsd/media-visualizers.demo";
    private static int inLeft, inRight;
    private static final int[] in=new int[BANDS];
    private static long at;
    private static boolean fed;
    private boolean demo;
    private final VizTdm tdm=new VizTdm();
    private long heard;

    /** One measurement, 20-50 a second. b may be null when the source has no spectrum. */
    public static void put(int l,int r,int[] b) { synchronized(in) {
        inLeft=l; inRight=r;
        for(int i=0;i<BANDS;i++) in[i]=b!=null && i<b.length?b[i]:0;
        at=System.currentTimeMillis(); fed=true; }
    }
    static boolean demoWanted() { return new java.io.File(FLAG).isFile(); }
    /** Called when the screen opens. */
    public void open() { demo=demoWanted(); heard=0; tdm.open(); }
    /** Called when it closes. */
    public void close() { tdm.close(); }

    /** t = ms since the screen opened, it drives the test signal (the same t gives the same levels). */
    public int read(long t) {
        synchronized(in) {
            long age=System.currentTimeMillis()-at;
            if(fed && age>=0 && age<STALE) {
                left=inLeft; right=inRight; System.arraycopy(in,0,band,0,BANDS);
                return LIVE;
            }
        }
        long now=System.currentTimeMillis();
        if(tdm.read()) {
            heard=now;
            left=tdm.left; right=tdm.right; System.arraycopy(tdm.band,0,band,0,BANDS);
            return LIVE;
        }
        // between two tracks the stream closes for a moment: silence, not a missing signal
        if(heard!=0 && now>=heard && now-heard<2000) { left=right=-6000; for(int i=0;i<BANDS;i++) band[i]=0; return LIVE; }
        if(!demo) return NONE;
        test(t);
        return DEMO;
    }
    // 118 beats a minute for 16 s, then 4 s of silence.
    private void test(long t) {
        if(t%20000L>=16000L) { left=right=-6000; for(int i=0;i<BANDS;i++) band[i]=0; return; }
        double s=t/1000.0, k=Math.pow(0.5+0.5*Math.cos(s*12.36),4);
        left =(int)(100*(-6+3.5*Math.sin(s*5.7)+2*Math.sin(s*13)+5.5*k));
        right=(int)(100*(-6+3.5*Math.sin(s*5.7+0.9)+2*Math.sin(s*13+1.7)+5.5*k));
        for(int i=0;i<BANDS;i++) {
            double v=11+5*Math.sin(0.43*i+s*3)+3*Math.sin(i*2.34-s*5)+8*k*12.0/(12+i)+3*Math.cos(i*0.18);
            band[i]=v<0?0:v>24?1000:(int)(v*1000/24);
        }
    }
}
