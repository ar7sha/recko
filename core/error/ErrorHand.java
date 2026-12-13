// ErrorHand.java
package core.error;

import java.util.*;
import java.util.concurrent.BlockingQueue;
import core.Log;

public class ErrorHand {
    /** Loger , GUI are service ,anything else is module */
    public enum Type {
        MODULE, SERVICE
    }

    private static class M {
        String moduleName;
        List<HashMap<String, Object>> states;
        HashMap<String, Object> last_state;

        public M(String name, List<HashMap<String, Object>> states, HashMap<String, Object> last) {
            this.moduleName = name;
            this.states = states;
            this.last_state = last;
        }

        @Override
        public String toString() {
            return "" + this.moduleName + this.states + this.last_state + "";
        }
    }

    private static class S {
        String name;
        String error;

        public S(String name, String error) {
            this.name = name;
            this.error = error;
        }

        @Override
        public String toString() {
            return "service_" + this.name + "_ERROR_" + this.error;
        }
    }

    S service;
    M module;
    Type t;
    BlockingQueue<Echan> chan;
    Log logger;
    BlockingQueue<Echan> selfErrorChan;

    public ErrorHand(Type t, BlockingQueue<Echan> chan, Log l, BlockingQueue<Echan> selfErrorChan) {
        this.t = t;
        this.chan = chan;
        this.logger = l;
        this.selfErrorChan = selfErrorChan;
        this.Onwrie();
    }

    private void e() {
        if (this.t == Type.SERVICE) {
            String a = "";
            String b = "";
            try {
                b = chan.take().getStr();
                a = chan.take().getStr();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                // call gui
            }
            this.service = new S(a, b);
            this.logger.log(this.service.toString(), "ErrorHand");

        }
        if (this.t == Type.MODULE) {
            String a = "";
            List<HashMap<String, Object>> b = new ArrayList<>();
            HashMap<String, Object> c = new HashMap<>();
            try {
                a = chan.take().getStr();
                b = chan.take().getList();
                c = chan.take().getMap();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                // call gui
            }
            this.module = new M(a, b, c);
            this.logger.log(this.module.toString(), "ErrorHand");
        }
    }

    private void Onwrie() {
        Runnable watcher = () -> {
            while (true) {
                try {
                    Echan m = this.chan.take();
                    if (m.getStr().equals("eee")) {
                        this.e();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    // call gui
                }
            }
        };
        Thread t = new Thread(watcher);
        t.start();
    }
}
