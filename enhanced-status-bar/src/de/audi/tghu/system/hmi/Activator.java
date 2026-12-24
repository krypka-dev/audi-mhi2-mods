package de.audi.tghu.system.hmi;

import de.audi.atip.activator.AbstractHMIActivator;
import de.audi.atip.hmi.view.AbstractScreenFactory;
import de.audi.atip.hmi.view.Screen;
import de.audi.tghu.system.hmi.mibhigh3d.StatusLineSystemFactory;
import de.audi.tghu.system.hmi.mibhigh3d.SystemScreenFactory;

/** Stands in for the firmware class of the same name: the same bundle, but with our screen factory. If ours fails, the stock one is used. */
public class Activator extends AbstractHMIActivator {
    private SystemScreenFactory factory;

    public Activator() { super(0,"System",System.getProperty("variant.skin","MIBHigh3D")); }

    protected AbstractScreenFactory getScreenFactory() { return factory(); }

    private SystemScreenFactory factory() {
        if(factory==null) {
            try { factory=new StatusLineSystemFactory(getFramework()); }
            catch(Throwable t) {
                de.audi.tghu.hmi.view.StatusLineLog.log("system factory failed, stock one used");
                factory=new SystemScreenFactory(getFramework());
            }
        }
        return factory;
    }
    public Screen[] getPartialPopupStubs(int terminal) { return factory().getPartialPopupStubs(terminal); }
    public Screen getPartialPopup(int terminal,int id) { return factory().getPartialPopup(terminal,id,factory()); }
}
