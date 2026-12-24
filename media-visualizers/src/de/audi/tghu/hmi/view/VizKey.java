package de.audi.tghu.hmi.view;

import de.audi.atip.hmi.modelaccess.ChoiceModelGUI;
import de.audi.atip.hmi.modelaccess.LabelModelGUI;
import de.audi.atip.hmi.view.HMIView;
import de.audi.tghu.hmi.view.d4.SoftKeyWidgetD4;
import java.util.List;

/** The upper left soft key of the Media player screens: "Visualization" instead of "Repeat".
 *  The factory key leaves the tree but not the lists of the screen: the conditions there cast by place and may go on setting it, unseen. */
public final class VizKey {
    private VizKey() {}

    /** Swaps the widget called name for our key; false = not found, nothing changed. */
    public static boolean swap(ScreenWidget s,String name,int[][] colors,int event) {
        AbstractWidget old=find(s,name);
        AbstractWidget parent=old==null?null:old.parent;
        List l=parent==null?null:parent.getChildren();
        int at=l==null?-1:l.indexOf(old);
        if(at<0) return false;
        LabelWidget text=new LabelWidget(21,11,208,44);
        text.setWidgetName("visualizerKeyLabel");
        text.setAlignment(1,5);
        text.setText("Visualization");
        text.setColors(colors);
        text.setChainedAction(8,1024);
        text.setMirrored(false);
        SoftKeyWidgetD4 key=new SoftKeyWidgetD4(16,55,208,44);
        key.setWidgetName("visualizerKey");
        key.setListenEvent(9);
        key.setBitmaps(new int[]{8000,8000,8000,8000,8000});
        key.setEvent(event);
        key.add(text);
        key.setParent(parent);
        l.set(at,key);
        // the button and the icon of "Repeat" get no model any more
        for(int i=0;s.views!=null && i<s.views.length;i++)
            for(int j=0;s.views[i]!=null && j<s.views[i].length;j++)
                if(s.views[i][j] instanceof AbstractWidget && inside((AbstractWidget)s.views[i][j],old)) { s.views[i]=new HMIView[0]; break; }
        return true;
    }
    private static boolean inside(AbstractWidget w,AbstractWidget top) {
        for(;w!=null;w=w.parent) if(w==top) return true;
        return false;
    }
    static AbstractWidget find(AbstractWidget w,String name) {
        if(name.equals(w.getWidgetName())) return w;
        List l=w.getChildren();
        for(int i=0;l!=null && i<l.size();i++) {
            AbstractWidget x=find((AbstractWidget)l.get(i),name);
            if(x!=null) return x;
        }
        return null;
    }

    /** The very condition of the factory text "No playable files", for Bluetooth with a known track that is not stopped or broken. */
    static boolean noList() {
        if(!"0".equals(value(20398)) || !"11".equals(value(20005))) return false;
        String s=value(20439);
        if(s.equals("4") || s.equals("5") || s.equals("?")) return false;
        Object t=AbstractWidget.hmiService.getModel(0,20142);
        String n=t instanceof LabelModelGUI?((LabelModelGUI)t).getText():null;
        return n!=null && n.length()>0;
    }
    private static String value(int id) {
        Object m=AbstractWidget.hmiService.getModel(0,id);
        return m instanceof ChoiceModelGUI?String.valueOf(((ChoiceModelGUI)m).getValue()):"?";
    }
}
