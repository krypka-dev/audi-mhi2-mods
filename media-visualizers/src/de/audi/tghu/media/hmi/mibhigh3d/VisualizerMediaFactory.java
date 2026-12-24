package de.audi.tghu.media.hmi.mibhigh3d;

import de.audi.atip.base.IFrameworkAccess;
import de.audi.atip.hmi.view.Screen;
import de.audi.atip.statemachine.VizSm;
import krypka.visualizer.VizLog;

/** The stock Media screens plus our own one; what VizScreen adds to a stock screen it adds after the firmware has built it. */
public class VisualizerMediaFactory extends MediaScreenFactory {
    public VisualizerMediaFactory(IFrameworkAccess framework) { super(framework); }

    protected Screen createScreen(int id,int terminal) {
        try { if(id==VizSm.SCREEN) return VizScreen.build(this,terminal); }
        catch(Throwable t) { VizLog.log("screen failed ".concat(String.valueOf(t))); t.printStackTrace(); }
        Screen s=super.createScreen(id,terminal);
        try { VizScreen.extend(this,s,id); }
        catch(Throwable t) { VizLog.log("stock screen kept ".concat(String.valueOf(t))); t.printStackTrace(); }
        return s;
    }
}
