package de.audi.tghu.media.hmi.mibhigh3d;

import krypka.visualizer.VizLog;
import de.audi.atip.hmi.view.HMIView;
import de.audi.atip.hmi.view.Screen;
import de.audi.atip.statemachine.VizSm;
import de.audi.tghu.hmi.view.AbstractWidget;
import de.audi.tghu.hmi.view.LabelWidget;
import de.audi.tghu.hmi.view.ScreenWidget;
import de.audi.tghu.hmi.view.VizJump;
import de.audi.tghu.hmi.view.VizKey;
import de.audi.tghu.hmi.view.VizLink;
import de.audi.tghu.hmi.view.VizWidget;
import de.audi.tghu.hmi.view.d4.MenuWidgetD4;
import de.audi.tghu.hmi.view.d4.PlayBarWidgetD4;
import java.util.List;

/** The screen "Visualization" and its line in the factory menu "Media settings" (screen 20005). */
public final class VizScreen {
    private VizScreen() {}
    static final int SETTINGS=20005;
    // Now playing, track list, the bare Bluetooth player
    static final int PLAYING=20094, LIST=20114, BARE=20062;

    /** Media settings gets one more line, the player screens get our key and timer; any other screen is left alone. */
    static void extend(MediaScreenFactory f,Screen made,int id) {
        if(id==SETTINGS) {
            MenuWidgetD4 menu=menu((AbstractWidget)(Object)made);
            if(menu!=null) menu.add(new VizLink("Visualization",VizSm.EVENT));
            VizLog.log(menu!=null?"menu line added":"no menu on 20005");
        } else if(id==PLAYING || id==LIST || id==BARE) {
            ScreenWidget s=(ScreenWidget)(Object)made;
            boolean ok=VizKey.swap(s,id==BARE?"skNW":"skNWRepeat",f.getColorArray(2),VizSm.KEY);
            if(id!=BARE) s.add(new VizJump(id==LIST));
            VizLog.log((ok?"key on ":"no key on ").concat(String.valueOf(id)));
        }
    }
    static MenuWidgetD4 menu(AbstractWidget w) {
        if(w instanceof MenuWidgetD4) return (MenuWidgetD4)w;
        List l=w.getChildren();
        for(int i=0;l!=null && i<l.size();i++) {
            MenuWidgetD4 m=menu((AbstractWidget)l.get(i));
            if(m!=null) return m;
        }
        return null;
    }
    private static LabelWidget label(MediaScreenFactory f,int n,int x,int y,int w,int font,int align,int model) {
        LabelWidget l=new LabelWidget(x,y,w,36);
        l.setAlignment(align,5);
        l.setFonts(f.getFonts(font,n));
        l.setColors(f.getColorArray(0));
        l.setMirrored(false);
        l.setHighlighted(true);                          // white, as on the factory player screen
        if(model!=0) l.setModelID(model); else l.setText("");
        return l;
    }
    private static int[][] plain(int c) { return new int[][]{{c,c,c,c}}; }
    static Screen build(MediaScreenFactory f,int n) {
        LabelWidget title=label(f,n,236,15,328,1,2,0);
        LabelWidget state=label(f,n,600,15,180,10,3,0);
        state.setColors(plain(-6645094));
        LabelWidget name=label(f,n,60,305,680,2,2,20142);
        LabelWidget artist=label(f,n,60,341,680,11,2,20123);
        // on the paper label of the cassette
        LabelWidget paper=label(f,n,243,112,282,2,1,20142);
        paper.setColors(plain(-14343905));
        LabelWidget time=label(f,n,20,377,110,2,1,20136);
        LabelWidget left=label(f,n,670,377,110,2,3,20137);
        PlayBarWidgetD4 bar=new PlayBarWidgetD4(134,375,532,40);
        bar.setWidgetName("playBar");
        bar.setFillOffsetX(2);
        bar.setFillOffsetY(2);
        bar.setColors(f.getColorArray(15));
        bar.setBitmaps(new int[]{8184,8185,8186,8187,8188,8189,8190,8047,8552});
        bar.setModelID(20138);
        // first child: it gets the knob before the play bar
        VizWidget viz=new VizWidget(title,state,new LabelWidget[]{name},new LabelWidget[]{paper});
        ScreenWidget s=new ScreenWidget(VizSm.SCREEN);
        s.setScreenFactory(f);
        s.setDefaultSK(0);
        s.setFonts(f.getFonts(0,n));
        s.setColors(f.getColorArray(0));
        s.setUseForMainWizardPreview(false);
        s.setMainWizardPreviewBehaviour(1);
        s.setViews(new int[]{20123,20136,20137,20138,20142},new HMIView[][]{{artist},{time},{left},{bar},{name,paper}});
        s.setModelIDs(new int[0]);
        s.setEventIDs(new int[0]);
        s.add(viz);
        s.add(title);
        s.add(state);
        s.add(name);
        s.add(paper);
        s.add(artist);
        s.add(time);
        s.add(left);
        s.add(bar);
        s.add(f.getRefWidget(n,23,f));                   // place of the factory status bar: clock, source
        krypka.visualizer.VizLog.log("screen built");
        return s;
    }
}
