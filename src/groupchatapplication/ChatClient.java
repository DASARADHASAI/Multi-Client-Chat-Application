package groupchatapplication;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.Scanner;

public class ChatClient {
    public static void main(String[] args) {
        int PORT = 6000;
        try{
            Socket socket = new Socket("localhost",PORT);
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);

            Scanner scanner = new Scanner(System.in);


            // create thread to read messages from server
            Thread thread = new Thread(() -> {
                try{
                    String response;

                    while((response = bufferedReader.readLine()) != null) {
                        System.out.println(response);
                        if(response.equalsIgnoreCase("GoodBye! Connection closing."))
                        {
                            System.out.println("Exiting chat...");
                            socket.close();
                            System.exit(0);
                        }
                    }
                } catch (IOException e) {
                     System.out.println(e);
                }
            });
            thread.start();

            // send message to server
            while(true){
                String msg = scanner.nextLine();
                writer.println(msg);
                if(msg.equalsIgnoreCase("bye"))
                break;
            }
        } catch (UnknownHostException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
