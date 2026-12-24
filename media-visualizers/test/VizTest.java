package de.audi.tghu.media.hmi.mibhigh3d;
import krypka.visualizer.VizLevels;
import de.audi.atip.hmi.*; import de.audi.atip.hmi.event.*; import de.audi.atip.hmi.modelaccess.*; import de.audi.atip.hmi.model.HMIModel;
import de.audi.tghu.hmi.view.*;
import java.awt.*; import java.awt.image.BufferedImage; import java.io.File; import java.lang.reflect.*; import java.util.*; import java.util.List; import java.util.concurrent.*;
/** The real VizScreen, VizWidget, LabelWidget and PlayBarWidgetD4 on stand-ins for the native drawing and the timer thread (stub/). VizTest OUTDIR writes the previews. */
public class VizTest {
    static final BlockingQueue<ATIPEvent> events=new LinkedBlockingQueue<>();
    static final Map<Integer,Object> model=new HashMap<>();
    static sun.misc.Unsafe U; static HWGManager hwg; static HMITerminalImpl term; static InitializationContext ctx; static VizWidget viz; static List<AbstractWidget> kids; static int paints; static RedrawContext rc=new RedrawContext();
    static Object get(Class c,Object o,String n) throws Exception { for(;c!=null;c=c.getSuperclass()) try { Field f=c.getDeclaredField(n); f.setAccessible(true); return f.get(o); } catch(NoSuchFieldException e) {} throw new Error(n); }
    static void set(Class c,Object o,String n,Object v) throws Exception { for(;c!=null;c=c.getSuperclass()) try { Field f=c.getDeclaredField(n); f.setAccessible(true); f.set(o,v); return; } catch(NoSuchFieldException e) {} throw new Error(n); }
    static Object dummy(Class t) { return t==boolean.class?(Object)false:t==int.class?(Object)0:t==long.class?(Object)0L:t==float.class?(Object)0f:t==double.class?(Object)0d:null; }
    static <T> T proxy(InvocationHandler h,Class... c) { return (T)Proxy.newProxyInstance(VizTest.class.getClassLoader(),c,h); }
    static Object any(Class c) { return c.isInterface()?proxy((p,m,a)->{ if(m.getDeclaringClass()==Object.class) return m.getName().equals("equals")?(Object)(p==a[0]):m.getName().equals("hashCode")?(Object)1:"any"; if(m.getName().startsWith("is")&&m.getReturnType()==boolean.class) return m.getName().equals("isLtr"); return m.getReturnType()==de.audi.atip.log.LogChannel.class?de.audi.atip.log.NullLogChannel.getInstance():m.getReturnType().isInterface()?any(m.getReturnType()):dummy(m.getReturnType()); },c):null; }
    static Object label(int id,String s) { Object o=proxy((p,m,a)->m.getName().equals("getText")?model.get(id):m.getName().equals("getModelType")?(Object)3:m.getName().equals("getLength")?(Object)((String)model.get(id)).length():m.getName().equals("getStatus")?(Object)0:dummy(m.getReturnType()),HMIModelGUI.class,LabelModelGUI.class,HMIModel.class); model.put(id,s); return o; }
    static final Map<Integer,Object> proxies=new HashMap<>();
    static void track(String title,String artist,String a,String b,int percent,int state) { model.put(20142,title); model.put(20123,artist); model.put(20136,a); model.put(20137,b); model.put(20138,percent); model.put(20439,state); }
    static AbstractWidget named(AbstractWidget w,String n) { if(n.equals(w.getWidgetName())) return w; if(w.getChildren()!=null) for(Object o:w.getChildren()) { AbstractWidget x=named((AbstractWidget)o,n); if(x!=null) return x; } return null; }
    static void check(boolean b,String s) { if(!b) throw new AssertionError(s); }

