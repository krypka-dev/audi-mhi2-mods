package de.audi.tghu.media.hmi;

import de.audi.atip.activator.AbstractHMIActivator;
import de.audi.atip.hmi.view.AbstractScreenFactory;
import de.audi.atip.hmi.view.Screen;
import de.audi.tghu.media.hmi.mibhigh3d.VisualizerMediaFactory;
import de.audi.tghu.media.hmi.mibhigh3d.MediaScreenFactory;

/** Stands in for the firmware class of the same name: the same bundle, but with our screen factory. If ours fails, the stock one is used. */
public class Activator extends AbstractHMIActivator {
    private MediaScreenFactory factory;

    public Activator() { super(2,"Media",System.getProperty("variant.skin","MIBHigh3D")); }

    protected AbstractScreenFactory getScreenFactory() { return factory(); }

    private MediaScreenFactory factory() {
        if(factory==null) {
            try { factory=new VisualizerMediaFactory(getFramework()); }
            catch(Throwable t) {
                krypka.visualizer.VizLog.log("media factory failed, stock one used");
                factory=new MediaScreenFactory(getFramework());
            }
        }
        return factory;
    }
    public Screen[] getPartialPopupStubs(int terminal) { return factory().getPartialPopupStubs(terminal); }
    public Screen getPartialPopup(int terminal,int id) { return factory().getPartialPopup(terminal,id,factory()); }
}
