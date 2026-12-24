package fi.hybrid.hwg;
import java.awt.*; import java.util.*;
public class Composite extends Drawable {
    final int w,h; final java.util.List<Drawable> kids=new ArrayList<>(); final Map<Drawable,Integer> depth=new IdentityHashMap<>();
    Composite(int a,int b){w=a;h=b;}
    public int getWidth(){return w;} public int getHeight(){return h;}
    public boolean addDrawable(Drawable d,int z){ check(); d.check(); if(!kids.contains(d)) kids.add(d); depth.put(d,z); return true; }
    public boolean removeDrawable(Drawable d){ depth.remove(d); return kids.remove(d); }
    public void clearDrawables(){ check(); kids.clear(); depth.clear(); }
    void draw(Graphics2D g){ g.clipRect(0,0,w,h); java.util.List<Drawable> l=new ArrayList<>(kids); l.sort((a,b)->depth.get(b)-depth.get(a)); for(Drawable d:l) d.paint(g); }
    public void render(Graphics2D g){ paint(g); }
}
