package de.audi.tghu.system.hmi.mibhigh3d;

import de.audi.atip.base.IFrameworkAccess;
import de.audi.atip.hmi.view.Screen;
import de.audi.tghu.hmi.view.StatusLineCell;

/** The stock factory; in the popup that carries the clock line our cell takes the place of the hidden debug cell. */
public class StatusLineSystemFactory extends SystemScreenFactory {
    private static final int STATUS_LINE=16;

    public StatusLineSystemFactory(IFrameworkAccess framework) { super(framework); }

    public Screen getPartialPopup(int terminal,int id,SystemScreenFactory f) {
        Screen s=super.getPartialPopup(terminal,id,f);
        if(id==STATUS_LINE) StatusLineCell.install(s,getFonts(7,terminal));
        return s;
    }
}
