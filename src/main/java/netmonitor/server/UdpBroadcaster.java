package netmonitor.server;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;

public class UdpBroadcaster implements AutoCloseable {

    private final DatagramSocket socket;
    private final ClientRegistry registry;

    public UdpBroadcaster(ClientRegistry registry) throws SocketException{
        this.registry = registry;
        this.socket = new DatagramSocket(6000);
    }

    public void broadcast(String message) {
        byte[] data = message.getBytes(StandardCharsets.UTF_8);

        //Treballem amb una copia per no bloquejar el registre
        for (ClientInfo client : registry.obtenirCopiaClients()) {
            DatagramPacket packet = new DatagramPacket(data, data.length, client.getAddress(), client.getUdpPort());

            //Evitem escritures sobre el mateix socket
            try {
                synchronized (socket) {
                    socket.send(packet);
                }
            } catch (IOException e) {
                System.err.println("Error enviant el client");
            }
        }
    }

    @Override
    public void close(){
        socket.close();
    }

}