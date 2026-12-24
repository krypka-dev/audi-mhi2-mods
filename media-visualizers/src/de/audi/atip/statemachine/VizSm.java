package de.audi.atip.statemachine;

/** Two states and two transitions of the Media state machine (module 2), copies of the factory "repeat mode" screen of Media settings:
 *  1) settings 20120 --EVENT--> leaf in 20126. BACK (121) is handled by 20126 itself and returns to the settings.
 *  2) any Media screen 20079 --KEY--> leaf in 20126 with its own BACK: the factory transition 20197, with which the key Settings closes
 *     the settings, so it leads to the player. No audio, no mediators. */
public final class VizSm {
    private VizSm() {}
    public static final int SCREEN=20900, EVENT=20990, KEY=20989;
    static final int STATES=471, TRANS=983, SETTINGS=20120, GROUP=20126, MEDIA=20079, MODEL=124, CLOSE=20197;

    /** Called by VisualizerMediaSMM right after the firmware has filled its tables. */
    public static void extend(AbstractSMM m) {
        if(m.moduleID!=2) return;
        if(m.stateFlagList==null || m.stateFlagList.length!=STATES || m.transFlagList==null || m.transFlagList.length!=TRANS
           || m.stateSuperstateList[MODEL]!=GROUP || m.stateDHSList[127]!=20005 || m.stateTriggerEventList[SETTINGS-20000]==null
           || m.stateTriggerEventList[MEDIA-20000]==null || m.transTrgtStateList[CLOSE-20000][0]!=20358 || m.transTrgtFlagList[CLOSE-20000][0]!=32) {
            krypka.visualizer.VizLog.log("media sm tables unexpected, not extended");
            return;
        }
        state(m,null,null);
        state(m,new int[]{121},new int[]{CLOSE});
        enter(m,SETTINGS-20000,EVENT,20000+TRANS);
        enter(m,MEDIA-20000,KEY,20000+TRANS+1);
        for(int i=0;i<2;i++) {
            m.transFlagList=add(m.transFlagList,0);
            m.transTrgtStateList=add(m.transTrgtStateList,new int[]{20000+STATES+i});
            m.transTrgtFlagList=add(m.transTrgtFlagList,new int[]{64});
            if(m.transIncludeJumpEvent!=null) m.transIncludeJumpEvent=add(m.transIncludeJumpEvent,-1);
        }
        krypka.visualizer.VizLog.log("media sm extended: states 20471 20472, transitions 20983 20984");
        // emulator build only
    }
    private static void state(AbstractSMM m,int[] events,int[] trans) {
        m.stateFlagList=add(m.stateFlagList,m.stateFlagList[MODEL]);
        m.stateSuperstateList=add(m.stateSuperstateList,GROUP);
        m.stateDHSList=add(m.stateDHSList,SCREEN);
        m.stateTriggerEventList=add(m.stateTriggerEventList,events);
        m.stateOutTransList=add(m.stateOutTransList,trans);
        m.stateMediatorList=add(m.stateMediatorList,null);
        m.stateSyncTriggerList=add(m.stateSyncTriggerList,null);
        m.stateSyncExitTriggerList=add(m.stateSyncExitTriggerList,null);
        m.stateSyncTargetList=add(m.stateSyncTargetList,null);
    }
    private static void enter(AbstractSMM m,int s,int event,int trans) {
        m.stateTriggerEventList[s]=add(m.stateTriggerEventList[s],event);
        m.stateOutTransList[s]=add(m.stateOutTransList[s],trans);
    }
    private static int[] add(int[] a,int v) {
        int[] b=new int[a.length+1];
        System.arraycopy(a,0,b,0,a.length);
        b[a.length]=v;
        return b;
    }
    private static int[][] add(int[][] a,int[] v) {
        if(a==null) return null;
        int[][] b=new int[a.length+1][];
        System.arraycopy(a,0,b,0,a.length);
        b[a.length]=v;
        return b;
    }
}
