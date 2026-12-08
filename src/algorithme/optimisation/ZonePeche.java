package algorithme.optimisation;

/**
 * Représente une zone de pêche avec ses caractéristiques.
 * Utilisé comme item dans l'algorithme du sac à dos.
 */
public class ZonePeche {

    private int    id;
    private String nom;
    private double latitude;
    private double longitude;
    private int    coutCarburant;    // en litres (poids dans le sac à dos)
    private double captureAttendue;  // en kg (valeur dans le sac à dos)
    private boolean disponible;      // false si alerte météo sur la zone

    public ZonePeche(int id, String nom, double latitude,
                     double longitude, int coutCarburant,
                     double captureAttendue) {
        this.id             = id;
        this.nom            = nom;
        this.latitude       = latitude;
        this.longitude      = longitude;
        this.coutCarburant  = coutCarburant;
        this.captureAttendue = captureAttendue;
        this.disponible     = true;
    }

    public int    getId()             { return id; }
    public String getNom()            { return nom; }
    public double getLatitude()       { return latitude; }
    public double getLongitude()      { return longitude; }
    public int    getCoutCarburant()  { return coutCarburant; }
    public double getCaptureAttendue(){ return captureAttendue; }
    public boolean isDisponible()     { return disponible; }
    public void setDisponible(boolean d) { this.disponible = d; }

    @Override
    public String toString() {
        return String.format("Zone[%d|%s|carb:%dL|cap:%.1fkg|%s]",
            id, nom, coutCarburant, captureAttendue,
            disponible ? "OK" : "FERMEE");
    }
}