package de.audi.tghu.hmi.view;

import krypka.visualizer.VizLevels;
import fi.hybrid.hwg.Composite;

/** One picture of the visualizer. build() makes the drawables once, step() counts, draw() only moves what step() changed. */
abstract class VizMode {
    abstract String title();
    abstract void build(VizWidget w,Composite root);
    /** signal = VizLevels.NONE, DEMO or LIVE; dt in ms. Returns whether draw() has anything to do. */
    abstract boolean step(VizLevels v,int signal,VizTrack track,int dt);
    abstract void draw();
    /** The grey line in the corner: the picture says itself what it is missing. */
    String missing(int signal,VizTrack track) { return signal==VizLevels.NONE?"No signal":""; }

    /** The share of the way to the target covered in dt, time constant tau. */
    static float part(int dt,int tau) { return (float)dt/(tau+dt); }
}
