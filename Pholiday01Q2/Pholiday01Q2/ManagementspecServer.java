package Pholiday01Q2;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.BindException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.channels.ReadPendingException;
import java.rmi.ServerRuntimeException;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.smartcardio.ResponseAPDU;

import Pholiday01Q2.enums.ResponseType;

public class ManagementspecServer {

    private int port=8081;
    private static final int MAX__CONNECTIONS=50;

    private SharedSpectacleData shalderData;
    private ExecutorService threadpool;
    private ServerSocket serverSocket;

    public ManagementspecServer(){
        shalderData =SharedSpectacleData.getInstance();
        threadpool= Executors.newFixedThreadPool(MAX__CONNECTIONS);
    }
    public void start(){
        try {
            serverSocket= new ServerSocket(port);
            System.out.println("Managementspectacle server startrd on port "+port);
            System.out.println("Waiting for admin connections ...");
            while(serverSocket !=null && !serverSocket.isClosed()){
                try{
                    Socket adminsocket = serverSocket.accept();
                    System.out.println("New mangemeent client : "+adminsocket);
                    threadpool.submit( new ManagementspecHandler(adminsocket,shalderData));
                    
                }catch(Exception e ){
                    if(serverSocket.isClosed()){
                        System.out.println("Server socket closed ,stopping management spectacle server ...");
                    }else{
                        e.printStackTrace();
                    }
                }
            }
        }catch (BindException e){
            System.out.println("ERROR: the port " + port + " is already in use.");
            System.out.println("Stopping management server...");
        } catch (Exception e) {
            System.out.println("ERROR: an unexpected error occurred in management server.");
            e.printStackTrace();
        }
    }
    public void stop(){
        try {
            System.out.println("Stopping management server...");
            if(!serverSocket.isClosed() && serverSocket !=null){
                serverSocket.close();
            }
            threadpool.shutdown();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public static void main(String[] args) {
        System.out.println("ManagementServer is running...");
        ManagementspecServer server = new ManagementspecServer();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down management server...");
            server.stop();
        }));
        server.start();
    }

    public class ManagementspecHandler implements Runnable{
        private Socket adminsocket;
        private SharedSpectacleData shalderData;
        
        public ManagementspecHandler(Socket adminsocket, SharedSpectacleData shalderData) {
            this.adminsocket = adminsocket;
            this.shalderData = shalderData;
        }
        
        @Override
        public void run(){
            try(
                ObjectOutputStream out =new ObjectOutputStream(adminsocket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(adminsocket.getInputStream())
            ){
                Request request =(Request) in.readObject();
                System.out.println("Received management request : "+request.getType()+" from admin : " +adminsocket);
                Reponse reponse;
                switch (request.getType()) {
                    case ADD_SPECTACLE:
                        reponse=handleAddspectacle(request);
                        break;
                    case REMOVE_SPECTACLE:
                        reponse=handleRemovespectacle(request);
                        break;
                    case MODIFY_SPECTACLE:
                        reponse =handleModifyspectacle(request);
                        break;
                    case LIST_SPECTACLES:
                        reponse= handeleListspectacle(request);
                        break;
                    case RESERVATION:
                        reponse = handleReservation(request);
                        break;
                    case CONSULTATION:
                        reponse = handleConsultation(request);
                        break;
                    default:
                        reponse= new Reponse(ResponseType.ERROR,"Invalid request type for management server: " + request.getType());
                        break;
                }

                out.writeObject(reponse);
                out.flush();

                System.out.println("Management response sent to admin : "+adminsocket+" , response type : "+reponse.getResponseType());
            } catch(Exception e ){
                System.out.println("ERROR: handling management client: " + adminsocket);
                e.printStackTrace();
            } finally {
                try {
                    if (adminsocket != null && !adminsocket.isClosed()) {
                        adminsocket.close();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        
        
        public Reponse handleAddspectacle(Request request){
            String name = request.getNameSpectacle();
            int totalPlaces =request.getNumberPlace();
            String dateTime =request.getDateTime();
            if(name == null || name.trim().isEmpty()){
                return new Reponse(ResponseType.ERROR, "Spectacle name cannot be empty.");
            }
            if(totalPlaces<=0){
                return new Reponse(ResponseType.ERROR, "Total places must be greater than zero.");
            }
            try{
                if(shalderData.addSpectacles(name, totalPlaces, dateTime)){
                    return new Reponse (ResponseType.SPECTACLE_ADDED,"Spectacle added successfully: " + name);
                }else{
                    return new Reponse(ResponseType.ERROR,"Failed to add spectacle , name or date might already exist .");
                }
            } catch (Exception e){
                return new Reponse(ResponseType.ERROR,"Invalid date format . please use dd/MM/yyyy HH:mm ");
            }

        }
        private Reponse handleRemovespectacle( Request request ){
            String name = request.getNameSpectacle();
            if(name == null || name.trim().isEmpty()){
                return new Reponse (ResponseType.ERROR,"Spectacle name cannot be empty.");
            }
            if(shalderData.removeSpectacle(name)){
                return new Reponse (ResponseType.SPECTACLE_REMOVED,"Spectaclee removed successfully : "+name);
            }else{
                return new Reponse (ResponseType.SPECTACLE_NOT_FOUND,"Spectacle not found :  "+name);
            }
        }
        private Reponse handleModifyspectacle(Request request){
            Long id = request.getIdSpectacle();
            if(id== null){
                return new Reponse(ResponseType.ERROR,"Spectacle ID cannot be null for modification.");
            }
            String newName =request.getNameSpectacle();
            int newTotalplaces= request.getNumberPlace();
            String neewdate =request.getDateTime();
            try {
                if(shalderData.modifySpectacle(id, newName, newTotalplaces, neewdate)){
                    return new Reponse(ResponseType.SPECTACLE_MODIFIED,"Spectacle modifiied successfully :"+newName);
                }else{
                    return new Reponse (ResponseType.ERROR," Failed to modify spectacle . ID not found or name/date conflict.");
                }
            } catch (Exception e) {
                return new Reponse(ResponseType.ERROR,"Invalid date format . please use dd/MM/yyyy HH:mm ");
            }
        }
        private Reponse handeleListspectacle(Request request ){
            String spectaclesList = shalderData.getAllSpectacles();
            return new Reponse(ResponseType.LIST_SPECTACLES, spectaclesList);
        }
        private Reponse handleReservation(Request request) {
            Spectacle spectacle = shalderData.findByName(request.getNameSpectacle());
            if(spectacle == null) {
                return new Reponse(ResponseType.SPECTACLE_NOT_FOUND, "Spectacle not found : " + request.getNameSpectacle());
            }
            if(request.getNumberPlace() <= 0) {
                return new Reponse(ResponseType.ERROR, "Invalid number of places requested : " + request.getNumberPlace());
            }
            List<Integer> siegesReserves = spectacle.reserverSiege(request.getNumberPlace());
            if (siegesReserves != null && !siegesReserves.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                for(int i = 0; i < siegesReserves.size(); i++) {
                    if(i > 0) sb.append(", ");
                    sb.append("Seat ").append(siegesReserves.get(i));
                }
                String message = "Reservation successful for " + request.getNumberPlace() + " places in spectacle: " + request.getNameSpectacle();
                return new Reponse(ResponseType.RESERVATION_CONFIRMED, request.getNumberPlace(), message, siegesReserves);
            } else {
                return new Reponse(ResponseType.INSUFFICIENT_PLACES, "Reservation failed, Not enough places available.");
            }
        }
        private Reponse handleConsultation(Request request) {
            Spectacle spectacle = shalderData.findByName(request.getNameSpectacle());
            if (spectacle == null) {
                return new Reponse(ResponseType.SPECTACLE_NOT_FOUND, "Spectacle not found : " + request.getNameSpectacle());
            }
            return new Reponse(ResponseType.PLACES_DISPONIBLES, "Spectacle found : " + spectacle.toString());
        }
    }

}

