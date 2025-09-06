package Pholiday01Q2;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.BindException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import Pholiday01Q2.enums.*;


public class ConsultationServer {
    private int port=8082;
    private static final int MAX_CONNECTIIONS =50;
    private SharedSpectacleData sharedData;
    private ExecutorService threadpool;
    private ServerSocket serversocket;
    
    public ConsultationServer(){
        sharedData=SharedSpectacleData.getInstance();
        threadpool=Executors.newFixedThreadPool(MAX_CONNECTIIONS);
    }

    public void start(){
        try {
            serversocket=new ServerSocket(port);
            System.out.println("ConsultationServer started on port   "+port);
            System.out.println("Waiting for client connections..");
            while(serversocket!=null && !serversocket.isClosed()){
                try {
                    Socket clientsoocket= serversocket.accept();
                    System.out.println("New consultation client conneted : "+clientsoocket);
                    threadpool.submit(new ConsultationHandler(clientsoocket,sharedData));
                } catch (Exception e) {
                    if(serversocket.isClosed()){
                        System.out.println("Serveer socket closeed , stopping consultation server ...");
                    }else{
                        e.printStackTrace();
                    }
                }
                
                
            }
        } catch (BindException e) {
            System.out.println("ERROR: the port "+port+" is already in use .");
            System.out.println(  "Stopping consultation server...");
        } catch(Exception e){
            System.out.println("ERROR: an unexpected error occured in consultaiion server .");
            e.printStackTrace();
        }
    }

    public void stop(){
        try{
            if(serversocket!=null && !serversocket.isClosed()){
                serversocket.close();
            }
            threadpool.shutdown();
        } catch ( Exception e){
            e.printStackTrace();
        }
    }

    public static void main(String[] args){
        System.out.println("ConsultationServer is running...");
        ConsultationServer server = new ConsultationServer();
        Runtime.getRuntime().addShutdownHook( new Thread(()-> {
            System.out.println("Shutting down consultation server ...");
            server.stop();}
        ));
        server.start();
    }
    public class ConsultationHandler implements Runnable{
        private Socket clientsocket;
        private SharedSpectacleData sharedData;
        
        public ConsultationHandler(Socket clientsocket, SharedSpectacleData sharedData) {
            this.clientsocket = clientsocket;
            this.sharedData = sharedData;
        }

        @Override
        public void run(){
            try(
                ObjectOutputStream out = new ObjectOutputStream(clientsocket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(clientsocket.getInputStream())
            ){

                Request request = (Request) in.readObject();
                System.out.println("Received consultation request :"+request.getType()+" from client : "+clientsocket);
                
                Reponse reponse ;
                switch (request.getType()) {
                    case CONSULTATION:
                        reponse = handleConsultation(request);
                        break;
                    case LIST_SPECTACLES:
                        reponse=handleListSpectacles(request);
                        break;
                    default:
                        reponse= new Reponse(ResponseType.ERROR,"Invalide request type for consultation server: "+request.getType());
                        break;
                }

                out.writeObject(reponse);
                out.flush();

                System.out.println("Consultation reeponsee to client : "+clientsocket+",reponse : "+reponse.getResponseType());

            } catch( Exception e){
                System.out.println("ERROR: handling consultation client :"+clientsocket);
                e.printStackTrace();
            }finally{

                try{
                    if(clientsocket!=null && !clientsocket.isClosed()){
                        clientsocket.close();
                    }
                }catch(Exception r){
                    r.printStackTrace();
                }
            }
        }
    
        private Reponse handleConsultation(Request request){
            // Interroge le serveur Management pour la consultation à jour
            try (
                Socket socket = new Socket("localhost", 8081);
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream())
            ) {
                out.writeObject(request);
                out.flush();
                Reponse reponse = (Reponse) in.readObject();
                return reponse;
            } catch (Exception e) {
                return new Reponse(ResponseType.ERROR, "ERROR: unable to consult spectacle from management server: " + e.getMessage());
            }
        }

        private Reponse handleListSpectacles(Request request){
            // Interroge le serveur Management pour la liste à jour
            try (
                Socket socket = new Socket("localhost", 8081);
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream())
            ) {
                out.writeObject(request);
                out.flush();
                Reponse reponse = (Reponse) in.readObject();
                return reponse;
            } catch (Exception e) {
                return new Reponse(ResponseType.ERROR, "ERROR: unable to get up-to-date spectacles from management server: " + e.getMessage());
            }
        }

    }
}
