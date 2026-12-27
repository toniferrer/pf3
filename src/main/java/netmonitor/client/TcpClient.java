package netmonitor.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.DatagramSocket;
import java.net.Socket;
import java.util.Scanner;

public class TcpClient {
    public static void main(String[] args){
        try(Socket tcp =  new Socket("127.0.0.1", 5000); DatagramSocket udp =  new DatagramSocket()){
            PrintWriter out = new PrintWriter(tcp.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(tcp.getInputStream()));

            Scanner scan = new Scanner(System.in);

            Thread listener =  new Thread(new UdpNotificationListener(udp));
            listener.start();
            System.out.println("Port " + udp.getLocalPort());

            //Primer ordre TCP que rep el servidor.
            out.println("UDPPORT " + udp.getLocalPort());

            try{
                while(true){
                    System.out.println("Netmonitor \n 1. Hora del servidor\n 2. Enviar un missatge\n 3. Clients conectats\n 4. BYE\n 5. Aturar servidor" );
                    String opcio = scan.nextLine();

                    String ordre = switch(opcio){
                        case "1" -> "TIME";
                        case "2" -> {System.out.println("Missatge: "); yield "ECHO " + scan.nextLine();}
                        case "3" -> "COUNT";
                        case "4" -> "BYE";
                        case "5" -> "SHUTDOWN";
                        default -> null;
                    };

                    if(ordre == null){
                        System.out.println("No vàlid");
                        continue;
                    }

                    out.println(ordre);

                    String resposta = in.readLine();

                    if(resposta == null){
                        System.out.println("Servidor tancat");
                        break;
                    }

                    System.out.println(resposta);

                    //BYE i SHUTDOWN tanquen el menu.
                    if(opcio.equals("4") || opcio.equals("5")){
                        break;
                    }
                }
            }finally{
                //Tancar udp desbloqueja el receive del listener
                udp.close();
                tcp.close();
                listener.join(1000);

                System.out.println("Fil " + !listener.isAlive());
            }
        }catch(IOException e){
            System.err.println("Error " + e.getMessage());
        }catch(InterruptedException e){
            Thread.currentThread().interrupt();
        }
    }
}
