package de.audi.atip.timer;
import java.util.concurrent.*;
/** Same behaviour as the factory one-shot timer: fireTimer from another thread, cancelTimer if it was still running. */
public class Timer {
    static final ScheduledExecutorService S=Executors.newSingleThreadScheduledExecutor(r->{ Thread t=new Thread(r); t.setDaemon(true); return t; });
    final String name; final long delay; final TimerListener to; ScheduledFuture<?> job;
    public Timer(String n,long d,boolean once,TimerListener l){ if(!once) throw new Error("one-shot only"); name=n; delay=d; to=l; }
    public void restart(){ job=S.schedule(()->to.fireTimer(this),delay,TimeUnit.MILLISECONDS); }
    public boolean cancel(){ if(!job.cancel(false)) return false; to.cancelTimer(this); return true; }
    public String getName(){ return name; }
}
