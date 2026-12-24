package fi.hybrid.hwg;
import java.awt.*; import java.awt.geom.AffineTransform;
/** PC stand-in for the native scene graph: position, scale, rotation and depth as the factory widgets use them (InfoboxWidgetD4, RotaryWidgetD4, PlayBarWidgetD4). */
public abstract class Drawable {
    public static int alive, made;
    int x,y,px,py; float sx=1,sy=1,deg,opacity=1; boolean dead; int modulate=-1;
    { alive++; made++; }
    public void setPosition(int a,int b){ check(); x=a; y=b; }
    public int getPosX(){return x;} public int getPosY(){return y;}
    public void setScale(float a,float b){ check(); sx=a; sy=b; }
    public void setRotation(float d,int a,int b){ check(); deg=d; px=a; py=b; }
    public void setOpacity(float o){ opacity=o; }
    public void setModulateColor(int c){ modulate=c; }
    public void enableFade(boolean b){}
    void check(){ if(dead) throw new IllegalStateException("used after destroy"); }
    public void destroy(){ check(); dead=true; alive--; }
    void paint(Graphics2D g){ check(); Graphics2D h=(Graphics2D)g.create(); h.translate(x,y); if(deg!=0) h.rotate(Math.toRadians(deg),px,py); h.scale(sx,sy); draw(h); h.dispose(); }
    abstract void draw(Graphics2D g);
}
