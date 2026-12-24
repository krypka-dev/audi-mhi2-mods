package fi.hybrid.hwg;
import java.awt.*; import java.awt.font.FontRenderContext;
public class TextElement extends Drawable { Font f; public String s; int color; static final FontRenderContext R=new FontRenderContext(null,true,true);
    TextElement(Font a,String b,int c){f=a;s=b;color=c;}
    public Font getFont(){return f;} public void setFont(Font a){f=a;} public void setColor(int c){color=c;} public void setString(String t){s=t;}
    static String cut(Font f,String s,int w){ if(f.f.getStringBounds(s,R).getWidth()<=w) return s; while(s.length()>0 && f.f.getStringBounds(s+"…",R).getWidth()>w) s=s.substring(0,s.length()-1); return s+"…"; }
    public void setStringTruncateEllipsis(String t,int w){s=cut(f,t,w);}
    public int getWidth(){return (int)Math.ceil(f.f.getStringBounds(s,R).getWidth());}
    void draw(Graphics2D g){ g.setFont(f.f); g.setColor(new Color(color,true)); g.drawString(s,0,0); } }
