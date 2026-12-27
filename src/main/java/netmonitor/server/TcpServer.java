package netmonitor.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TcpServer {
    public static void main(String[] args){
        ClientRegistry registry = new ClientRegistry();

        try(ServerSocket serverSocket = new ServerSocket(5000); UdpBroadcaster broadcaster = new UdpBroadcaster(registry)){
            ExecutorService executor = Executors.newCachedThreadPool();
            System.out.println("Servidor TCP escoltant " + serverSocket.getLocalPort());

            try{
                while(true){
                    Socket socket = serverSocket.accept();
                    executor.execute(new ClientHandler(socket, registry, broadcaster));
                }
            }finally{
                    executor.shutdownNow();
            }
        }catch(IOException e){
            System.err.println("Error " + e.getMessage());
        }

    }

}