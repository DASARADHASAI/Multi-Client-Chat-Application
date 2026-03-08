package groupchatapplication;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ChatServer {
    private static int PORT = 6000;
    private static List<ClientHandler> clients = Collections.synchronizedList(new ArrayList<>());

    public static void main(String[] args) {
        System.out.println("Server started.. waiting for Clients...");
        try(ServerSocket serverSocket = new ServerSocket(PORT)) {

            while (true) {
                Socket socket = serverSocket.accept();


                ClientHandler clientHandler = new ClientHandler(socket,clients);
                clients.add(clientHandler);

                Thread thread = new Thread(clientHandler);
                thread.start();
            }

        }catch (IOException e) {
            System.out.println("There is some problem in connection establishment.");
        }
    }

    static void broadcast(String msg,ClientHandler sender){
        synchronized(clients){
            for(ClientHandler client: clients){
                if(client != sender) {
                    client.sendMessage(msg);

                    // client.writer.println(msg);
                }
            }
        }
    }
}
