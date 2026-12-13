// Log.java
package core;

import java.io.*;
import java.time.*;
import java.util.Base64;
import java.util.concurrent.*;

import core.error.Echan;
import core.error.SelfError;

public final class Log {
    String name;
    String error;
    static ProcessBuilder pb;
    static Process p;
    static BufferedWriter writer;
    static BufferedReader reader;
    BlockingQueue<String> chan;
    BlockingQueue<Echan> errorchan;
    SelfError se;

    static private String loggerSideError(String e) {
        return e.split(":", 2)[1];
    }

    private void Ecall() {
        String label = this.name + "_logger";
        try {
            this.errorchan.put(Echan.ofstr("eee"));
            this.errorchan.put(Echan.ofstr(label));
            this.errorchan.put(Echan.ofstr(this.error));
        } catch (InterruptedException e) {
            this.se.E(e.toString());
        }
    }

    public Log(String name, BlockingQueue<String> chan, BlockingQueue<Echan> errorchan) {
        this.name = name;
        this.chan = chan;
        this.errorchan = errorchan;
        this.se = new SelfError(errorchan);
        pb = new ProcessBuilder("perl", "services/log/logger.pl");
        try {
            p = pb.start();
        } catch (IOException e) {
            this.error = e.toString();
            Ecall();
        }
        writer = new BufferedWriter(new OutputStreamWriter(p.getOutputStream()));
        reader = new BufferedReader(new InputStreamReader(p.getInputStream()));

    }

    public void log(String event, String caller) {
        var logText = LocalDateTime.now() + ":::" + event + ":::" + caller;
        var pack = "write(" + Base64.getEncoder().encodeToString(logText.getBytes()) + "," + this.name + ")";
        try {
            writer.write(pack);
            writer.newLine();
            writer.flush();
            var i = 0;
            String line;
            while (!"ok".equals(line = reader.readLine())) {
                i++;
                if (line == null) {
                    continue;
                } else if (line.startsWith("failed")) {
                    this.error = loggerSideError(line);
                    Ecall();
                }
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    this.error = e.toString();
                    Ecall();
                }
                if (i / 100 > 10) {
                    this.error = "time out";
                    Ecall();
                    break;
                }
            }
        } catch (IOException e) {
            this.error = e.toString();
            Ecall();
        }
    }

    public String showLastLine() {
        var pack = "readlast(" + this.name + ")";
        String a = "edge case founded";
        String cache = a;
        try {
            writer.write(pack);
            writer.newLine();
            writer.flush();
        } catch (IOException e) {
            this.error = e.toString();
            Ecall();
        }
        try {
            while (!"ok".equals((a = reader.readLine()))) {
                switch (a) {
                    case "ok":
                        break;
                    default:
                        if (a.startsWith("failed")) {
                            this.error = loggerSideError(a);
                            Ecall();
                        }
                        cache = a;
                        break;
                }
            }

        } catch (IOException e) {
            this.error = e.toString();
            Ecall();
        }
        return cache;
    }

    /** get output with BlockingQueue */
    public void showalllogs() {
        var pack = "show(" + this.name + ")";
        try {
            writer.write(pack);
            writer.newLine();
            writer.flush();
        } catch (IOException e) {
            this.error = e.toString();
            Ecall();
        }
        String line;
        try {
            while (!"ok".equals((line = reader.readLine()))) {
                if ("start list".equals(line)) {
                    continue;
                }
                if ("list end".equals(line)) {
                    continue;
                }
                try {
                    chan.put(line);
                } catch (InterruptedException e) {
                    this.error = e.toString();
                    Ecall();
                }
            }
            try {
                chan.put("end");
            } catch (InterruptedException e) {
                this.error = e.toString();
                Ecall();
            }
        } catch (IOException e) {
            this.error = e.toString();
            Ecall();
        }
    }
}
