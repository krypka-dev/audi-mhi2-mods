package krypka.visualizer;

import java.io.RandomAccessFile;

/** Levels of the MPL1 sound (Bluetooth; USB and SD by the code, not tried) from the shared memory of the factory audio driver. Read only.
 *  Seen on the car 24.12.2026: ints at +24 and +28 = the two filled fragments, -1 = the stream is closed; fragment i at 160+i*16384,
 *  the first 2048 bytes are 512 frames of 16 bit stereo at 48 kHz, left first. The volume knob does not change them. */
final class VizTdm {
    static String PATH="/dev/shmem/NVshm-tdm-0";
    static final int N=512, SIZE=2048;
    /** 0 VU in 1/100 dB of full scale: loud music lies at -11..-15. */
    static final int ZERO=-1200;
    /** The columns show FLOOR..FLOOR+SPAN dB per third of an octave. */
    static final float FLOOR=-62, SPAN=48;
    int left, right;
    final int[] band=new int[VizLevels.BANDS];
    private RandomAccessFile f;
    private final byte[] head=new byte[32], buf=new byte[SIZE];
    private final float[] re=new float[N], im=new float[N], cos=new float[N/2], sin=new float[N/2], win=new float[N], power=new float[N/2];
    private final float[] from=new float[VizLevels.BANDS], to=new float[VizLevels.BANDS];

    VizTdm() {
        for(int i=0;i<N/2;i++) { cos[i]=(float)Math.cos(2*Math.PI*i/N); sin[i]=(float)Math.sin(2*Math.PI*i/N); }
        for(int i=0;i<N;i++) win[i]=(float)(0.5-0.5*Math.cos(2*Math.PI*i/N));
        for(int i=0;i<VizLevels.BANDS;i++) {
            double c=1000*Math.pow(2,(i-17)/3.0)*N/48000;     // centre in bins, band 17 = 1 kHz
            from[i]=(float)(c/1.122462); to[i]=(float)(c*1.122462);
        }
    }
    void open() { close(); try { f=new RandomAccessFile(PATH,"r"); } catch(java.io.IOException e) { f=null; } }
    void close() { if(f!=null) try { f.close(); } catch(java.io.IOException e) {} f=null; }

    /** False when no sound stream is open. */
    boolean read() {
        if(f==null) return false;
        try {
            f.seek(0); f.readFully(head);
            int a=word(24), b=word(28);
            if(b<0 || b>2) return false;
            for(int k=0;k<N/2;k++) power[k]=0;
            double l=0, r=0; int n=0;
            // two fragments of three, about 21 of every 40 ms, one FFT each: they do not join. Below 100 Hz the columns move together.
            for(int k=0;k<2;k++) {
                int i=k==0?b:a;
                if(i<0 || i>2 || k==1 && a==b) continue;
                f.seek(160+i*16384); f.readFully(buf);
                for(int j=0;j<N;j++) {
                    int x=(short)(buf[j*4]&255|buf[j*4+1]<<8), y=(short)(buf[j*4+2]&255|buf[j*4+3]<<8);
                    l+=(double)x*x; r+=(double)y*y;
                    re[j]=(x+y)*win[j]/65536f; im[j]=0;
                }
                fft(); n++;
                for(int j=1;j<N/2;j++) power[j]+=re[j]*re[j]+im[j]*im[j];
            }
            left=level(l/(n*N)); right=level(r/(n*N));
            for(int i=0;i<band.length;i++) band[i]=column(i,n);
            return true;
        } catch(java.io.IOException e) { close(); return false; }
    }
    private int word(int o) { return head[o]&255|(head[o+1]&255)<<8|(head[o+2]&255)<<16|head[o+3]<<24; }
    /** Mean square of the samples to 1/100 dB over 0 VU. A full scale sine is -3 dB here, as RMS. */
    static int level(double sq) { return sq<1?-6000:Math.max(-6000,(int)(1000*Math.log(sq/1073741824.0)/Math.log(10))-ZERO); }
    private int column(int i,int n) {
        float s=0;
        for(int k=Math.max(1,(int)(from[i]+.5f));k<N/2 && (k==1 || k-.5f<to[i]);k++) {
            float lo=Math.max(k==1?0:k-.5f,from[i]), hi=Math.min(k+.5f,to[i]);
            if(hi>lo) s+=power[k]*(hi-lo);
        }
        if(s<=0) return 0;
        // one-sided spectrum with a Hann window: mean square = sum*2/(N*N*0.375)
        float db=(float)(10*Math.log(s*2/(n*N*(float)N*.375f))/Math.log(10));
        float v=(db-FLOOR)*1000/SPAN;
        return v<0?0:v>1000?1000:(int)v;
    }
    private void fft() {
        for(int i=1,j=0;i<N;i++) {
            int bit=N>>1;
            for(;(j&bit)!=0;bit>>=1) j^=bit;
            j^=bit;
            if(i<j) { float t=re[i]; re[i]=re[j]; re[j]=t; }     // im is all zero here
        }
        for(int len=2;len<=N;len<<=1) for(int i=0,h=len/2,st=N/len;i<N;i+=len) for(int k=0;k<h;k++) {
            float c=cos[k*st], s=-sin[k*st], x=re[i+k+h]*c-im[i+k+h]*s, y=re[i+k+h]*s+im[i+k+h]*c;
            re[i+k+h]=re[i+k]-x; im[i+k+h]=im[i+k]-y; re[i+k]+=x; im[i+k]+=y;
        }
    }
}
