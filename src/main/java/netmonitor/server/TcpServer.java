package netmonitor.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class TcpServer {
    private final ServerSocket serverSocket;
    private final ClientRegistry registry;
    private final UdpBroadcaster broadcaster;
    private final ExecutorService executor = Executors.newCachedThreadPool();
    private final Set<Socket> sockets = ConcurrentHashMap.newKeySet();
    private volatile boolean actiu = true;

    public TcpServer(ServerSocket serverSocket, ClientRegistry registry, UdpBroadcaster broadcaster){
        this.serverSocket = serverSocket;
        this.registry = registry;
        this.broadcaster = broadcaster;
    }

    public static void main(String[] args) {
        ClientRegistry registry = new ClientRegistry();

        try (ServerSocket ss = new ServerSocket(5000); UdpBroadcaster b = new UdpBroadcaster(registry)) {
            new TcpServer(ss, registry, b).start();
        }catch(IOException e) {
            System.err.println("Error "+ e.getMessage());
        }
    }

    private void start(){
            System.out.println("Servidor TCP escoltant " + serverSocket.getLocalPort());

            try {
                while (actiu) {
                    Socket socket = serverSocket.accept();
                    sockets.add(socket);
                    executor.execute(new ClientHandler(socket, registry, broadcaster, this));
                }
            }catch(IOException e){
                if(actiu)System.err.println("Error "+e.getMessage());
            }finally{
                shutdown();

                try{
                    // Espera com a 2s a que acabin els handlers.
                    executor.awaitTermination(2, TimeUnit.SECONDS);
                }catch(InterruptedException e){
                    Thread.currentThread().interrupt();
                }
            }
    }

    public synchronized void shutdown(){
        if(!actiu)return;

        broadcaster.broadcast("SERVER_DOWN|El servidor s'apaga");
        actiu=false;

        try{serverSocket.close();}catch(IOException ignored){}
        for(Socket socket:sockets){
            try{socket.close();}catch(IOException ignored){}
        }
        executor.shutdownNow();
    }

    public boolean actiu(){
        return actiu;
    }

    public void eliminarSocket(Socket socket){
        sockets.remove(socket);
    }

}