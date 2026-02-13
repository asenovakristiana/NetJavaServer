package netJava2026_project_final_fn25657_version1;

import java.net.Socket;
import java.util.LinkedList;
import java.util.List;

public class ConnectionHandler implements Runnable {

    protected static List<Socket> pool = new LinkedList<>();

    public static void processRequest(Socket requestToHandle) {
        synchronized (pool) {
            pool.add(requestToHandle);
            pool.notifyAll();
        }
    }

    @Override
    public void run() {

        while (Server.running) {
            Socket connection;

            synchronized (pool) {
                while (pool.isEmpty() && Server.running) {
                    try {
                        pool.wait();
                    } catch (InterruptedException e) {
                        continue;
                    }
                }
                if (!Server.running) break;
                connection = pool.remove(0);
            }

            new Task(connection).start();
        }

        System.out.println("ConnectionHandler stopped.");
    }
}
