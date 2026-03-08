package groupchatapplication;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.SocketException;
import java.util.List;
import java.time.LocalTime;

public class ClientHandler implements Runnable {
    private Socket socket;
    private BufferedReader bufferedReader;
    private PrintWriter writer;
    private String clientUserName;
    private List<ClientHandler> clients;



    ClientHandler(Socket socket,List<ClientHandler> clients) {
        try{
            this.socket = socket;
            this.clients = clients;
            bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            writer = new PrintWriter(socket.getOutputStream(), true);

        }catch (IOException e){
            System.out.println(e);
        }
    }
    @Override
    public void run() {
        try{
            writer.println("Welcome to Group Chat....");
            writer.println("Enter your Name: ");
            // Read username form client
            clientUserName = bufferedReader.readLine();


            // broadcast to all clients
            System.out.println("[SERVER] " + clientUserName + " joined the chat.");
            ChatServer.broadcast("Server: " + clientUserName + " has joined the chat. ",this);

            String message;

            while ((message = bufferedReader.readLine()) != null) {

                if (message.equalsIgnoreCase("bye")) {
                    break;
                }
                if(message.equalsIgnoreCase("@users")){
                    writer.println("Active users: " + clients.size());

                    for(ClientHandler client : clients){
                        writer.println(client.clientUserName);
                    }
                    continue;
                }
                // help commands
                if(message.equalsIgnoreCase("@help")){
                    writer.println("Available commands:");
                    writer.println("@users - show active users");
                    writer.println("@username message - private message");
                    writer.println("bye - exit chat");
                    continue;
                }
                // private message
                if(message.startsWith("@")){
                    String[] parts = message.split(" ",2);

                    if(parts.length < 2){
                        writer.println("Invalid private message format.");
                        continue;
                    }
                    String user = parts[0].substring(1);
                    String msg = parts[1];
                    boolean found = false;
                    for(ClientHandler client : clients){
                        if(client.clientUserName.equalsIgnoreCase(user)){
                            client.sendMessage("[Private] " + clientUserName + " : " + msg);
                            writer.println("[Private to " + user + "] " + msg);
                            found = true;
                            break;
                        }
                    }
                    if(!found){
                        writer.println("User not found.");
                    }
                    continue;
                }
                // time stamp
                String time = LocalTime.now().withNano(0).toString();
                ChatServer.broadcast("[" + time + "] " + clientUserName + " : " + message, this);
            }
            System.out.println(clientUserName + " disconnected.");

        }catch (SocketException s){
            System.out.println(clientUserName + " disconnected.");
        }
        catch (IOException e) {
            System.out.println(e);
        }finally {
            try{
                writer.println("GoodBye! Connection closing.");
                clients.remove(this);
                System.out.println("Active clients: " +clients.size());
                ChatServer.broadcast("Server: " +clientUserName + " has left the chat.",this);
                socket.close();
            }catch (IOException e){
                System.out.println(e);
            }
        }
    }

    public void sendMessage(String msg){
        writer.println(msg);
    }
}



