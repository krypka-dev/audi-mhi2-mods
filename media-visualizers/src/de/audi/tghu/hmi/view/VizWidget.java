package de.audi.tghu.hmi.view;

import krypka.visualizer.VizLevels;
import de.audi.atip.hmi.event.KeyEvent;
import de.audi.atip.hmi.event.TimerSyncer;
import de.audi.atip.hmi.event.WheelButtonEvent;
import de.audi.atip.timer.Timer;
import de.audi.atip.timer.TimerListener;
import fi.hybrid.hwg.Bitmap;
import fi.hybrid.hwg.Composite;
import java.io.InputStream;
import java.util.Hashtable;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** The visualizer on its own Media screen (VizScreen). Knob = next picture. Everything runs in the HMI event thread; the one timer is armed
 *  again only after a frame is counted, and nothing is counted while the last one waits for its paint: a busy unit gets fewer frames,
 *  never a queue. The timer dies with disconnecting(). */
public final class VizWidget extends AbstractWidget implements TimerListener {
    static final int FRAME=40, IDLE=200, TRACK=200;
    static int mode;                                     // kept until the restart of the unit
    /** Our own jar, the pictures are in it. */
    static String ARCHIVE="/eso/hmi/lsd/jars/MediaVisualizers.jar";

    final VizMode[] modes={new VizMeter(),new VizSpectrum(),new VizTape()};
    private final LabelWidget title, state;
    private final LabelWidget[] outside, inside;         // the track name under the picture / on the cassette
    private final VizLevels levels=new VizLevels();
    final VizTrack track=new VizTrack();
    private final Hashtable bitmaps=new Hashtable();
    private final java.util.List boxes=new java.util.ArrayList();
    Timer tick;
    private boolean broken, built, waiting;
    private String stateText="";
    private long opened, last, trackAt, asked;
    private int frames;

    public VizWidget(LabelWidget title,LabelWidget state,LabelWidget[] outside,LabelWidget[] inside) {
        setBounds(0,0,800,431);
        setWidgetName("visualizer");
        this.title=title; this.state=state; this.outside=outside; this.inside=inside;
    }
    protected int getCompositeCount() { return 1; }

    // --- drawables for the pictures ---
    /** An empty composite; it clips what lies in it. Greater depth = further back. */
    Composite box(Composite parent,int w,int h,int x,int y,int depth) {
        Composite c=terminal.getHWGManager().getComposite(w,h);
        boxes.add(c);
        c.setPosition(x,y);
        parent.addDrawable(c,depth);
        return c;
    }
    /** A composite with one picture. The bitmap may be shared, so it is the composite that moves and turns. */
    Composite put(Composite parent,String name,int w,int h,int x,int y,int depth) {
        Composite c=box(parent,w,h,x,y,depth);
        c.addDrawable(bitmap(name),0);
        return c;
    }
    private Bitmap bitmap(String name) {
        Bitmap b=(Bitmap)bitmaps.get(name);
        if(b==null) {
            try { b=load("visualizers/".concat(name).concat(".png")); }
            catch(java.io.IOException e) { throw new IllegalStateException(name.concat(" ").concat(String.valueOf(e))); }
            bitmaps.put(name,b);
        }
        return b;
    }
    private Bitmap load(String entry) throws java.io.IOException {
        ZipFile z=new ZipFile(ARCHIVE);
        try {
            ZipEntry e=z.getEntry(entry);
            if(e==null) throw new java.io.IOException("no entry");
            // createBitmap wants the whole file, a zip stream may give less at a time
            java.io.ByteArrayOutputStream png=new java.io.ByteArrayOutputStream(65536);
            byte[] buf=new byte[4096];
            InputStream in=z.getInputStream(e);
            for(int n=in.read(buf);n>0;n=in.read(buf)) png.write(buf,0,n);
            in.close();
            return terminal.getHWGManager().getGraphicsHWG().createBitmap(Bitmap.RGBA,new java.io.ByteArrayInputStream(png.toByteArray()),0);
        } finally { z.close(); }
    }
    private void drop() {
        HWGManager m=terminal.getHWGManager();
        if(composites[0]!=null) composites[0].clearDrawables();
        for(int i=boxes.size()-1;i>=0;i--) ((Composite)boxes.get(i)).clearDrawables();
        for(int i=boxes.size()-1;i>=0;i--) m.destroyDrawable((Composite)boxes.get(i));
        boxes.clear();
        built=false;
    }

