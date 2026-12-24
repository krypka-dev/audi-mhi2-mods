package de.audi.tghu.hmi.view;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Vector;

/** Which values are shown. Kept in FILE as "11" (voltage, fuel); without the file both are on. Used from the HMI event thread only. */
final class StatusLineSettings {
    static final int VOLTAGE=0, FUEL=1, COUNT=2;
    static String FILE="/mnt/persist/enhanced-status-bar/settings.conf";
    private static final boolean[] on={true,true};
    private static final Vector listeners=new Vector();
    static { load(); }
    private StatusLineSettings() {}

    static boolean shown(int value) { return on[value]; }
    static boolean any() { return on[VOLTAGE] || on[FUEL]; }
    static void attach(Object l) { if(!listeners.contains(l)) listeners.addElement(l); }
    static void detach(Object l) { listeners.removeElement(l); }

    static void toggle(int value) {
        on[value]=!on[value];
        save();
        for(int i=listeners.size()-1;i>=0;i--) {
            Object l=listeners.elementAt(i);
            if(l instanceof StatusLineCell) ((StatusLineCell)l).settingsChanged();
            else ((StatusLineCheck)l).settingsChanged();
        }
    }
    /** A missing or damaged file keeps the defaults. */
    static void load() {
        try {
            FileInputStream in=new FileInputStream(FILE);
            try { for(int i=0;i<COUNT;i++) { int c=in.read(); if(c=='0' || c=='1') on[i]=c=='1'; } } finally { in.close(); }
        } catch(IOException none) {}
    }
    private static void save() {
        byte[] b={(byte)(on[VOLTAGE]?'1':'0'),(byte)(on[FUEL]?'1':'0'),(byte)'\n'};
        try {
            FileOutputStream out=new FileOutputStream(FILE);
            try { out.write(b); } finally { out.close(); }
        } catch(IOException e) { System.out.println("STATUSBAR settings not saved"); }
    }
}
