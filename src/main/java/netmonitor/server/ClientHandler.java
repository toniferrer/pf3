package netmonitor.server;

import java.net.Socket;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final ClientRegistry registry;
    private final UdpBroadcaster broadcaster;
    private ClientInfo clientInfo;

    public ClientHandler(Socket socket, ClientRegistry registry, UdpBroadcaster broadcaster){
        this.socket = socket;
        this.registry = registry;
        this.broadcaster = broadcaster;
    }

    @Override
    public void run(){

    }
}
