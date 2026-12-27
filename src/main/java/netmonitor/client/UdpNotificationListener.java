package netmonitor.client;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;

public class UdpNotificationListener implements Runnable {
    private final DatagramSocket socketUdp;

    public UdpNotificationListener(DatagramSocket socketUdp){
        this.socketUdp = socketUdp;
    }

    @Override
    public void run(){
        byte[] buffer = new byte[1024];

        while(!socketUdp.isClosed()) {
            try{
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socketUdp.receive(packet);

                String message = new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8);
                System.out.println("[ALERTA UPD] " + message);
            }catch(SocketException e){
                //Al tancar el socket desde el client mostrem que el fil acaba
                if(!socketUdp.isClosed()){
                    System.err.println("Error en el listener " + e.getMessage());
                }
                break;
            }catch(IOException e){
                if(!socketUdp.isClosed()){
                    System.err.println("Error rebent Udp " + e.getMessage());
                }
                break;
            }
        }
    }
}