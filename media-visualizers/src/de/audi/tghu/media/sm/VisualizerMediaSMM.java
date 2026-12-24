package de.audi.tghu.media.sm;

import de.audi.atip.base.IFrameworkAccess;
import de.audi.atip.statemachine.VizSm;

/** The stock Media state machine with the two states of the visualizer added to its tables. */
public class VisualizerMediaSMM extends MediaSMM {
    public VisualizerMediaSMM(IFrameworkAccess framework,int terminal,String name) { super(framework,terminal,name); }
    protected void init() {
        super.init();
        VizSm.extend(this);
    }
}
