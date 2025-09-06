package Pholiday01Q2;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.BindException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import Pholiday01Q2.enums.RequestType;
import Pholiday01Q2.enums.ResponseType;

public class ReservationServer {
    private int port = 8083;
    private static final int MAX_CONNECTIONS = 50;

    private ExecutorService threadpool;
    private ServerSocket serversocket;

    public ReservationServer() {
        threadpool = Executors.newFixedThreadPool(MAX_CONNECTIONS);
    }

    public void start() {
        try {
            serversocket = new ServerSocket(port);
            System.out.println("Reservation server started on port " + port);
            System.out.println("Waiting for new client connections...");
            while (serversocket != null && !serversocket.isClosed()) {
                try {
                    Socket clientsocket = serversocket.accept();
                    System.out.println("New reservation client connected : " + clientsocket);
                    threadpool.submit(new ReservationHandler(clientsocket));
                } catch (Exception e) {
                    if (serversocket.isClosed()) {
                        System.out.println("Server closed, stopping reservation server...");
                    } else {
                        e.printStackTrace();
                    }
                }
            }
        } catch (BindException e) {
            System.out.println("ERROR: the port " + port + " is already in use.");
            System.out.println("Stopping reservation server ...");
        } catch (Exception e) {
            System.out.println("ERROR: an unexpected error occurred in reservation server.");
            e.printStackTrace();
        }
    }

    public void stop() {
        try {
            System.out.println("Stopping reservation server...");
            if (serversocket != null && !serversocket.isClosed()) {
                serversocket.close();
            }
            threadpool.shutdown();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        System.out.println("ReservationServer is running");
        ReservationServer server = new ReservationServer();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down reservation server ...");
            server.stop();
        }));
        server.start();
    }

    public class ReservationHandler implements Runnable {
        private Socket clientsocket;

        public ReservationHandler(Socket clientsocket) {
            this.clientsocket = clientsocket;
        }

        @Override
        public void run() {
            try (
                ObjectOutputStream out = new ObjectOutputStream(clientsocket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(clientsocket.getInputStream())
            ) {
                Request request = (Request) in.readObject();
                System.out.println("Received reservation request : " + request.getType() + " from client : " + clientsocket);

                Reponse reponse;
                switch (request.getType()) {
                    case RESERVATION:
                        reponse = proxyToManagement(request);
                        if (reponse == null || reponse.getResponseType() == null) {
                            reponse = new Reponse(ResponseType.ERROR, "Reservation failed: no response or invalid response from management server.");
                        }
                        break;
                    case LIST_SPECTACLES:
                        reponse = proxyToManagement(request);
                        if (reponse == null) {
                            reponse = new Reponse(ResponseType.ERROR, "No response from management server for LIST_SPECTACLES.");
                        }
                        break;
                    default:
                        reponse = new Reponse(ResponseType.ERROR, "Invalid request type for reservation server: " + request.getType());
                        break;
                }
                out.writeObject(reponse);
                out.flush();
                System.out.println("Reservation response sent to client : " + clientsocket + ", response : " + reponse.getResponseType() + ", message : " + reponse.getMessage());
            } catch (Exception e) {
                System.out.println("ERROR: handling of reservation client :" + clientsocket);
                e.printStackTrace();
            } finally {
                try {
                    if (clientsocket != null && !clientsocket.isClosed()) {
                        clientsocket.close();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        private Reponse proxyToManagement(Request request) {
            try (
                Socket socket = new Socket("localhost", 8081);
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream())
            ) {
                out.writeObject(request);
                out.flush();
                Reponse reponse = (Reponse) in.readObject();
                if (reponse == null) {
                    return new Reponse(ResponseType.ERROR, "No response from management server.");
                }
                return reponse;
            } catch (Exception e) {
                return new Reponse(ResponseType.ERROR, "ERROR: unable to communicate with management server: " + e.getMessage());
            }
        }
    }
}
