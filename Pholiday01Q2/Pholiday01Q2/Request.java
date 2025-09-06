package Pholiday01Q2;

import java.io.Serializable;

import Pholiday01Q2.enums.RequestType;

public class Request implements Serializable{
    private static final long serialVersionUID = 1L;

    private RequestType type;
    private String nameSpectacle;
    private int numberPlace;
    private String dateTime;
    private Long idSpectacle;
    //list all spectacle
    public Request(RequestType type) {
        this.type = type;
    }
    //consultation
    public Request(RequestType type, String nameSpectacle) {
        this.type = type;
        this.nameSpectacle = nameSpectacle;
    }
    //reservation
    public Request(RequestType type, String nameSpectacle, int numberPlace) {
        this.type = type;
        this.nameSpectacle = nameSpectacle;
        this.numberPlace = numberPlace;
    }
    //add
    public Request(RequestType type, String nameSpectacle, int numberPlace, String dateTime) {
        this.type = type;
        this.nameSpectacle = nameSpectacle;
        this.numberPlace = numberPlace;
        this.dateTime = dateTime;
    }
    //modify
    public Request(RequestType type, String nameSpectacle, int numberPlace, String dateTime, Long idSpectacle) {
        this.type = type;
        this.nameSpectacle = nameSpectacle;
        this.numberPlace = numberPlace;
        this.dateTime = dateTime;
        this.idSpectacle = idSpectacle;
    }
    public RequestType getType() {return type;}
    public void setType(RequestType type) {this.type = type;}
    public String getNameSpectacle() {return nameSpectacle;}
    public void setNameSpectacle(String nameSpectacle) {this.nameSpectacle = nameSpectacle;}
    public int getNumberPlace() {return numberPlace;}
    public void setNumberPlace(int numberPlace) {this.numberPlace = numberPlace;}
    public String getDateTime() {return dateTime;}
    public void setDateTime(String dateTime) {this.dateTime = dateTime;}
    public Long getIdSpectacle() {return idSpectacle;}
    @Override
    public String toString() {
        return "Request [type=" + type + ", nameSpectacle=" + nameSpectacle + ", numberPlace=" + numberPlace
                + ", dateTime=" + dateTime + ", idSpectacle=" + idSpectacle + "]";
    }
    
}
