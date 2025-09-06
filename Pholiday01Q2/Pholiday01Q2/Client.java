package Pholiday01Q2;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ConnectException;
import java.net.Socket;
import java.util.Scanner;

import Pholiday01Q2.enums.RequestType;
import Pholiday01Q2.enums.ResponseType;

public class Client {
    private String host="localhost";
    private int consultationport = 8082;
    private int reservationport =8083;

    private Scanner scanner;

    public Client() {
        scanner=new Scanner(System.in);
    }

    public void start(){
        System.out.println("Welcome to client server...");
        System.out.println("Consultation server : "+host+" : "+consultationport);
        System.out.println("Reservation server : "+host+" : "+reservationport);
        while (true){
            afficherMenu();
            int choicee;
            try {
                choicee = Integer.parseInt(scanner.nextLine().trim());
            } catch (Exception e) {
                System.out.println("Invalid input. Please enter a number.");
                continue;
            }
            switch (choicee){
                case 1:
                    ConsulterSpectacles();
                    break;
                case 2:
                    ReserverPlaces();
                    break;
                case 3:
                    ListerSpectacles();
                    break;
                case 4:
                    System.out.println("Exiting...");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
                    break;
            }
        }
    }
    public void afficherMenu(){
        System.out.println(" Client Menu : ");
        System.out.println("1. Consultation of spectacles");
        System.out.println("2. Reservation of places");
        System.out.println("3. Listing of spectacles");
        System.out.println("4. Exit");
        System.out.print("Enter your choice: ");
    }

    private void ConsulterSpectacles(){
        System.out.println("Consulting spectacles ...");
        System.out.println("Enter the name of spectacle : ") ;
        String name=scanner.nextLine().trim();
        if(name.isEmpty()){
            System.out.println("Name of spectacle cannot be empty for consultation.");
            return;
        }
        Request request = new Request(RequestType.CONSULTATION,name);
        Reponse reponse = envoyerRequeestToConsultation(request);

        if (reponse != null) {
            if (reponse.getResponseType() == ResponseType.PLACES_DISPONIBLES) {
                System.out.println("Success: "+ reponse.getMessage());
            } else {
                System.out.println("ERROR: " + reponse.getMessage());
            }
        }
    }

    private void ReserverPlaces(){
        System.out.println("Reserving places ...");
        System.out.println("Enter the name of spectacle : ") ;
        String name=scanner.nextLine().trim();

        if(name.isEmpty()){
            System.out.println("Name of spectacle cannot be empty for RESERVATION.");
            return;
        }

        System.out.println("Enter the number of places to reserve :");
        int nbplaces;
        try {
            nbplaces = Integer.parseInt(scanner.nextLine().trim());
        } catch (Exception e) {
            System.out.println("Invalid number format.");
            return;
        }
        if(nbplaces<=0){
            System.out.println("Invalid number of places, must be greater than zero.");
            return;
        }
        Request request = new Request(RequestType.RESERVATION,name,nbplaces);
        Reponse reponse = envoyerRequeestToReservation(request);

        if(reponse==null){
            System.out.println("No response from Reservation server. Please check if the server is running.");
            return;
        }
        switch(reponse.getResponseType()){
            case RESERVATION_CONFIRMED:
                System.out.println("Success: "+reponse.getMessage());
                if( reponse.getNumberseat()!=null && !reponse.getNumberseat().isEmpty()){
                    System.out.print("Your seat number(s): ");
                    for(int i=0;i<reponse.getNumberseat().size();i++){
                        if(i>0) System.out.print(", ");
                        System.out.print(reponse.getNumberseat().get(i));
                    }
                    System.out.println();
                    System.out.println("Please keep this information for your records."); 
                }
                break;
            case INSUFFICIENT_PLACES:
                System.out.println("ERROR: "+reponse.getMessage());
                break;
            case SPECTACLE_NOT_FOUND:
                System.out.println("ERROR: "+reponse.getMessage());
                break;
            default:
                System.out.println("ERROR: "+reponse.getMessage());
                break;
        }
    }

    private void ListerSpectacles(){
        System.out.println("Listing all spectacles...");
        Request request = new Request (RequestType.LIST_SPECTACLES);
        Reponse reponse = envoyerRequeestToConsultation(request);
        if (reponse != null) {
            if (reponse.getResponseType() == ResponseType.LIST_SPECTACLES) {
                System.out.println("Spectacles:");
                System.out.println(reponse.getMessage());
            } else {
                System.out.println("ERROR: " + reponse.getMessage());
            }
        }
    }
    private Reponse envoyerRequeestToConsultation(Request request){
        return envoyerRequest(request,host,consultationport,"Consultation");
    }
    private Reponse envoyerRequeestToReservation(Request request){
        return envoyerRequest(request,host,reservationport,"Reservation");
    }
    private Reponse envoyerRequest(Request request,String host,int port,String serverType ){
        try(
            Socket client = new Socket(host,port);
            ObjectOutputStream out = new ObjectOutputStream(client.getOutputStream());
            ObjectInputStream in = new ObjectInputStream(client.getInputStream())
        ){
            out.writeObject(request);
            out.flush();

            Reponse reponse = (Reponse) in.readObject();
            return reponse;

        } catch (ConnectException e){
            System.out.println("ERROR : Connection refused to "+serverType+" server. Is the server running?");
            System.out.println("ERROR : "+e.getMessage());
            System.out.println("TIP: Start the " + serverType + " server on port " + port + " before using this feature.");
            return null;
        }catch(IOException e){
            System.out.println("ERROR : in I/O operation with "+serverType+" server : "+e.getMessage());
            if(e.getMessage() == null) {
                System.out.println("TIP: The " + serverType + " server may not be running, the port " + port + " is blocked, or the server crashed.");
            }
            return null;
        }catch (ClassNotFoundException e){
            System.out.println("ERROR : reading response from "+serverType+" server : "+e.getMessage());
            return null;
        }
    }
    
    public static void main(String[] args){
        System.out.println(" client is running...");
        Client client = new Client();
        client.start();
    }
}

