package de.audi.tghu.settings.hmi.mibhigh3d;

import de.audi.atip.base.IFrameworkAccess;
import de.audi.atip.hmi.view.HMIView;
import de.audi.atip.hmi.view.Screen;
import de.audi.tghu.hmi.view.AbstractWidget;
import de.audi.tghu.hmi.view.AdvancedSettingsLink;
import de.audi.tghu.hmi.view.LabelCellWidget;
import de.audi.tghu.hmi.view.ScreenWidget;
import de.audi.tghu.hmi.view.StatusLineCell;
import de.audi.tghu.hmi.view.StatusLineCheck;
import de.audi.tghu.hmi.view.d4.BorderWidgetD4;
import de.audi.tghu.hmi.view.d4.CursorBarWidgetD4;
import de.audi.tghu.hmi.view.d4.MenuWidgetD4;
import de.audi.tghu.hmi.view.d4.ScrollBarWidgetD4;
import de.audi.tghu.hmi.view.d4.SubtitleWidgetD4;

/**
 * The stock factory plus one line on Setup MMI, "Advanced settings", and the screen behind it.
 * That screen takes the id of the firmware's "Smart display" setup, which these cars do not use: the way in, BACK and MENU
 * are the firmware's own, no state machine is changed.
 */
public class AdvancedSettingsFactory extends SettingsScreenFactory {
    private static final int SETUP=110024, ADVANCED=110094, OPEN_ADVANCED=110212;

    public AdvancedSettingsFactory(IFrameworkAccess framework) { super(framework); }

    protected Screen createScreen(int id,int terminal) {
        if(id==ADVANCED) {
            try { return advanced(terminal); }
            catch(Throwable t) { de.audi.tghu.hmi.view.StatusLineLog.log("advanced settings screen failed"); t.printStackTrace(); de.audi.tghu.hmi.view.StatusLineLog.log(String.valueOf(t)); }
        }
        Screen s=super.createScreen(id,terminal);
        if(id==SETUP) {
            try {
                AbstractWidget menu=StatusLineCell.find((AbstractWidget)(Object)s,"menu");
                if(menu!=null) menu.add(new AdvancedSettingsLink("Advanced settings",OPEN_ADVANCED));
                de.audi.tghu.hmi.view.StatusLineLog.log(menu!=null?"setup line added":"no menu on Setup MMI");
            } catch(Throwable t) { de.audi.tghu.hmi.view.StatusLineLog.log("setup line failed"); t.printStackTrace(); de.audi.tghu.hmi.view.StatusLineLog.log(String.valueOf(t)); }
        }
        return s;
    }

    private static int[] range(int from,int to) {
        int[] a=new int[to-from+1];
        for(int i=0;i<a.length;i++) a[i]=from+i;
        return a;
    }
    private static LabelCellWidget heading(String name,String text) {
        LabelCellWidget l=new LabelCellWidget();
        l.setWidgetName(name);
        l.setAlignment(2,0,0,-1);
        l.setText(text);
        return l;
    }
    /** Geometry, pictures and conditions are those of the firmware's settings lists. */
    private Screen advanced(int n) {
        LabelCellWidget title=heading("subtitleText","Advanced settings");
        title.setFonts(getFonts(3,n));
        title.setDepth(50);
        SubtitleWidgetD4 sub=new SubtitleWidgetD4(0,53,800,75);
        sub.setWidgetName("subTitle");
        sub.setFonts(getFonts(2,n));
        sub.setColors(getColorArray(5));
        sub.setBitmaps(new int[]{8117,8118});
        sub.add(title,0);
        sub.add(heading("breadcrumbText","Setup MMI"),1);

        ScrollBarWidgetD4 scroll=new ScrollBarWidgetD4(16,114,60,264);
        scroll.setWidgetName("scrollBar");
        scroll.setMinimumLength(30);
        scroll.setMaximumLength(200);
        scroll.setColors(getColorArray(5));
        scroll.setXRtl(708);
        CursorBarWidgetD4 cursor=new CursorBarWidgetD4(41,104,739,285);
        cursor.setWidgetName("cursorBar");
        cursor.setColors(getColorArray(5));
        cursor.setBitmaps(range(8081,8106));
        cursor.setBitmapsRtl(new int[]{9008,9009,9010,9011,9012,9013,9014,9015,9016,9017,9018,8092,8093,9019,9020,9021,9022,9023,9024,9025,9026,9027,9028,9029,8105,8106});
        cursor.setXRtl(20);
        MenuWidgetD4 menu=new MenuWidgetD4(79,123,607,250);
        menu.setWidgetName("menu");
        menu.setToolTipTime(10000);
        menu.setColors(getColorArray(5));
        menu.setXRtl(62);
        menu.add(scroll);
        menu.add(cursor);
        menu.add(new StatusLineCheck(0));
        menu.add(new StatusLineCheck(1));

        BorderWidgetD4 border=new BorderWidgetD4(0,0,800,396);
        border.setWidgetName("border");
        border.setBitmaps(range(8010,8045));
        border.add(sub);
        border.add(menu);
        int[] corners={9,0,7,8,4,14};
        AbstractWidget[] ref=new AbstractWidget[corners.length];
        for(int i=0;i<ref.length;i++) ref[i]=getRefWidget(n,corners[i],this);

        ScreenWidget s=new ScreenWidget(ADVANCED);
        s.setScreenFactory(this);
        s.setDefaultSK(11);
        s.setFonts(getFonts(0,n));
        s.setColors(getColorArray(5));
        s.setUseForMainWizardPreview(false);
        s.setMainWizardPreviewBehaviour(1);
        s.setViews(new int[0],new HMIView[0][]);
        s.setModelIDs(new int[0]);
        s.setEventIDs(new int[0]);
        AbstractWidget[] w=refWidgets[n];
        s.setConditionWidgets(new int[]{-1,247,277,60000},new AbstractWidget[][]{
            {w[6],w[5],w[2],w[1],w[0],w[0]},{w[0],w[0]},{w[1],w[0],w[0]},{w[3]}});
        s.add(border);
        for(int i=0;i<ref.length;i++) s.add(ref[i]);
        de.audi.tghu.hmi.view.StatusLineLog.log("advanced settings built");
        return s;
    }
}
