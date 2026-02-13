package netJava2026_project_final_fn25657_version1;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {

    public static volatile boolean running = true;
    public static ServerSocket serverSocket;

    public static void main(String[] args) {

        try {
            serverSocket = new ServerSocket(3020);
            System.out.println("Server 2026 started on port 3020");

            Thread handler = new Thread(new ConnectionHandler());
            handler.start();

            while (running) {
                try {
                    Socket incoming = serverSocket.accept();
                    ConnectionHandler.processRequest(incoming);
                } catch (IOException e) {
                    if (!running) break;
                    System.out.println("Accept error: " + e);
                }
            }

            System.out.println("Server shutting down...");
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }

        } catch (IOException e) {
            System.out.println("Server error: " + e);
        }
    }
}