    // --- life ---
    public void connected(InitializationContext c) {
        stop();
        super.connected(c);
        broken=waiting=false; frames=0; trackAt=0;
        levels.open();
        track.read(terminal.getTerminalID());
        opened=last=System.currentTimeMillis();
        labels();
        setCompositesDirty(true);
        arm(FRAME);
    }
    public void disconnecting() {
        VizJump.vizClosed();
        stop();
        levels.close();
        if(terminal==null) { super.disconnecting(); return; }
        if(frames>0) krypka.visualizer.VizLog.log(new StringBuffer("closed frames=").append(frames).append(" ms=").append(System.currentTimeMillis()-opened).toString());
        drop();
        for(java.util.Enumeration e=bitmaps.elements();e.hasMoreElements();) terminal.getHWGManager().destroyDrawable((Bitmap)e.nextElement());
        bitmaps.clear();
        super.disconnecting();
    }
    private void stop() {
        Timer t=tick;
        tick=null;
        if(t!=null) t.cancel();
    }
    private void arm(int ms) {
        try {
            tick=new Timer("Media visualizers",ms,true,new TimerSyncer(this));
            tick.restart();
        } catch(RuntimeException e) { tick=null; krypka.visualizer.VizLog.log("timer unavailable"); }
    }
    private void fail(Throwable e) {
        broken=true;
        stop();
        krypka.visualizer.VizLog.log("stopped ".concat(String.valueOf(e)));
        say("Not available");
    }
    public void cancelTimer(Timer t) {}
    public void fireTimer(Timer t) {
        if(t==null || t!=tick || broken) return;
        tick=null;
        boolean moved=false;
        try {
            long now=System.currentTimeMillis();
            if(waiting && now-asked<1000 && now>=asked) { arm(FRAME); return; }
            moved=frame(now-opened,(int)Math.max(0,Math.min(100,now-last)));
            last=now;
            if(moved) { asked=now; repaint(); }
        } catch(Throwable e) { fail(e); return; }
        arm(moved?FRAME:IDLE);
    }
    /** Counts one frame; true if there is something to paint. */
    boolean frame(long t,int dt) {
        if(!built || !isOnScreen() || !isVisible()) return false;
        if(t-trackAt>=TRACK || t<trackAt || trackAt==0) { trackAt=t; track.read(terminal.getTerminalID()); }
        int signal=levels.read(t);
        boolean said=say(signal==VizLevels.DEMO?"DEMO":modes[mode].missing(signal,track));
        boolean moved=modes[mode].step(levels,signal,track,dt);
        if(moved) { waiting=true; setCompositeDirty(0); }
        return moved || said;
    }
    private boolean say(String s) {
        if(s.equals(stateText)) return false;
        stateText=s;
        state.setText(s);
        state.setCompositeDirty(0);
        return true;
    }
    private void repaint() { if(initContext!=null) ((ScreenWidget)initContext.getScreen()).doCheckedRepaint(); }

    private void labels() {
        title.setText(modes[mode].title());
        title.setCompositeDirty(0);
        boolean tape=modes[mode] instanceof VizTape;
        for(int i=0;i<outside.length;i++) outside[i].setVisible(!tape);
        for(int i=0;i<inside.length;i++) inside[i].setVisible(tape);
    }
    public void render(RedrawContext c) {
        waiting=false;
        if(broken) return;
        try {
            if(composites[0]==null) initializeDefaultComposite(c,500);
            if(!built) {
                modes[mode].build(this,composites[0]);
                for(int i=0;i<modes.length;i++) put(composites[0],i==mode?"dot-1":"dot-0",10,10,400-modes.length*9+i*18+4,64,10);
                built=true;
            } else modes[mode].draw();
            frames++;
        } catch(Throwable e) { fail(e); }
    }

    // --- knob ---
    public void keyTurned(WheelButtonEvent e) {
        if(e.isConsumed() || e.getKeyCode()==65) return;
        e.consume(true);
        if(!built || broken) return;
        mode=(mode+(e.getDirection()==WheelButtonEvent.RIGHTTURN?1:modes.length-1))%modes.length;
        drop();
        labels();
        setCompositeDirty(0);
        if(tick!=null) { stop(); arm(FRAME); }
    }
    /** The press does nothing here; without this the factory play bar would take it and start seeking. BACK (15) goes on to the state machine. */
    public void keyPressed(KeyEvent e) { if(!e.isConsumed() && e.getKeyCode()==KeyEvent.INC_MENU_ENTER) e.consume(false); }
    public void keyReleased(KeyEvent e) { if(!e.isConsumed() && e.getKeyCode()==KeyEvent.INC_MENU_ENTER) e.consume(false); }
}
