package de.audi.tghu.hmi.view;

import de.audi.atip.base.IFrameworkAccess;
import de.audi.atip.hmi.HMIService;
import de.audi.atip.hmi.view.*;
import de.audi.atip.log.*;
import fi.hybrid.hwg.Font;
import java.lang.reflect.*;
import java.util.*;

/** The firmware's own screen factories with and without the module: what changes on a screen, and that nothing else does. */
public class ScreenTest {
    static sun.misc.Unsafe U;
    static void ok(boolean c,String s) { if(!c) throw new AssertionError(s); }
    static Object any(Class<?> c) {
        return Proxy.newProxyInstance(ScreenTest.class.getClassLoader(),new Class<?>[]{c},(p,m,a)->{
            Class<?> r=m.getReturnType();
            if(m.getName().equals("equals")) return p==a[0];
            if(m.getName().equals("hashCode")) return 1;
            if(r==LogChannel.class) return NullLogChannel.getInstance();
            if(r==String.class) return "";
            if(r.isInterface() && r.getName().startsWith("de.audi")) return any(r);
            if(r.getName().startsWith("de.audi")) { for(Field f:r.getDeclaredFields()) if(f.getType()==r && Modifier.isStatic(f.getModifiers())) { f.setAccessible(true); if(f.get(null)!=null) return f.get(null); } return U.allocateInstance(r); }
            return r==boolean.class?(Object)false:r==int.class?(Object)0:r==long.class?(Object)0L:r==float.class?(Object)0f:null;
        });
    }
    static void fonts(String pkg) throws Exception {
        Class<?> c=Class.forName(pkg+".FontFactory");
        Field f=c.getDeclaredField("fontArrays"); f.setAccessible(true);
        Font[][] a=(Font[][])f.get(null);
        for(int i=0;i<a.length;i++) a[i]=new Font[]{(Font)U.allocateInstance(Font.class)};
    }
    /** Every widget with its place in the tree. */
    static void tree(AbstractWidget w,String at,List<String> out) {
        String me=at+"/"+w.getWidgetName()+":"+w.getClass().getSimpleName();
        out.add(me);
        List<?> l=w.getChildren();
        for(int i=0;l!=null && i<l.size();i++) tree((AbstractWidget)l.get(i),me+"["+i+"]",out);
    }
    static List<String> tree(Screen s) { List<String> l=new ArrayList<>(); tree((AbstractWidget)(Object)s,"",l); return l; }
    static Screen screen(Object factory,int id) throws Exception {
        for(Class<?> c=factory.getClass();;c=c.getSuperclass()) try {
            Method m=c.getDeclaredMethod("createScreen",int.class,int.class); m.setAccessible(true); return (Screen)m.invoke(factory,id,0);
        } catch(NoSuchMethodException up) {}
    }
    static Object activated(String cls,IFrameworkAccess fw) throws Exception {
        Object a=Class.forName(cls).getDeclaredConstructor().newInstance();
        for(Class<?> c=a.getClass();c!=null;c=c.getSuperclass()) for(Field f:c.getDeclaredFields()) if(f.getType()==IFrameworkAccess.class) { f.setAccessible(true); f.set(a,fw); }
        Method m=a.getClass().getDeclaredMethod("getScreenFactory"); m.setAccessible(true);
        return m.invoke(a);
    }
    public static void main(String[] x) throws Exception {
        Field u=sun.misc.Unsafe.class.getDeclaredField("theUnsafe"); u.setAccessible(true); U=(sun.misc.Unsafe)u.get(null);
        IFrameworkAccess fw=(IFrameworkAccess)any(IFrameworkAccess.class);
        AbstractWidget.framework=fw; AbstractWidget.hmiService=(HMIService)any(HMIService.class);
        fonts("de.audi.tghu.system.hmi.mibhigh3d"); fonts("de.audi.tghu.settings.hmi.mibhigh3d");

        // status line: the only difference is the class of one cell, at the same place
        Object sys=activated("de.audi.tghu.system.hmi.Activator",fw);
        ok(sys.getClass().getSimpleName().equals("StatusLineSystemFactory"),"system factory "+sys.getClass());
        de.audi.tghu.system.hmi.mibhigh3d.SystemScreenFactory stock=new de.audi.tghu.system.hmi.mibhigh3d.SystemScreenFactory(fw), ours=(de.audi.tghu.system.hmi.mibhigh3d.SystemScreenFactory)sys;
        Screen line=ours.getPartialPopup(0,16,ours);
        List<String> was=tree(stock.getPartialPopup(0,16,stock)), now=tree(line);
        ok(was.stream().filter(s->s.endsWith(":DebugInfoCellWidget")).count()==1,"one debug cell in the firmware");
        List<String> want=new ArrayList<>(); for(String s:was) want.add(s.replace("statusDebugInfo:DebugInfoCellWidget","statusDebugInfo:StatusLineCell"));
        ok(want.equals(now),"other widgets changed\n"+want+"\n"+now);
        int hits=0; AbstractPartialPopupWidget s=(AbstractPartialPopupWidget)(Object)line; AbstractWidget cell=StatusLineCell.find(s,"statusDebugInfo");
        for(HMIView[] v:s.views) for(HMIView w:v) { ok(w==null || w.getClass()!=DebugInfoCellWidget.class,"the old cell still gets the updates"); if(w==(Object)cell) hits++; }
        ok(hits==1 && cell.getModelID()==284,"our cell gets the updates of model 284: "+hits);
        for(int id:new int[]{0,1,5,10,14}) ok(tree(stock.getPartialPopup(0,id,stock)).equals(tree(ours.getPartialPopup(0,id,ours))),"popup "+id);
        System.out.println("PASS status line: one cell replaced at its place, "+now.size()+" widgets, the rest is stock");

        // Setup MMI: one more line, the last one; and our screen
        Object set=activated("de.audi.tghu.settings.hmi.Activator",fw), plain=new de.audi.tghu.settings.hmi.mibhigh3d.SettingsScreenFactory(fw);
        ok(set.getClass().getSimpleName().equals("AdvancedSettingsFactory"),"settings factory "+set.getClass());
        was=tree(screen(plain,110024)); now=tree(screen(set,110024));
        List<String> more=new ArrayList<>(now); more.removeAll(was);
        ok(now.size()==was.size()+1 && more.size()==1 && more.get(0).endsWith("advancedSettings:AdvancedSettingsLink"),"Setup MMI "+more);
        ScreenWidget adv=(ScreenWidget)(Object)screen(set,110094);
        { AbstractWidget menu=StatusLineCell.find(adv,"menu"); int n=0; for(Object o:menu.getChildren()) if(o instanceof StatusLineCheck) n++; ok(n==2,"two check boxes, not "+n); }
        for(int id:new int[]{110014,110034,110095}) ok(tree(screen(plain,id)).equals(tree(screen(set,id))),"screen "+id);
        System.out.println("PASS Setup MMI has one more line, Advanced settings has two check boxes, the rest is stock");

        // the choice survives a restart
        java.io.File f=java.io.File.createTempFile("esb",".conf"); StatusLineSettings.FILE=f.getPath();
        StatusLineSettings.toggle(1); ok(StatusLineSettings.shown(0) && !StatusLineSettings.shown(1),"fuel off");
        ok(new String(java.nio.file.Files.readAllBytes(f.toPath())).equals("10\n"),"file");
        java.nio.file.Files.write(f.toPath(),"01\n".getBytes()); StatusLineSettings.load(); ok(!StatusLineSettings.shown(0) && StatusLineSettings.shown(1),"read back");
        java.nio.file.Files.write(f.toPath(),"??".getBytes()); StatusLineSettings.load(); ok(!StatusLineSettings.shown(0) && StatusLineSettings.shown(1),"a damaged file changes nothing"); f.delete();
        System.out.println("PASS settings are kept");
    }
}