    static final List<Integer> fired=new ArrayList<>();
    static Object fired(int e) { fired.add(e); return null; }
    static void choice(int id,int v) { model.put(id,v); if(!proxies.containsKey(id)) proxies.put(id,proxy((p,m,a)->m.getName().equals("getValue")?model.get(id):dummy(m.getReturnType()),HMIModelGUI.class,ChoiceModelGUI.class,HMIModel.class)); }
    static MediaScreenFactory factory(Class c) throws Exception { MediaScreenFactory f=(MediaScreenFactory)U.allocateInstance(c); set(MediaScreenFactory.class,f,"colorArrays",new int[64][][]); set(MediaScreenFactory.class,f,"refWidgets",new AbstractWidget[8][64]); return f; }
    static void tree(AbstractWidget w,String at,List<String> out) { at+="/"+w.getWidgetName()+":"+w.getClass().getSimpleName(); out.add(at); if(w.getChildren()!=null) for(Object o:w.getChildren()) tree((AbstractWidget)o,at,out); }
    static List<String> tree(Object screen) { List<String> l=new ArrayList<>(); tree((AbstractWidget)screen,"",l); return l; }
    static void setup() throws Exception {
        Field u=sun.misc.Unsafe.class.getDeclaredField("theUnsafe"); u.setAccessible(true); U=(sun.misc.Unsafe)u.get(null);
        AbstractWidget.framework=(de.audi.atip.base.IFrameworkAccess)any(de.audi.atip.base.IFrameworkAccess.class);
        TimerSyncer.setEventSink(proxy((p,m,a)->{ if(m.getName().equals("postEvent")) events.add((ATIPEvent)a[0]); return dummy(m.getReturnType()); },EventDispatcher.class));
        track("","","","",0,0);
        for(int id:new int[]{20142,20123,20136,20137}) proxies.put(id,label(id,(String)model.get(id)));
        proxies.put(20138,proxy((p,m,a)->m.getName().equals("getValue")?model.get(20138):m.getName().equals("getMaximum")?(Object)100:m.getName().equals("getModelType")?(Object)5:m.getName().equals("getStep")?(Object)1:dummy(m.getReturnType()),HMIModelGUI.class,RangeModelGUI.class,HMIModel.class));
        proxies.put(20439,proxy((p,m,a)->m.getName().equals("getValue")?model.get(20439):dummy(m.getReturnType()),HMIModelGUI.class,ChoiceModelGUI.class,HMIModel.class));
        AbstractWidget.hmiService=proxy((p,m,a)->m.getName().equals("getModel")?proxies.get(a[a.length-1]):m.getName().equals("fireSMEvent")?fired((Integer)a[1]):m.getReturnType().isInterface()?any(m.getReturnType()):dummy(m.getReturnType()),HMIService.class);
        Layout layout=(Layout)U.allocateInstance(Class.forName("de.audi.tghu.hmi.view.mibhigh.LayoutMIBHigh"));
        hwg=new HWGManager(layout);
        term=(HMITerminalImpl)U.allocateInstance(Class.forName("de.audi.tghu.hmi.view.mibhigh.HMITerminalImplMIBHigh"));
        Class T=HMITerminalImpl.class; set(T,term,"hwgManager",hwg); set(T,term,"layout",layout); set(T,term,"redrawContext",rc); set(T,term,"framework",AbstractWidget.framework);
        set(T,term,"stringUtility",U.allocateInstance(StringUtility.class));
        MediaScreenFactory f=factory(VisualizerMediaFactory.class);
        ScreenWidget s=(ScreenWidget)(Object)VizScreen.build(f,0);
        kids=new ArrayList<>(); for(Object o:s.getChildren()) if(!(o instanceof StatusBarStub)) kids.add((AbstractWidget)o);
        check(kids.size()==s.getChildren().size()-1,"unexpected "); viz=(VizWidget)kids.get(0);
        ScreenWidget paint=new ScreenWidget(20900) { public void doCheckedRepaint() { paint(); } public void paint() { VizTest.paint(); } };
        ctx=new InitializationContext(term); ctx.setScreen((de.audi.atip.hmi.view.Screen)(Object)paint); ctx.setScreenFactory(f); ctx.setScreenID(20900); ctx.setCompositeID(1);
        int[] ids=s.getViewIDs(); for(int i=1;i<ids.length;i++) check(ids[i]>ids[i-1],"unexpected ");
    }
    static void open() { for(AbstractWidget w:kids) { if(w.getModelID()!=0) w.setModel((HMIModelGUI)proxies.get(w.getModelID())); w.setOnScreen(true); w.connected(ctx); } paint(); }
    static void close() { for(AbstractWidget w:kids) w.disconnecting(); }
    static void paint() { paints++; for(AbstractWidget w:kids) if(w.hasState(3)) w.managePaint(rc); }
    /** The event thread for ms milliseconds. */
    static void run(long ms) throws Exception { long end=System.currentTimeMillis()+ms; for(long left;(left=end-System.currentTimeMillis())>0;) { ATIPEvent e=events.poll(left,TimeUnit.MILLISECONDS); if(e!=null) ((ATIPNotifyEvent)e).getReceiver().processEvent(e); } }
    static void models() { for(AbstractWidget w:kids) if(w.getModelID()!=0) { w.disconnecting(); w.connected(ctx); } paint(); }
    static void knob(int dir) { WheelButtonEvent e=new WheelButtonEvent(null,10403,0L,17,dir,1,0); for(AbstractWidget w:kids) if(!e.isConsumed()) w.keyTurned(e); check(e.isConsumed() && e.isRepaintNeeded(),"unexpected "); paint(); }
    static BufferedImage shot() { BufferedImage i=new BufferedImage(800,480,BufferedImage.TYPE_INT_RGB); Graphics2D g=i.createGraphics(); g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON); g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON); g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR); hwg.root.render(g);
        g.setColor(new Color(0x1a1a1a)); g.fillRect(0,432,800,48); g.setColor(new Color(0x777777)); g.fillRect(0,431,800,1); g.setFont(new java.awt.Font("Fira Sans",0,17)); g.setColor(new Color(0x888888)); g.drawString("factory status bar (drawn by the MMI)",260,462); return i; }
    static void save(File d,String n) throws Exception { if(d!=null) { d.mkdirs(); javax.imageio.ImageIO.write(shot(),"png",new File(d,n+".png")); } }

    static float[] angles() throws Exception { return (float[])((float[])get(Class.forName("de.audi.tghu.hmi.view.VizMeter"),mode(0),"angle")).clone(); }
    static Object mode(int i) throws Exception { return ((Object[])get(VizWidget.class,viz,"modes"))[i]; }
    static Object tick() throws Exception { return get(VizWidget.class,viz,"tick"); }
    static String state() throws Exception { return (String)get(VizWidget.class,viz,"stateText"); }
    static void pick(int m) throws Exception { set(VizWidget.class,null,"mode",m); }

    public static void main(String[] arg) throws Exception {
        File out=arg.length>0?new File(arg[0]):null, flag=File.createTempFile("viz",".flag");
        Field ar=VizWidget.class.getDeclaredField("ARCHIVE"); ar.setAccessible(true); ar.set(null,System.getProperty("viz.jar"));
        Field fl=VizLevels.class.getDeclaredField("FLAG"); fl.setAccessible(true); fl.set(null,"/no/flag");
        setup();

        // 1. A car today: no levels. The needles rest, the timer slows down, nothing is painted for nothing.
        open(); int empty=fi.hybrid.hwg.Drawable.alive; run(700);
        check(state().equals("No signal"),"unexpected "+state()); check(angles()[0]<-.95f && angles()[1]<-.95f,"unexpected ");
        save(out,"vu-no-signal"); int p=paints; run(1000); check(paints==p,"unexpected "+(paints-p));
        close(); check(tick()==null,"unexpected "); p=paints; run(400); check(paints==p,"unexpected ");
        check(((Map)get(VizWidget.class,viz,"bitmaps")).isEmpty(),"unexpected ");
        System.out.println("PASS no signal, no idle repaints, timer stopped on exit");

        // 2. DEMO, 30 frames a second at most, pictures decoded once
        fl.set(null,flag.getPath());
        track("Midnight City","M83","1:23","-2:40",34,1); models(); close(); open(); int dec=fi.hybrid.hwg.Bitmap.decoded, made=fi.hybrid.hwg.Drawable.made; p=paints; run(3000);
        int fps=(paints-p)/3; check(state().equals("DEMO"),"unexpected "); check(fps>=15 && fps<=26,"unexpected "+fps);
        check(fi.hybrid.hwg.Bitmap.decoded==dec,"unexpected "); check(fi.hybrid.hwg.Drawable.made==made,"unexpected "+(fi.hybrid.hwg.Drawable.made-made));
        float[] a=angles(); check(a[0]>-.9f && a[1]>-.9f && Math.abs(a[0]-a[1])>.001f,"unexpected "); save(out,"vu-demo");
        System.out.println("PASS demo "+fps+" frames/s on the PC, no decoding and no new drawables in a frame");

        // 3. knob: all pictures, both directions, no leak
        int alive=fi.hybrid.hwg.Drawable.alive; String[] names={"spectrum-demo","cassette-demo"};
        for(int i=0;i<2;i++) { knob(0); run(1500); save(out,names[i]); }
        knob(0); run(200); int loaded=fi.hybrid.hwg.Drawable.alive; for(int i=0;i<30;i++) { knob(i%7==0?1:0); run(15); } while((Integer)get(VizWidget.class,null,"mode")!=0) knob(0); run(200);
        check(fi.hybrid.hwg.Drawable.alive<=loaded+2,"unexpected "+loaded+" -> "+fi.hybrid.hwg.Drawable.alive);
        System.out.println("PASS knob");

        // 4. in and out
        close(); int base=fi.hybrid.hwg.Drawable.alive; for(int i=0;i<20;i++) { open(); run(30); close(); }
        check(fi.hybrid.hwg.Drawable.alive<=base+2,"unexpected "+base+" -> "+fi.hybrid.hwg.Drawable.alive); check(tick()==null,"unexpected ");
        System.out.println("PASS re-entry x20");

        // 5. cassette: pause stops the reels, no metadata, long names
        pick(2); fl.set(null,"/no/flag"); open(); run(500); Object tape=mode(2); float[] turn=(float[])get(tape.getClass(),tape,"turn"); float t0=turn[0]; run(400); check(turn[0]<t0,"unexpected ");
        check(state().equals(""),"unexpected "+state());
        track("Midnight City","M83","1:24","-2:39",35,0); run(3500); t0=turn[0]; p=paints; run(600); check(turn[0]==t0 && paints-p<=1,"unexpected ");
        track("","","-:-","-:-",0,-1); run(500); check(state().equals("No track time"),"unexpected "+state()); models(); save(out,"cassette-no-metadata");
        float kept=((Float)get(tape.getClass(),tape,"shown")).floatValue(); check(Math.abs(kept-84f/243)<.02f,"unexpected "+kept);
        String big="A very long title that does not fit into one line of the screen under any circumstances A very long title that does not fit into one line of the screen under any circumstances (Extended Remastered Version 2026)";
        track(big,big,"61:07","-3:58",94,1); models(); run(900); save(out,"cassette-long-title"); close(); pick(0); open(); run(300); save(out,"vu-long-title"); close();
        System.out.println("PASS pause, no metadata, long names");

        track("X","Y","9:00","-1:00",90,1); pick(1); open(); run(300); set(tape.getClass(),tape,"shown",Float.valueOf(-1)); knob(0); check(((Float)get(tape.getClass(),tape,"drawn")).floatValue()>.89f,"unexpected "); close();
        System.out.println("PASS first cassette frame, tape kept without metadata");

        // 6. levels from outside win over DEMO and go stale
        fl.set(null,flag.getPath()); track("Nightcall","Kavinsky","0:10","-4:08",4,1); pick(0); open();
        for(int i=0;i<40;i++) { VizLevels.put(0,-2000,null); run(25); }
        a=angles(); check(state().equals("") && Math.abs(a[0]-.45f)<.02f && Math.abs(a[1]+.92f)<.02f,"unexpected "+a[0]+" "+a[1]+" "+state());
        fl.set(null,"/no/flag"); close(); open(); run(900); check(state().equals("No signal"),"unexpected "+state()); close();
        System.out.println("PASS live levels, stale source");

        // 6b. the shared memory of the car: left only, 1 kHz, -12 dB RMS; then a closed stream
        File shm=File.createTempFile("tdm",".bin"); Class tdm=Class.forName("krypka.visualizer.VizTdm"); Field pt=tdm.getDeclaredField("PATH"); pt.setAccessible(true); pt.set(null,shm.getPath());
        java.nio.ByteBuffer m=java.nio.ByteBuffer.allocate(53248).order(java.nio.ByteOrder.LITTLE_ENDIAN); m.putInt(20,-1).putInt(24,1).putInt(28,2);
        for(int i=1;i<3;i++) for(int j=0;j<512;j++) m.putShort(160+i*16384+j*4,(short)(11640*Math.sin(j*2*Math.PI*1000/48000)));
        java.nio.file.Files.write(shm.toPath(),m.array()); VizLevels v=new VizLevels(); v.open(); Thread.sleep(600);
        check(v.read(0)==VizLevels.LIVE && Math.abs(v.left)<30 && v.right==-6000,"unexpected "+v.left+" "+v.right); int top=0; for(int i=0;i<31;i++) if(v.band[i]>v.band[top]) top=i; check(top==17,"unexpected "+top);
        m.putInt(20,2).putInt(24,-1).putInt(28,-1); java.nio.file.Files.write(shm.toPath(),m.array()); check(v.read(0)==VizLevels.LIVE && v.left==-6000,"unexpected "); Thread.sleep(2100); check(v.read(0)==VizLevels.NONE,"unexpected "); v.close(); v.close();
        pick(0); open(); run(300); check(state().equals("No signal"),"unexpected "); m.putInt(20,-1).putInt(24,1).putInt(28,2); java.nio.file.Files.write(shm.toPath(),m.array()); run(1500); a=angles(); check(state().equals("") && a[0]>.4f && a[1]<-.9f,"unexpected "+a[0]+" "+a[1]); close(); shm.delete(); pt.set(null,"/no/memory");
        System.out.println("PASS shared memory of the audio driver");

        // 6c. the key instead of Repeat on the real factory screens
        for(int id:new int[]{20094,20114,20062}) {
            MediaScreenFactory f=(MediaScreenFactory)ctx.getScreenFactory(); String old=id==20062?"skNW":"skNWRepeat";
            ScreenWidget raw=(ScreenWidget)(Object)factory(MediaScreenFactory.class).createScreen(id,0); AbstractWidget was=named(raw,old); check(was!=null,"unexpected "+old+"unexpected "+id); int views=raw.getViews().length;
            ScreenWidget s=(ScreenWidget)(Object)f.createScreen(id,0); AbstractWidget k=named(s,"visualizerKey"); check(k!=null && named(s,old)==null,"unexpected "+id);
            check(s.getViews().length==views-(id==20062?0:2),"unexpected "+views+" -> "+s.getViews().length); check(((Integer)get(k.getClass(),k,"event")).intValue()==20989,"unexpected ");
            if(id==20094) { AbstractWidget t=(AbstractWidget)k.getChildren().get(0); t.setFonts(f.getFonts(0,0)); t.setOnScreen(true); t.connected(ctx); t.managePaint(rc); save(out,"key"); t.disconnecting(); }
        }
        System.out.println("PASS key on 20094, 20114, 20062");

        // 6c2. Media settings has one more line, other screens are the firmware's; our screen comes from the factory
        MediaScreenFactory ours=(MediaScreenFactory)ctx.getScreenFactory(), stock=factory(MediaScreenFactory.class);
        List<String> more=tree(ours.createScreen(20005,0)), was5=tree(stock.createScreen(20005,0)); check(more.size()==was5.size()+1,"one line"); more.removeAll(was5); check(more.size()==1 && more.get(0).endsWith("visualizerLink:VizLink"),"line "+more);
        int same=0; for(int id=20000;id<20120;id++) { if(id==20005||id==20094||id==20114||id==20062) continue; Object a1,b1; try { a1=stock.createScreen(id,0); } catch(Throwable t) { continue; } b1=ours.createScreen(id,0); check(tree(a1).equals(tree(b1)),"screen "+id); same++; }
        check(same>40,"only "+same+" screens compared"); check(named((AbstractWidget)(Object)ours.createScreen(20900,0),"visualizer")!=null,"our screen");
        System.out.println("PASS one line in Media settings, "+same+" other screens are stock");

        // 6d. no track list: "Now playing" opens by itself, but not after BACK from there
        AbstractWidget list=named((ScreenWidget)(Object)((MediaScreenFactory)ctx.getScreenFactory()).createScreen(20114,0),"visualizerJump"), now=named((ScreenWidget)(Object)((MediaScreenFactory)ctx.getScreenFactory()).createScreen(20094,0),"visualizerJump");
        check(list!=null && now!=null && named((ScreenWidget)(Object)((MediaScreenFactory)ctx.getScreenFactory()).createScreen(20062,0),"visualizerJump")==null,"unexpected ");
        choice(223,0); choice(20005,11); choice(20398,1); track("Song","","","",0,1); fired.clear();
        list.connected(ctx); run(2600); check(fired.isEmpty(),"unexpected "); choice(20398,0); run(2600); check(fired.equals(Arrays.asList(20217)),"unexpected "+fired); list.disconnecting();
        fired.clear(); now.connected(ctx); run(4500); check(fired.isEmpty(),"unexpected "); now.disconnecting(); list.connected(ctx); run(4500); check(fired.isEmpty(),"unexpected "); list.disconnecting(); run(1600);
        list.connected(ctx); run(1000); list.disconnecting(); run(2500); check(fired.isEmpty(),"unexpected ");
        track("","","","",0,1); list.connected(ctx); run(2600); track("Song","","","",0,4); run(2200); choice(20005,1); track("Song","","","",0,1); run(2200); check(fired.isEmpty(),"unexpected "); choice(20005,11); run(2200); check(fired.size()==1,"unexpected "); list.disconnecting();
        fired.clear(); open(); run(1600); close(); list.connected(ctx); run(500); check(fired.size()==1,"unexpected "+fired); list.disconnecting();
        System.out.println("PASS no track list opens now playing");

        // 7. a missing picture stops the visualizer, not the screen
        ar.set(null,"/no/such.zip"); open(); run(200); check(state().equals("Not available") && tick()==null,"unexpected "+state()); paint(); close();
        System.out.println("PASS missing pictures");
        flag.delete(); System.exit(0);
    }
}
