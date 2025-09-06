package Pholiday01Q2;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;

public class Spectacle{

    private static Long compteurId =0L;
    private Long id ;
    private String titleSpectacle;
    private int placeTotales;
    private int placeDisponible;
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private LocalDateTime dateTime;
    private boolean[] siegeOccupes;
    private Semaphore reservationSemaphore;
    
    public Spectacle(String titleSpectacle, int placeDisponible, LocalDateTime dateTime) {
        this.id = ++compteurId;
        this.titleSpectacle = titleSpectacle;
        this.placeDisponible = placeDisponible;
        this.dateTime = dateTime;
        this.placeTotales=placeDisponible;
        this.siegeOccupes=new boolean[placeDisponible];
        this.reservationSemaphore=new Semaphore(1);
    }


    public Long getId() {return id;}
    public String getTitleSpectacle() {return titleSpectacle;}
    public void setTitleSpectacle(String titleSpectacle) {this.titleSpectacle = titleSpectacle;}
    public int getPlaceTotales() {return placeTotales;}
    public void setPlaceTotales(int placeTotales) {
        try {
            reservationSemaphore.acquire();
            this.placeTotales = placeTotales;
            // PROBLÈME ICI : vous recalculez mal placeDisponible
            // this.placeDisponible = placeDisponible; // ❌ ERREUR
            
            // CORRECTION : recalculer les places disponibles correctement
            int placesOccupees = 0;
            for (boolean siege : siegeOccupes) {
                if (siege) placesOccupees++;
            }
            this.placeDisponible = placeTotales - placesOccupees;
            
            // Redimensionner le tableau si nécessaire
            if (siegeOccupes.length != placeTotales) {
                boolean[] nouveauTableau = new boolean[placeTotales];
                System.arraycopy(siegeOccupes, 0, nouveauTableau, 0, 
                               Math.min(siegeOccupes.length, placeTotales));
                this.siegeOccupes = nouveauTableau;
            }
            // Ajoute la mise à jour ici aussi
            updatePlaceDisponible();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            reservationSemaphore.release();
        }
    
    }
    public int getPlaceDisponible() {return placeDisponible;}
    public void setPlaceDisponible(int placeDisponible) {this.placeDisponible = placeDisponible;}
    public String getFormatter() {return dateTime.format(formatter);}
    public LocalDateTime getDateTime() {return dateTime;}
    public void setDateTime(LocalDateTime dateTime) {this.dateTime = dateTime;}


    @Override
    public String toString() {
        return "Spectacle [id=" + id + ", titleSpectacle=" + titleSpectacle 
                + ", placeDisponible=" + placeDisponible + "/" + placeTotales+", dateTime=" + getFormatter()+ "]";
    }

    // Ajoute cette méthode utilitaire pour recalculer les places disponibles
    private void updatePlaceDisponible() {
        int occupees = 0;
        for (boolean occupe : siegeOccupes) {
            if (occupe) occupees++;
        }
        this.placeDisponible = placeTotales - occupees;
    }

    public List<Integer> reserverSiege(int nbPlaces){

        try {
            reservationSemaphore.acquire();
            List<Integer> siegeReserves=new ArrayList<>();
            if(nbPlaces>placeDisponible){
                return null;
            }
            int comp = 0;
            for(int i=0;i<siegeOccupes.length && comp<nbPlaces;i++){
                if(!siegeOccupes[i]){
                    siegeOccupes[i]=true;
                    siegeReserves.add(i+1);
                    comp++;
                }
            }
            // placeDisponible-=nbPlaces; // Supprime cette ligne
            updatePlaceDisponible(); // Ajoute cette ligne pour recalculer correctement
            return siegeReserves;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }finally{
            reservationSemaphore.release();
        }
    }

    public boolean reserverPlaces( int nbPlaces){
        List<Integer> seiges = reserverSiege(nbPlaces);
        if(seiges ==null){
            return false;
        }
        return true;
    }
    
    
}
