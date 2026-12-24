package de.audi.tghu.hmi.view;

import java.io.*;
import java.nio.file.Files;

/** CarDataReader against a made-up /proc, and the numbers and colours of the cell. */
public class ReaderTest {
    static void ok(boolean c,String s) { if(!c) throw new AssertionError(s); }
    static void put(File f,int off,byte[] b) throws IOException { try(RandomAccessFile r=new RandomAccessFile(f,"rw")) { r.seek(off); r.write(b); } }
    static void le(byte[] b,int o,int v) { for(int i=0;i<4;i++) b[o+i]=(byte)(v>>8*i); }
    static int data(int i) { return CarDataReader.FROM+i*32+CarDataReader.DATA; }
    static void is(int c,double v,String text,int color) {
        String t=StatusLineCell.format(c,v);
        ok(t.equals(text) && StatusLineCell.color(c,t,7)==color,v+" gives "+t);
    }
    public static void main(String[] a) throws Exception {
        int y=StatusLineCell.YELLOW, r=StatusLineCell.RED;
        is(0,Double.NaN,"--- V",7); is(0,14.84,"14.8 V",7); is(0,12.3,"12.3 V",7); is(0,12.2,"12.2 V",y); is(0,12.0,"12.0 V",y); is(0,11.9,"11.9 V",r);
        is(1,Double.NaN,"--- L",7); is(1,60,"60 L",7); is(1,21,"21 L",7); is(1,20,"20 L",y); is(1,10,"10 L",y); is(1,9,"9 L",r); is(1,0,"0 L",r);

        File d=Files.createTempDirectory("esb").toFile();
        CarDataReader.PROC=d+"/proc"; CarDataReader.CAR=d+"/car"; CarDataReader.ENV=d+"/Env"; CarDataReader.STATUS=d+"/status"; CarDataReader.PERIOD=300;
        byte[] car=new byte[4096], env=new byte[4096], m=new byte[CarDataReader.SIZE], volt=new byte[12]; car[0]=1; env[0]=2;
        int[] id={0x100,0x105,0x3C3,0x6B2,0x6B7}, at={4,5,18,37,39};
        for(int i=0;i<41;i++) { le(m,i*32,CarDataReader.CLASS); le(m,i*32+4,i); }
        for(int k=0;k<5;k++) le(m,at[k]*32+10,id[k]);
        ok(CarDataReader.find(m)!=null,"41 frames"); byte[] twice=m.clone(); le(twice,41*32,CarDataReader.CLASS); ok(CarDataReader.find(twice)==null,"a double frame");
        byte[] wrong=m.clone(); le(wrong,39*32+10,0x6B8); ok(CarDataReader.find(wrong)==null,"another id");
        put(new File(CarDataReader.CAR),0,car); put(new File(CarDataReader.ENV),0,env);
        new File(CarDataReader.PROC,"77").mkdirs(); new File(CarDataReader.PROC,"88").mkdirs();
        File as=new File(CarDataReader.PROC,"77/as"), es=new File(CarDataReader.PROC,"88/as");
        put(as,CarDataReader.CODE,car); put(as,CarDataReader.FROM,m); put(as,data(39)+5,new byte[]{33});
        le(volt,0,CarDataReader.VOLT_1); le(volt,4,CarDataReader.VOLT_2); le(volt,8,148); put(es,CarDataReader.CODE,env); put(es,CarDataReader.VOLT,volt);
        CarDataReader x=new CarDataReader(); x.start();
        for(int i=1;i<8;i++) { put(as,data(37)+7,new byte[]{(byte)i}); Thread.sleep(150); }
        ok(x.litres()==33 && x.voltage()==14.8,"values "+x.litres()+" "+x.voltage());
        Thread.sleep(1600); ok(Double.isNaN(x.litres()) && x.voltage()==14.8,"the car sleeps: no litres");
        put(as,data(37)+7,new byte[]{99}); put(as,data(39)+5,new byte[]{(byte)0x80}); Thread.sleep(500); ok(Double.isNaN(x.litres()),"marked as not valid");
        le(volt,0,1); put(es,CarDataReader.VOLT,volt); Thread.sleep(500); ok(Double.isNaN(x.voltage()),"another Env: no volts");
        x.active=false;
        System.out.println("PASS reader, numbers, colours");
    }
}
