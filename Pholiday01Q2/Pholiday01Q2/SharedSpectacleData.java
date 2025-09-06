package Pholiday01Q2;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;

public class SharedSpectacleData{
    private static SharedSpectacleData instance;
    private Map<Long,Spectacle> spectacles;
    private Semaphore readSemaphore;
    private Semaphore writSemaphore;
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public SharedSpectacleData(){
        spectacles=new ConcurrentHashMap<>();
        readSemaphore=new Semaphore(10);
        writSemaphore=new Semaphore(1);
        intialiserSpectacle();
    }

    public static synchronized SharedSpectacleData getInstance(){
        if(instance==null){
            instance= new SharedSpectacleData();
        }
        return instance;
    }

    public void intialiserSpectacle(){
        try{
            writSemaphore.acquire();
            Spectacle s1 = new Spectacle( "Concert A", 100, LocalDateTime.of(2025, 9, 15, 20, 0));
            Spectacle s2 = new Spectacle( "Play B", 50, LocalDateTime.of(2025, 9, 16, 18, 0));
            Spectacle s3 = new Spectacle( "Wednesday", 175, LocalDateTime.of(2025, 9, 17, 19, 0));
            Spectacle s4 = new Spectacle("One Piece", 200, LocalDateTime.of(2025, 9, 6, 21, 0));


            spectacles.put(s1.getId(),s1);
            spectacles.put(s2.getId(),s2);
            spectacles.put(s3.getId(),s3);
            spectacles.put(s4.getId(),s4);

            System.out.println("SharedSpectacleData initialized with :"+spectacles.size()+"spectacles");

        } catch (InterruptedException e){
            Thread.currentThread().interrupt();
        }finally{
            writSemaphore.release();
        }
    }

    public Spectacle findByName(String name){
        try {
            readSemaphore.acquire();
            for(Spectacle s : spectacles.values()){
                if(s.getTitleSpectacle().equalsIgnoreCase(name)){
                    return s;
                }
            }
            return null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }finally{
            readSemaphore.release();
        }
    }
    public Spectacle findByDate( String dateTime){
        try {
            readSemaphore.acquire();
            LocalDateTime date = LocalDateTime.parse(dateTime,formatter);
            for(Spectacle s : spectacles.values()){
                if(s.getDateTime().equals(date)){
                    return s ;
                }
            }
            return null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }finally{
            readSemaphore.release();
        }
    }
    public String getAllSpectacles(){
        try {
            
            readSemaphore.acquire();
            StringBuilder sb = new StringBuilder();
            for(Spectacle s : spectacles.values()){
                sb.append(".").append(s.toString()).append("\n");
            }
            return sb.toString();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "ERROR: retrieving spectacles";
        }finally{
            readSemaphore.release();
        }
    }

    public Spectacle getById(Long id){
        try{
            readSemaphore.acquire();
            return spectacles.get(id);
        } catch( InterruptedException e){
            Thread.currentThread().interrupt();
            return null;
        } finally{
            readSemaphore.release();
        }
    }

    public boolean addSpectacles(String name , int totalPlaces , String dateTime){
        try {
            writSemaphore.acquire();
            readSemaphore.acquire(10);
            if(findByNameUnsafe(name)!=null){
                return false;
            }
            if(findByDateUnsafe(dateTime)!=null){
                return  false;
            }
            LocalDateTime date = LocalDateTime.parse(dateTime,formatter);
            Spectacle newspe = new Spectacle(name, totalPlaces, date);
            spectacles.put(newspe.getId(),newspe);
            return true;
        } catch (Exception e) {
            return false;
        } finally {
            readSemaphore.release(10);
            writSemaphore.release();
        }
    }

    public boolean removeSpectacle(String name){
        try {
            writSemaphore.acquire();
            readSemaphore.acquire(10);

            Spectacle spectacle =findByNameUnsafe(name);
            if(spectacle==null){
                return false;
            }
            spectacles.remove(spectacle.getId());
            return true;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }finally{
            readSemaphore.release(10);
            writSemaphore.release();
        }
    }

    public boolean modifySpectacle(Long id,String newname,int newTotalPlaces,String newDateTime){

        try{
            writSemaphore.acquire();
            readSemaphore.acquire(10);
            
            Spectacle spectacle = spectacles.get(id);
            if (spectacle == null) {
                return false;
            }
            Spectacle existName = findByNameUnsafe(newname);
            if(existName !=null && !existName.getId().equals(id)){
                return false;
            }
            Spectacle exiistDate = findByDateUnsafe(newDateTime);
            if(exiistDate!=null && !exiistDate.getId().equals(id)){
                return false;
            }
            LocalDateTime date =LocalDateTime.parse(newDateTime, formatter);
            spectacle.setDateTime(date);
            spectacle.setPlaceTotales(newTotalPlaces);
            spectacle.setTitleSpectacle(newname);
            return true;

        } catch(Exception e){
            return false;
        } finally{
            writSemaphore.release();
            readSemaphore.release(10);
        }
    }



    private Spectacle findByNameUnsafe(String name) {
        for (Spectacle s : spectacles.values()) {
            if (s.getTitleSpectacle().equalsIgnoreCase(name)) {
                return s;
            }
        }
        return null;
    }
    
    private Spectacle findByDateUnsafe(String dateTime) {
        try {
            LocalDateTime date = LocalDateTime.parse(dateTime, formatter);
            for (Spectacle s : spectacles.values()) {
                if (s.getDateTime().equals(date)) {
                    return s;
                }
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }


}