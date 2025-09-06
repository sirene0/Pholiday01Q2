package Pholiday01Q2;

import java.io.Serializable;
import java.util.List;

import Pholiday01Q2.enums.ResponseType;

public class Reponse implements Serializable{

    private static final long serialVersionUID = 1L;
    
    private int nbPlacesReserved;
    private String message;
    private ResponseType responseType;
    private List<Integer> numberseat;
    
    public Reponse( ResponseType responseType,String message) {
        this.message = message;
        this.responseType = responseType;
        this.nbPlacesReserved=0;
        this.numberseat=null;
    }

    public Reponse( ResponseType responseType,int nbPlacesReserved, String message) {
        this.nbPlacesReserved = nbPlacesReserved;
        this.message = message;
        this.responseType = responseType;
        this.numberseat=null;
    }

    public Reponse( ResponseType responseType,int nbPlacesReserved, String message,  List<Integer> numberseat) {
        this.nbPlacesReserved = nbPlacesReserved;
        this.message = message;
        this.responseType = responseType;
        this.numberseat = numberseat;
    }

    public int getNbPlacesReserved() {return nbPlacesReserved;}
    public void setNbPlacesReserved(int nbPlacesReserved) {this.nbPlacesReserved = nbPlacesReserved;}
    public String getMessage() {return message;}
    public void setMessage(String message) {this.message = message;}
    public ResponseType getResponseType() {return responseType;}
    public void setResponseType(ResponseType responseType) {this.responseType = responseType;}
    public List<Integer> getNumberseat() {return numberseat;}
    public void setNumberseat(List<Integer> numberseat) {this.numberseat = numberseat;}

    @Override
    public String toString() {
        return "Reponse [nbPlacesReserved=" + nbPlacesReserved + ", message=" + message + ", responseType="
                + responseType + ", numberseat=" + numberseat + "]";
    }

    
    
}