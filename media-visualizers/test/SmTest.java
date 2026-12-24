package de.audi.atip.statemachine;
import java.lang.reflect.*;
/** The real tables of MediaSMM with VizSm: way in from Media settings, BACK to them, everything else untouched. The way is checked on the tables, not by the engine. */
public class SmTest {
    static AbstractSMM load(Class c) throws Exception {
        Field u=sun.misc.Unsafe.class.getDeclaredField("theUnsafe"); u.setAccessible(true);
        AbstractSMM m=(AbstractSMM)((sun.misc.Unsafe)u.get(null)).allocateInstance(c);
        Field f=AbstractSMM.class.getDeclaredField("moduleID"); f.setAccessible(true); f.setInt(m,2);
        Method i=m.getClass().getDeclaredMethod("init"); i.setAccessible(true); i.invoke(m); return m;
    }
    static int[] way(AbstractSMM m,int state,int ev) { int[] e=m.stateTriggerEventList[state-20000]; int r=-1; for(int i=0;i<e.length;i++) if(e[i]==ev) { check(r<0,"unexpected "); r=m.stateOutTransList[state-20000][i]; } check(r>=0,state+"unexpected "+ev); return new int[]{m.transTrgtStateList[r-20000][0],m.transTrgtFlagList[r-20000][0]}; }
    static void check(boolean b,String s) { if(!b) throw new AssertionError(s); }
    public static void main(String[] a) throws Exception {
        AbstractSMM old=load(de.audi.tghu.media.sm.MediaSMM.class), m=load(de.audi.tghu.media.sm.VisualizerMediaSMM.class);
        int s=m.stateFlagList.length-1; check(s==472,"unexpected "+s); s=471;
        for(Object x:new Object[]{m.stateSuperstateList,m.stateDHSList,m.stateTriggerEventList,m.stateOutTransList,m.stateMediatorList,m.stateSyncTriggerList,m.stateSyncExitTriggerList,m.stateSyncTargetList}) check(x==null || Array.getLength(x)==473,"unexpected ");
        for(Object x:new Object[]{m.transFlagList,m.transTrgtStateList,m.transTrgtFlagList}) check(Array.getLength(x)==985,"unexpected ");
        int[] w=way(m,20120,VizSm.EVENT); check(w[0]==20471 && w[1]==64,"unexpected "); check(m.stateDHSList[s]==20900,"unexpected ");
        w=way(m,m.stateSuperstateList[s],121); check(w[0]==20126 && w[1]==32,"unexpected "); w=way(m,20126,2); check(w[0]==20120 && w[1]==16,"unexpected "); check(m.stateDHSList[127]==20005 && m.stateSuperstateList[127]==20120,"unexpected ");
        w=way(m,20079,VizSm.KEY); check(w[0]==20472 && w[1]==64,"unexpected "); check(m.stateDHSList[472]==20900 && m.stateSuperstateList[472]==20126,"unexpected ");
        w=way(m,20472,121); int[] close=way(old,20423,134); check(java.util.Arrays.equals(w,close),"unexpected "); check(m.stateTriggerEventList[79].length==old.stateTriggerEventList[79].length+1,"unexpected ");
        for(int q=0;q<471;q++) { int[] e=old.stateTriggerEventList[q]; if(e!=null) for(int x:e) check(x!=VizSm.EVENT && x!=VizSm.KEY,"unexpected "); check(old.stateDHSList[q]!=VizSm.SCREEN,"unexpected ");
            check(m.stateFlagList[q]==old.stateFlagList[q] && m.stateSuperstateList[q]==old.stateSuperstateList[q] && (q==120 || q==79 || java.util.Arrays.equals(m.stateTriggerEventList[q],e)),"unexpected "+q); }
        VizSm.extend(m); check(m.stateFlagList.length==473,"unexpected ");
        w=way(old,20022,20217); check(w[0]==20015 && old.stateDHSList[23]==20094 && old.stateSuperstateList[23]==20015,"unexpected "); for(int q=19,k=0;q!=22;q=old.stateSuperstateList[q]-20000) check(k++<5,"unexpected ");
        // getDeclaredMethods links the class, with -Xverify:all that is the bytecode check against the factory library
        for(String c:new String[]{"de.audi.tghu.media.sm.Activator","de.audi.tghu.media.sm.VisualizerMediaSMM","de.audi.tghu.media.hmi.Activator","de.audi.tghu.media.hmi.mibhigh3d.VisualizerMediaFactory","de.audi.tghu.hmi.view.VizLink","de.audi.atip.statemachine.VizSm","krypka.visualizer.VizLevels","de.audi.tghu.media.hmi.mibhigh3d.VizScreen","de.audi.tghu.hmi.view.VizWidget","de.audi.tghu.hmi.view.VizMode","de.audi.tghu.hmi.view.VizMeter","de.audi.tghu.hmi.view.VizSpectrum","de.audi.tghu.hmi.view.VizTape","de.audi.tghu.hmi.view.VizTrack","de.audi.tghu.hmi.view.VizKey","de.audi.tghu.hmi.view.VizJump","krypka.visualizer.VizLog","krypka.visualizer.VizTdm"}) Class.forName(c,false,SmTest.class.getClassLoader()).getDeclaredMethods();
        System.out.println("PASS state machine, bytecode of 18 classes verified");
    }
}
