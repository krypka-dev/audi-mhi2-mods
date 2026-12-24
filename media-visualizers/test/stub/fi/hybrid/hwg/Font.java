package fi.hybrid.hwg;
public class Font { final java.awt.Font f; final int size; static final java.awt.Canvas C=null;
    public Font(String n,int style,int s){size=s;f=new java.awt.Font(n,style,s);}
    public int getSize(){return size;} public int getAscent(){return size;} public int getDescent(){return size/4;} }
