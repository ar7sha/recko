package core.connect;

import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.file.Files;
import java.util.concurrent.BlockingQueue;
import core.Log;
import core.error.Echan;
import core.error.SelfError;

import java.nio.file.Path;
import java.io.*;
import java.net.StandardProtocolFamily;
import java.net.UnixDomainSocketAddress;

public class R_uds {

    private Path SocketPath;

    public R_uds(Path path, BlockingQueue<Echan> errorChan, Log logger) {
        this.SocketPath = path;
        this.logger = logger;
        this.selfE = new SelfError(errorChan);
        this.e = errorChan;
        this.logger.log("UDS Configured", "R_uds");
    }

    // delete the old socket if it exists

    public int start() {
        if (Files.notExists(SocketPath)) {
            try {
                Files.createDirectories(SocketPath.getParent());
            } catch (IOException e) {
                try {
                    this.e.put();
                } catch (InterruptedException e) {
                    // TODO: handle exception
                }
            }
        }
        UnixDomainSocketAddress addr = UnixDomainSocketAddress.of(SocketPath);

        ServerSocketChannel server;
        try {
            server = ServerSocketChannel.open(StandardProtocolFamily.UNIX);
            server.bind(addr);
            SocketChannel client = server.accept(); // accept client connection on the same addressF
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        return 0;
    }

}
