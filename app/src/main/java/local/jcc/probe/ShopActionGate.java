package local.jcc.probe;

/** Main-thread gate: one gesture at a time, then capture a frame after rendering can settle. */
final class ShopActionGate {
    private long sequence, notBefore, nextRefresh;
    private boolean inFlight;
    private BuyPolicy.Kind kind;
    long delay(long now) { return inFlight ? -1 : Math.max(0, notBefore-now); }
    long refreshDelay(long now){return Math.max(0,nextRefresh-now);}
    long begin(BuyPolicy.Kind action, long now) {
        if (delay(now) != 0) throw new IllegalStateException("上一个动作尚未结束");
        if(action==BuyPolicy.Kind.REFRESH){if(refreshDelay(now)>0)throw new IllegalStateException("刷新间隔尚未到达");nextRefresh=now+java.util.concurrent.ThreadLocalRandom.current().nextInt(180,221);}
        kind = action; inFlight = true; return ++sequence;
    }
    boolean finish(long id, long now) {
        if (!inFlight || id != sequence) return false;
        inFlight = false; notBefore = now + (kind == BuyPolicy.Kind.REFRESH ? 0 : 16); return true;
    }
}
