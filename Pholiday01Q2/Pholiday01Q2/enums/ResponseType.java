package Pholiday01Q2.enums;

public enum ResponseType {
    PLACES_DISPONIBLES,     // Réponse avec le nombre de places disponibles
    SPECTACLE_NOT_FOUND,    // Spectacle non trouvé
    LIST_SPECTACLES,        // Liste des spectacles
    
    // Réponses de réservation
    RESERVATION_CONFIRMED,   // Réservation confirmée avec succès
    INSUFFICIENT_PLACES,     // Pas assez de places disponibles
    
    // Réponses de gestion (Admin)
    SPECTACLE_ADDED,        // Spectacle ajouté avec succès
    SPECTACLE_REMOVED,      // Spectacle supprimé avec succès
    SPECTACLE_MODIFIED,     // Spectacle modifié avec succès
    
    // Réponses d'erreur générales
    ERROR
}
