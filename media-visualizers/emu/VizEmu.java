package de.audi.atip.statemachine;

import krypka.visualizer.VizLevels;
import java.io.File;

/** EMULATOR ONLY, compiled only by build.sh ... emu: opens the visualizer without a media source. With any Media screen shown:
 *  touch /ramdisk/visualizer-open */
final class VizEmu implements Runnable {
    static final String OPEN="/ramdisk/visualizer-open";
    private final AbstractSMM m;
    private VizEmu(AbstractSMM m) { this.m=m; }
    static void start(AbstractSMM m) {
        Thread t=new Thread(new VizEmu(m),"visualizer-emulator");
        t.setDaemon(true);
        t.start();
        krypka.visualizer.VizLog.log("EMU test entry armed");
    }
    public void run() {
        File f=new File(OPEN);
        while(true) {
            try { Thread.sleep(1000); } catch(InterruptedException e) { return; }
            if(!f.exists() || !f.delete()) continue;
            try {
                m.getFramework().getHMIService().fireSMEvent(m.terminalID,VizSm.EVENT);
                krypka.visualizer.VizLog.log("EMU open");
            } catch(RuntimeException e) { krypka.visualizer.VizLog.log("EMU open failed ".concat(String.valueOf(e))); }
        }
    }
}
