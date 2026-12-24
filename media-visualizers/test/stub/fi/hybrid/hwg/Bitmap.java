package fi.hybrid.hwg;
import java.awt.*; import java.awt.image.BufferedImage;
public class Bitmap extends Drawable {
    public static final int RGBA=1; public static int decoded;
    final BufferedImage i;
    public Bitmap(BufferedImage b){i=b;}
    public int getWidth(){return i.getWidth();} public int getHeight(){return i.getHeight();}
    void draw(Graphics2D g){ g.drawImage(i,0,0,null); }
}
