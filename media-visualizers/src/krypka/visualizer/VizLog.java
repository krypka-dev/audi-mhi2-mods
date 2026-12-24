package krypka.visualizer;

import de.audi.tghu.tools.profiling.SlogSink;

/** One line for the system log of the unit (sloginfo). */
public final class VizLog {
    private static SlogSink sink;
    private VizLog() {}
    public static synchronized void log(String s) {
        String line="VISUALIZER ".concat(s);
        System.out.println(line);
        String os=System.getProperty("os.name");
        if("Linux".equals(os) || "Mac OS X".equals(os)) return;        // the tests on a PC
        try {
            if(sink==null) sink=new SlogSink();
            sink.writeString(line);
        } catch(Throwable t) {}
    }
}
