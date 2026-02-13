package netJava2026_project_final_fn25657_version1;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class Client {

    private final String hostIp;
    private final int hostPort;
    private BufferedReader socketReader;
    private PrintWriter socketWriter;
    private Socket client = null;

    public Client(String hostIp, int hostPort) {
        this.hostIp = hostIp;
        this.hostPort = hostPort;
    }

    public static void main(String[] args) throws IOException {

        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("Commands:");
            System.out.println("  LIST");
            System.out.println("  TAKE <taskId> <clientId>");
            System.out.println("  STATUS <taskId>");
            System.out.println("  RESULT <taskId> <result>");
            System.out.println("  Q  (shutdown server)");
            System.out.print("Enter command: ");

            String cmd = scanner.nextLine().trim();
            if (cmd.isEmpty()) continue;

            Client c = new Client("127.0.0.1", 3020);
            c.setUpConnection();
            String resp = c.sendCommand(cmd);
            c.tearDownConnection();

            System.out.println("Response:\n" + resp);

            if (cmd.equalsIgnoreCase("Q")) {
                System.out.println("Client exiting...");
                break;
            }
        }

        scanner.close();
    }

    public void setUpConnection() throws IOException {
        client = new Socket(hostIp, hostPort);
        socketReader = new BufferedReader(new InputStreamReader(client.getInputStream()));
        socketWriter = new PrintWriter(client.getOutputStream(), true);
    }

    public String sendCommand(String cmd) {
        StringBuilder sb = new StringBuilder();
        try {
            socketWriter.println(cmd);
            String line;
            while ((line = socketReader.readLine()) != null) {
                if (line.equals("END")) break;
                sb.append(line).append("\n");
            }
        } catch (IOException e) {
            return "Error: " + e;
        }
        return sb.toString();
    }

    public void tearDownConnection() {
        try {
            if (socketReader != null) socketReader.close();
            if (socketWriter != null) socketWriter.close();
            if (client != null) client.close();
        } catch (IOException e) {
            System.out.println("Error closing connection: " + e);
        }
    }
}
