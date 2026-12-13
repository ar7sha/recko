//Module.java
package core;

import java.io.*;
import java.util.*;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

import core.error.Echan;
import core.error.SelfError;

import java.time.LocalDateTime;

public final class Module {
    String moduleName;
    /** include Filename(without extension) */
    String moduleMainFileAddr;
    /** description */
    String des;
    /** data which sends to module */
    String send;
    /** data which module sends to us */
    String receive;
    /** module language */
    String lang;
    /** test data */
    String test_data;
    String error;
    Log logger;
    SelfError e;
    WayBackMachine wayBackMachine = new WayBackMachine();
    private long timeout;
    private ProcessBuilder pb;
    private boolean getData;
    /**
     * 0 = ok ,
     * 1 = not ok
     **/
    private int health;
    /**
     * 0 = loading ,
     * 1 = standby ,
     * 2 = running ,
     * 3 = stopped
     **/
    private int status;
    /**
     * -1 = none ,
     * 0 = ok(normal) ,
     * 1 = failed ,
     * 2 = crashed ,
     * 3 = timeout
     */
    private int reason;
    /**
     * key : Language , value: Command ,
     * value : native => binary file
     **/
    static final Map<String, String> langs = new HashMap<>();
    {
        langs.put("python", "python|.py");
        langs.put("go", "native|.exe");
        langs.put("c", "native|.exe");
        langs.put("java", "java|.class");
        langs.put("nim", "native|.exe");
        langs.put("perl", "perl|.pl");
        langs.put("js", "node|.js");
    }

    private BlockingQueue<Echan> errorchan;

    private String LoadCheck() {
        String m1 = null;
        switch (this.health) {
            case 0:
                m1 = "health";
                break;
            case 1:
                m1 = "not health";
                break;
        }
        String m2 = null;
        String m3 = null;
        if (m1.equals("health")) {
            return "it's ok , no problem";
        } else {
            switch (this.status) {
                case 0:
                    m2 = "loading";
                    break;
                case 1:
                    m2 = "standby";
                    break;
                case 2:
                    m2 = "running";
                    break;
                case 3:
                    m2 = "stopped";
                    break;

            }
            switch (this.reason) {
                case -1:
                    m3 = "none";
                    break;
                case 0:
                    m3 = "normal";
                    break;
                case 1:
                    m3 = "failed";
                    break;
                case 2:
                    m3 = "crashed";
                    break;
                case 3:
                    m3 = "timeout";
                    break;
            }
        }
        return "" + m1 + " | " + m2 + " | " + m3;
    }

    private static String LoadFailed(String a) {
        var b = a.split(":");
        String r = "edge case founded";
        switch (b.length) {
            case 0:
                r = "nothing was return by module";
                break;
            case 1:
                r = "module didn't return cause of fail";
                break;
            case 2:
                r = b[1];
                break;
            default:
                if (b.length > 3) {
                    r = "module is crazy , i don't no why";
                }
                break;
        }
        return r;
    }

    private void x4() {
        try {
            Process p = this.pb.start();
            boolean finished = p.waitFor(this.timeout, TimeUnit.SECONDS);
            this.receive = new String(p.getInputStream().readAllBytes());
            this.error = new String(p.getErrorStream().readAllBytes());
            if (finished) {
                int exitCode = p.exitValue();
                if (exitCode == 0) {
                    if (this.receive.startsWith("failed")) {
                        this.health = 1;
                        this.status = 3;
                        this.reason = 1;
                    } else {
                        this.health = 0;
                        this.status = 1;
                        this.reason = 0;
                    }
                } else {
                    this.health = 1;
                    this.status = 3;
                    if (this.receive.startsWith("failed")) {
                        this.reason = 1;
                        this.error = LoadFailed(this.receive);
                        this.wayBackMachine.set();
                        this.Ecall();
                    } else {
                        this.reason = 2;
                    }
                }
            } else {
                p.destroyForcibly();
                p.waitFor();
                this.health = 1;
                this.status = 3;
                this.reason = 3;
            }
        } catch (IOException | InterruptedException e) {
            this.error = e.toString();
            this.wayBackMachine.set();
            this.Ecall();
        }
    }

    /**
     * Stable
     * 
     * @return status of Module
     */
    public String load() {
        this.status = 0;
        this.reason = -1;
        this.logger.log("loading module", this.moduleName);
        if (langs.containsKey(this.lang)) {
            if (langs.get(this.lang).equals("native|.exe")) {
                if (this.getData) {
                    this.pb = new ProcessBuilder(this.moduleMainFileAddr + langs.get(this.lang).split("\\|")[1],
                            "-d",
                            this.test_data);
                    this.x4();
                } else {
                    this.pb = new ProcessBuilder(this.moduleMainFileAddr + langs.get(this.lang).split("\\|")[1]);
                    this.x4();
                }
            } else {
                if (!this.getData) {
                    this.pb = new ProcessBuilder(langs.get(this.lang).split("\\|")[0],
                            this.moduleMainFileAddr + langs.get(this.lang).split("\\|")[1]);
                    this.x4();
                } else {
                    this.pb = new ProcessBuilder(langs.get(this.lang).split("\\|")[0],
                            this.moduleMainFileAddr + langs.get(this.lang).split("\\|")[1], "-d",
                            this.test_data);
                    this.x4();
                }
            }
        } else {
            this.error = "module language is not supported";
            this.wayBackMachine.set();
            this.Ecall();
        }
        var res = LoadCheck();
        if (res.equals("it's ok , no problem")) {
            return res;
        } else {
            var a = res.split("\s\\|\s");
            return "health : " + a[0] + " status : " + a[1] + " reason : " + a[2];
        }
    }

