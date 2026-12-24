package de.audi.tghu.media.hmi.mibhigh3d;
import fi.hybrid.hwg.Font;
public class FontFactory { static final int[] S={28,28,25,27,27,25,28,28,28,88,18,22};
    public static Font[] getFonts(int n,int t,de.audi.atip.base.IFrameworkAccess f){ return new Font[]{new Font("Fira Sans",n==1?1:0,S[n])}; } }
