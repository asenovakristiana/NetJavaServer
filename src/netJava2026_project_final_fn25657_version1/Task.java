package netJava2026_project_final_fn25657_version1;

import java.io.*;
import java.net.Socket;

public class Task extends Thread {

    private final Socket socket;

    public Task(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {

        System.out.println("Task started in " + getName());

        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            String line = in.readLine();
            System.out.println("Task " + getName() + " received: " + line);

            if (line == null) {
                out.println("Empty request");
                out.println("END");
                return;
            }

            String[] parts = line.split(" ", 3);
            String cmd = parts[0].toUpperCase();

            String response;

            switch (cmd) {
                case "LIST":
                    response = TaskStore.listTasks();
                    break;

                case "TAKE":
                    if (parts.length < 3) {
                        response = "Usage: TAKE <taskId> <clientId>";
                    } else {
                        response = TaskStore.takeTask(parts[1], parts[2]);
                    }
                    break;

                case "STATUS":
                    if (parts.length < 2) {
                        response = "Usage: STATUS <taskId>";
                    } else {
                        response = TaskStore.statusTask(parts[1]);
                    }
                    break;

                case "RESULT":
                    if (parts.length < 4) {
                        response = "Usage: RESULT <taskId> <clientId> <result>";
                    } else {
                        String taskId = parts[1];
                        String clientId = parts[2];
                        String result = parts[3];
                        response = TaskStore.resultTask(taskId, clientId, result);
                    }
                    break;


                case "Q":
                    System.out.println("Shutdown command received in " + getName());
                    Server.running = false;
                    try {
                        if (Server.serverSocket != null && !Server.serverSocket.isClosed()) {
                            Server.serverSocket.close();
                        }
                    } catch (IOException ignored) {}
                    response = "Server shutting down...";
                    break;

                default:
                    response = "Unknown command: " + cmd;
            }

            out.print(response);
            if (!response.endsWith("\n")) out.print("\n");
            out.println("END");

        } catch (Exception e) {
            System.out.println("Task error: " + e);
        } finally {
            try { socket.close(); } catch (Exception ignored) {}
            System.out.println("Task finished in " + getName());
        }
    }
}
