package de.audi.tghu.hmi.view;

import de.audi.atip.hmi.event.TimerSyncer;
import de.audi.atip.hmi.view.HMIView;
import de.audi.atip.hmi.view.Screen;
import de.audi.atip.timer.Timer;
import de.audi.atip.timer.TimerListener;
import de.audi.tghu.hmi.view.d4.StatusBarWidgetD4;
import fi.hybrid.hwg.Bitmap;
import fi.hybrid.hwg.Font;
import fi.hybrid.hwg.TextElement;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;

/**
 * Battery voltage and fuel next to the clock; "---" while there is no data. Takes the slot of the firmware's debug cell, which is
 * empty on a normal unit, and still shows the debug text when the unit sends one.
 * The unit's class library is older than Java 5: no '+' on strings, no inner classes.
 */
public final class StatusLineCell extends DebugInfoCellWidget implements TimerListener {
    private static final int N=StatusLineSettings.COUNT, SLOT=47, MODEL=284;
    private static final int GROUP=16, GAP=6;                 // pixels between the two values, between icon and number
    private static final int PERIOD=5, START=40;              // seconds; the reader does not run during the boot
    private static final int[] ICON_WIDTH={26,20};
    private static final String[] WIDEST={"88.8 V","888 L"};  // the field keeps this width, so the line does not move
    static final int YELLOW=0xFFFFC800, RED=0xFFFF3B30;
    private static int seconds;

    private String drawn="";
    private Timer clock;
    private boolean ours, tried;
    private Font font, measured;
    private final int[] field=new int[N];
    private final TextElement[] text=new TextElement[N];
    private final Bitmap[] icon=new Bitmap[N];

    // --- into the firmware's status line ---
    /** Swaps the debug cell for ours, in the line itself and in the list that hands out model updates. Leaves the screen as it was on any doubt. */
    public static void install(Screen popup,Font[] fonts) {
        try {
            AbstractPartialPopupWidget s=(AbstractPartialPopupWidget)(Object)popup;
            StatusBarWidgetD4 bar=(StatusBarWidgetD4)find(s,"statusBar");
            AbstractWidget old=find(s,"statusDebugInfo");
            if(bar==null || old==null || old instanceof StatusLineCell) { System.out.println("STATUSBAR status line not as expected"); return; }
            StatusLineCell cell=new StatusLineCell();
            cell.setWidgetName("statusDebugInfo");
            cell.setAlignment(2,0,0,-1);
            cell.setFonts(fonts);
            cell.setModelID(MODEL);
            bar.add(cell,SLOT);
            for(int i=0;s.views!=null && i<s.views.length;i++) {
                HMIView[] v=s.views[i];
                for(int j=0;v!=null && j<v.length;j++) if(v[j]==old) v[j]=cell;
            }
            System.out.println("STATUSBAR cell installed");
        } catch(Throwable t) { System.out.println("STATUSBAR cell failed"); t.printStackTrace(); }
    }
    public static AbstractWidget find(AbstractWidget w,String name) {
        if(name.equals(w.getWidgetName())) return w;
        List l=w.getChildren();
        for(int i=0;l!=null && i<l.size();i++) {
            AbstractWidget x=find((AbstractWidget)l.get(i),name);
            if(x!=null) return x;
        }
        return null;
    }

    // --- values ---
    static String format(int c,double v) {
        if(Double.isNaN(v)) return c==0?"--- V":"--- L";
        return c==0?String.valueOf((float)(Math.floor(v*10+0.5)/10)).concat(" V"):String.valueOf((int)Math.floor(v+0.5)).concat(" L");
    }
    /** Battery: 12.2 V and less yellow, below 12.0 red. Fuel: 20 L and less yellow, below 10 red. Judged by the number on the screen. */
    static int color(int c,String t,int normal) {
        if(t.startsWith("---")) return normal;
        float v=Float.parseFloat(t.substring(0,t.indexOf(' ')));
        return v<(c==0?11.95f:9.5f)?RED:v<(c==0?12.25f:20.5f)?YELLOW:normal;
    }
    private static String value(int c) {
        return format(c,seconds<START?Double.NaN:c==0?CarDataReader.volts():CarDataReader.fuel());
    }
    public void fireTimer(Timer t) {
        if(t==null || t!=clock) return;
        if(seconds<START) { seconds+=PERIOD; return; }
        if(!StatusLineSettings.any() || !ours) return;
        String now=value(0).concat(value(1));
        if(now.equals(drawn)) return;
        drawn=now;
        settingsChanged();
    }
    public void cancelTimer(Timer t) {}
    void settingsChanged() {
        if(!ours) return;
        updateCellManager();
        triggerRepaint();
    }
    protected void formatInfoText(String debug) {
        ours=debug==null || debug.length()==0;
        if(!ours) super.formatInfoText(debug);
    }

