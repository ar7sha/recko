package core.error;

import java.util.concurrent.BlockingQueue;

public class SelfError {
    private int n;
    private Exception eCache;
    private BlockingQueue<Echan> chan;

    public SelfError(BlockingQueue<Echan> chan) {
        this.chan = chan;
    }

    public void E(String e) {
        try {
            this.chan.put(Echan.ofstr(e));
        } catch (InterruptedException e1) {
            n = n + 1;
            if (n > 10) {
                if (eCache == null) {
                    eCache = e1;
                } else if (eCache.equals(e1)) {
                    return;
                } else {
                    n = 0;
                    eCache = e1;
                    this.E(e1.toString());
                }
            }
            this.E(e1.toString());
        }
    }
}
