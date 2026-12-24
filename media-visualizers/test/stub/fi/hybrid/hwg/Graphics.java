package fi.hybrid.hwg;
import java.io.*;
public class Graphics {
    public Composite createComposite(int w,int h){ return new Composite(w,h); }
    public Bitmap createBitmap(int f,InputStream in,int flags) throws IOException { Bitmap.decoded++; return new Bitmap(javax.imageio.ImageIO.read(in)); }
    public TextElement createTextElementTruncateEllipsis(Font f,String s,int c,int w){ return new TextElement(f,TextElement.cut(f,s,w),c); }
}
