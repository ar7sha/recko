package core.connect;


public class Connect {
    public enum Methods {
        UDS , WSS
    }
    // socket path = /var/run/recko/recko.socket
    protected Methods Method;
    public Connect(Methods method) {
        this.Method = method;
    }
}
