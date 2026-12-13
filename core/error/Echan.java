// Echan.java
package core.error;

import java.util.*;

public class Echan {
    public enum Mtype {
        STR, LIST, MAP
    }

    private final Object data;
    private final Mtype t;

    private Echan(Object data, Mtype t) {
        this.data = data;
        this.t = t;
    }

    public static Echan ofstr(String data) {
        return new Echan(data, Mtype.STR);
    }

    public static Echan oflist(List<HashMap<String, Object>> data) {
        return new Echan(data, Mtype.LIST);
    }

    public static Echan ofmap(HashMap<String, Object> data) {
        return new Echan(data, Mtype.MAP);
    }

    public String getStr() {
        if (t == Mtype.STR) {
            return (String) data;
        }
        return "~";
    }

    public HashMap<String, Object> getMap() {
        if (t == Mtype.MAP) {
            return (HashMap<String, Object>) data;
        }
        return new HashMap<String, Object>();
    }

    public List<HashMap<String, Object>> getList() {
        if (t == Mtype.LIST) {
            return (List<HashMap<String, Object>>) data;
        }
        List<HashMap<String, Object>> a = new ArrayList<>();
        return a;
    }
}
