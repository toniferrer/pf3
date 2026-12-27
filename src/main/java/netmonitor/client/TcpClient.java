package netmonitor.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.DatagramSocket;
import java.net.Socket;
import java.util.Scanner;
import java.util.NoSuchElementException;

public class TcpClient {
    public static void main(String[] args){
        try(Socket tcp =  new Socket("127.0.0.1", 5000); DatagramSocket udp =  new DatagramSocket()){
            PrintWriter out = new PrintWriter(tcp.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(tcp.getInputStream()));

            Thread listener =  new Thread(new UdpNotificationListener(udp));
            listener.start();
            System.out.println("Port " + udp.getLocalPort());

            //Primer ordre TCP que rep el servidor.
            out.println("UDPPORT " + udp.getLocalPort());

            //Daemon del menu
            Thread menu = new Thread(()->showMenu(out,tcp));
            menu.setDaemon(true);
            menu.start();

            try{
                //El hilo principal detecta respuestas y cierres del servidor.
                String resposta;
                while((resposta=in.readLine())!=null){
                    System.out.println(resposta);
                }
                System.out.println("Servidor tancat");
            }finally{
                udp.close();
                tcp.close();
                listener.join(1000);
                System.out.println("Fil "+!listener.isAlive());
            }

        }catch(IOException e){
            System.err.println("Error " + e.getMessage());
        }catch(InterruptedException e){
            Thread.currentThread().interrupt();
        }
    }

    private static void showMenu(PrintWriter out, Socket tcp){
        Scanner scan = new Scanner(System.in);

        try{
            while(true){
                System.out.println("Netmonitor \n 1. Hora del servidor\n 2. Enviar un missatge\n 3. Clients connectats\n 4. Sortir (BYE)\n 5. Aturar el servidor (SHUTDOWN)");

                String opcio=scan.nextLine();

                String ordre=switch(opcio){
                    case "1" -> "TIME";
                    case "2" -> {
                        System.out.println("Missatge: ");
                        yield "ECHO "+scan.nextLine();
                    }
                    case "3" -> "COUNT";
                    case "4" -> "BYE";
                    case "5" -> "SHUTDOWN";
                    default -> null;
                };

                if(ordre==null){
                    System.out.println("No vàlid");
                    continue;
                }

                out.println(ordre);

                //BYE tanca el menú i SHUTDOWN pot ser denegat.
                if(opcio.equals("4"))return;
            }
        }catch(NoSuchElementException e){
            //Si es tanca l'entrada, tamquem TCP per avisar
            try{tcp.close();}catch(IOException ignored){}
        }
    }
}
