package de.audi.tghu.settings.hmi;

import de.audi.atip.activator.AbstractHMIActivator;
import de.audi.atip.hmi.view.AbstractScreenFactory;
import de.audi.atip.hmi.view.Screen;
import de.audi.tghu.settings.hmi.mibhigh3d.AdvancedSettingsFactory;
import de.audi.tghu.settings.hmi.mibhigh3d.SettingsScreenFactory;

/** Stands in for the firmware class of the same name: the same bundle, but with our screen factory. If ours fails, the stock one is used. */
public class Activator extends AbstractHMIActivator {
    private SettingsScreenFactory factory;

    public Activator() { super(11,"Settings",System.getProperty("variant.skin","MIBHigh3D")); }

    protected AbstractScreenFactory getScreenFactory() { return factory(); }

    private SettingsScreenFactory factory() {
        if(factory==null) {
            try { factory=new AdvancedSettingsFactory(getFramework()); }
            catch(Throwable t) {
                de.audi.tghu.hmi.view.StatusLineLog.log("settings factory failed, stock one used");
                factory=new SettingsScreenFactory(getFramework());
            }
        }
        return factory;
    }
    public Screen[] getPartialPopupStubs(int terminal) { return factory().getPartialPopupStubs(terminal); }
    public Screen getPartialPopup(int terminal,int id) { return factory().getPartialPopup(terminal,id,factory()); }
}
