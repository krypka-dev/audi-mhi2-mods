package de.audi.tghu.media.sm;

import de.audi.atip.activator.AbstractSMMActivator;
import krypka.visualizer.VizLog;

/** Stands in for the firmware class of the same name: the same state machines for the same terminals, but ours. If ours fails, the stock one is used. */
public class Activator extends AbstractSMMActivator {
    private MediaSMM machine(int terminal,String name) {
        try { return new VisualizerMediaSMM(framework,terminal,name); }
        catch(Throwable t) {
            VizLog.log("state machine failed, stock one used");
            return new MediaSMM(framework,terminal,name);
        }
    }
    public void init() {
        smmList=new MediaSMM[7];
        if(framework.isFrontMU()) {
            smmList[0]=machine(0,"main");
            if(framework.isDualView()) smmList[2]=machine(2,"frontPassenger");
        } else {
            smmList[3]=machine(3,"rearSeatLeft");
            if("enabled".equalsIgnoreCase(System.getProperty("media.mui.rightterminal","enabled"))) smmList[4]=machine(4,"rearSeatRight");
        }
        reqActionProxies=MediaSMMActions.REQUIRED_ACTION_PROXY_MODULE_IDS;
    }
}
