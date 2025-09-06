package Pholiday01Q2;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ConnectException;
import java.net.Socket;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

import Pholiday01Q2.enums.RequestType;
import Pholiday01Q2.enums.ResponseType;

public class Admin {
    private String host = "localhost";
    private int  port = 8081;

    private Scanner scanner;

    public Admin(){
        scanner= new Scanner(System.in);
    }

    public void start() {
        System.out.println(" Welcome to admin server...");
        System.out.println("Connecting to Management server at " + host + ":" + port);

        while (true) {
            afficherMenu();
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    AddSpectacle();
                    break;
                case 2:
                    RemoveSpectacle();
                    break;
                case 3:
                    ModifySpectacle();
                    break;
                case 4:
                    listerSpectacles();
                    break;
                case 5:
                    System.out.println(" Exiting...");
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
                    break;
            }
        }
    }

    private void afficherMenu() {
        System.out.println("Admin Menu : ");
        System.out.println("1. Add spectacle");
        System.out.println("2. Remove spectacle");
        System.out.println("3. Modify spectacle");
        System.out.println("4. List spectacles");
        System.out.println("5. Exit");
        System.out.print("Enter your choice: ");
    }
    
    private void AddSpectacle(){
        System.out.println("Adding spectacle ...");
        String name;
        do {
            System.out.println("Enter the name of spectacles : ");
            name = scanner.nextLine().trim();
            if(name.isEmpty()){
                System.out.println("name spectacle cannot be empty .");
                continue;
            }
            if(spectacleExists(name)){
                System.out.println("Nmae of spectacleiis already exists .please choose another name.");
                continue;
            }
        } while (name.isEmpty()|| spectacleExists(name));

        int  totalPlaces;
        do {
            System.out.println("Enter the total number of places : ");
            totalPlaces = scanner.nextInt();
            scanner.nextLine();
            if(totalPlaces<=0){
                System.out.println("Total number of places must be greater than zero.");
            }
        } while (totalPlaces<=0);

        String date;
        do {
            System.out.println("Enter the date of the spectacle (dd/MM/yyyy HH:mm):");
            date = scanner.nextLine();
            if (!verifiedDate(date)) {
                System.out.println(" Invalid date format. Please use dd/MM/yyyy HH:mm.");
                continue;
            }
            if (!dateIsFree(date)) {
                System.out.println("Date already booked, please choose another date.");
                continue;
            }
            break;
        } while (true);

        Request request = new Request ( RequestType.ADD_SPECTACLE,name,totalPlaces,date);
        Reponse reponse = envoyerRequest(request);
        if(reponse!= null ){
            if(reponse.getResponseType()==ResponseType.SPECTACLE_ADDED){
                System.out.println("Spectacle added successfully : "+reponse.getMessage());
            }else{
                System.out.println("ERROR addiing soectacle : "+ reponse.getMessage());
            }
        }
    }
    private void RemoveSpectacle(){
        System.out.println("Removing spectacle...");
        System.out.println("Enter the name of spectacles to removes : ");
        String name = scanner.nextLine().trim();
        
        if(name.isEmpty()){
            System.out.println("name spectacle cannot be empty .");
            return;
        }
        Request request = new Request(RequestType.REMOVE_SPECTACLE,name);
        Reponse reponse = envoyerRequest(request);
        if(reponse != null ){
            System.out.println("Spectacle removed successfully : "+reponse.getMessage());
        }else{
            System.out.println("ERROR removed soectacle : "+ reponse.getMessage());
        }
    }

    private void ModifySpectacle(){
        System.out.println("Modifying spectacle...");
        listerSpectacles();
        System.out.println();

        System.out.println("Enter the name of spectacles to modify : ");
        String name = scanner.nextLine().trim();
        
        if(name.isEmpty()){
            System.out.println("name spectacle cannot be empty .");
            return;
        }
        Long idspectacle = getIdSpectacle(name);
        if(idspectacle==null){
            System.out.println("Spectacle not found .");
            return;
        }

        String newName ;
        do {
            System.out.println("Enter the new name of spectacles : ");
            newName = scanner.nextLine().trim();
            if(newName.isEmpty()){
                System.out.println("name spectacle cannot be empty .");
                continue;
            }
            if(spectacleExists(newName) && !newName.equalsIgnoreCase(name)){
                System.out.println("Name of spectacle already exists. Please choose another name.");
                continue;
            }
            break;
        } while (true);

        int  newtotalPlaces;
        do {
            System.out.println("Enter the new total number of places : ");
            newtotalPlaces = scanner.nextInt();
            scanner.nextLine();
            if(newtotalPlaces<=0){
                System.out.println("Total number of places must be greater than zero.");
            }
        } while (newtotalPlaces<=0);

        String newdate;
        do {
            System.out.println("Enter the new date of the spectacle (dd/MM/yyyy HH:mm):");
            newdate = scanner.nextLine();
            if (!verifiedDate(newdate)) {
                System.out.println(" Invalid date format. Please use dd/MM/yyyy HH:mm.");
                continue;
            }
            if (!dateIsFree(newdate) && !newdate.equalsIgnoreCase(getSpectacleDateById(idspectacle))) {
                System.out.println("Date already booked, please choose another date.");
                continue;
            }
            break;
        } while (true);

        Request request = new Request ( RequestType.MODIFY_SPECTACLE,newName,newtotalPlaces,newdate,idspectacle);
        Reponse reponse =envoyerRequest(request);
        
        if(reponse != null && reponse.getResponseType()== ResponseType.SPECTACLE_MODIFIED){
            System.out.println("Spectacle modified successfully : "+reponse.getMessage());
        }else{
            System.out.println("ERROR modifying spectacle : "+(reponse != null ? reponse.getMessage() : "No response from server"));
        }
    }

    private void listerSpectacles(){
        System.out.println("Listing spectacles : ");

        Request request = new Request (RequestType.LIST_SPECTACLES);
        Reponse reponse = envoyerRequest(request);

        if(reponse.getResponseType ()== ResponseType.LIST_SPECTACLES){
            System.out.println("Specatacles : \n"+reponse.getMessage());
        }else{
            System.out.println("ERROR listing spectacles : "+reponse.getMessage());
        }
    }

    private boolean spectacleExists(String name ) {
        Request request = new Request ( RequestType.CONSULTATION,name);
        Reponse reponse =envoyerRequest(request);
        if(reponse !=null && reponse.getResponseType() == ResponseType.PLACES_DISPONIBLES){
            return true;
        }else{ return false;}
    }

    private Long getIdSpectacle(String name) {
        Request request = new Request(RequestType.LIST_SPECTACLES);
        Reponse reponse = envoyerRequest(request);
        if (reponse != null && reponse.getResponseType() == ResponseType.LIST_SPECTACLES) {
            String[] lines = reponse.getMessage().split("\n");
            for (String line : lines) {
                line = line.trim();
                if (line.isEmpty()) continue;
                if (line.toLowerCase().contains("titlespectacle=" + name.toLowerCase())) {
                    int idStart = line.indexOf("id=");
                    if (idStart >= 0) {
                        idStart += 3;
                        int idEnd = line.indexOf(",", idStart);
                        if (idEnd > idStart) {
                            try {
                                String idStr = line.substring(idStart, idEnd).trim();
                                return Long.parseLong(idStr);
                            } catch (NumberFormatException e) {
                                System.out.println("ERROR : parsing ID from line: " + line);
                            }
                        }
                    }
                }
            }
            System.out.println("Spectacle '" + name + "' not found in the list.");
        }
        return null;
    }

    // Ajoute cette méthode utilitaire pour obtenir la date d'un spectacle par son ID
    private String getSpectacleDateById(Long id) {
        Request request = new Request(RequestType.LIST_SPECTACLES);
        Reponse reponse = envoyerRequest(request);
        if (reponse != null && reponse.getResponseType() == ResponseType.LIST_SPECTACLES) {
            String[] lines = reponse.getMessage().split("\n");
            for (String line : lines) {
                line = line.trim();
                if (line.isEmpty()) continue;
                if (line.contains("id=" + id + ",")) {
                    int dateStart = line.indexOf("dateTime=");
                    if (dateStart >= 0) {
                        dateStart += "dateTime=".length();
                        int dateEnd = line.indexOf("]", dateStart);
                        if (dateEnd > dateStart) {
                            return line.substring(dateStart, dateEnd).trim();
                        }
                    }
                }
            }
        }
        return "";
    }
    private boolean verifiedDate(String date) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            formatter.parse(date);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    private boolean dateIsFree(String date) {
        Request request = new Request(RequestType.LIST_SPECTACLES);
        Reponse reponse = envoyerRequest(request);
        if (reponse != null && reponse.getResponseType() == ResponseType.LIST_SPECTACLES) {
            String[] spectacles = reponse.getMessage().split("\n");
            for (String spectacle : spectacles) {
                if (spectacle.contains(date)) {
                    return false;
                }
            }
        }
        return true;
    }
    
    private Reponse envoyerRequest(Request request) {
        try (
            Socket socket = new Socket(host, port);
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream())
        ) {

            out.writeObject(request);
            out.flush();
            Reponse reponse = (Reponse) in.readObject();
            return reponse;
            
        } catch (ConnectException e) {
            System.out.println(" Connection refused. Is the Management server running?");
            System.out.println("ERROR : " + e.getMessage());
            return null;
        } catch (IOException e) {
            System.out.println(" ERROR : in I/O operation: " + e.getMessage());
            return null;
        } catch (ClassNotFoundException e) {
            System.out.println(" ERROR :reading response from server: " + e.getMessage());
            return null;
        }
    }
    
    public static void main(String[] args){
        System.out.println("Admin is running ...");
        Admin admin = new Admin();
        admin.start();
    }
    
}

