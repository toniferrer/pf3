package netmonitor.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.time.LocalTime;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final ClientRegistry registry;
    private final UdpBroadcaster broadcaster;
    private final TcpServer server;
    private ClientInfo clientInfo;
    private String ip;

    public ClientHandler(Socket socket, ClientRegistry registry, UdpBroadcaster broadcaster, TcpServer server){
        this.socket = socket;
        this.registry = registry;
        this.broadcaster = broadcaster;
        this.server = server;
    }

    @Override
    public void run(){
        try(Socket s = socket;
            BufferedReader in=new BufferedReader(new InputStreamReader(s.getInputStream()));
            PrintWriter out=new PrintWriter(s.getOutputStream(),true)){

            String handshake=in.readLine();
            if(handshake==null)return;
            String[] parts=handshake.split(" ");
            if(parts.length!=2 || !parts[0].equals("UDPPORT")){
                out.println("ERROR|Handshake no vàlid");
                return;
            }

            int port=Integer.parseInt(parts[1]);
            if(port<1 || port>65535){
                out.println("ERROR|Port UDP no vàlid");
                return;
            }

            clientInfo=new ClientInfo(s.getInetAddress(),port);
            ip=clientInfo.getAddress().getHostAddress();
            registry.registrarClient(clientInfo);
            broadcaster.broadcast("NEWCLIENT|"+ip+" s'ha connectat");
            sendTotal();

            String linea;
            while(server.actiu() && (linea=in.readLine())!=null){
                String ordre=linea.split(" ",2)[0];

                switch(ordre){
                    case "TIME" -> out.println(LocalTime.now());
                    case "ECHO" -> {
                        if(linea.startsWith("ECHO ") && linea.length()>5){
                            String text=linea.substring(5);
                            out.println("OK");
                            broadcaster.broadcast("MSG|"+ip+": "+text);
                        }else{
                            out.println("ERROR|Text no vàlid");
                        }
                    }
                    case "COUNT" -> out.println("CLIENTS|"+registry.getTotalClients());
                    case "BYE" -> {
                        out.println("BYE");
                        return;
                    }
                    case "SHUTDOWN" -> {
                        if(s.getInetAddress().isLoopbackAddress()){
                            server.shutdown();
                            return;
                        }
                        out.println("ERROR|Permis denegat");
                    }
                    default -> out.println("ERROR|Comanda no vàlida");
                }
            }
        }catch(IOException | IllegalArgumentException e){
            if(server.actiu())System.err.println("Error "+e.getMessage());
        }finally{
            //Executa tant amb BYE com amb una desconnexió forçada.
            if(clientInfo!=null){
                registry.eliminarClient(clientInfo);
                broadcaster.broadcast("CLIENT_LEFT|"+ip+" s'ha desconnectat");
                sendTotal();
            }
            server.eliminarSocket(socket);
        }
    }

    private void sendTotal(){
        broadcaster.broadcast("TOTAL|Actualment hi ha "+registry.getTotalClients()+" clients connectats");
    }
}
