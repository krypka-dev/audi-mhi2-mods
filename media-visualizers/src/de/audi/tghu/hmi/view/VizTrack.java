package de.audi.tghu.hmi.view;

import de.audi.atip.hmi.modelaccess.ChoiceModelGUI;
import de.audi.atip.hmi.modelaccess.LabelModelGUI;

/** Where the track is, from the models of the factory Media player (Bluetooth, USB, SD, jukebox).
 *  CarPlay is not here: its models carry no position. */
final class VizTrack {
    static final int ELAPSED=20136, REMAIN=20137, STATE=20439;
    /** 0..1, or -1 when the player gives no time. */
    float position=-1;
    /** Tape speed: 1 playing, 0 stopped, more while seeking, minus = backwards. */
    float speed;

    void read(int terminal) {
        try {
            position=position(text(terminal,ELAPSED),text(terminal,REMAIN));
            Object m=AbstractWidget.hmiService.getModel(terminal,STATE);
            speed=m instanceof ChoiceModelGUI?speed(((ChoiceModelGUI)m).getValue()):0;
        } catch(RuntimeException e) { position=-1; speed=0; }
    }
    private static String text(int terminal,int id) {
        Object m=AbstractWidget.hmiService.getModel(terminal,id);
        return m instanceof LabelModelGUI?((LabelModelGUI)m).getText():null;
    }
    /** The numbers the factory gives to the HMI (AbstractMediaPlayer.updateHMIPlaybackState), not DSIMediaPlayer.PLAYBACKSTATE_*:
     *  1 playing, 0 paused, 2 forward, 3 backward, 4 stopped, 5 error, -1 anything else. */
    static float speed(int state) {
        switch(state) {
            case 1: return 1;
            case 2: return 6;
            case 3: return -6;
            default: return 0;
        }
    }
    static float position(String elapsed,String remain) {
        int a=seconds(elapsed), b=seconds(remain);
        return a<0 || b<0 || a+b==0?-1:(float)a/(a+b);
    }
    /** "3:07" or "-3:07"; anything else, "-:-" included, is -1. */
    static int seconds(String s) {
        if(s==null) return -1;
        int c=s.indexOf(':'), from=s.startsWith("-")?1:0;
        if(c<=from) return -1;
        try {
            int m=Integer.parseInt(s.substring(from,c)), r=Integer.parseInt(s.substring(c+1));
            return m<0 || r<0 || r>59?-1:m*60+r;
        } catch(NumberFormatException e) { return -1; }
    }
}