    /**
     * 
     * 
     * @param send
     */
    public void run(String send) {
        this.logger.log("runing module", this.moduleName);
        this.status = 2;
        if (send == null || send.equals("")) {
            if (this.send == null || this.send.equals("")) {
                this.status = 1;
                this.error = "no input";
                this.wayBackMachine.set();
                this.Ecall();
            } else {
                if (langs.containsKey(this.lang)) {
                    if (langs.get(this.lang).equals("native|.exe")) {
                        if (this.getData) {
                            this.pb = new ProcessBuilder(
                                    this.moduleMainFileAddr + langs.get(this.lang).split("\\|")[1],
                                    "-d", this.send);
                            this.x4();
                        } else {
                            this.pb = new ProcessBuilder(
                                    this.moduleMainFileAddr + langs.get(this.lang).split("\\|")[1]);
                            this.x4();
                        }
                    } else {
                        if (!this.getData) {
                            this.pb = new ProcessBuilder(langs.get(this.lang).split("\\|")[0],
                                    this.moduleMainFileAddr + langs.get(this.lang).split("\\|")[1]);
                            this.x4();
                        } else {
                            this.pb = new ProcessBuilder(langs.get(this.lang).split("\\|")[0],
                                    this.moduleMainFileAddr + langs.get(this.lang).split("\\|")[1], "-d",
                                    this.send);
                            this.x4();
                        }
                    }
                }
            }
        } else {
            if (send == null || send.equals("")) {
                this.status = 1;
                this.error = "no input";
                this.wayBackMachine.set();
                this.Ecall();

            } else {
                if (langs.containsKey(this.lang)) {
                    if (langs.get(this.lang).equals("native|.exe")) {
                        if (this.getData) {
                            this.pb = new ProcessBuilder(
                                    this.moduleMainFileAddr + langs.get(this.lang).split("\\|")[1],
                                    "-d", send);
                            this.x4();
                        } else {
                            this.pb = new ProcessBuilder(
                                    this.moduleMainFileAddr + langs.get(this.lang).split("\\|")[1]);
                            this.x4();
                        }
                    } else {
                        if (!this.getData) {
                            this.pb = new ProcessBuilder(langs.get(this.lang).split("\\|")[0],
                                    this.moduleMainFileAddr + langs.get(this.lang).split("\\|")[1]);
                            this.x4();
                        } else {
                            this.pb = new ProcessBuilder(langs.get(this.lang).split("\\|")[0],
                                    this.moduleMainFileAddr + langs.get(this.lang).split("\\|")[1], "-d",
                                    send);
                            this.x4();
                        }
                    }
                }
            }
        }
    }

    public String getOutput() {
        this.logger.log("get output called", this.moduleName);
        return this.receive;
    }

    public HashMap<String, Object> setState() {
        HashMap<String, Object> state = new HashMap<>();
        state.put("health", this.health);
        state.put("reason", this.reason);
        state.put("status", this.status);
        state.put("error", this.error);
        state.put("time", LocalDateTime.now());
        return state;
    }

    public class WayBackMachine {
        List<HashMap<String, Object>> states;

        public WayBackMachine() {
            this.states = new ArrayList<>();
        }

        public void set() {
            this.states.add(setState());
        }

        /** @return states */
        public List<HashMap<String, Object>> getall() {
            List<HashMap<String, Object>> copy = new ArrayList<>();
            for (HashMap<String, Object> i : this.states) {
                copy.add(i);
            }
            return copy;
        }

        /** @return last state */
        public HashMap<String, Object> get() {
            HashMap<String, Object> last = new HashMap<>();
            var tmp = states.getLast();
            for (String key : tmp.keySet()) {
                var t = tmp.get(key);
                if (t instanceof String) {
                    last.put(key, new String(t.toString()));
                } else if (t instanceof LocalDateTime) {
                    var tt = t;
                    last.put(key, tt);
                } else if (t instanceof Integer) {
                    var ttt = t;
                    last.put(key, ttt);
                }
            }
            return last;
        }
    }

    public void Ecall() {
        var emessage = Echan.ofstr("eee");
        var m1 = Echan.ofstr(this.moduleName);
        var m2 = Echan.oflist(this.wayBackMachine.getall());
        var m3 = Echan.ofmap(this.wayBackMachine.get());
        try {
            this.errorchan.put(emessage);
            this.errorchan.put(m1);
            this.errorchan.put(m2);
            this.errorchan.put(m3);
        } catch (InterruptedException er) {
            this.e.E(er.toString());
        }
    }

    // bul => build and use later
    public Module(String name, String mainFileAddr, String des, String lang, boolean bul, String send, boolean getdata,
            long timeout, Log logger, BlockingQueue<Echan> chan) {
        this.moduleMainFileAddr = mainFileAddr;
        this.des = des;
        this.lang = lang;
        if (bul) {
            this.send = send;
        }
        this.getData = getdata;
        this.timeout = timeout;
        this.moduleName = name;
        this.errorchan = chan;
        this.logger = logger;
        this.e = new SelfError(this.errorchan);
        this.logger.log("new module with name_" + this.moduleName, "Module name_" + this.moduleName);
    }

}
