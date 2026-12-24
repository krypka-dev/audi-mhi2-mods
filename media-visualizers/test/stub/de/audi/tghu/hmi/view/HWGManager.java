package de.audi.tghu.hmi.view;
import fi.hybrid.hwg.Bitmap; import fi.hybrid.hwg.Composite; import fi.hybrid.hwg.Drawable; import fi.hybrid.hwg.Graphics; import fi.hybrid.hwg.TextElement; import java.awt.Color; import java.awt.Graphics2D; import java.awt.RenderingHints; import java.awt.image.BufferedImage;
public class HWGManager {
    public final Composite root; final Graphics g=new Graphics(); final Layout layout;
    public HWGManager(Layout l){ layout=l; root=g.createComposite(800,480); }
    public Composite getComposite(int w,int h){ return g.createComposite(w,h); }
    public void addDrawable(Drawable d,int z,int parent){ root.addDrawable(d,z); }
    public void releaseDrawable(Drawable d,int parent){ root.removeDrawable(d); }
    public Composite getContainerComposite(int n){ return root; }
    public void destroyDrawable(Drawable d){ root.removeDrawable(d); d.destroy(); }
    public Graphics getGraphicsHWG(){ return g; }
    public Layout getLayout(){ return layout; }
    public TextElement createTextElementTruncateEllipsis(fi.hybrid.hwg.Font f,String s,int c,int w){ return g.createTextElementTruncateEllipsis(f,s,c,w); }
    public void setStringTruncateEllipsis(TextElement t,String s,int w){ t.setStringTruncateEllipsis(s,w); }
    // the factory pictures of the play bar are not in lsd.jar: plain shapes of about the same size
    final java.util.Map<Integer,Bitmap> cache=new java.util.HashMap<>();
    public Bitmap getBitmap(int id,int a,boolean b,int c){ return cache.computeIfAbsent(id,k->{
        int w=k==8190?18:k==8185||k==8188?1:3, h=k==8190?18:k>=8187&&k<=8189?8:12;
        BufferedImage i=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB); Graphics2D q=i.createGraphics(); q.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        if(k>=8184&&k<=8186){ q.setColor(new Color(0x8a8a8a)); q.fillRect(0,0,w,1); q.fillRect(0,h-1,w,1); if(k!=8185) q.fillRect(k==8184?0:w-1,0,1,h); }
        else if(k>=8187&&k<=8189){ q.setColor(new Color(0xffaa06)); q.fillRect(0,0,w,h); }
        return new Bitmap(i); }); }
}
