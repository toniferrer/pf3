package netmonitor.server;

import java.util.ArrayList;
import java.util.List;

public class ClientRegistry {
    private final List<ClientInfo> clients = new ArrayList<>();

    //Registrar un client amb Synchronized
    public synchronized  void registrarClient(ClientInfo info){
        clients.add(info);
    }

    //Eliminar un client amb Synchronized
    public synchronized void eliminarClient(ClientInfo info){
        clients.remove(info);
    }

    //Retornar el total de clients amb Synchronized
    public synchronized int getTotalClients(){
        return clients.size();
    }

    //Retornar una llista dels clients amb Synchronized
    public synchronized List<ClientInfo> obtenirCopiaClients(){
        return new ArrayList<>(clients);
    }
}
