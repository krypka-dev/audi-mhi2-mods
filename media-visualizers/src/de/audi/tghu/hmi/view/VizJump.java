package de.audi.tghu.hmi.view;

import krypka.visualizer.VizLog;
import de.audi.atip.timer.Timer;

/** Bluetooth player without a track list (Chrome, YouTube): the factory list screen 20114 says "No playable files" although music plays.
 *  After 2 s there it sends 20217, what a press on a track line sends, and "Now playing" 20094 opens: it does not need the list.
 *  Back from "Visualization" it goes at once: 0.15 s, only for the state machine to finish the change of screens.
 *  The second one sits on 20094 and only notes when that is left: after BACK from there the list stays. */
public final class VizJump extends IdleTimerWidget {
    private static final int PLAYING_EVENT=20217;
    private static long left, viz;
    private final boolean list;
    private boolean armed;

    public VizJump(boolean list) {
        this.list=list;
        setWidgetName("visualizerJump");
        setEvent(PLAYING_EVENT);
    }
    static void vizClosed() { viz=System.currentTimeMillis(); }
    public void connected(InitializationContext c) {
        setIdleTimeout(Math.abs(System.currentTimeMillis()-viz)<1000?150:2000);
        super.connected(c);
        armed=list && Math.abs(System.currentTimeMillis()-left)>1500;
        if(armed) restartTimer();
    }
    public void disconnecting() {
        armed=false;
        if(!list) left=System.currentTimeMillis();
        super.disconnecting();
    }
    public void fireTimer(Timer t) {
        if(!armed) return;
        if(!VizKey.noList()) { restartTimer(); return; }
        VizLog.log("no track list, open now playing");
        super.fireTimer(t);
    }
}
