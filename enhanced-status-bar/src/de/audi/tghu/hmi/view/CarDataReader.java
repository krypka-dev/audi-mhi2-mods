package de.audi.tghu.hmi.view;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;

/**
 * Fuel and battery voltage from the memory of two processes of the unit's other processor (RCC). Read only, once every 5 s.
 * Fuel: /bin/car keeps the last content of the 41 CAN frames it receives, each in an object of its own:
 *   +0 class pointer 0x2683B8, +4 index 0..40, +10 CAN id, +14 eight data bytes. Signal layout as in vw_mlb.dbc of opendbc.
 * Voltage: Env keeps the last mainboard voltage, in tenths of a volt, at 0x1BF0F4 behind the mark 0x122, 0xFF2200BE.
 * The addresses belong to K3663 (MU1425). Every object, id and mark is checked: on another program version there is no value, not a wrong one.
 */
final class CarDataReader extends Thread {
    static String PROC="/net/rcc/proc", CAR="/net/rcc/bin/car", ENV="/net/rcc/bin/Env", STATUS="/fs/tmpfs/enhanced-status-bar.txt";
    static final int CODE=0x100000, FROM=0x280000, SIZE=0xC0000, PAGE=4096, CLASS=0x2683B8;
    static final int FRAMES=41, OBJECT=22, DATA=14, CLOCK=37, CLUSTER=39;
    static final int VOLT=0x1BF0EC, VOLT_1=0x122, VOLT_2=0xFF2200BE;
    private static final int[] AT={4,5,18,CLOCK,CLUSTER}, ID={0x100,0x105,0x3C3,0x6B2,0x6B7};
    static int PERIOD=5000;

    private static CarDataReader one;
    volatile boolean active=true;
    private final int[] address=new int[FRAMES];
    private byte[] clock;
    private long ticked;                                      // last change of the clock frame: the car's bus is awake
    private double fuel=Double.NaN, volt=Double.NaN;
    private int errors;

    CarDataReader() {
        super("enhanced-status-bar");
        setDaemon(true);
        setPriority(Thread.MIN_PRIORITY);
    }
    private static synchronized CarDataReader reader() {
        if(one==null || !one.isAlive()) { one=new CarDataReader(); one.start(); }
        return one;
    }
    static double volts() { return reader().voltage(); }
    static double fuel() { return reader().litres(); }
    synchronized double voltage() { return volt; }
    synchronized double litres() { return System.currentTimeMillis()-ticked>3*PERIOD?Double.NaN:fuel; }

    static int le(byte[] b,int o) { return b[o]&255|(b[o+1]&255)<<8|(b[o+2]&255)<<16|(b[o+3]&255)<<24; }

    /** Offsets of the frame objects, or null unless all 41 are there exactly once with the ids we know. */
    static int[] find(byte[] m) {
        int[] at=new int[FRAMES];
        int n=0;
        for(int o=0;o+OBJECT<=m.length;o+=4) {
            if(le(m,o)!=CLASS) continue;
            int i=le(m,o+4);
            if(i<0 || i>=FRAMES) continue;
            if(at[i]!=0) return null;
            at[i]=o;
            n++;
        }
        if(n!=FRAMES) return null;
        for(int k=0;k<ID.length;k++) if(le(m,at[AT[k]]+10)!=ID[k]) return null;
        return at;
    }
    /** Litres from the cluster's frame; NaN while the car marks them as not valid. */
    static double litres(byte[] f) { return (f[5]&128)!=0 || (f[5]&127)>120?Double.NaN:f[5]&127; }
    static double volts(byte[] b) {
        int v=le(b,8);
        return le(b,0)==VOLT_1 && le(b,4)==VOLT_2 && v>=50 && v<=200?v/10.0:Double.NaN;
    }

    private static void close(RandomAccessFile f) { if(f!=null) try { f.close(); } catch(IOException e) {} }

    /** The memory of the process whose first code page equals that of this program file; ids and addresses change at every start. */
    private static RandomAccessFile attach(String program) throws IOException {
        byte[] want=new byte[PAGE], got=new byte[PAGE];
        RandomAccessFile f=new RandomAccessFile(program,"r");
        try { f.readFully(want); } finally { close(f); }
        String[] list=new File(PROC).list();
        for(int i=0;list!=null && i<list.length;i++) {
            char c=list[i].charAt(0);
            if(c<'0' || c>'9' || "1".equals(list[i])) continue;
            f=null;
            try {
                f=new RandomAccessFile(PROC.concat("/").concat(list[i]).concat("/as"),"r");
                f.seek(CODE);
                f.readFully(got);
                if(java.util.Arrays.equals(want,got)) return f;
            } catch(IOException next) {}
            close(f);
        }
        return null;
    }
    private static byte[] image(RandomAccessFile f) {
        byte[] m=new byte[SIZE];
        for(int p=0;p<SIZE;p+=PAGE) try { f.seek(FROM+p); f.readFully(m,p,PAGE); } catch(IOException hole) {}
        return m;
    }
    private byte[] frame(RandomAccessFile f,int i) throws IOException {
        byte[] b=new byte[OBJECT], d=new byte[8];
        f.seek(address[i]);
        f.readFully(b);
        if(le(b,0)!=CLASS || le(b,4)!=i) throw new IOException("object moved");
        System.arraycopy(b,DATA,d,0,8);
        return d;
    }
    /** For bug reports: one line in RAM, no history. */
    private void status(String what) {
        FileOutputStream o=null;
        try {
            o=new FileOutputStream(STATUS);
            o.write(new StringBuffer(what).append(" volts=").append(voltage()).append(" litres=").append(litres())
                .append(" errors=").append(errors).append('\n').toString().getBytes());
        } catch(IOException e) {}
        if(o!=null) try { o.close(); } catch(IOException e) {}
    }
    private boolean readVoltage(RandomAccessFile env) {
        double v=Double.NaN;
        boolean ok=false;
        if(env!=null) try {
            byte[] b=new byte[12];
            env.seek(VOLT);
            env.readFully(b);
            v=volts(b);
            ok=true;
        } catch(IOException gone) {}
        synchronized(this) { volt=v; }
        return ok;
    }
    public void run() {
        while(active) {
            RandomAccessFile car=null, env=null;
            try {
                car=attach(CAR);
                int[] at=car==null?null:find(image(car));
                if(at==null) status(car==null?"no car process":"frames not found");
                else {
                    for(int i=0;i<FRAMES;i++) address[i]=FROM+at[i];
                    for(int n=0;active;n++) {
                        byte[] c=frame(car,CLOCK), k=frame(car,CLUSTER);
                        synchronized(this) {
                            if(clock==null || !java.util.Arrays.equals(clock,c)) ticked=System.currentTimeMillis();
                            clock=c;
                            fuel=litres(k);
                        }
                        if(env==null && n%12==0) env=attach(ENV);
                        if(!readVoltage(env)) { close(env); env=null; }
                        status("ok");
                        sleep(PERIOD);
                    }
                }
            } catch(InterruptedException stop) {
            } catch(Throwable t) { errors++; status("error ".concat(t.getClass().getName())); }
            close(car);
            close(env);
            synchronized(this) { ticked=0; clock=null; fuel=volt=Double.NaN; }
            if(active) try { sleep(PERIOD); } catch(InterruptedException e) {}
        }
    }
}