    // --- drawing ---
    /** The smallest font at hand: an active mute icon leaves little room here. */
    private Font font() {
        if(font!=null) return font;
        font=parent==null?getFont(fontIndex):parent.getFont(0);
        Font[][] sets={parent==null?null:parent.getFonts(),getFonts()};
        for(int k=0;k<sets.length;k++) for(int i=0;sets[k]!=null && i<sets[k].length;i++)
            if(sets[k][i]!=null && (font==null || sets[k][i].getSize()<font.getSize())) font=sets[k][i];
        return font;
    }
    private int width() {
        Font f=font();
        if(measured!=f) {
            for(int c=0;c<N;c++) field[c]=terminal.getStringUtility().getStringWidth(WIDEST[c],f);
            measured=f;
        }
        int w=0;
        for(int c=0;c<N;c++) if(StatusLineSettings.shown(c)) w+=(w==0?0:GROUP)+ICON_WIDTH[c]+GAP+field[c];
        return w;
    }
    public int getContentWidth() {
        if(!ours) {
            int debug=super.getContentWidth();                // reads the model, which may switch to ours
            if(!ours) return debug;
        }
        return StatusLineSettings.any()?width():0;
    }
    private Bitmap load(byte[] png) {
        try { return terminal.getHWGManager().getGraphicsHWG().createBitmap(Bitmap.RGBA,new ByteArrayInputStream(png),Bitmap.FLAG_ROTATABLE_SCALABLE); }
        catch(IOException bad) { return null; }
        catch(RuntimeException bad) { return null; }
    }
    public void render(RedrawContext ctx) {
        if(!ours) { super.render(ctx); return; }
        if(!StatusLineSettings.any() || !checkComposites() || !isCompositeDirty()) return;
        if(!tried) {
            tried=true;
            icon[0]=load(StatusLineIcons.battery());
            icon[1]=load(StatusLineIcons.fuel());
        }
        Font f=font();
        width();
        int base=y+terminal.getStringUtility().calculateBaselineY(height,f,5);
        int normal=ctx.getColor(getCurrentVisState());
        int x=getX()+leftOffset;
        for(int c=0;c<N;c++) {
            if(!StatusLineSettings.shown(c)) continue;
            if(icon[c]!=null) {
                icon[c].setPosition(x,y+(height-icon[c].getHeight())/2);
                composites[compositeIndex].addDrawable(icon[c],0);
            }
            x+=ICON_WIDTH[c]+GAP;
            String t=value(c);
            text[c]=initializeTextElement(text[c],f,t);
            text[c].setColor(color(c,t,normal));
            text[c].setPosition(x,base);
            composites[compositeIndex].addDrawable(text[c],0);
            x+=field[c]+GROUP;
        }
    }

    // --- life ---
    public void connected(InitializationContext c) {
        super.connected(c);
        StatusLineSettings.attach(this);
        stopClock();
        try {
            clock=new Timer("Enhanced status bar",PERIOD*1000L,false,new TimerSyncer(this));
            clock.restart();
        } catch(RuntimeException e) { clock=null; System.out.println("STATUSBAR no timer"); }
    }
    private void stopClock() {
        Timer old=clock;
        clock=null;
        if(old!=null) old.cancel();
    }
    public void disconnecting() {
        HWGManager m=terminal.getHWGManager();
        stopClock();
        StatusLineSettings.detach(this);
        super.disconnecting();
        for(int c=0;c<N;c++) {
            if(text[c]!=null) m.destroyDrawable(text[c]);
            if(icon[c]!=null) m.destroyDrawable(icon[c]);
            text[c]=null; icon[c]=null;
        }
        measured=font=null; drawn="";
        tried=ours=false;
    }
}
